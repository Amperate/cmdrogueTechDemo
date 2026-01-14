package com.ampr8.cmdrogue.game.enemies;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.ampr8.cmdrogue.game.characters.Characters;
import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.core.HistoryLog;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;

public class Combat {

    public static ArrayList<String> combatHelpList = new ArrayList<>();

    static 
    {
        combatHelpList.add("Melee (blunt):");
        combatHelpList.add("command: 'punch', stamina: 0, damage: attack/2");
        combatHelpList.add("command: 'kick', stamina: 5, damage: attack");
        combatHelpList.add("command: 'uppercut', stamina: 15, damage: attack*2");
        combatHelpList.add("---------------------------------------------------------");

        combatHelpList.add("Other:");
        combatHelpList.add("command: 'throw [item] at [enemy]', stamina cost and damage dealt dependent upon item thrown");
        combatHelpList.add("command: 'wait', do nothing and skip turn in combat");
        combatHelpList.add("command: 'flee [direction]', attempt to flee from combat (67% chance success)");
        combatHelpList.add("command: 'inv' or 'inventory', displays player inventory");
        combatHelpList.add("command: 'exit', exit the game");
        combatHelpList.add("---------------------------------------------------------");


    }

    public static List<String> combatPrompter(Player player, Scanner scanner, int currentTime, int dayCounter, String dayStage, String coordKey, HistoryLog historyLog) 
    {
        player.setCombatPromptRefresh(true);
        player.setInCombat(true);

        boolean clearOutput;
        List<String> removedItemNames = new ArrayList<>();
        boolean exitCombat = false;

        while (true) 
        {
            if (!player.getInCombat())
                {break;}

            if(exitCombat) 
                {break;}

            String outputMessage = "default outputMessage is default and should never appear";

            //updates combatHelpList
            checkEquippedWeapon(player); 

            if (player.getCombatPromptRefresh()) 
            {
                historyLog.updateEntry(displayEnemiesStatus(player), true);

                String playerStatus = player.displayCharacterStatus();
                historyLog.updateEntry(playerStatus + "\n", true);

                player.setCombatPromptRefresh(false);
            }
    
            System.out.println("(type help for command list)");
            System.out.print("What will you do next? ");
     
            String input = scanner.nextLine().trim().toLowerCase();
            
            String historyEntry = "What will you do next? " + input; //acquire history String
            
            String[] combatParts = handleCombatInput(input, player, scanner, currentTime, dayCounter, dayStage, coordKey, historyLog);

            clearOutput = Boolean.parseBoolean(combatParts[0]);
            outputMessage = historyEntry + "\n\n" + combatParts[1];
            boolean isFleeing = Boolean.parseBoolean(combatParts[3]);
            boolean validFlee = Boolean.parseBoolean(combatParts[4]);

            String[] endCheckObject = checkCombatEnd(Enemies.getEnemiesAt(player.getX(), player.getY()), player, currentTime, dayCounter, historyLog);

            if (!endCheckObject[0].isEmpty())
                {outputMessage += "\n" + endCheckObject[0];}

            if (!combatParts[2].isEmpty())
                {removedItemNames.add(combatParts[2]);}

            if (player.getExiting() && player.getCurrentHealth() > 0)
            {
                exitCombat = true;

                historyLog.newEntry(outputMessage);
            }

            else if (clearOutput && !combatParts[1].isEmpty() && !player.getWasInCombat() && !player.getInCombat()) //added getWasInCombat here, limits scope to only mid combat clear output
                {historyLog.newEntry(outputMessage);}

            else if (clearOutput && !combatParts[1].isEmpty() && !player.getWasInCombat())
                {historyLog.newEntry(outputMessage);}

            else if (clearOutput && !combatParts[1].isEmpty())
                {historyLog.newEntry(outputMessage);}   //edited one

            else if (!clearOutput && !Boolean.parseBoolean(combatParts[3]))
                {historyLog.updateEntry(combatParts[1], true);}
            
            else if (isFleeing)
            {
                historyLog.newEntry(combatParts[1]);

                if (validFlee)
                {
                    player.setInCombat(false);
                    break;
                }
            }

            if (!exitCombat)
                {player.setCombatPromptRefresh(clearOutput);}

            player.setIsWaiting(false);

            if (player.getCurrentHealth() <= 0)
            {
                System.out.println(CMDRogue.gameOver(player));
                break;
            }
        }

        

        return removedItemNames;
    }

    //Translate while loop above into a method for front end use
    public static String[] processCombatTurn(String input,
            Player player,
            Scanner scanner,
            int currentTime,
            int dayCounter,
            String dayStage,
            String coordKey,
            HistoryLog historyLog       
    ) {

        List<String> removedItemNames = new ArrayList<>();

        String historyEntry = "What will you do next? " + input; //acquire history String
            
        String[] combatParts = handleCombatInput(input, player, scanner, currentTime, dayCounter, dayStage, coordKey, historyLog);

        boolean exitCombat = false;
        boolean clearOutput = Boolean.parseBoolean(combatParts[0]);
        String outputMessage = historyEntry + "\n\n" + combatParts[1];
        boolean isFleeing = Boolean.parseBoolean(combatParts[3]);
        boolean validFlee = Boolean.parseBoolean(combatParts[4]);

        String[] endCheckObject = checkCombatEnd(Enemies.getEnemiesAt(player.getX(), player.getY()), player, currentTime, dayCounter, historyLog);

        if (!endCheckObject[0].isEmpty())
            {outputMessage += "\n" + endCheckObject[0];}

        if (!combatParts[2].isEmpty())
            {removedItemNames.add(combatParts[2]);}

        if (player.getExiting() && player.getCurrentHealth() > 0)
            {
                exitCombat = true;

                historyLog.newEntry(outputMessage);
            }

        else if (clearOutput && !combatParts[1].isEmpty() && !player.getWasInCombat() && !player.getInCombat()) //added getWasInCombat here, limits scope to only mid combat clear output
            {historyLog.newEntry(outputMessage);}

        else if (clearOutput && !combatParts[1].isEmpty() && !player.getWasInCombat())
            {historyLog.newEntry(outputMessage);}

        else if (clearOutput && !combatParts[1].isEmpty())
            {historyLog.newEntry(outputMessage);}   //edited one

        else if (!clearOutput && !Boolean.parseBoolean(combatParts[3]))
            {historyLog.updateEntry(combatParts[1], true);}
            
        else if (isFleeing) {
            historyLog.newEntry(combatParts[1]);

            if (validFlee)
            {
                player.setInCombat(false);
            }
        }

        if (!exitCombat)
            {player.setCombatPromptRefresh(clearOutput);}

        player.setIsWaiting(false);

        if (player.getCurrentHealth() <= 0)
        {
            System.out.println(CMDRogue.gameOver(player));
        }

        String[] returnObject = {outputMessage, String.join(",", removedItemNames), Boolean.toString(exitCombat)};
        
        return returnObject;
    }
    

    public static String[] sortEnemyStrings(List<Enemy> group)
    {
        String nameLine = "";
        String healthLine = "";

        for (Enemy e : group)
        {
            nameLine += String.format("%-15s|", e.getUnitName());

            //maxHealth 4 digit spacing check
            if (e.getMaxHealth() >= 1000)
            {
                //currentHealth 4 digit spacing check
                if (e.getCurrentHealth() >= 1000)
                {healthLine += String.format("HP %d/%d   |", e.getCurrentHealth(), e.getMaxHealth());}
                
                //currentHealth 3 digit check
                else if (e.getCurrentHealth() >= 100)
                {healthLine += String.format("HP %d/%d    |", e.getCurrentHealth(), e.getMaxHealth());}

                //currentHealth 2 digit check
                else if (e.getCurrentHealth() >= 10)
                {healthLine += String.format("HP %d/%d     |", e.getCurrentHealth(), e.getMaxHealth());}

                //currentHealth 1 digit else
                else
                {healthLine += String.format("HP %d/%d      |", e.getCurrentHealth(), e.getMaxHealth());}
            }

            //maxHealth 3 digit spacing check
            else if (e.getMaxHealth() >= 100)
            {
                //currentHealth 3 digit check
                if (e.getCurrentHealth() >= 100)
                {healthLine += String.format("HP %d/%d     |", e.getCurrentHealth(), e.getMaxHealth());}

                //currentHealth 2 digit check
                else if (e.getCurrentHealth() >= 10 && e.getCurrentHealth() <= 99)
                {healthLine += String.format("HP %d/%d      |", e.getCurrentHealth(), e.getMaxHealth());}

                //currentHealth 1 digit else
                else
                {healthLine += String.format("HP %d/%d       |", e.getCurrentHealth(), e.getMaxHealth());}

            }

            //maxHealth 2 digit spacing check
            else if (e.getMaxHealth() > 9 && e.getMaxHealth() < 100)
            {
                //currentHealth 2 digit check
                if (e.getCurrentHealth() > 9)
                {healthLine += String.format("HP %d/%d       |", e.getCurrentHealth(), e.getMaxHealth());}
                //and 1 digit else
                else
                {healthLine += String.format("HP %d/%d        |", e.getCurrentHealth(), e.getMaxHealth());}
            }

            //maxHealth 1 digit
            else
            {healthLine += String.format("HP %d/%d        |", e.getCurrentHealth(), e.getMaxHealth());}
        }

        return new String[] {nameLine, healthLine};
    }

    public static String displayEnemiesStatus(Player player) 
    {
        ArrayList<Enemy> enemies = Enemies.getEnemiesAt(player.getX(), player.getY());
        Map<String, ArrayList<Enemy>> enemyCategoriesMap = new LinkedHashMap<>();
        Map<String, Integer> enemyRanks = Enemies.getEnemySortRanks();

        String message = "";

        if ((enemies == null || enemies.isEmpty()) && player.getWasInCombat()) {
            return "";
        }

        //this is the same as enemies.sort((a, b) -> enemyRanks.get(a.getName()).compareTo(enemyRanks.get(b.getName())))
        enemies.sort(Comparator.comparingInt(e -> enemyRanks.get(e.getName())));

        for (Enemy e : enemies) 
        {
            if (!e.isDead()) 
            {   
                enemyCategoriesMap.putIfAbsent(e.getName(), new ArrayList<>());

                ArrayList<Enemy> enemySubList = enemyCategoriesMap.get(e.getName());
                enemySubList.add(e);
            }
        }

        String nextEnemyGroupName = enemies.getFirst().getName();
        int nextGroupStartIndex = 0;
        int maxEnemyColumns = 1;

        for (int i = 1; i <= enemyCategoriesMap.size(); i++)
        {
            ArrayList<Enemy> eGroup = enemyCategoriesMap.get(nextEnemyGroupName);

            //lastEnemyGroupName = enemies.get

            if (eGroup.size() <= 5)
            {
                String[] outputHolder = sortEnemyStrings(eGroup);
                message += "\n" + outputHolder[0];
                message += "\n" + outputHolder[1] + "\n";

                nextGroupStartIndex += eGroup.size();

                if (maxEnemyColumns < 5)
                    {maxEnemyColumns = eGroup.size();}
            }

            else
            {
                maxEnemyColumns = 5;

                int wholeGroups = (eGroup.size() / 5);
                int remainderGroup = (eGroup.size() % 5);

                for (int n = 0; n < wholeGroups; n++)
                {
                    List<Enemy> sublist = eGroup.subList(n * 5, (((1 + n) * 5)));
                    String[] outputHolder = sortEnemyStrings(sublist);
                    message += "\n" + outputHolder[0];
                    message += "\n" + outputHolder[1] + "\n";
                    nextGroupStartIndex += 5;
                }

                if (remainderGroup > 0)
                {
                    List<Enemy> remainderList = eGroup.subList(wholeGroups * 5, eGroup.size());
                    String[] outputHolder = sortEnemyStrings(remainderList);
                    message += "\n" + outputHolder[0];
                    message += "\n" + outputHolder[1] + "\n";
                    nextGroupStartIndex += remainderList.size();
                }
            }

            if (i < enemyCategoriesMap.size())
            {
                message += "\n";

                for (int n = 0; n < maxEnemyColumns; n++)
                    {message += "────────────────";}

                message += "\n";

                nextEnemyGroupName = enemies.get(nextGroupStartIndex).getName();
            }
        }

        return message;
    }

    public static void displayCombatHelpList()
    {
        for (String command : combatHelpList) 
        {
            System.out.println(command);
        }
        System.out.println("To see this list again, type 'help'.");
    }

    public static String[] handleCombatInput(String rawInput, Player player, Scanner scanner, int currentTime, int dayCounter, String dayStage, String coordKey, HistoryLog historyLog) 
    {
        boolean usePlayerTurn = false;
        String input = rawInput.toLowerCase();
        String[] parts = input.split(" ", 2);
        String attackType = parts[0];
        ArrayList<Enemy> enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());
        String removedItemName = "";
        String outputMessage = "";

        if (enemiesHere == null)
            {enemiesHere = new ArrayList<>();}

        if (input.trim().equals("help"))
        {
            displayCombatHelpList();
        }

        else if (input.equals("inv") || input.equals("inventory"))
        {
            outputMessage = player.getInventory().showInventory();
        }

        else if (input.equals("exit"))
        {
            System.out.println(CMDRogue.gameOver(player));

            player.setExiting(true);
        }

        else if (input.trim().equals("wait"))
        {
            outputMessage = "You strategically wait!";

            player.setIsWaiting(true);

            outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);
            if (!xFactorChecker(enemiesHere).isEmpty())
                {outputMessage += "\n" + xFactorChecker(enemiesHere);}

            if (!player.applyActiveEffects().isEmpty())
                {outputMessage += "\n" + player.applyActiveEffects();}
            
            usePlayerTurn = true;
        }

        else if (input.startsWith("flee ")) 
        {
            outputMessage = "\nYou try to flee!";

            String fleeDirection = input.substring(4).trim();

            String[] blockedObject = player.blockedChecker(fleeDirection, player.getX(), player.getY(), true);
            boolean blocked =  Boolean.parseBoolean(blockedObject[0]);

            if (!blocked)
            {
                if (player.calculateFleeChance())
                {
                    String[] fleeObject = handleFleeLogic(input, player, scanner, currentTime, dayCounter, dayStage, coordKey, historyLog);
    
                    outputMessage += fleeObject[0];
                
                    boolean validFlee = Boolean.parseBoolean(fleeObject[1]);
        
                    if (validFlee)
                    {return new String[] {"true", outputMessage, removedItemName, "true", Boolean.toString(validFlee)};}
                }
    
                else
                {
                    outputMessage += "\n\nThe enemy(s) block your way!!!";
    
                    outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);
                    if (!xFactorChecker(enemiesHere).isEmpty())
                        {outputMessage += "\n" + xFactorChecker(enemiesHere);}
        
                    if (!player.applyActiveEffects().isEmpty())
                        {outputMessage += "\n" + player.applyActiveEffects();}
                            
                    usePlayerTurn = true;
                }
            }

            else 
            {
                outputMessage += "\n\n" + blockedObject[1];
                outputMessage +=  "\nYou can't flee that way right now!";
            }
        }
        
        else if (input.startsWith("pick up "))
        {
            String[] inputObject = input.split(" ");
            String itemName = inputObject[2];
            Item foundItem = null;

            for (Item item : ItemMap.getItemsAt(player.getX() + "," + player.getY()))
            {
                if (item != null && item.getName() != null && item.getName().equalsIgnoreCase(itemName))
                {
                    foundItem = item;
                    break;
                }
            }

            if (itemName.equals("all"))
                {outputMessage = "You can't pick up everything at once in combat!";}

            else if (foundItem != null)
            {
                player.getInventory().addItem(foundItem, 1);
                outputMessage += "\nYou obtained a " + foundItem.getName() + "!";
                removedItemName = foundItem.getName();
                enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());

                outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);
                if (!xFactorChecker(enemiesHere).isEmpty())
                    {outputMessage += "\n" + xFactorChecker(enemiesHere);}

                if (!player.applyActiveEffects().isEmpty())
                    {outputMessage += "\n" + player.applyActiveEffects();}

                usePlayerTurn = true;
            }

            else
            {
                String out = "\nItem " + itemName + " not found at coordinates " + coordKey;
                outputMessage += out;
            }
        }

        else if (input.startsWith("use "))
        {
            String[] useResult = player.useItemStarter(input);

            outputMessage = useResult[0];

            usePlayerTurn = Boolean.parseBoolean(useResult[1]);

            if (!usePlayerTurn)
                {outputMessage = "You can't use that item right now!";}

            else {
                enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());

                String enemyTurnOutput = handleEnemyTurn(enemiesHere, player);

                if (!enemyTurnOutput.isEmpty())
                    {outputMessage += "\n" + enemyTurnOutput;}

                String xFactorOutput = xFactorChecker(enemiesHere);

                if (!xFactorOutput.isEmpty())
                    {outputMessage += "\n" + xFactorOutput;}

                String activeEffectsOutput = player.applyActiveEffects();

                if (!activeEffectsOutput.isEmpty())
                    {outputMessage += "\n" + activeEffectsOutput;}
            }
        }
        
        else if (input.startsWith("drop "))
        {
            String itemName = input.substring(5);
            Item item = player.getInventory().getItemByName(itemName);

            if (itemName != null)
            {
                if (item != null)
                {
                    if (player.getInventory().hasItem(item.getFullName()))
                    {
                        player.getInventory().removeItem(item, 1);
                        ItemMap.addItemToMap(coordKey, item);
                        outputMessage = "You dropped a " + item.getName();
                    }

                    else 
                        {outputMessage = "You don't have a " + item.getName() + " to drop!";}
                }

                else 
                    {outputMessage = "Target item has returned null!";}
            }

            else 
                {outputMessage = "itemName is null! please specify the item to drop";}
        }

        else if (input.startsWith("equip ")) 
        {
            String itemName = input.substring(6);
            Item item = player.getInventory().getItemByName(itemName);
            outputMessage += "\n" + player.equipItem(item);
        } 
        
        else if (input.startsWith("unequip ")) 
        {
            String itemName = input.substring(8);
            Item item = player.getInventory().getItemByName(itemName);
            outputMessage += "\n" + player.unequipItem(item);
        }

        else if (input.startsWith("throw "))
        {
            String[] inputParts = input.split(" ");
            String constructedItemName = "";
            int targetEnemyStartIndex = 3;
            String constructedEnemyUnitName = "";
            Item targetThrownItem = null;
            Enemy targetEnemy = null;


            //future name constructor method here again
            for (int i = 1; i <= (inputParts.length - 1); i++)
            {
                if (inputParts[i].equalsIgnoreCase("at")) //if last time firing with an enemy designation detected
                {
                    targetEnemyStartIndex = i + 1;
                    targetThrownItem = player.getInventory().getItemByName(constructedItemName);
                    break;
                }

                else
                {
                    if (i == 1 && (inputParts.length - 1) == 1) //if one word item no enemy designation
                        {constructedItemName = inputParts[1];
                         break;}

                    else if (i == 1) //if first word of multiple word item then don't break loop
                        {constructedItemName = inputParts[1];}

                    else if (i > 1 && i == (inputParts.length - 1)) //add a space for multi word item names
                        {constructedItemName += " " + inputParts[i];}

                    else if (i > 1)
                        {constructedItemName += " " + inputParts[i];}
                }
            }

            targetThrownItem = player.getInventory().getItemByName(constructedItemName);

            if (targetThrownItem == null)
            {
                outputMessage = "You don't have that item to throw!";
                return new String[] {"false", outputMessage, removedItemName, "false", "false"};
            }

            if (targetEnemyStartIndex > (inputParts.length - 1)) //if no specified target, default to first enemy
                {targetEnemy = Enemies.getFirstEnemyAt(player.getX(), player.getY());}

            else
            {
                for (int i = targetEnemyStartIndex; i < inputParts.length; i++)
                {
                    if (CMDRogue.checkIsNumber(inputParts[i]))
                        {constructedEnemyUnitName += " " + inputParts[i];
                         targetEnemy = Enemies.getEnemyByName(constructedEnemyUnitName, player.getX(), player.getY());
                         break;}

                    else if (i == (inputParts.length - 1)) //last fire, not a number
                    {

                        if (i == targetEnemyStartIndex) //if also first fire do not include space
                            {constructedEnemyUnitName = inputParts[i];
                             targetEnemy = Enemies.getFirstEnemyFromType(constructedEnemyUnitName, player.getX(), player.getY());
                             break;}

                        else
                            {constructedEnemyUnitName = " " + inputParts[i];}
                    }

                    else
                    {
                        if (i == targetEnemyStartIndex) //if first fire, but not also last
                            {constructedEnemyUnitName = inputParts[targetEnemyStartIndex];}

                        else if (i == (inputParts.length - 1)) //last fire, no unit number designation
                            {constructedEnemyUnitName += " " + inputParts[i];
                             Enemies.getFirstEnemyFromType(constructedEnemyUnitName, player.getX(), player.getY());
                             break;}

                        else
                            {constructedEnemyUnitName += " " + inputParts[i];}
                    }
                }
            }

            String[] throwReturns = player.processThrowing(targetThrownItem, targetEnemy);

            outputMessage += throwReturns[0];

            usePlayerTurn = Boolean.parseBoolean(throwReturns[1]);
            
            if (!usePlayerTurn)
                {outputMessage = "You don't have enough stamina to throw that!";}

            else 
            {
                outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);

                if (!xFactorChecker(enemiesHere).isEmpty())
                    {outputMessage += "\n" + xFactorChecker(enemiesHere);}

                if (!player.applyActiveEffects().isEmpty())
                    {outputMessage += "\n" + player.applyActiveEffects();}
            }
        }
        
        else if (input.trim().equals("dodge"))
        {
            String[] staminaObject = player.useStamina(5);
            boolean canAfford = Boolean.parseBoolean(staminaObject[0]);
            outputMessage = staminaObject[1];

            if (canAfford)
            {
                player.setIsDodging(true);

                outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);

                if (!xFactorChecker(enemiesHere).isEmpty())
                    {outputMessage += "\n" + xFactorChecker(enemiesHere);}

                if (!player.applyActiveEffects().isEmpty())
                    {outputMessage += "\n" + player.applyActiveEffects();}
                
                usePlayerTurn = true;
            }

            else 
                {outputMessage = "You don't have enought stamina to dodge!";}
        }

        else if (input.trim().equalsIgnoreCase("chop") ||
                 input.trim().equalsIgnoreCase("mine") ||
                 input.trim().equalsIgnoreCase("dig")) {

            outputMessage = "That action is not available during combat!";
        }
        
        else if (isAttackCommand(input)) 
        {
            if (getValidMoves(player).contains(attackType))
            {
                outputMessage += "\n" + handleAttack(input, player, currentTime, dayCounter, historyLog);
                usePlayerTurn = true;
            }
            else
                {outputMessage = "Not a valid move right now! Did you equip your weapon?";}
        } 
        
        else 
        {
            if (player.isConsoleMode()) {outputMessage = "Please enter a valid move. Type 'help' for a list of combat options.";}
            usePlayerTurn = false;
        }

        return new String[] {Boolean.toString(usePlayerTurn), outputMessage, removedItemName, "false", "false"};
    }

    private static boolean isAttackCommand(String input) 
    {
        return input.startsWith("punch") || input.startsWith("kick") || input.startsWith("uppercut") || 
                input.startsWith("slash") || input.startsWith("stab") ||
                input.startsWith("strike") || input.startsWith("slam");
    }

    private static String handleAttack(String input, Player player, int currentTime, int dayCounter, HistoryLog historyLog) 
    {
        String[] parts = input.split(" ", 2);
        String attackType = parts[0];
        String targetName = (parts.length > 1) ? parts[1].trim() : null;

        ArrayList<Enemy> enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());
        Enemy target = findTargetEnemy(enemiesHere, targetName);

        String outputMessage = "";

        if (target == null)
        {
            if (enemiesHere.size() == 1)
            {
                outputMessage = "Target not recognized, initiating attack on only enemy.";

                Enemy singleTarget = enemiesHere.getFirst();
                outputMessage += executeAttackTurns(player, singleTarget, enemiesHere, attackType, currentTime, dayCounter, historyLog);
            }

            else 
            {
                outputMessage = "Target not recognized, initiating attack on first enemy.";

                Enemy defaultTarget = Enemies.getFirstEnemyAt(player.getX(), player.getY());
                outputMessage += executeAttackTurns(player, defaultTarget, enemiesHere, attackType, currentTime, dayCounter, historyLog);
            }
        }

        else if (getValidMoves(player).contains(attackType))
        {
            outputMessage += executeAttackTurns(player, target, enemiesHere, attackType, currentTime, dayCounter, historyLog);
        }

        else 
        {
            outputMessage = "You can't do that right now. Try equipping a weapon or using a different move.";
            outputMessage += "\nType 'help' for a list of options.";
        }
        
        return outputMessage;
    }

    public static List<String> getValidMoves(Player player) 
    {
        List<String> validMoves = new ArrayList<>();
    
        if (player.isEquipped(Item.getItemFromIndex("Rusty Sword")) ||
            player.isEquipped(Item.getItemFromIndex("Iron Sword")) ||
            player.isEquipped(Item.getItemFromIndex("Steel Sword"))) 
        {
            validMoves.add("slash");
            validMoves.add("stab");
        }

        else if (player.isEquipped(Item.getItemFromIndex("Makeshift Club")))
        {
            validMoves.add("strike");
            validMoves.add("slam");
        }
        
        //basic attacks available anytime
        validMoves.add("kick");
        validMoves.add("punch");
        validMoves.add("uppercut");
    
        //basic non-attack moves
        validMoves.add("dodge");

        if (player.isConsoleMode()) {
            validMoves.add("equip");
            validMoves.add("unequip");
            validMoves.add("flee");
            validMoves.add("throw");
        } 
    
        return validMoves;
    }

    private static String executeAttackTurns(Player player, Enemy target, ArrayList<Enemy> enemiesHere, String attackType, int currentTime, int dayCounter, HistoryLog historyLog)
    {
        String outputMessage = "";

        enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());

        outputMessage += "\n" + processAttack(player, target, attackType, historyLog);
        outputMessage += "\n" + handleEnemyTurn(enemiesHere, player);
        outputMessage += "\n" + xFactorChecker(enemiesHere);

        boolean isEnemy = false;

        for (Enemy enemy : enemiesHere)
        {
            if (enemiesHere.contains(enemy))
            {isEnemy = true; break;}
        }

        if (isEnemy)
            {outputMessage += "\n" + player.applyActiveEffects();}

        return outputMessage;
    }

    private static Enemy findTargetEnemy(List<Enemy> enemies, String name) 
    {
        if (enemies.size() == 1) return enemies.getFirst();
        if (name == null || name.isEmpty()) return null;

        for (Enemy e : enemies) {
            if (e.getUnitName().equalsIgnoreCase(name) || e.getName().equalsIgnoreCase(name)) {
                return e;
            }
        }
        return null;
    }

    private static String processAttack(Player player, Enemy target, String type, HistoryLog historyLog) 
    {

        if (CMDRogue.isDebugMode()) {System.out.println("DEBUG processAttack type=[" + type + "] len=" + (type == null ? -1 : type.length()));}

        String message = "";

        String attackType = switch (type)
        {
            case "punch", "kick", "uppercut", "slam", "strike" -> "blunt";
            case "slash" -> "slashing";
            case "stab" -> "piercing";
            default -> "";
        };

        int damage = switch (type) 
        {
            case "punch" -> player.getTempAttack() / 2;
            case "kick" -> player.getTempAttack();
            case "uppercut" -> player.getTempAttack() * 2;
            case "slash", "stab" -> {
                if (player.isEquipped(Item.getItemFromIndex("Rusty Sword"))) 
                    {yield (int) Math.round(player.getTempAttack() * 1.5);}
                else if (player.isEquipped(Item.getItemFromIndex("Iron Sword")))
                    {yield player.getTempAttack() * 2;}
                else if (player.isEquipped(Item.getItemFromIndex("Steel Sword")))
                    {yield player.getTempAttack() * 3;}
                else
                    {yield 0;}
            }

            case "strike" -> player.isEquipped(Item.getItemFromIndex("Makeshift Club")) ? player.getTempAttack() * 3 : 0;
            case "slam" -> player.isEquipped(Item.getItemFromIndex("Makeshift Club")) ? player.getTempAttack() * 4 : 0;
            default -> 0;
        };

        int cost = switch (type) 
        {
            //barehanded
            //punch is free
            case "kick" -> 5;
            case "uppercut" -> 15;

            //sword
            case "slash", "stab" -> 10;

            //club
            case "strike" -> 15;
            case "slam" -> 20;

            default -> 0;
        };

        if (player.getCurrentStamina() < cost) 
            {return "You don't have enough stamina!";}

        else 
        {
            String[] staminaParts = player.useStamina(cost);
            message += "\n" + staminaParts[1];
    
            message += "\nYou " + type + " the enemy " + target.getUnitName();

            boolean unarmedAttack = switch (type) {
                case "punch", "kick", "uppercut" -> true;
                default -> false;
            };

            if (player.rightHandWeapon != null && !unarmedAttack)
            {message += " with your " + player.rightHandWeapon.getFullName();}            

            message += "!\n" + target.takeDamage(damage, attackType, player);
        }

        return message;
    }

    public static String handleEnemyTurn(List<Enemy> enemies, Characters character) 
    {
        String output = "";
        Player player = null;

        //future again temporary patching, will do party support later
        if (character instanceof Player)
            {player = (Player) character;}
        
        for (Enemy e : enemies) 
        {
            if (!e.isDead()) 
            {output += "\n" + e.performAttack(player);}
        }
        player.setIsDodging(false);

        return output;
    }

    public static String xFactorChecker(ArrayList<Enemy> enemies) 
    {    
        List<Enemy> newEnemies = new ArrayList<>();

        String message = "";

        for (Enemy e : enemies) 
        {
            if (!e.getXFactor().equals("")) 
            {
                String xFactorAction = e.getXFactor();

                switch (xFactorAction) 
                {
                    case "slime split":
                        e.setCurrentHealth(e.getCurrentHealth() / 2);
                        Slime newSlime = new Slime();

                        List<Enemy> combined = new ArrayList<>(enemies);
                        combined.addAll(newEnemies);

                        int slimeNumber = getNextAvailableUnitNumber(combined, "Slime");

                        newSlime.setUnitName("Slime " + slimeNumber);
                        newSlime.setCurrentHealth(e.getCurrentHealth());
                        newEnemies.add(newSlime);
                        message += "\nThe split slimes burble angrily...";
                        break;

                    case "goblin spawnx2":
                        for (int i = 0; i < 2; i++) 
                        {
                            Goblin newGoblin = new Goblin();

                            List<Enemy> combinedLists = new ArrayList<>(enemies);
                            combinedLists.addAll(newEnemies);

                            int goblinNumber = getNextAvailableUnitNumber(combinedLists, "Goblin");

                            for (Enemy currentEnemy : newEnemies)
                            {
                                if (currentEnemy.getName().equalsIgnoreCase("goblin"))
                                    {goblinNumber++;}
                            }

                            newGoblin.setUnitName("Goblin " + goblinNumber);
                            newEnemies.add(newGoblin);
                        }
                        message += "\nTwo goblins rush into the fight!";
                        break;

                    case "disbelief":
                        //don't need to do anything with this mid-combat, but maybe later there could be something flavorful here. Just need to avoid the error message for now
                        continue; //but we gotta bail out of checkXFactor before it wipes disbelief

                    default:
                        message = "Error: Unrecognized xFactorAction: " + xFactorAction;
                        break;
                }

            e.setXFactor("");
            }
        }

        enemies.addAll(newEnemies);

        return message;
    }


    public static int getNextAvailableUnitNumber(List<Enemy> enemiesHere, String enemyType) 
    {
        List<Integer> takenNumbers = new ArrayList<>();

        for (Enemy enemy : enemiesHere) {
            if (enemy.getName().equals(enemyType)) 
            {
                String unitName = enemy.getUnitName();
                if (unitName != null) 
                {
                    String[] parts = unitName.split(" ");
                    if (parts.length == 2) 
                    {
                        try 
                        {
                            int number = Integer.parseInt(parts[1]);
                            takenNumbers.add(number);
                        }
                        
                        catch (NumberFormatException e) {}
                    }
                }
            }
        }

        for (int i = 1; i <= takenNumbers.size() + 1; i++) 
        {
            if (!takenNumbers.contains(i)) 
                {return i;}
        }

        return takenNumbers.size() + 1;
    }

    public static String[] checkCombatEnd(List<Enemy> enemies, Player player, int currentTime, int dayCounter, HistoryLog historyLog) 
    {
        String message = "";
        boolean exitCombat = false;

        if (enemies.isEmpty())
        {
            player.setInCombat(false);
            player.resetCurrentStamina();
            player.setWasInCombat(true);
            player.setCurrentTime(player.getCurrentTime() + 30);

            exitCombat = true;
        }

        return new String[] {message, Boolean.toString(exitCombat)};
    }

    public static String[] handleFleeLogic(String flee, Player player, Scanner passedScanner, int currentTime, int dayCounter, String dayStage, String coordKey, HistoryLog historyLog)
    {
        String message = "";
        boolean validFlee = false;

        if (!flee.equals("")) 
        {
            if (flee.length() > 5)
            {
                String fleeDirection = flee.substring(5);

                if (fleeDirection.equals("north") || fleeDirection.equals("south") || fleeDirection.equals("east") || fleeDirection.equals("west") )
                {
                    String[] blockedObject = player.blockedChecker(fleeDirection, player.getX(), player.getY(), true);
                    boolean blocked =  Boolean.parseBoolean(blockedObject[0]);

                    if (!blocked)
                    {
                        message += "\n" + player.handlePlayerMovement(fleeDirection, false, false, true);                       

                        player.setFleeDirection(fleeDirection);
                        player.setIsFleeing(true);

                        player.setInCombat(false);

                        validFlee = true;

                        return new String[] {message, Boolean.toString(validFlee)};
                    }

                    else 
                    { 
                        message += "\n" + blockedObject[1];
                        message += "\nYou can't flee that way right now!";
                    }
                }

                else 
                { 
                    message += "\nInvalid direction entered for 'flee' - you have to run *away* after all!";
                }
            }

            else
            {
                message += "\nflee is an insufficient length. String flee= " + flee;
            }
        }

        return new String[] {message, Boolean.toString(validFlee)};
    }

    public static void checkEquippedWeapon(Player player)
    {
        if ((player.isEquipped(Item.getItemFromIndex("Rusty Sword")) ||
             player.isEquipped(Item.getItemFromIndex("Iron Sword")) || 
             player.isEquipped(Item.getItemFromIndex("Steel Sword"))) && 
             !combatHelpList.contains("Sword (slashing/piercing):"))
        {
            combatHelpList.add("Sword (slashing/piercing):");
            combatHelpList.add("command: 'slash', stamina: 10, damage: attack*2");
            combatHelpList.add("command: 'stab', stamina: 10, damage: attack*2");
            combatHelpList.add("---------------------------------------------------------");
        }

        else if (combatHelpList.contains("Sword (slashing/piercing):"))
        {
            combatHelpList.removeIf(entry -> entry.equals("Sword (slashing/piercing):"));
            combatHelpList.removeIf(entry -> entry.equals("command: 'slash', stamina: 10, damage: attack*2"));
            combatHelpList.removeIf(entry -> entry.equals("command: 'stab', stamina: 10, damage: attack*2"));

            combatHelpList.remove(combatHelpList.size() - 1);
        }

        if (player.isEquipped(Item.getItemFromIndex("Makeshift CLub")) && !combatHelpList.contains("Club (blunt):"))
        {
            combatHelpList.add("Club (blunt):");
            combatHelpList.add("command: 'strike', stamina: 15, damage: attack*3");
            combatHelpList.add("command: 'slam', stamina: 20, damage: attack*4");
            combatHelpList.add("---------------------------------------------------------");
        }

        else if (combatHelpList.contains("Club (blunt)"))
        {
            combatHelpList.removeIf(entry -> entry.equals("Club (blunt):"));
            combatHelpList.removeIf(entry -> entry.equals("command: 'strike', stamina: 15, damage: attack*3"));
            combatHelpList.removeIf(entry -> entry.equals("command: 'slam', stamina: 20, damage: attack*4"));

            combatHelpList.remove(combatHelpList.size() - 1);
        }
    }
}
