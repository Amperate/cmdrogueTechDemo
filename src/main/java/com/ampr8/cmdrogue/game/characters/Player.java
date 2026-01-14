package com.ampr8.cmdrogue.game.characters;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.ampr8.cmdrogue.game.characters.npcs.GaryTheGuide;
import com.ampr8.cmdrogue.game.characters.npcs.MurphyTheMerchant;
import com.ampr8.cmdrogue.game.characters.npcs.NPCs;
import com.ampr8.cmdrogue.game.characters.npcs.NpcHelperMap;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.enemies.Enemy;
import com.ampr8.cmdrogue.game.items.Container;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNodes;

public class Player extends Characters {

    //Stats
    private int currentTime = 360; //start time 6 am
    private String dayStage = "morning";
    private int dayCounter = 1;
    
    private int level = 1;
    private int currentXP = 0;
    private int xpToNextLevel = 100;


    //Combat-relevant stuff
    private boolean wasInCombat = false;
    private boolean isDodging = false;
    private boolean isWaiting = false;
    private boolean isFleeing = false;
    private String fleeDirection = "";
    private boolean combatPromptRefresh = true;

    //NPCs related variables!
    public ArrayList<String> lastDialogueOptions = new ArrayList<>();
    public String lastDialogueChoice = "";
    public String lastRawDialogueChoice = "";
    public boolean boughtSomething = false;
    public boolean canMove = true;

    //System && counters
    public String lastInput = "";   //may not need this after all but leaving for now
    private boolean exitingGame = false;
    private int usedItemCount = 0;
    public HashMap<String[], Integer> NPCEncounterMap = new HashMap<>();
    public HashMap<String, Integer> killCounterMap = new HashMap<>();

    public Player(String name)
    {
        super(name);
        setX(2);
        setY(2);

        setMaxHealth(100);
        setCurrentHealth(100);
        setAttack(10);
        setTempAttack(this.getAttack());
        setMaxStamina(100);
        setCurrentStamina(100);
        setHasMagic(false);
        inventory.addGoldToThis(50);
    }
    

    //Getters
    //Stats getters
    public int getCurrentTime() {return currentTime;}
    public String getDayStage() {return dayStage;}
    public int getDayCounter() {return dayCounter;}
    public int getLevel() {return level;}
    public int getCurrentXP() {return currentXP;}
    public int getXpToNextLevel() {return xpToNextLevel;}


    //Combat getters
    public boolean getWasInCombat() {return wasInCombat;}
    public boolean getIsDodging() {return isDodging;}
    public boolean getIsWaiting() {return isWaiting;}
    public boolean getIsFleeing() {return isFleeing;}
    public String getFleeDirection() {return fleeDirection;}
    public boolean getCombatPromptRefresh() {return combatPromptRefresh;}

    //NPCs related getters
    public ArrayList<String> getLastDialogueOptions() {return lastDialogueOptions;}
    public String getLastDialogueChoice() {return lastDialogueChoice;}

    //System and stats getters
    public String getLastInput() {return lastInput;}
    public boolean getExiting() {return exitingGame;}
    public int getUsedItemCount() {return usedItemCount;}
    public HashMap<String[], Integer> getNPCEncounterMap() {return NPCEncounterMap;}
    public int getEncountersWith(NPCs targetNPC) {return NPCEncounterMap.getOrDefault(targetNPC.getFullName(), 0);}
    public HashMap<String, Integer> getKillCounterMap() {return killCounterMap;}
    public int getKillCounterByEnemyName(String enemyName) {return killCounterMap.getOrDefault(enemyName, 0);}

    //Setters!
    //STATS Setters on the floor!
    public void setCurrentTime(int timeChange) {currentTime = timeChange;}
    public void setDayStage(String newDaystage) {dayStage = newDaystage;}
    public void setDayCounter(int dayCounterPassed) {dayCounter = dayCounterPassed;}
    public void setLevel(int newLevel) {level = newLevel;}
    public void setCurrentXP(int newXP) {currentXP = newXP;}
    public void setXpToNextLevel(int newXPThreshold) {xpToNextLevel = newXPThreshold;}
    
    //Combat Setters and more!!
    public void setWasInCombat(boolean wasCombat) {wasInCombat = wasCombat;}
    public void setIsDodging(boolean determinant) {isDodging = determinant;}
    public void setIsWaiting(boolean wait) {isWaiting = wait;}
    public void setIsFleeing(boolean newFlee) {isFleeing = newFlee;}
    public void setFleeDirection(String newDirection) {fleeDirection = newDirection;}
    public void setCombatPromptRefresh(boolean newStatus) {combatPromptRefresh = newStatus;}

    //NPcs related setters!
    public void setLastDialogueOptions(ArrayList<String> newOptions) {lastDialogueOptions = newOptions;}
    public void setLastDialogueChoice(String lastChoice) {lastDialogueChoice = lastChoice;}

    //System methods behind every door!!!
    public void setLastInput(String whatchaDoin) {lastInput = whatchaDoin;}
    public void setUsedItemCount(int newCount) {usedItemCount = newCount;}
    public void setExiting(boolean peaceOut) {exitingGame = peaceOut;}
    public void increaseUsedItemCount(int added) {usedItemCount += added;}

    private boolean consoleMode = true;

    public void setConsoleMode(boolean mode) {consoleMode = mode;}

    public boolean isConsoleMode() {return consoleMode;}

    //Adders!!
    public void addEnemyToKillCounterMap(Enemy enemy)
        {killCounterMap.computeIfAbsent(enemy.getName(), k -> 0);
         killCounterMap.put(enemy.getName(), (killCounterMap.get(enemy.getName()) + 1));}

    public void addNPCEncounterToMap (NPCs targetNPC)
        {NPCEncounterMap.computeIfAbsent(targetNPC.getFullName(), k -> 0);
         NPCEncounterMap.put(targetNPC.getFullName(), (NPCEncounterMap.get(targetNPC.getFullName()) + 1));}

    public String addXP(int amountGained) {
        
        String message = "";

        if (amountGained <= 0) return "";

        currentXP += amountGained;
        message = "\nYou gained " + amountGained + " XP!";

        while (currentXP >= xpToNextLevel) {
            currentXP -= xpToNextLevel;
            message += levelUp();
        }

        return message;
    }


    //Updaters!!
    public void updateWasInCombatStatus()
        {if (wasInCombat && !getInCombat())
         {wasInCombat = false;}}

    public void rest() //only called when tile is empty of enemies
        {setCurrentHealth(getMaxHealth());
         setCurrentMana(getMaxMana());}

    public String displayKillCounters()
    {
        String message = "Enemies killed:";
        int totalKills = 0;

        //Slimes!
        int slimeCount = getKillCounterByEnemyName("Slime");
        if (slimeCount > 0) 
            {message += "\nSlimes: " + slimeCount;
             totalKills += slimeCount;}
        
        //Goblins!
        int goblinCount = getKillCounterByEnemyName("Goblin");
        if (goblinCount > 0) 
            {message += "\nGoblins : " + goblinCount;
             totalKills += goblinCount;}

        //Bandits!
        int banditCount = getKillCounterByEnemyName("Bandit");
        if (banditCount > 0)
            {message += "\nBandits : " + banditCount;
             totalKills += banditCount;}

        //Trolls!
        int trollCount = getKillCounterByEnemyName("Troll");
        if (trollCount > 0)
            {message += "\nTrolls: " + trollCount;
             totalKills += trollCount;}

        //Total kill count!
        if (totalKills > 0)
            {message += "\n\nTotal enemies killed: " + totalKills;}
        else
            {message += "\nYou didn't kill any enemies...";}

        return message;
    }

    public String levelUp() {
        level++;
        int healthIncrease = (int) Math.round(Math.random() * level) + 20;
        int staminaIncrease = (int) Math.round(Math.random() * level) + 10;
        int attackIncrease = (int) Math.round(Math.random() * level / 2) + 5;

        setMaxHealth(getMaxHealth() + healthIncrease);
        setCurrentHealth(getMaxHealth());
        setMaxStamina(getMaxStamina() + staminaIncrease);
        setCurrentStamina(getMaxStamina());
        setAttack(getAttack() + attackIncrease);
        setTempAttack(getAttack());

        int base = xpToNextLevel;
        double growth = 1.5;

        xpToNextLevel = (int) Math.round(base * Math.pow(growth, level - 1));

        String message = "\n\n*** Congratulations! You leveled up to Level " + level + "! ***\n"
                       + "Max Health increased by " + healthIncrease + "!\n"
                       + "Max Stamina increased by " + staminaIncrease + "!\n"
                       + "Attack increased by " + attackIncrease + "!\n";

        return message;
    }

    //Combat stuff
    //useStamina moved to Override below line 650

    public boolean calculateFleeChance()
    {
        boolean fleeSuccess = false;

        if (Math.random() <= (.67))
        {
            fleeSuccess = true;
        }

        return fleeSuccess;
    }

    
    //
    //
    //
    // MOVEMENT CHUNK
    //
    //
    //

    public String handlePlayerMovement(String direction, boolean displayStatus, boolean resting, boolean fleeing)
    {
        String message = "";

        String[] blockedObject = blockedChecker(direction, getX(), getY(), true);
        boolean blocked = Boolean.parseBoolean(blockedObject[0]);

        if (!blocked || direction.isEmpty())
        {
            if (!fleeing)
            {
                message += movePlayerAndProcess(direction, resting);
            }

            else
            {
                message = "You successfully flee to the " + direction + "!";
                setCurrentTime(getCurrentTime() + 30);
                message += "\n\n" + movePlayerAndProcess(direction, false);

                resetCurrentStamina();
                setInCombat(false);
                setWasInCombat(true);
            }
        }

        else
            {message = blockedObject[1];}

        return message;
    }

    public String movePlayerAndProcess(String direction, boolean resting)
    {
        String message = "";

        String[] blockedObject = blockedChecker(direction, getX(), getY(), true);
            boolean blocked = Boolean.parseBoolean(blockedObject[0]);


        if (!blocked || direction.isEmpty())
        {
            //call movePlayer for new coords
            movePlayer(direction);
            setCurrentTime(getCurrentTime() + 30);

            //call processPostMoveLogic
            String[] timeChange = processPostMoveLogic(direction, getX(), getY(), currentTime, dayCounter, true, resting);
            setCurrentTime(Integer.parseInt(timeChange[0]));
            setDayCounter(Integer.parseInt(timeChange[1]));
            setDayStage(timeChange[2]);
            message += timeChange[3];
        }

        else 
        {message = blockedObject[1];}

        return message;
    }

    public String[] blockedChecker(String direction, int x, int y, boolean displayMessage)
    {
        boolean blockedBoolean = false;
        String message = "\n\n";
        int pluralChecker = 0;

        if (x == 0) 
        {
            if (displayMessage) 
            {message += "A dangerous forest lies to the west.\n"; pluralChecker++;}

            if (direction.equals("west") || direction.equals(""))
            {blockedBoolean = true;}
        }

        if (y == 0)
        {
            if (displayMessage) 
            {message += "A hefty mountain range looms to the north.\n"; pluralChecker++;}

            if (direction.equals("north") || direction.equals(""))
            {blockedBoolean = true;}
        }

        if (x == 4) 
        {
            if (displayMessage) 
            {message += "A wide and mighty river bars passage to the east.\n"; pluralChecker++;} 

            if (direction.equals("east") || direction.equals(""))
            {blockedBoolean = true;}
        }

        if (y == 4) 
        {
            if (displayMessage) 
            {message += "The ocean gleams in the sunlight to the south.\n"; pluralChecker++;} 
            
            if (direction.equals("south") || direction.equals(""))
            {blockedBoolean = true;}
        }
        
        if (displayMessage && pluralChecker > 0) 
        {message += (pluralChecker > 1) ? "You cannot go those ways." : "You cannot go that way.";}

        return new String[] {Boolean.toString(blockedBoolean), message};
    }

    public void movePlayer(String direction) 
    {
        switch (direction) {
            case "north":
                if (getY() != 0) {setY(getY() - 1);}
                break;
            case "south":
                if (getY() != 4) {setY(getY() + 1);}
                break;
            case "east":
                if (getX() != 4) {setX(getX() + 1);}
                break;
            case "west":
                if (getX() != 0) {setX(getX() - 1);}
                break;
            case "":
                break;
            default:
                if (isConsoleMode() || CMDRogue.isDebugMode()) {System.out.println("Invalid direction entered.");}
                break;
        }
    }

    public String displayContainersHere()
    {
        String message = "";
        String playerCoordKey = getX() + "," + getY();

        ArrayList<Container> containersHere = Container.getContainersAt(playerCoordKey);

        if (!containersHere.isEmpty())
        {
            int berryBushCount = 0;
            int mushroomLogCount = 0;

            for (Container currentContainer : containersHere)
            {
                if (currentContainer.getType().equals("berry bush"))
                    {berryBushCount++;}

                if (currentContainer.getName().equalsIgnoreCase("mushroom log"))
                    {mushroomLogCount++;}
            }

            if (berryBushCount > 0)
            {
                message += findContainerMessageAt(playerCoordKey, "scarlet berry bush", berryBushCount);

                if (mushroomLogCount > 0) {message += "\n";} //if there are logs as well, add spacing
            }

            if (mushroomLogCount > 0)
                {message += findContainerMessageAt(playerCoordKey, "mushroom log", mushroomLogCount);}
        }

        return message;
    }

    public String findContainerMessageAt(String coordKey, String containerName, int containerCount)
    {
        String message = "";

        switch (containerName)
        {
            case "scarlet berry bush":

                switch (coordKey)
                {
                    case "0,0":
                        message = "Amidst those surrounding trees you spy " + containerCount + " berry bushes, ripe for picking!";
                        break;
                    case "0,2":
                        message = "Just over one of those hills, you catch a glimpse of " + containerCount + " berry bushes!";
                        break;
                    case "0,3":
                        message = "On the fringes of the marsh, you come across " + containerCount + " berry bushes!";
                        break;
                    case "1,0":
                        message = "It seems the deer haven't been here yet, as there are " + containerCount + " berry bushes nearby!";
                        break;
                    case "3,0":
                        message = "Betwixt the apple trees lie " + containerCount + " berry bushes!";
                        break;
                    case "4,3":
                        message = containerCount + " nearby berry bushes yield some fruit, despite the lumberjacks' disturbance of the forest.";
                        break;
                    default:
                        message = "ERROR in coordKey switch statement in scarlet berry bush switch statment in Player.findContainerMessageAt";
                        break;
                }

                break;

            case "mushroom log":
                
                switch (coordKey)
                {
                    case "0,0":
                        message = "In the eaves of the temple you spot " + containerCount + " logs with some mushrooms!";
                        break;

                    case "0,2":
                        message = "In a wooded patch on another hill, you sight " + containerCount + " logs bearing mushrooms for foraging!";
                        break;

                    case "0,3":
                        message = "Amidst the bog you happen upon " + containerCount + " logs ripe with pickable mushrooms!";
                        break;

                    case "3,0":
                        message = "On the fringes of the grove you find " + containerCount + " mushroom logs - with a few caps to snag!";
                        break;

                    case "4,0":
                        message = "In the shade of the mouth of the cave, some fungi have been making a home on " + containerCount + " logs.";
                        break;

                    case "4,3":
                        message = "Among the fallen trees, some older ones have grown mushrooms! " + containerCount + " logs look like they've ripe mushrooms.";
                        break;

                    default:
                        message = "ERROR in mushroom log switch statement for coordKey";
                        break;
                }

                break;

            default:
                message = "ERROR: container name " + containerName + " not recognized in findContainerMessageAt";
                break;
        }

        return message;
    }

    public String[] processPostMoveLogic(String direction, int x, int y, int currentTime, int dayCounter, boolean displayStatus, boolean resting) 
    {
        String message = "";

        if (resting)
            {message += "You awaken feeling refreshed!\n\n\n";}

        //update time variables post move
        String[] timeChange = CMDRogue.dayTickoverCheck(currentTime, dayCounter);
        currentTime = Integer.parseInt(timeChange[0]);
        dayCounter = Integer.parseInt(timeChange[1]);
        String dayStage = CMDRogue.dayStageChecker(currentTime);     //update dayStage so commandHandler can set player's correctly

        if (consoleMode && displayStatus) {
            //displays day counter
            message += timeChange[2];

            //Time Message
            message += CMDRogue.timeWriter(currentTime, dayCounter);

            message += "\n\n\n";
        }

        //Tile Message
        message += CMDRogue.updateOutput(x, y); //can leave \n's here because there will always be tile output

        //berry bushes and containers messages!
        message += "\n\n" + displayContainersHere();

        message += "\n\n" + GatheringNodes.displayNodesAt(this.getX() + "," + this.getY());

        if (CMDRogue.FURNACE_COORDKEY.equals(this.getX() + "," + this.getY()))
        {
            message += "\nAn old stone furnace stands here." +
                       " You could use it to smelt ores if you have them and wood to fuel it.\n";
        }

        //RestSafety Message
        if (!resting) {
            String[] restMessage = CMDRogue.restSafetyChecker(x, y, this);
            message += restMessage[1];
        }

        //blocked Message
        String[] blockedMessage = blockedChecker(direction, x, y, true);
        message += blockedMessage[1];

        //Items Message
        message += ItemMap.displayItemsAt(x + "," + y);

        //NPC discovery message
        ArrayList<NPCs> NPCsHere = NPCs.getNPCListHere(x, y);
        ArrayList<NPCs> leavingResetList = new ArrayList<>();

        MurphyTheMerchant murphy = null;
        GaryTheGuide gary = null;

        if (!NPCsHere.isEmpty())
        {
            for (NPCs currentNPC : NPCsHere)
            {
                murphy = NpcHelperMap.getMurphy(currentNPC);
                gary = NpcHelperMap.getGary(currentNPC);

                if (murphy != null)
                {
                    if (direction.isEmpty() && murphy.leaving)
                    {
                        //display leaving message if leaving shop
                        message += "\n\n" + murphy.shopGoodbyeMessage();
                        leavingResetList.add(currentNPC);
                    }

                    else //display encounter message if not leaving shop
                        {message += murphy.encounterNPC(this);}
                }

                if (gary != null)
                {
                    message += gary.encounterNPC(this);
                }
            }

            //reset leaving for each npc here
            for (NPCs npc : leavingResetList)
                {npc.leaving = false;}

            ArrayList<String> dialogueOptions = new ArrayList<>();

            for (NPCs thisNPC : NPCsHere)
            {
                ArrayList<String> passedList = thisNPC.dialoguePrompter(this, dialogueOptions);

                for (String entry : passedList)
                    {dialogueOptions.add(entry);}
            }

            message += "\n\n"; //spacing between npc dialogue and player choices

            //now to actually print the dialogue options properly...
            for (int i = 0; i <= dialogueOptions.size() - 1; i++)
            {
                String entryPlusInputLabel = ("[" + (i + 1) + "] " + dialogueOptions.get(i));
                message += "\n" + String.format("%20s%s", "", entryPlusInputLabel);
                dialogueOptions.set(i, entryPlusInputLabel);
            }

            //update player list of dialogue options
            setLastDialogueOptions(dialogueOptions);
        }

        if (!Enemies.isEnemyAt(x, y) && consoleMode)
        {
            //Active effects message
            message += applyActiveEffects();

            //Display player status next
            message += displayCharacterStatus();
        }

        if (getWasInCombat())
            {updateWasInCombatStatus();}
        
        return new String[]{Integer.toString(currentTime), Integer.toString(dayCounter), dayStage, message};
    }

    @Override

    public String[] useStamina(int spentStamina)
    {
        boolean canAfford;
        String message = "";

        if (tireless)
            {canAfford = true;}

        else if (getCurrentStamina() >= spentStamina)
        {
            setCurrentStamina(getCurrentStamina() - spentStamina);
            message = "You used " + spentStamina + " stamina.";
            canAfford = true;
        }
        else
        { 
            message = "You don't have enough stamina for that! Try punching or flee!";
            canAfford = false;
        }

        return new String[] {Boolean.toString(canAfford), message};
    }

    public String searchContainers(String coordKey) 
    {
        String message = "";

        ArrayList<Container> containersHere = Container.getContainersAt(coordKey);
        HashMap<Item, Integer> foundItems = new HashMap<>();

        if (containersHere.isEmpty()) 
        {
            message = "There are no containers to search here.";
        } 
        else 
        {
            for (Container currentContainer : containersHere) 
            {
                HashMap<Item, Integer> containerItems = currentContainer.getContents().getItems();

                if (containerItems.isEmpty()) 
                {
                    message += "\nThe " + currentContainer.getName() + " is empty.";
                } 
                else 
                {
                    for (Map.Entry<Item, Integer> entry : containerItems.entrySet()) 
                    {
                        Item item = entry.getKey();
                        int quantity = entry.getValue();

                        foundItems.put(item, foundItems.getOrDefault(item, 0) + quantity);
                    }
                }
            }

            if (!foundItems.isEmpty()) 
            {
                message += "\nYou search about and find:\n";
                for (Map.Entry<Item, Integer> entry : foundItems.entrySet()) 
                {
                    Item item = entry.getKey();
                    int quantity = entry.getValue();

                    message += "- " + quantity + " x " + item.getFullName() + "\n";
                    inventory.addItem(item, quantity);
                }
            } 
            else 
            {
                message += "\nAll containers here are empty.";
            }
        }

        return message;
    }
}
