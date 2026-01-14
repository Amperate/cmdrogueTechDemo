package com.ampr8.cmdrogue.game.characters.npcs;

import java.util.*;

import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.characters.Characters;
import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;

public class NPCs extends Characters{
    
    //using Character.name for first name
    private String[] fullName;     //initializing full name as an object for ease of parsing user input later, idk maybe it will be a good idea
    private boolean merchant = false;
    public boolean didBusiness = false;
    public boolean didGoodBusiness = false;
    private int cumulativeBusinessWorth = 0;
    public int cumulativeBusinessDiscountGoal = 1000;
    private boolean discount = false;
    private double buyPriceModifier = 1.25;    //sets the default shop's price modifier for the player
    private double sellPriceModifier = .85;   //sets gold received by player for items sold
    public boolean met = false;
    private boolean hostile = false;       //do something with later plz future me

    public NPCs(String[] name)
        {super(name[0]); 
         this.fullName = name;}

    //Getters
    public String[] getFullName() {return fullName;}
    public boolean getMerchant() {return merchant;}
    public int getCumulativeBusinessWorth() {return cumulativeBusinessWorth;}
    public boolean getDiscount() {return discount;}
    public double getBuyPriceModifier() {return buyPriceModifier;}
    public double getSellPriceModifier() {return sellPriceModifier;}
    public boolean getHostile() {return hostile;}
        
    public static HashMap<String, ArrayList<NPCs>> getNPCMap() {return NPCMap;}
    public static ArrayList<NPCs> getNPCListHere(int x, int y) {return NPCMap.getOrDefault(x + "," + y, new ArrayList<NPCs>());}

    public static NPCs getNPCHere(int x, int y, String[] name)
    {
        ArrayList<NPCs> NPCsHere = getNPCListHere(x, y);

        if (NPCsHere.isEmpty())
            {return null;}

        String targetFirst = name.length > 0 ? name[0] : "";

        for (NPCs currentNPC : NPCsHere)
        {
            String[] currentFullName = currentNPC.getFullName();
            
            if (currentFullName != null && currentFullName.length > 0 && currentFullName[0].equalsIgnoreCase(targetFirst))
            {
                boolean nameMatches = true;

                //check remaining name parts if any
                for (int i = 1; i < name.length; i++)
                {
                    if (i >= currentFullName.length || !currentFullName[i].equalsIgnoreCase(name[i]))
                    {
                        nameMatches = false;
                        break;
                    }
                }

                if (nameMatches)
                    {return currentNPC;}
            }

            
        }
        //else if not found
        return null;
    }

    //Setters
    public void setFullName(String[] nameObj) {fullName = nameObj;}
    public void setMerchant(boolean yeaOrNay) {merchant = yeaOrNay;}
    public void setCumulativeBusinessWorth(int goodDeals) {cumulativeBusinessWorth = goodDeals;}
    public void setDiscount(boolean itAllAddsUp) {discount = itAllAddsUp;}
    public void setBuyPriceModifier(double whatGoesAround) {buyPriceModifier = whatGoesAround;}
    public void setSellPriceModifier(double comesAround) {sellPriceModifier = comesAround;}
    public void setHostile(boolean didYouHitThem) {hostile = didYouHitThem;}

    public void addToCumulativeBusinessWorth(int goodCustomerRelationships) {cumulativeBusinessWorth += goodCustomerRelationships;}

    //NPCList initialization
    private static HashMap<String, ArrayList<NPCs>> NPCMap = new HashMap<>();      //String is coordKey, List is list of NPCs
    
    public static boolean isNPCHere(int x, int y) 
        {return NPCMap.containsKey(x + "," + y);}

    public int getBuyPrice(Item item) {return (int)(item.getValue() * buyPriceModifier);}
    public int getSellPrice(Item item) {return (int)(item.getValue() * sellPriceModifier);}


    //
    //
    //
    //Overridden in each NPC file

    public String shopGoodbyeMessage() {return "";}

    public String encounterNPC(Player player) 
        {player.addNPCEncounterToMap(this);
         return "";}

    //now the ones that need a little love...

    public ArrayList<String> dialoguePrompter(Player player, ArrayList<String> currentNPCsPrompts) 
    {
        ArrayList<String> thisNPCsPrompts = new ArrayList<>();
        ArrayList<NPCs> folksHere = getNPCListHere(player.getX(), player.getY());

        if (folksHere.size() == 1)
        {
            if (this.merchant && !player.trading)
                {thisNPCsPrompts.add("Trade");}
        }

        for (String entry : currentNPCsPrompts)
            {thisNPCsPrompts.add(entry);}

        if (folksHere.size() > 1)
        {
            //add a character preface for when multiple NPCs encountered
            for (int i = 1; i <= thisNPCsPrompts.size() - 1; i++)
            {
                //attach name label to dialogue options for when there are multiple NPCs in tile and not trading with either
                thisNPCsPrompts.set(i, "[" + getName() + "] " + thisNPCsPrompts.get(i));
            }
        }

        return thisNPCsPrompts;
    }

    public String[] processPlayerDialogueChoice(int inputNumber, Player player, ArrayList<NPCs> NPCsHere) 
    {
        ArrayList<String> lastDialogueOptions = player.getLastDialogueOptions();

        String targetEntry = "";
        String fakeBooleanIsTarget = "false";
        for (String entry : lastDialogueOptions)
        {
            int index = lastDialogueOptions.indexOf(entry);
            if (index == (inputNumber - 1))
            {
                targetEntry = entry;
                break;
            }
        }

        //now that we have the raw '[1] [Murphy] Trade' string, we gotta split it up
        String[] targetEntryParts = targetEntry.split(" ");

        player.setLastDialogueChoice(targetEntry);

        //pull the rawChoice out of the entry and assign it to player to process in instanitiated NPC's override in processDialogueChoice
        player.lastRawDialogueChoice = determineRawChoice(targetEntryParts, this);

        if (NPCsHere.size() > 1)
        {
            String nameComparator = "[" + this.getName() + "]";
            if (nameComparator.equals(targetEntryParts[1]))
                {fakeBooleanIsTarget = "true";}
        }

        else //has to be target if only NPC so set it to true idk if this is future proof
            {fakeBooleanIsTarget = "true";}

        return new String[] {player.lastRawDialogueChoice, fakeBooleanIsTarget};
    }

    public String determineRawChoice(String[] playerChoice, NPCs targetNPC)
    {
        String rawChoice = "";
        boolean hasTargetName = false;

        for (int i = 0; i <= (playerChoice.length - 1); i++)
        {
            playerChoice[i].trim();
            
            if (i == 2 && hasTargetName)    //playerChoice contains targetNPC's name, omit it for processing raw choice
                {rawChoice = playerChoice[i];}

            
            else if (i >= 2)    //playerChoice continues from there, though hasTargetName is still true bear that in mine future me
                {rawChoice += " " + playerChoice[i];}


            else if (i == 1)    //second chunk in playerChoice is not the target's name
            {
                if (playerChoice[1].equals("[" + targetNPC.getName() + "]"))
                {hasTargetName = true;}

                else
                {rawChoice = playerChoice[1];}
            }

            //ignore target name if present for processing raw choice
            //and ignore input number for -you guessed it- processing raw choice
        }

        return rawChoice;
    }

    //Shop Display! Yay!!
    public ArrayList<String> showTradingScreen(Player player, boolean initiatingTrading)
    {
        ArrayList<String> tradingOutputList = new ArrayList<>();

        //instanced NPC overrides and adds intro dialogue &&
        //adjusts prices ahead of the following

        tradingOutputList.add("────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────");
        tradingOutputList.add(String.format("%-75s|%-75s", getName() + "'s Inventory", player.getName() + "'s Inventory"));
        tradingOutputList.add("────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────");
        tradingOutputList.add(String.format("%-35s %-19s %-12s %-6s| %-35s %-19s %-5s %-10s", 
            "Item", "Type","Price (g)", "Stock", "Item", "Type", "Sell Value (g)", "Qty"));
        tradingOutputList.add("────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────");

        HashMap<Item, Integer> merchantInventory = this.getInventory().getItems();
        HashMap<Item, Integer> playerInventory = player.getInventory().getItems();

        int maxRows = Math.max(merchantInventory.size(), playerInventory.size());

        for (int i = 0; i < maxRows; i++)
        {
            String merchantLine = "";
            String playerLine = "";

            //add and format merchantLine
            if (i < merchantInventory.size())
            {
                Item merchantItem = null;
                int merchantLoopCounter = 0;

                for (Item currentMerchantItem : merchantInventory.keySet())
                {
                    if (merchantLoopCounter == i)
                        {merchantItem = currentMerchantItem;
                         break;}

                    merchantLoopCounter++;
                }

                if (merchantItem != null) {
                                         
                    merchantLine = String.format("%-35s %-19s %-12d %-6s", 
                                                 merchantItem.getFullName(), 
                                                 merchantItem.getCategory(), 
                                                 getBuyPrice(merchantItem), 
                                                 this.getInventory().getItemCount(merchantItem.getFullName(), 
                                                 "string"));
                }
            }

            else
                {merchantLine = String.format("%-35s %-19s %-12s %-6s", "", "", "", "");}

            
            //add and format playerLine
            //add and format merchantLine
            if (i < playerInventory.size())
            {
                Item playerItem = null;
                int playerLoopCounter = 0;

                for (Item currentPlayerItem : playerInventory.keySet())
                {
                    if (playerLoopCounter == i)
                        {playerItem = currentPlayerItem;
                         break;}

                    playerLoopCounter++;
                }

                if (playerItem != null) {
                                         
                    playerLine = String.format("%-35s %-19s %-5d %10s", 
                                                playerItem.getFullName(), 
                                                playerItem.getCategory(), 
                                                getSellPrice(playerItem), 
                                                player.getInventory().getItemCount(playerItem.getFullName(), 
                                                "string"));
                }
            }

            else
                {playerLine = String.format("%-35s %-19s %-5s %10s", "", "", "", "");}

            //then put it all together for the list line
            tradingOutputList.add(String.format("%s| %s", merchantLine, playerLine));
        }

        tradingOutputList.add("────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────");

        //Gold display just after inventory display
        tradingOutputList.add(String.format("%75s|%75s", 
                                            this.getName() + "'s Gold: " + this.getInventory().getGoldCount(), 
                                            player.getName() + "'s Gold: " + player.getInventory().getGoldCount()));

        tradingOutputList.add("");
        tradingOutputList.add("");

        if (player.isConsoleMode()) {
            //display usage tip
            tradingOutputList.add("To buy or sell an item, type '[buy/sell] [itemName] [quantity]'");
            tradingOutputList.add("Example usage:");
            tradingOutputList.add("'buy old chest' = buy 1 'old chest' from " + this.getName());
            tradingOutputList.add("'sell knife 10' = sells 10 knives (or all if player has less than 10 knives to sell)");
            tradingOutputList.add("");
            tradingOutputList.add("To stop trading, type 'leave'");
        }

        return tradingOutputList;
    }

    public String[] processTrade(String[] inputParts, Player player, NPCs targetNPC)
    {
        String message = "";
        String clearOutput = "false";

        String targetItemParts[] = new String[inputParts.length - 1];
        String[] tradeParts = new String[2];
        int itemQuantity = 1;
        boolean quantitySpecified = false;

        for (int i = 0; i < inputParts.length; i++)
        {
            if (i == 0)
                {/* we ignore the buy/sell input for targetItemParts */}

            else
            {
                if (i == inputParts.length - 1 && CMDRogue.checkIsNumber(inputParts[i]))
                {
                    itemQuantity = Integer.parseInt(inputParts[i].trim());
                    quantitySpecified = true;
                    break;
                }

                else {
                    targetItemParts[i - 1] = inputParts[i];
                }
            }
        }

        boolean allQuantityCase = false;
        
        //construct buyOrSell-less input string no matter the length
        String constructedItemName = "";
        for (int i = 0; i < targetItemParts.length; i++) 
        {
            //no space for 
            if (i == 0)
                {constructedItemName = targetItemParts[0];}

            else if (i > 0)
            {
                if (i == targetItemParts.length - 1 && quantitySpecified)
                {
                    break;
                } else if (i == targetItemParts.length - 1 && targetItemParts[i].equals("all")) {
                    allQuantityCase = true;
                    break;
                }
                
                else {
                    constructedItemName += " " + targetItemParts[i];
                }
            }      
        }


        //wonky item-less input safeguard
        if (targetItemParts.length == 1 && CMDRogue.checkIsNumber(targetItemParts[0]))
        {message = "ERROR: " + inputParts[0] + " " + targetItemParts[0] + " of what??" + 
                         "\n(Enter input like 'buy potion', 'sell cloth 3', 'sell rusty key all')";}    //this needs to be removed or improved

        //this should never happen but we keep safeguards until proven unnecessary
        else if (!inputParts[0].trim().equals("buy") && !inputParts[0].trim().equals("sell"))
            {message = "ERROR: unsupported argument for inputParts[0] passed to NPCs.processTrade(): inputParts[0] = " + inputParts[0];}

        else
        {
            //and a hard-workin' for loop to process the targetItemParts properly 
            for (int i = 0; i <= (targetItemParts.length - 1); i++)
            {
                //added failsafe to hopefully stomp out weird entries or numbered item names like 'buy potion 45 1' or 'buy old 2 chest' or such
                if (CMDRogue.checkIsNumber(targetItemParts[i]) 
                    && i != (targetItemParts.length - 1))
                {
                    MurphyTheMerchant murphy = NpcHelperMap.getMurphy(targetNPC);

                    if (murphy != null)
                    {
                        tradeParts = murphy.doBusinessWithPlayer(constructedItemName, inputParts[0].trim(), player, murphy, Integer.toString(itemQuantity));

                        message += "DEBUG: should have done business with player... input parts[0].trim() == " + inputParts[0].trim() + "; quantity.trim() == " + targetItemParts[i].trim() + "\n";
                    }
                    
                    message += tradeParts[0];
                    clearOutput = tradeParts[1];
                    break;
                }

                else
                {

                    MurphyTheMerchant murphy = NpcHelperMap.getMurphy(targetNPC);

                    if (murphy != null)
                    {
                        //targetItemParts is just an item name
                        if (i == (targetItemParts.length - 1)) //before end of loop
                        {

                            if (allQuantityCase)
                            {
                                tradeParts = murphy.doBusinessWithPlayer(constructedItemName, inputParts[0].trim(), player, targetNPC, "all");
                            }

                            else // default to quantity == 1
                            {
                                if (CMDRogue.isDebugMode()) {
                                    System.out.println("DEBUG: constructedItemName is " + constructedItemName + ". Defaulting quantity to 1.");
                                }

                                tradeParts = murphy.doBusinessWithPlayer(constructedItemName, inputParts[0].trim(), player, targetNPC, Integer.toString(itemQuantity));
                            }


                            message += tradeParts[0];
                            clearOutput = tradeParts[1];
                            break;
                        }
                    }
                }
            }

            if (Boolean.parseBoolean(clearOutput))
            {player.boughtSomething = true;}
        }

        return new String[] {message, clearOutput};
    }

    //doBusinessWithPlayer parent method does stuff too
    public String[] doBusinessWithPlayer(String itemName, String playerBuyOrSell, Player player, NPCs targetNPC, String quantity)
    {
        String message = "";
        int intQuantity = 1;

        //parse integer of quantityBought
        if (CMDRogue.checkIsNumber(quantity))
            {intQuantity = Integer.parseInt(quantity);}

        else if (quantity.equalsIgnoreCase("all"))
        {
            if (playerBuyOrSell.equals("buy") && quantity.equals("all"))
            {
                intQuantity = Integer.parseInt(
                                        targetNPC.getInventory().getItemCount(
                                        targetNPC.getInventory().getItemByName(itemName).getFullName(),
                                        "int"));
            }

            else if (playerBuyOrSell.equals("sell") && quantity.equals("all"))
            {
                intQuantity = Integer.parseInt(
                                        player.getInventory().getItemCount(
                                        player.getInventory().getItemByName(itemName).getFullName(),
                                        "int"));
            }
        }        

        if (CMDRogue.isDebugMode()) {
            message += "DEBUG: entering proper else statement in doBusinessWithPlayer super...";
        }
        
        String[] returnParts = {};

        if (playerBuyOrSell.equalsIgnoreCase("buy"))
        {
            if (CMDRogue.isDebugMode()) {
                message += "DEBUG: buying item...\n";
            }

            MurphyTheMerchant murphy = NpcHelperMap.getMurphy(targetNPC);

            if (murphy != null)
            {
                try {
                //safeguard against item not being in targetNPC's inventory
                    if (!murphy.getInventory().hasItem(murphy.getInventory().getItemByName(itemName).getFullName()))
                        {message = "\n\n" + targetNPC.getName() + " doesn't have " + itemName + " to sell.";}
                    else
                    {
                        int buyPrice = intQuantity * getBuyPrice(targetNPC.getInventory().getItemByName(itemName));
                        returnParts = buyOrSellItem(itemName, buyPrice, player, targetNPC, intQuantity);
                        if (targetNPC.justDidGoodBusiness && !targetNPC.didGoodBusiness)
                            {targetNPC.didGoodBusiness = true;}
                    }
                } 
                catch (Exception e) {
                    message += "\n\nERROR: something went wrong trying to process the buy order for " + itemName + "." +
                               "\nMake sure you spelled the item name correctly and that " + targetNPC.getName() + " has it in stock." +
                               "\nBuy or sell syntax: '[buy/sell] [item name] [quantity/'all']'" +
                               "\nException message: " + e.getMessage();
                }
            }
        }

        else if (playerBuyOrSell.equalsIgnoreCase("sell"))
        {
            if (CMDRogue.isDebugMode()) {
                message = "DEBUG: selling item...\n";
            }
            
            try {
            //safeguard against item not being in players's inventory
                if (!player.getInventory().hasItem(player.getInventory().getItemByName(itemName).getFullName()))
                    {message = "\n\n" + targetNPC.getName() + " doesn't have " + itemName + " to sell.";}
            
                else
                {
                    int sellPrice = intQuantity * getSellPrice(player.getInventory().getItemByName(itemName));
                
                    returnParts = buyOrSellItem(itemName, sellPrice, targetNPC, player, intQuantity);
                }
            }
            catch (Exception e) {
                message += "\n\nERROR: something went wrong trying to process the sell order for " + itemName + "." +
                           "\nMake sure you spelled the item name correctly and that you have it in your inventory." +
                           "\nBuy or sell syntax: '[buy/sell] [item name] [quantity/'all']'" +
                           "\nException message: " + e.getMessage();
            }
        }
        //assign returnParts to respective variables if everything went right
        if (returnParts.length == 2)
        {
            if (!returnParts[0].isEmpty())
                {message += returnParts[0];}                
        }

        return new String[] {message, "true"};
    }

    public String[] buyOrSellItem(String itemName, int price, Characters buyer, Characters seller, int quantity)
    {
        String message = "\n\n";
        String clearOutput = "false";

        Item targetItem = seller.getInventory().getItemByName(itemName);   //changed this to seller

            if (!buyer.canAfford(price))
            {
                if (quantity == 1)
                    {message += buyer.getName() + " doesn't have enough gold for that." + 
                               "\n(costs " + getBuyPrice(targetItem) + " gold)";}
                else if (quantity > 1)
                    {message += buyer.getName() + " doesn't have enough gold for those." + 
                               "\n(costs " + getBuyPrice(targetItem) + " gold per " + targetItem.getName() + ", and with " + quantity + " desired leaves a total of " + price + " gold";}
            }

            else 
            {
                //exchange gold and items properly
                seller.giveItemTo(targetItem, quantity, buyer);
                buyer.giveGoldTo(price, seller);

                //update business variables
                addToCumulativeBusinessWorth(price);
                buyer.justDidBusiness = true;
                seller.justDidBusiness = true;
                

                if (cumulativeBusinessWorth >= cumulativeBusinessDiscountGoal)
                {
                    buyer.justDidGoodBusiness = true;
                    seller.justDidGoodBusiness = true;
                }

                //vvv becomes first line of new output AFTER userInput logging
                if (quantity > 1)
                    { 
                        message += buyer.getName() + " gave " + seller.getName() + " " + price + " gold";
                        message += "\n" + buyer.getName() + " bought " + quantity + " " + itemName + "s from " + seller.getName();
                    }
                else
                    {message += buyer.getName() + " bought a(n) " + itemName + " for " + Math.abs(price) + " gold!";}
                clearOutput = "true";
            }

        return new String[] {message, clearOutput};
    }
}
