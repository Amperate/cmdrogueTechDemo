package com.ampr8.cmdrogue.game.items.crafting;

import java.util.ArrayList;
import java.util.List;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;

public class CraftingHelper {
    private CraftingHelper() {
        // Prevent instantiation
    }

    final static List<String> craftableItems = new ArrayList<>();
    final static List<String> craftableItemsButtons = new ArrayList<>();

    static {
        craftableItems.add("bandage");
        craftableItems.add("improvised bandage");
        craftableItems.add("bandages");
        craftableItems.add("improvised bandages");

        craftableItems.add("small healing potion");
        craftableItems.add("small healing potions");

        craftableItems.add("boreal vigor");
        craftableItems.add("boreal vigors");

        craftableItems.add("iron sword");
        craftableItems.add("iron swords");

        craftableItems.add("iron pickaxe");
        craftableItems.add("iron pickaxes");

        craftableItems.add("bomb");
        craftableItems.add("handmade bomb");
        craftableItems.add("bombs");
        craftableItems.add("handmade bombs");

        craftableItems.add("Improvised Bandage");
        craftableItems.add("Small Healing Potion");
        craftableItems.add("Boreal Vigor");
        craftableItems.add("Iron Sword");
        craftableItems.add("Iron Pickaxe");
        craftableItems.add("Handmade Bomb");
    }

    static {
        craftableItemsButtons.add("Improvised Bandage");
        craftableItemsButtons.add("Small Healing Potion");
        craftableItemsButtons.add("Boreal Vigor");
        craftableItemsButtons.add("Iron Sword");
        craftableItemsButtons.add("Iron Pickaxe");
        craftableItemsButtons.add("Handmade Bomb");
    }

    public static List<String> getCraftableItems() {
        return craftableItems;
    }

    public static List<String> getCraftableItemsButtons() {
        return craftableItemsButtons;
    }

    public static String craftStarter(String itemString, Player player)
    {
        String message = "";
        String[] craftInputParts = itemString.split(" ");
        boolean intQuantity = false;
        int quantityCrafted = 0;
        String constructedItemName = "";
        
        //future and again the constructedItemName shows its ugly head
        for (int i = 0; i < craftInputParts.length; i++)
        {
            if (i == 0) //if first
            {
                constructedItemName = craftInputParts[i];
            }

            else if (i == craftInputParts.length - 1) //if last entry
            {
                if (CMDRogue.checkIsNumber(craftInputParts[i]))
                {
                    intQuantity = true;
                    quantityCrafted = Integer.parseInt(craftInputParts[i]);
                }

                else if (craftInputParts[i].equals("all"))
                {
                    intQuantity = true;
                    quantityCrafted = 10000;
                }

                else
                {
                    constructedItemName += " " + craftInputParts[i];
                }
            }

            else if (i > 0) //if second entry or more
            {
                if (i == 1 && constructedItemName.isEmpty())
                    {constructedItemName = craftInputParts[i];}

                else
                    {constructedItemName += " " + craftInputParts[i];}
            }
            
            else //entry is somewhere between
                {constructedItemName += " " + craftInputParts[i];}
        }

        if (craftInputParts[0].equals("all"))
            {message += craftItems(constructedItemName, hasMaterials(constructedItemName, 10000, player), player);} //Integer.MAX_VALUE could not be passed around so casually so current max of items is 10000

        else if (intQuantity)
            {message += craftItems(constructedItemName, hasMaterials(constructedItemName, quantityCrafted, player), player);}
        
        else //craft 1 by default
            {message += craftItems(constructedItemName, 1, player);}

        return message;
    }

    public static int hasMaterials(String itemName, int amountToCraft, Player player)
    {
        int amountAbleToCraft = 0;
        Inventory inventory = player.getInventory();

        //future store recipes in craft list map?
        int maxPotionsByBottles = Integer.parseInt(inventory.getItemCount("empty bottle", "int"));
        int maxPotionsByBerries = Integer.parseInt(inventory.getItemCount("scarlet berry", "int")) / 5;
        int maxPotionsByGel = Integer.parseInt(inventory.getItemCount("slime gel", "int")) / 3;

        int maxVigorsByMushrooms = Integer.parseInt(inventory.getItemCount("woodscale mushroom", "int")) / 3;
        int maxVigorsByGel = Integer.parseInt(inventory.getItemCount("slime gel", "int")) / 5;


        int maxBandageCount = (Integer.parseInt(inventory.getItemCount("cloth", "int")) / 2);
        int maxPotionCount = Math.min(maxPotionsByBottles, Math.min(maxPotionsByBerries, maxPotionsByGel));
        int maxVigorCount = Math.min(maxPotionsByBottles, Math.min(maxVigorsByMushrooms, maxVigorsByGel));

        int maxSwordCount = Math.min(Integer.parseInt(inventory.getItemCount("Iron Bar", "int")) / 5, 
                                     Integer.parseInt(inventory.getItemCount("Wood Log", "int")) / 2);

        int maxPickaxeCount = Math.min(Integer.parseInt(inventory.getItemCount("Iron Bar", "int")) / 3, 
                                       Integer.parseInt(inventory.getItemCount("Wood Log", "int")) / 2);
        
        
            switch (itemName.toLowerCase())
            {
                case "bandage":
                case "improvised bandage":
                case "bandages":
                case "improvised bandages":

                    if (amountToCraft > maxBandageCount)
                        {amountAbleToCraft = maxBandageCount;}

                    else
                        {amountAbleToCraft = amountToCraft;}
                    break;

                case "small healing potion":
                case "small healing potions":

                    if (amountToCraft > maxPotionCount)
                        {amountAbleToCraft = maxPotionCount;}

                    else 
                        {amountAbleToCraft = amountToCraft;}
                    break;

                case "boreal vigor":
                case "boreal vigors":

                    if (amountToCraft > maxVigorCount)
                        {amountAbleToCraft = maxVigorCount;}

                    else
                        {amountAbleToCraft = amountToCraft;}

                    break;

                case "iron sword":
                case "iron swords":
                    if (amountToCraft > maxSwordCount)
                        {amountAbleToCraft = maxSwordCount;}

                    else
                        {amountAbleToCraft = amountToCraft;}
                    break;

                case "iron pickaxe":
                case "iron pickaxes":

                    if (amountToCraft > maxPickaxeCount)
                        {amountAbleToCraft = maxPickaxeCount;}

                    else
                        {amountAbleToCraft = amountToCraft;}
                    break;

                case "bomb":
                case "bombs":
                case "handmade bomb":
                case "handmade bombs":
                    int maxBombsByCloth = Integer.parseInt(inventory.getItemCount("Cloth", "int"));
                    int maxBombsByGunpowder = Integer.parseInt(inventory.getItemCount("Gunpowder", "int")) / 2;
                    int maxBombsByIron = Integer.parseInt(inventory.getItemCount("Iron Bar", "int"));

                    int maxBombCount = Math.min(maxBombsByCloth, Math.min(maxBombsByGunpowder, maxBombsByIron));

                    if (amountToCraft > maxBombCount)
                        {amountAbleToCraft = maxBombCount;}

                    else
                        {amountAbleToCraft = amountToCraft;}
                    break;

                default:
                    break;
            }

        return amountAbleToCraft;
    }

    public static String craftItems(String itemString, int count, Player player)
    {
        String message = "";
        int craftedItemCount = 0;
        int usedMaterialCount1 = 0;
        int usedMaterialCount2 = 0;
        int usedMaterialCount3 = 0;
        Item craftedItem = null;

        Inventory inventory = player.getInventory();

        if (count == 0)
        {count = 1;}

        if (craftableItems.contains(itemString))
        {
            switch (itemString.toLowerCase())
            {
                case "improvised bandage":
                case "bandage":

                    inventory.removeItem(inventory.getItemByName("cloth"), count * 2);
                    usedMaterialCount1 += count * 2;

                    craftedItem = Item.getItemFromIndex("Improvised Bandage");
                    inventory.addItem(craftedItem, count);

                    if (count == 1)
                        {message = "\nYou used two cloth...";}

                    else
                        {message = "You used " + usedMaterialCount1 + " cloth...";}

                    craftedItemCount += count;
                
                    break;

                case "small healing potion":
                    
                    inventory.removeItem(Item.getItemFromIndex("Empty Bottle"), count);
                    //don't currently need to affect usedMaterial1 given following flavor text

                    inventory.removeItem(Item.getItemFromIndex("Scarlet Berry"), count * 5);
                    usedMaterialCount2 += count * 5;

                    inventory.removeItem(Item.getItemFromIndex("Slime Gel"), count * 3);
                    usedMaterialCount3 += count * 3;

                    craftedItem = Item.getItemFromIndex("small healing potion");
                    inventory.addItem(craftedItem, count);
                    
                    
                    if (count == 1)
                        {message = "\nYou combine the the scarlet berries and slime gel in the empty bottle...";}

                    else
                        {message = "\nYou combine " + usedMaterialCount2 + " scarlet berries and " + usedMaterialCount3 + " slime gel in your empty bottles, give it a good shake and...";}

                    craftedItemCount += count;

                    break;

                case "boreal vigor":

                    inventory.removeItem(Item.getItemFromIndex("Empty Bottle"), count);
                    
                    inventory.removeItem(Item.getItemFromIndex("Woodscale Mushroom"), count * 3);
                    usedMaterialCount2 = count * 3;

                    inventory.removeItem(Item.getItemFromIndex("Slime Gel"), count * 5);
                    usedMaterialCount3 = count * 5;

                    craftedItem = Item.getItemFromIndex("boreal vigor");
                    inventory.addItem(craftedItem, count);

                    if (count == 1)
                        {message = "\nYou combine the the woodscale mushrooms and slime gel in the empty bottle...";}

                    else
                        {message = "\nYou combine " + usedMaterialCount2 + " woodscale mushrooms and " + usedMaterialCount3 + " slime gel in your empty bottles, give it a good stir and...";}

                    craftedItemCount += count;
                    break;

                case "iron sword":
                    inventory.removeItem(Item.getItemFromIndex("Iron Bar"), count * 5);
                    usedMaterialCount1 += count * 5;

                    inventory.removeItem(Item.getItemFromIndex("Wood Log"), count * 2);
                    usedMaterialCount2 += count * 2;

                    craftedItem = Item.getItemFromIndex("Iron Sword");
                    inventory.addItem(craftedItem, count);

                    if (count == 1)
                        {message = "\nYou hammer away at the iron sword and trim the wood for the handle...";}

                    else
                        {message = "\nYou begin smithing " + count + " iron swords using " + usedMaterialCount1 + " iron bars and " + usedMaterialCount2 + " wood logs...";}

                    craftedItemCount += count;
                    break;

                case "iron pickaxe":
                    inventory.removeItem(Item.getItemFromIndex("Iron Bar"), count * 3);
                    usedMaterialCount1 += count * 3;

                    inventory.removeItem(Item.getItemFromIndex("Wood Log"), count * 2);
                    usedMaterialCount2 += count * 2;

                    craftedItem = Item.getItemFromIndex("Iron Pickaxe");
                    inventory.addItem(craftedItem, count);

                    if (count == 1)
                        {message = "\nYou hammer away at the iron pickaxe and shave the wood for the handle...";}

                    else
                        {message = "\nYou begin smithing " + count + " iron pickaxes using " + usedMaterialCount1 + " iron bars and " + usedMaterialCount2 + " wood logs...";}

                    craftedItemCount += count;
                    break;

                case "bomb":
                case "handmade bomb":
                case "bombs":
                case "handmade bombs":
                    
                    inventory.removeItem(Item.getItemFromIndex("Cloth"), count);
                    usedMaterialCount1 += count;

                    inventory.removeItem(Item.getItemFromIndex("Gunpowder"), count * 2);
                    usedMaterialCount2 += count * 2;

                    inventory.removeItem(Item.getItemFromIndex("Iron Bar"), count);
                    usedMaterialCount3 += count;

                    craftedItem = Item.getItemFromIndex("handmade bomb");
                    inventory.addItem(craftedItem, count);

                    if (count == 1)
                        {message = "\nYou carefully wrap gunpowder in cloth and secure it with iron...";}

                    else
                        {message = "\nYou carefully wrap " + usedMaterialCount2 + " gunpowder in " + usedMaterialCount1 + " pieces of cloth and secure them with " + usedMaterialCount3 + " iron bars...";}

                    craftedItemCount += count;
                    break;

                default:
                    message = "error in itemCrafter switch statement";
                    break;
            }            

            if (craftedItemCount > 0 && craftedItem != null)
            {
                if (craftedItemCount == 1)
                    {message += "\nYou crafted a " + craftedItem.getFullName() + "!\nYou tuck it away in your inventory.\n";}

                else
                    {message += "\n" + craftedItemCount + " " + craftedItem.getFullName() + "s crafted!\nYou tuck them away in your inventory.\n";}
            }
        }
    

        else
            {message = "\nItem " + itemString + " not found in known crafting recipes!";}

        return message;
    }
}
