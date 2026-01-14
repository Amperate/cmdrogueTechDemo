package com.ampr8.cmdrogue.game.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.characters.npcs.GaryTheGuide;
import com.ampr8.cmdrogue.game.characters.npcs.MurphyTheMerchant;
import com.ampr8.cmdrogue.game.characters.npcs.NPCs;
import com.ampr8.cmdrogue.game.enemies.Bandit;
import com.ampr8.cmdrogue.game.enemies.Combat;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.enemies.Enemy;
import com.ampr8.cmdrogue.game.enemies.Goblin;
import com.ampr8.cmdrogue.game.enemies.Slime;
import com.ampr8.cmdrogue.game.items.Container;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNodes;

public class CMDRogue {


    //initialize classes...
    public static HistoryLog historyLog = new HistoryLog();
    private static ArrayList<String> helpList = new ArrayList<>();

    //establish where furnace is for smelting
    public static final String FURNACE_COORDKEY = "4,0";

    //hardcoded debug mode for stack traces
    private static final boolean DEBUG_MODE = false;

    public static boolean isDebugMode() {
        return DEBUG_MODE;
    }

    static {
        helpList.add("-------Environment-------");
        helpList.add("'north'/'south'/'east'/'west' = Move in that direction to adjacent map tile.");
        helpList.add("'pick up [item name]' = Pick up an item. Type [all] instead to pick up all items in tile.");
        helpList.add("'search' = Search the area for containers (berry bushes, logs, etc) to gather resources from.");
        helpList.add("'chop' = at appropriate location, chop wood for resources.");
        helpList.add("'dig' = at appropriate location, dig for resources.");
        helpList.add("'mine' = at appropriate location, mine for resources.");
        helpList.add("");
        helpList.add("-------Player-------");
        helpList.add("'drop [item name]' = Drop an item.");
        helpList.add("'use [item name]' = use selected item, if applicable.");
        helpList.add("'equip [weapon name]' = equip designated weapon if present in inventory.");
        helpList.add("'unequip [weapon name]' =  unequip designated weapon if equipped.");
        helpList.add("'wait [minutes]' = wait however many minutes in place.");
        helpList.add("'rest' = after 6pm and at appropriate spot, rest to restore health and pass time.");
        helpList.add("'craft [item] [amount]' = if materials in inventory, crafts [amount] [item]s. Can also enter 'all' for max possible eg craft bandage all");
        helpList.add("'smelt [item] [amount]' = at furnace, smelts [amount] of [item] if materials in inventory. Can also enter 'all' for max possible eg smelt iron bar all");
        helpList.add("'craft help' = displays all crafting recipes.");
        helpList.add("");
        helpList.add("-------Display-------");
        helpList.add("'inventory'/'inv' = Check your inventory.");
        helpList.add("'status' = displays the Player's current stats.");
        helpList.add("'time' = displays the current time.");
        helpList.add("");
        helpList.add("-------Other-------");
        helpList.add("'help' = displays relevant helpList of acceptable commands");
        helpList.add("'history [n]' = displays last n entries of history log (or all if no integer n is entered)");
        helpList.add("'exit' = Quit the game.");
    }

    //and the main event of course!
    public static void main(String[] args)
    {
        Scanner inputScanner = new Scanner(System.in);

        //need to have the player prompt for their character's name THEN create the player character with that name
        Player player = new Player("");

        if (player.isConsoleMode()) {clearConsole();}

        //welcome message
        if (player.isConsoleMode()) {System.out.println("Welcome to CommandRogue!");}

        //prompt the user to name their character
        if (player.isConsoleMode()) {System.out.println();}
        if (player.isConsoleMode()) {System.out.print("Enter your character's name: ");}
        String chosenName = inputScanner.nextLine().trim();

        while (chosenName.isEmpty())
        {
            System.out.print("Please enter a valid name:");
            chosenName = inputScanner.nextLine();
        }

        if (player.isConsoleMode()) {System.out.println("Oh, you said '" + chosenName + "', right? (re-enter to confirm name)");} //future logic for goofy mis-hearing of name myb
        String confirmation = inputScanner.nextLine().trim();

        while (!confirmation.equals(chosenName))
        {
            if (player.isConsoleMode()) {System.out.println("Wait - now you're saying '" + confirmation + "', aren't you? (change detected, re-enter to confirm)");}
            String newConfirmation = inputScanner.nextLine().trim();
            chosenName = confirmation;
            confirmation = newConfirmation;
        }

        player.setName(chosenName);
        historyLog.newEntry("Greetings, " + player.getName() + "!");
        displayHelpList();

        ItemMap.initiateItemsInMap();
        GatheringNodes.instantiateGatheringNodes();

        historyLog.updateEntry("----------------------------------------------------------------------------------------------------------", true);

        //display initial output
        historyLog.updateEntry(player.handlePlayerMovement("", true, false, false), true);

        //blockedChecker     
        String[] blockedParts = player.blockedChecker("", player.getX(), player.getY(), true);     
        historyLog.updateEntry(blockedParts[1], true);

        //spawn initial berry bushes and containers!
        Container.spawnContainers(player);

        initiateEnemies();

        //get NPCMap && make an initialList
        HashMap<String, ArrayList<NPCs>> NPCMap = NPCs.getNPCMap();

        //declare initial NPCs
        MurphyTheMerchant murphy = new MurphyTheMerchant();
        GaryTheGuide gary = new GaryTheGuide();

        //and finally put the initialNPCs in the map
        NPCMap.computeIfAbsent("2,3", k -> new ArrayList<>()).add(murphy);
        NPCMap.computeIfAbsent("2,1", k -> new ArrayList<>()).add(gary);

        boolean running = true;
        boolean clearOutput = false;

        while (running) 
        {
            //snatch dat input
            String userInput = inputScanner.nextLine().toLowerCase().trim();
            
            String[] exploringResults = {};

            //now do som'n with it
            try {

                exploringResults = CommandHandlers.handleExploring(userInput, 
                                                                            player, 
                                                                            running, 
                                                                            inputScanner, 
                                                                            Enemies.getPopulationLimit(), 
                                                                            historyLog);
            } catch (IllegalArgumentException e) {
                System.out.println("An error occurred while processing your command: " + e.getMessage());
                if (DEBUG_MODE) {e.printStackTrace(); continue;}
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                if (DEBUG_MODE) {e.printStackTrace(); continue;}
            }

            //now save that stuff
            running = Boolean.parseBoolean(exploringResults[0]);
            Enemies.setPopulationLimit(Integer.parseInt(exploringResults[1]));
            String outputMessage = exploringResults[2];
            clearOutput = Boolean.parseBoolean(exploringResults[3]);
            String historyResult = exploringResults[4];

            //wait are there enemies?
            String[] enemyCheck = checkForEnemies(player);
            boolean enemiesPresent = Boolean.parseBoolean(enemyCheck[0]);

            // proceed to history handling

            if (!historyResult.isEmpty())
            {
                boolean displayHistory = Boolean.parseBoolean(historyResult);

                //double-check
                if (displayHistory)
                {
                    //println the whole enchilada
                    if (player.isConsoleMode()) {System.out.println(outputMessage);}
                }
            }

            else if (clearOutput && !player.getWasInCombat())
            {
                historyLog.newEntry(outputMessage);
            }

            else if (player.getIsFleeing() && player.getInCombat())
            {
                historyLog.newEntry(outputMessage);
                player.setIsFleeing(false);
            }

            else if (clearOutput)
            {
                historyLog.newEntry(outputMessage);
            }

            else if (!clearOutput)
            {
                historyLog.updateEntry(outputMessage, true);
            }

            else  
            {
                historyLog.updateEntry(outputMessage, true);
            }
            
            // so you said there *were* enemies?
            if (enemiesPresent)
            {
                while (enemiesPresent)
                {
                    historyLog.updateEntry(enemyCheck[1], true);

                    //goofiness to follow
                    int enemyCount = Enemies.getEnemiesAt(player.getX(), player.getY()).size();
    
                    List<String> removedItems = Combat.combatPrompter(player, inputScanner, player.getCurrentTime(), player.getDayCounter(), player.getDayStage(), player.getX() + "," + player.getY(), historyLog);
    
                    ItemMap.removeItemsFromCombat(removedItems, player.getX() + "," + player.getY());

                    enemyCheck = checkForEnemies(player);

                    enemiesPresent = Boolean.parseBoolean(enemyCheck[0]);

                    if (player.getExiting())
                    {
                        running = false;
                        outputMessage = "";
                        break;
                    }
    
                    if (player.getIsFleeing() && !enemiesPresent)
                    {
                        outputMessage = "\n\n";
                        player.setIsFleeing(false);
                    }

                    else if (player.getIsFleeing() && enemiesPresent)
                    {
                        player.setIsFleeing(false);
                    }
    
                    else
                    {
                        if (enemyCount > 1)
                        {
                            outputMessage = "\n\nAll enemies defeated";

                            //simple and fun for the whole family - its the little things that make games great
                            for (int i = 1; i <= enemyCount; i++)
                                {outputMessage += "!";}
                        }
                        
                        else
                            {outputMessage = "\n\nEnemy defeated!";}


                        outputMessage += "\n\n" + player.handlePlayerMovement("", true, false, false);
                    }
                }

                    if (running)
                    {
                        outputMessage += "\n\nAll is now relatively calm, not a hostile creature in sight.";
                        historyLog.updateEntry(outputMessage, true);
                    }
                    
            }

            else
            {
                if (running)
                    {outputMessage += "\n\nAll is relatively calm, not a hostile creature in sight";}
            }
        }

        inputScanner.close();
    }

    public static void initiateEnemies() {
        //spawn initial enemies w/ coords != player spawn (2,2)
        Enemy namedSlime = new Slime();
        Enemy namedSlime2 = new Slime();
        Enemy namedGoblin = new Goblin();
        Enemies.spawnEnemy(1, 1, new Bandit());
        Enemies.spawnEnemy(1, 0, new Slime());
        Enemies.spawnEnemy(0, 2, namedSlime);
        Enemies.spawnEnemy(0, 2, namedSlime2);
        Enemies.spawnEnemy(1, 3, new Goblin());
        Enemies.spawnEnemy(1, 3, new Slime());
        Enemies.spawnEnemy(4, 0, new Goblin());
        Enemies.spawnEnemy(4, 0, namedGoblin);
        namedSlime.setUnitName("Slime 1");
        namedSlime2.setUnitName("Slime 2");
        namedGoblin.setUnitName("Goblin 2");

    }

    //only ever called from backend, no need to check console mode
    public static void displayHelpList()
    {
        for (String command : helpList) 
        {
            System.out.println("- " + command);
        }
        System.out.println("To see this list again, type 'help'.");
    }

    public static String updateOutput(int x, int y)
    {

        String output = "";

        switch (y)
        {
            case 0:
            switch (x)
            {
                case 0:
                    output = "A solemn temple rests between some trees.";
                    break;
                case 1:
                    output = "An evergreen forest sprawls around you; deer can be heard and seen occasionally.";
                    break;
                case 2:
                    output = "A fort with plentiful guards towers over the scenery.";
                    break;
                case 3:
                    output = "An apple orchard fills the air with a sweet fragrance.";
                    break;
                case 4:
                    output = "A shallow cave and charred remains mark the shelter of many a passerby over the years.";
                    break;
                default: 
                    output = "x error"; 
                    break;
            }
            break;

            case 1:
            switch (x)
            {
                case 0:
                    output = "A village of hunters teems with youths preparing for the evening's hunt.";
                    break;
                case 1:
                    output = "An ancient monument sits, holding secrets long forgotten.";
                    break;
                case 2:
                    output = "A strange circular ring made of concrete sits on a platform. A piece has broken off and lies near it.";
                    break;
                case 3:
                    output = "The walls to a bustling city stand defensively before you.";
                    //make a fixed "dungeon" for the city proper
                    break;
                case 4:
                    output = "A shipyard is quiet for the moment, with everyone away to feast.";
                    break;
                default: 
                    output = "y error";
                    break;
            }
            break;

            case 2:
            switch (x)
            {
                case 0:
                    output = "Dozens of hills roll and bountiful flowers bloom around you in a grassy plain.";
                    break;
                case 1:
                    output = "Farmers tend to their fields of crops as you take in the scenery.";
                    break;
                case 2:
                    output = "An intricate fountain is centered here... you can't tell whether it's of a mermaid or a siren.";
                    break;
                case 3:
                    output = "Several kinds of animals graze in pastures around the area.";
                    break;
                case 4:
                    output = "A mill buzzes with the sounds of saws and creaks of the wheel turning in the river.";
                    break;
                default: 
                    output = "x error";
                    break;
            }
            break;

            case 3:
            switch (x)
            {
                case 0:
                    output = "A crane watches over the marsh before you from a tree nearby. Was that an alligator hiss you heard?";
                    break;
                case 1:
                    output = "This rocky outcropping is hard to traverse, but you see some pools with aquatic life thriving in them.";
                    break;
                case 2:
                    output = "An inn makes itself the centerpiece to this market; traders proclaim the exoticism of their wares all around you.";
                    break;
                case 3:
                    output = "Cozy cottages line the streets in this calm neighborhood.";
                    break;
                case 4:
                    output = "The forest groans as its trees topple at this logging site... but the villagers need homes built to be safe.";
                    break;
                default: 
                    output = "x error";
                    break;
            }
            break;

            case 4:
            switch (x)
            {
                case 0:
                    output = "A fishing village seems to be collectively waiting in quiet anticipation for the next big catch.";
                    break;
                case 1:
                    output = "A humble lighthouse stands tall on the coast here, warning sailors of the nearby rocky waters.";
                    break;
                case 2:
                    output = "The shoreline is flecked with swimmers and fish alike as waves crash against the beach in their relaxing, rumbling rhythm.";
                    break;
                case 3:
                    output = "You see a harbor has several large vessels preparing to go back out to sea again.";
                    break;
                case 4:
                    output = "This port town may seem crowded, but it still has an air of welcoming about it. ";
                    break;
                default: 
                    output = "x error";
                    break;
            }
            break;

            default: 
                output = "y error"; 
                break;
        }

        return output;
    }
    
    public static String[] dayTickoverCheck(int time, int dayCounter)
    {
        while (time >= 1440) 
        {
            time -= 1440;
            dayCounter++;
        }

        String dayMessage = "\nDay " + dayCounter;

        return new String[]{Integer.toString(time), Integer.toString(dayCounter), dayMessage};
    }

    public static String dayStageChecker(double time)
    {
        String currentDayStage = "";

            if (time >= 1080 || (time >= 0 && time < 360)) 
                {currentDayStage = "night";}

            else 
                {currentDayStage = "day";}

        return currentDayStage;
    }

    public static String[] restSafetyChecker(int x, int y, Player player)
    {
        String outputMessage = "\n\n";

        if ((x == 2 && y == 3) || (x == 0 && y == 1) || (x == 4 && y == 0))
        {
            outputMessage += "This seems like a safe place to rest at night...";

            if (Enemies.isEnemyAt(x, y))
            {
                outputMessage += "\nAn enemy's presence makes this place unsafe, however.";

                return new String[] {"false", outputMessage};
            }
            else return new String[] {"true", outputMessage};
        }

        else if (player.getCurrentHealth() < 30)
        {
            outputMessage += "You'll have to rest somewhere else...";
            return new String[] {"false", outputMessage};
        }

        else return new String[] {"false", ""};
    }

    public static void spawnPotion(int x, int y)
    {
        int xPotion = (int) Math.round(Math.random() * 4);
        int yPotion = (int) Math.round(Math.random() * 4);

        while (x == xPotion && y == yPotion)
        {
            xPotion = (int) Math.round(Math.random() * 4);
            yPotion = (int) Math.round(Math.random() * 4);
        }

        ItemMap.addItemToMap(xPotion + "," + yPotion, Item.getItemFromIndex("Small Healing Potion"));

    }

    public static String timeWriter(int time, int dayCounter)
    {
        int timeHours = (int) Math.floor(time / 60);
        int timeMinutes = (int) time % 60;
        boolean singleDigitClause = false;

        String outputMessage = "\n";

        if (timeMinutes < 10) {singleDigitClause = true;}

        if (time == 720) 
        {
            outputMessage += "12:00 pm";     
        }

        else if (time > 720) 
        {
            if (time < 780)
            {
                if (!singleDigitClause) 
                    {outputMessage += "12:" + timeMinutes + " pm";}
                else
                    {outputMessage += "12:0" + timeMinutes + " pm";}
            }

            else if (time < 1440) 
            {
                if (!singleDigitClause) 
                    {outputMessage += (timeHours - 12) + ":" + timeMinutes + "pm";}
                else 
                    {outputMessage += (timeHours - 12) + ":0" + timeMinutes + " pm";}
            }

            else
            {
                String[] newTime = dayTickoverCheck(time, dayCounter);
                String message = timeWriter(Integer.parseInt(newTime[0]), Integer.parseInt(newTime[1]));

                outputMessage += message;
            }
        }

        else if (time == 0) 
        {
            outputMessage += "12:00 am";
        }

        else if (time < 60)
        {
            if (!singleDigitClause) {outputMessage += "12:" + timeMinutes + " am";}
            else {outputMessage += "12:0" + timeMinutes + " am";}
        }

        else
        {
            if (!singleDigitClause) {outputMessage += timeHours + ":" + timeMinutes + " am";}
            else {outputMessage += timeHours + ":0" + timeMinutes + " am";}
        }

        return outputMessage;
    }

    public static void clearConsole() {
        try 
        {
            if (System.getProperty("os.name").contains("Windows")) 
                {new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();} 

            else 
            {
                // For Unix/Linux/macOS
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } 

        catch (Exception e) 
            {System.out.println("Unable to clear console.");}
    }
    

    public static boolean checkIsNumber(String x)
    {
        try
        {
            Integer.parseInt(x);
            return true;
        }

        catch (NumberFormatException e)
        {return false;}
    }

    public static String[] checkForEnemies(Player player)
    {
        String message = "";
        boolean enemiesPresent = false;

        if (Enemies.isEnemyAt(player.getX(), player.getY()))
        {
            enemiesPresent = true;

            List<Enemy> currentEnemies = Enemies.getEnemiesAt(player.getX(), player.getY());

            if (currentEnemies.size() == 1)
            {
                Enemy enemy = currentEnemies.getFirst();
                String encounterMessage = "\nEnemy " + enemy.getName() + " encountered!\n";
                message += encounterMessage;
            }

            else 
            {
                String encounterMessage = "\nMultiple enemies spotted";

                for (int i = 1; i < currentEnemies.size(); i++)
                {encounterMessage += "!";}

                message += encounterMessage + "\n";
            }

        }

        return new String[] {Boolean.toString(enemiesPresent), message};
    }

    public static String gameOver(Player player)
    {
        String message = "Game Over!";

        message += "\n\n" + player.getName()
        + "\nDays Survived: " + player.getDayCounter()
        + "\n" + player.displayKillCounters()
        + "\nItems Used: " + player.getUsedItemCount();

        //credits go here
        message += "\n\n\n-----------------CREDITS-----------------";
        message += "\n\nA game demo created by Jeremy Graham.\nBut I couldn't have done it without help..."
        + "\n\nChatGPT helped me teach myself how to code, and for that I have to mention this would not exist in anywhere near as nice a form without you Tensoon."
        + "\n\nMy go-to playtesters, my girlfriend and my brother, for playtesting and giving feedback on even the earliest, dinkiest versions of the game."
        + "\n\nMy family, for always supporting me through thick and thin."
        + "\n\nMy friends, without whom I would not be here today.";

        message += "\n\n\nAnd thank you, for playing the game!!!";

        player.setExiting(true);

        return message;
    }

    public static String italicizeString(String italicizeMe, Player player)
    {
        if (player.isConsoleMode()) {
        italicizeMe = "\033[3m" + italicizeMe + "\033[0m";
        }

        else {
            return "<em>" + italicizeMe + "</em>";
        }

        return italicizeMe;
    }
}
