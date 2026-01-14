package com.ampr8.cmdrogue.game.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.characters.npcs.MurphyTheMerchant;
import com.ampr8.cmdrogue.game.characters.npcs.NPCs;
import com.ampr8.cmdrogue.game.characters.npcs.NpcHelperMap;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.items.Container;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;
import com.ampr8.cmdrogue.game.items.crafting.CraftingHelper;
import com.ampr8.cmdrogue.game.items.crafting.RecipeHelp;
import com.ampr8.cmdrogue.game.items.crafting.SmeltingHandler;
import com.ampr8.cmdrogue.game.items.nodes.GatheringHandler;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNodes;

public class CommandHandlers {

    //
    //
    //
    //
    // exploration zone
    //
    //
    //

    public static String[] handleExploring(String userInput, Player player, boolean passedRunning, Scanner passedScanner, int enemyPopulation, HistoryLog historyLog)
    {
        String[] inputParts = userInput.split(" ");
        boolean running = passedRunning;
        String coordKey = player.getX() + "," + player.getY();
        int currentTime = player.getCurrentTime();
        int dayCounter = player.getDayCounter();
        int newEnemyPopulation = enemyPopulation;
        String outputMessage = "";
        boolean clearPreviousOutput = true;
        boolean leavingTrade = false;

        if (userInput.equals("exit"))
        {
            running = false;
            System.out.println(CMDRogue.gameOver(player));
            clearPreviousOutput = false;
        }

        else if (userInput.equals("help"))
        {
            CMDRogue.displayHelpList();
            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("history"))
        {
            String indexN = userInput.substring(7).trim();

            boolean isNumber = CMDRogue.checkIsNumber(indexN);

            if (!indexN.isEmpty() && isNumber)
                {
                    clearPreviousOutput = false;
                    int n = Integer.parseInt(indexN);
                    outputMessage = historyLog.writeLastNEntries(n);
                    return new String[] {Boolean.toString(running), Integer.toString(newEnemyPopulation),  outputMessage, Boolean.toString(clearPreviousOutput), "true"};
                }
            
            else if (indexN.isEmpty())
                {
                    clearPreviousOutput = false;
                    outputMessage = historyLog.writeHistory();
                    return new String[] {Boolean.toString(running), Integer.toString(newEnemyPopulation),  outputMessage, Boolean.toString(clearPreviousOutput), "true"};
                }
        }

        //NPC conversation handler-case Mk. II
        else if (inputParts.length == 1 && CMDRogue.checkIsNumber(inputParts[0]))
        {
            int inputNumber = Integer.parseInt(userInput);

            if (inputNumber == 0)
                {outputMessage = "0 is not a valid conversational input!\nTry just typing a number '1' through '" + player.getLastDialogueOptions().size() + "'";}

            else if (inputNumber <= player.getLastDialogueOptions().size() && NPCs.isNPCHere(player.getX(), player.getY()))
            {
                ArrayList<NPCs> NPCsHere = NPCs.getNPCListHere(player.getX(), player.getY());

                ArrayList<String> newDialogueChoices = new ArrayList<>();

                String[] processedParts = new String[] {"", "false"};

                for (NPCs npc : NPCsHere)
                {
                    processedParts = npc.processPlayerDialogueChoice(inputNumber, player, NPCsHere);
                    //returns {outputMessage, isThisTarget}

                    if (!processedParts[0].isEmpty())
                        {
                            outputMessage += player.getLastDialogueChoice() + processedParts[0] + "\n\n";
                        }
                    
                    boolean isTarget = Boolean.parseBoolean(processedParts[1]);
                    
                    //if only talking, do not clear output
                    if (isTarget)
                    {
                        newDialogueChoices = npc.dialoguePrompter(player, newDialogueChoices);

                        if (!newDialogueChoices.isEmpty())
                        {
                            //display dialogue choices if there are any
                            for (int i = 0; i <= (newDialogueChoices.size() - 1); i++)
                            {
                                String entryPlusInputLabel = "[" + (i + 1) + "] " + newDialogueChoices.get(i);
                                outputMessage += "\n" + String.format("%20s%s", "", entryPlusInputLabel);
                                newDialogueChoices.set(i, entryPlusInputLabel);
                            }
                        }

                        clearPreviousOutput = false;

                        //update player.lastDialogueOptions, empty or not
                        player.setLastDialogueOptions(newDialogueChoices);

                        if (player.trading) //display the returned shop inventory if trading
                        {   
                            ArrayList<String> shopInventoryList = new ArrayList<>();

                            MurphyTheMerchant murphy = NpcHelperMap.getMurphy(npc);

                            if (murphy != null)
                            {
                                murphy.conversing = false;
                                player.conversing = false;

                                //block player movement while trading
                                player.canMove = false;
                                player.trading = true;

                                shopInventoryList = murphy.showTradingScreen(player, true);

                                for (String entry : shopInventoryList)
                                    {outputMessage += "\n" + entry;}

                                clearPreviousOutput = true;
                            }
                        }
                    }
                }
            }

            else
            {
                outputMessage = "Input not accepted - theres nobody to talk to!";
                clearPreviousOutput = false;
            }
        }

        //Trading case-handler Model 1.5
        else if (inputParts[0].equalsIgnoreCase("buy") || inputParts[0].equalsIgnoreCase("sell"))
        {
            ArrayList<NPCs> npcsHere = NPCs.getNPCListHere(player.getX(), player.getY());
            boolean npcTrading = false;
            NPCs tradingNPC = null;

            for (NPCs npc : npcsHere)
            {
                if (npc.trading)
                {npcTrading = true;
                 tradingNPC = npc;
                 break;}
            }

            if (CMDRogue.isDebugMode()) {outputMessage += "DEBUG: input parts contains: \n'";}

            if (npcTrading)
            {
                //DEBUG for loop
                for (int i = 0; i < inputParts.length; i++)
                {
                    if (i == (inputParts.length - 1)) //if last part
                        {outputMessage += inputParts[i];}

                    else
                        {outputMessage += inputParts[i] + " ";}
                }
                outputMessage += "'.\n";
                
                //end DEBUG for loop
                
                //processTrade returns {message, clearOutput}
                String[] tradeParts = tradingNPC.processTrade(inputParts, player, tradingNPC);

                outputMessage = userInput + "\n\n" + tradeParts[0];
                clearPreviousOutput = Boolean.parseBoolean(tradeParts[1]);

                MurphyTheMerchant murphy = NpcHelperMap.getMurphy(tradingNPC);

                if (murphy != null)
                {
                    //re-display updated shop inventory upon completed transaction
                    ArrayList<String> updatedShopInventoryList = murphy.showTradingScreen(player, false);

                    outputMessage += "\n\n";

                    for (String entry : updatedShopInventoryList)
                        {outputMessage += "\n" + entry;}
                }
            }
        }

        else if (userInput.equalsIgnoreCase("leave"))
        {

            NPCs targetNPC = new NPCs(new String[] {""});

            boolean talking = false;
            boolean trading = false;

            for (NPCs npc : NPCs.getNPCListHere(player.getX(), player.getY()))
            {
                if (npc.conversing)
                {talking = true;
                 targetNPC = npc;
                 break;}

                else if (npc.trading)
                {trading = true;
                 targetNPC = npc;
                 break;}
            }

            //isn't actually relevant - placeholder for future conversation-locking variables
            if (talking)
            {
                targetNPC.conversing = false;
                player.conversing = false;

                //future conversational goodbye message method here??? 
            }

            else if (trading)
            {
                targetNPC.trading = false;
                player.trading = false;

                if (player.boughtSomething)
                {
                    player.justDidBusiness = false;
                    targetNPC.justDidBusiness = false;

                    player.justDidGoodBusiness = false;
                    targetNPC.justDidGoodBusiness = false;
                }

                leavingTrade = true;
                targetNPC.leaving = true;

                outputMessage = "Leave\n\n\n" + player.handlePlayerMovement("", true, false, false);
            }

            else
                {outputMessage = "Invalid time to leave -  you're not in a shop!";
                 clearPreviousOutput = false;}

            //allow player movement after leaving
            player.canMove = true;
        }

        else if (userInput.startsWith("cheat"))
        {
            if (inputParts.length > 1)
            {
                String baseCode = inputParts[1];

                switch (baseCode)
                {
                    case "stronk":
                        player.tireless = !player.tireless;
                        outputMessage = (player.tireless) ? "Infinite Stamina cheat activated!" : "Infinite Stamina cheat deactivated!";
                        break;

                    case "bold":
                        player.invincible = !player.invincible;
                        outputMessage = (player.invincible) ? "Invincibility cheat activated!" : "Invincibility cheat deactivated!";
                        break;

                    case "sleepy":
                        player.sleepy = !player.sleepy;
                        outputMessage = (player.sleepy) ? "Sleepy cheat activated!" : "Sleepy cheat deactivated!";
                        break;

                    case "give":
                        String constructedItemName = "";
                        int quantity = 1;

                        //future modularize item name construction? also do this in Murphy.buyOrSellItem()...
                        for (int i = 2; i < inputParts.length; i++)
                        {
                            if (i + 1 == inputParts.length)    
                            {
                                //if last input is a number
                                if (CMDRogue.checkIsNumber(inputParts[i]))
                                    {quantity = Integer.parseInt(inputParts[i]);}

                                //if last entry input string is just an item name
                                else
                                {
                                    //if its only one word name
                                    if (i == 2)
                                        {constructedItemName = inputParts[2];}

                                    else if (i > 2)
                                        {constructedItemName += " " + inputParts[i];}
                                    
                                } 
                            }

                            else
                            {
                                if (i == 2)
                                    {constructedItemName = inputParts[2];}

                                else if (i > 2)
                                    {constructedItemName += " " + inputParts[i];}
                            }

                        }

                        if (CMDRogue.isDebugMode()) {outputMessage += "DEBUG: constructed item name is " + constructedItemName;}

                        if (Item.checkIsItem(constructedItemName))
                        {
                            player.getInventory().addItem(Item.getItemFromIndex(constructedItemName), quantity);

                            outputMessage = "Give cheat activated! Received " + quantity + " " + constructedItemName + "s!";
                        }

                        else if (inputParts[2].equals("gold"))
                        {
                            int gold = 1;

                            if (inputParts.length == 4 && CMDRogue.checkIsNumber(inputParts[3]))
                                {gold  = Integer.parseInt(inputParts[3]);}

                            player.getInventory().addGoldToThis(gold);
                            outputMessage = "Gold cheat activated! You gained " + gold + " gold!";
                        }

                        else
                        {outputMessage += "Cheat not recognized!";}

                        break;
                    default:
                        outputMessage = "That's not a cheat - nice try, though ;)";
                        break;
                }
            }

            else
            {
                outputMessage = "Error processing cheat - need a code after!";
            }

            clearPreviousOutput = false;
        }

        else if (inputParts[0].trim().equalsIgnoreCase("search"))
        {
            ArrayList<Container> containersHere = Container.getContainersAt(coordKey);

            if (containersHere.isEmpty())
            {
                outputMessage = "There are no containers to search here!";
            }

            else
            {
                outputMessage += player.searchContainers(coordKey);

                Container.setContainersAt(coordKey, new ArrayList<Container>());
            }

            clearPreviousOutput = false;
        }

        else if (player.canMove && userInput.contains("pick up "))
        {
            String position = player.getX() + "," + player.getY();
            String targetItem = userInput.substring(8);

            if (ItemMap.isItemAt(position, targetItem))
            {
                Item foundItem = ItemMap.getItemAt(position, targetItem);
                player.getInventory().addItem(foundItem, 1);

                outputMessage = "You picked up a " + foundItem.getFullName() + "!";

                ItemMap.removeItemFromMap(position, foundItem, 1);
                
                if (foundItem.getName().equals("potion")) 
                    {CMDRogue.spawnPotion(player.getX(), player.getY());}
            }

            else if (targetItem.equals("all"))
            {
                if (!ItemMap.getItemsAt(coordKey).isEmpty())
                {
                    HashMap<Item, Integer> itemCountMap = new HashMap<>();   //gelCount and future others comparable so we don't have 16 'you grabbed a gel' messages...

                    for (Item item : ItemMap.getItemsAt(coordKey))
                    {
                        if (!itemCountMap.containsKey(item))
                            {itemCountMap.put(item, 1);}

                        else
                            {itemCountMap.put(item, itemCountMap.get(item) + 1);}
                    }

                    for (Map.Entry<Item, Integer> entry : itemCountMap.entrySet())
                    {
                        player.getInventory().addItem(entry.getKey(), entry.getValue());
                        ItemMap.removeItemFromMap(coordKey, entry.getKey(), entry.getValue());

                        //future to be replaced with plural checker
                        if (entry.getKey().getName().equals("knife") && entry.getValue() > 1)
                            {outputMessage += "\nYou got " + entry.getValue() + " knives!";}

                        else if (entry.getKey().getName().equals("cloth"))
                        {
                            if (entry.getValue() > 1)
                                {outputMessage += "\nYou got " + entry.getValue() + " cloth!";}

                            else
                                {outputMessage += "\nYou got a piece of cloth!";}
                        }
                        

                        else if (entry.getValue() > 1)
                            {outputMessage += "\nYou got " + entry.getValue() + " " + entry.getKey().getFullName() + "s!";}

                        else
                            {outputMessage += "\nYou got a " + entry.getKey().getFullName() + "!";}
                    }
                }
                
                else
                    {outputMessage = "There are no items in the tile to pick up!";}
            }

            else
                {outputMessage = "There is no " + targetItem + " to pick up!";}

            clearPreviousOutput = false;
        }

        else if (player.canMove && userInput.contains("drop "))
        {            
            String[] dropParts = userInput.split(" ");
            String inputItem = "";
            int quantity = 1;
            String lastToken = dropParts[dropParts.length - 1];

            for (int i = 1; i < dropParts.length - 1; i++)
            {
                if (CMDRogue.checkIsNumber(lastToken))
                {
                    quantity = Integer.parseInt(lastToken);
                }

                else if (lastToken.equalsIgnoreCase("all"))
                {
                    quantity = Integer.MAX_VALUE;
                }

                if (i == 1) {
                    inputItem = dropParts[i];
                }

                else if (i < dropParts.length - 1) {
                    inputItem += " " + dropParts[i];
                }
            }

            Item removalItem = player.getInventory().getItemByName(inputItem.trim());

            if (removalItem != null) {
                try {
                    int dropCount = player.getInventory().removeItem(removalItem, quantity);
                    if (dropCount > 0) {
                        outputMessage = "You dropped " + dropCount + " " + removalItem.getFullName() + "(s).\n";

                        for (int i = 1; i <= dropCount; i++) {
                            ItemMap.addItemToMap(coordKey, removalItem);
                        }
                    }
                    
                } catch (Exception e) {
                    outputMessage = "You have no " + inputItem + " to drop.\n" 
                                    + "Error dropping item: " + e.getMessage();
                    
                }
            }

            else {
                outputMessage = "Item not found in inventory to drop.";
            }

            clearPreviousOutput = false;              
        }

        else if (userInput.startsWith("craft "))
        {
            if (inputParts.length == 2 && inputParts[1].equalsIgnoreCase("help"))
            {
                outputMessage = RecipeHelp.getAllRecipesHelpText();
                clearPreviousOutput = false;
                return new String[] {Boolean.toString(running), Integer.toString(newEnemyPopulation),  outputMessage, Boolean.toString(clearPreviousOutput), "true"};
            }

            String craftItemString = userInput.substring(5).toLowerCase().trim();
            
            outputMessage = CraftingHelper.craftStarter(craftItemString, player);

            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("use "))
        {
            String[] useResult = player.useItemStarter(userInput);

            outputMessage = useResult[0];

            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("unequip "))
        {
            String inputItem = userInput.substring(8);
            Item equippedRightHand = player.rightHandWeapon;
            Item equippedArmor = player.chestEquipment;
            
            if (equippedRightHand != null && inputItem.equalsIgnoreCase(equippedRightHand.getFullName()))
            {
                outputMessage = player.unequipItem(equippedRightHand);
            }

            else if (equippedArmor != null && inputItem.equalsIgnoreCase(equippedArmor.getFullName()))
            {
                outputMessage = player.unequipItem(equippedArmor);
            }

            else
            {
                outputMessage = "You do not have that item equipped.";
            }

            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("equip "))
        {
            String inputItem = userInput.substring(6);
            Item item = player.getInventory().getItemByName(inputItem);
            outputMessage = player.equipItem(item);

            clearPreviousOutput = false;
        }

        else if (userInput.trim().equalsIgnoreCase("chop")) {
            outputMessage = GatheringHandler.handleChop(player, coordKey);
            clearPreviousOutput = false;
        }

        else if (userInput.trim().equalsIgnoreCase("mine")) {
            outputMessage = GatheringHandler.handleMine(player, coordKey);
            clearPreviousOutput = false;
        }

        else if (userInput.trim().equalsIgnoreCase("dig")) {
            outputMessage = GatheringHandler.handleDig(player, coordKey);
            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("smelt "))
        {
            outputMessage = SmeltingHandler.handleSmelt(player, coordKey, inputParts);

            clearPreviousOutput = false;
        }

        else if (userInput.startsWith("drink "))
        {
            String inputPotion = userInput.substring(5).trim().toLowerCase();
            boolean hasPotion = player.getInventory().hasItem(player.getInventory().getItemByName(inputPotion).getFullName());

            if (hasPotion)
                {
                    Item targetPotion = player.getInventory().getItemByName(inputPotion);

                    String[] potionParts = targetPotion.potionPicker(player);

                    outputMessage = potionParts[0];
                    
                    if (Boolean.parseBoolean(potionParts[1])) //if potion was successfully drank, remove
                        {player.getInventory().removeItem(targetPotion, 1);}
                }

            else
                {outputMessage = "item passed to potionPicker was null";}

            
            clearPreviousOutput = false;
        }

        else if (userInput.equals("inventory") || userInput.equals("inv")) 
        {
            outputMessage = player.getInventory().showInventory();

            clearPreviousOutput = false;
        }

        else if (userInput.contains("wait "))
        {
            String waitTime = userInput.substring(5);

            if (CMDRogue.checkIsNumber(waitTime))
            {
                int waitTimeNumber = Integer.parseInt(waitTime);
                player.setCurrentTime(player.getCurrentTime() + waitTimeNumber);
                outputMessage += player.handlePlayerMovement("", true, false, false);
            }

            else
                {outputMessage = "Please enter an integer greater than 0 after 'wait' for minutes to wait, ie: 'wait 60'; 'wait 1440'";}
        }

        else if (userInput.equals("rest"))
        {
            if (player.canMove && 
               ((player.getDayStage().equals("night") || player.sleepy)))
            {
                String[] restObject = CMDRogue.restSafetyChecker(player.getX(), player.getY(), player);
                boolean safeRest = Boolean.parseBoolean(restObject[0]);
                //don't need restSafetyChecker outputMessage bc it has already printed upon the player entering tile

                if (safeRest)
                {
                    player.setCurrentTime(player.getCurrentTime() + 400);
                    player.rest();

                    outputMessage += player.handlePlayerMovement("", true, true, false);

                    String[] spawnObject = Enemies.spawnEnemies(enemyPopulation, player);

                    newEnemyPopulation = Integer.parseInt(spawnObject[0]);

                    //debugging log to see enemies, remove upon sharing game
                    String removeTheFollowing = "clearly I forgot to";
                    if (CMDRogue.isDebugMode()) {outputMessage += "\n" + spawnObject[1];}

                    //debugging log for spawnBerryBushes but can just remove 'outputMessage = ' in future
                    //also in future when debugging log no longer required, move this to dayTickoverCheck? maybe the enemy spawn logic too? idk
                    if (CMDRogue.isDebugMode()) {outputMessage += Container.spawnContainers(player);}

                    GatheringNodes.instantiateGatheringNodes();
                }

                else 
                    {
                        outputMessage = "You must be in a safe place to sleep.";
                        clearPreviousOutput = false;
                    }
            }
            else 
                {outputMessage = "You cannot rest right now. You must wait until night and be in a safe location to rest.";
                 clearPreviousOutput = false;}
        }

        else if (userInput.equals("time"))
        {
            String timeMessage = CMDRogue.timeWriter(currentTime, dayCounter);
            outputMessage += "\n" + timeMessage;

            clearPreviousOutput = false;
        }

        else if (userInput.equals("status"))
        {
            String playerStatus = player.displayCharacterStatus();
            outputMessage += "\n" + playerStatus;

            outputMessage += "\n" + player.displayActiveEffects();

            clearPreviousOutput = false;
        }

        else if (player.canMove && (userInput.equals("north")||userInput.equals("south")||userInput.equals("east")||userInput.equals("west")))
        {
            String[] blockedObject = player.blockedChecker(userInput, player.getX(), player.getY(), true);
            boolean blocked = Boolean.parseBoolean(blockedObject[0]);

            if (blocked)
            {
                outputMessage = blockedObject[1];
                clearPreviousOutput = false;
            }

            else if (!player.canMove)
                {outputMessage = "Can't move right now - you have to leave first!";
                 clearPreviousOutput = false;}

            else
            {
                outputMessage = player.handlePlayerMovement(userInput, true, false, false);
            }
        }

        else
        {
            outputMessage = "Please enter a valid input into the system. Type 'help' for a list of commands.";
            clearPreviousOutput = false;
        }

        if (clearPreviousOutput && !player.trading && !player.getWasInCombat() && !leavingTrade && player.isConsoleMode())
            {outputMessage = userInput + "\n\n\n" + outputMessage;}

        return new String[] {Boolean.toString(running), Integer.toString(newEnemyPopulation),  outputMessage, Boolean.toString(clearPreviousOutput), ""};
    }

}
