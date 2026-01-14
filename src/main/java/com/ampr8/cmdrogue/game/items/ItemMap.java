package com.ampr8.cmdrogue.game.items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ItemMap 
{

    private static HashMap<String, List<Item>> itemMap = new HashMap<>();

    public static void initiateItemsInMap()
    {
        addItemToMap("0,1", Item.getItemFromIndex("rusty sword"));
        addItemToMap("2,2", Item.getItemFromIndex("small healing potion"));
        addItemToMap("4,0", Item.getItemFromIndex("makeshift club"));
    }
    
    public static void setItemMap(HashMap<String, List<Item>> newItemMap)
    {
        itemMap = newItemMap;
    }

    public static List<Item> getItemsAt(String coordKey)
    {
        return itemMap.getOrDefault(coordKey, new ArrayList<>());
    }

    public static HashMap<String, List<Item>> getItemMap()
    {return itemMap;}

    public static void updateItemMap(String coordKey, List<Item> passedList)
    {
        itemMap.put(coordKey, passedList);
    }

    public static boolean isItemAt(String coordKey, String fullItemName) {
        List<Item> items = itemMap.get(coordKey);
    
        if (items == null) {
            return false; // no items at that tile
        }
    
        for (Item item : items) {
            if (item.getFullName().equalsIgnoreCase(fullItemName) || 
                item.getName().equalsIgnoreCase(fullItemName) ||
                item.getCategory().equalsIgnoreCase(fullItemName) ||
                item.getSubCategory().equalsIgnoreCase(fullItemName)) {
                return true; // match found
            }
        }
    
        return false; // no match found
    }

    public static Item getItemAt(String coordKey, String fullItemName) {
        List<Item> items = itemMap.get(coordKey);
    
        if (items == null) 
            {return null;}
    
        for (Item item : items) 
        {
            if (item.getFullName().equalsIgnoreCase(fullItemName) || 
                item.getName().equalsIgnoreCase(fullItemName) ||
                item.getCategory().equalsIgnoreCase(fullItemName) ||
                item.getSubCategory().equalsIgnoreCase(fullItemName)) 
                {return item;}
        }
    
        return null;
    }

    public static void addItemToMap(String coordKey, Item item)
    {
        itemMap.computeIfAbsent(coordKey, k -> new ArrayList<>()).add(item);

        /* For learning purposes and future self's remembrance, this line of code is essentially doing this:

        k is the variable for a missing list to then add, can be anything and -> is a shorthand function


        if (!itemMap.containsKey(coordKey)) 
        {
            itemMap.put(coordKey, new ArrayList<>());
        }

        itemMap.get(coordKey).add(item);


        */
    }

    public static void removeItemFromMap(String coordKey, Item item, int count)
    {
        List<Item> itemsInTile = getItemsAt(coordKey);
    
        if (itemsInTile != null)
        {
            for (int i = 0; i < count; i++)
            {
                itemsInTile.remove(item);
    
                if (itemsInTile.isEmpty())
                    {itemMap.remove(coordKey);}
            }
        }
    }

    public static String removeItemsFromCombat(List<String> itemNames, String coordKey)
    {
        String message = "";
        boolean removeItem = false;
        Item targetItem = null;

        for (String entry : itemNames)
        {
            message += "removeItemsFromCombat() attempting to find item " + entry + " in itemMap..." + coordKey;

            List<Item> tileItems = getItemsAt(coordKey);

            if (!tileItems.isEmpty())
            {message += "\nTheres stuff in tileItems!!";}

            for (Item currentItem : tileItems)
            {
                message += "\nattempting to check " + currentItem.getName() + " against " + entry + "...";

                if (currentItem.getName().equals(entry))
                {
                    removeItem = true;
                    targetItem = currentItem;
                    message += "\n " + entry + " found, setting removeItem to true...";
                }

                else
                {
                    message += "\n" + currentItem.getName() + " did not return .equals(" + entry + ")";
                }
            }

            if (removeItem && targetItem != null)
            {
                message += "attempting to finally actually remove " + targetItem.getName() + " from ItemMap...";
                removeItemFromMap(coordKey, targetItem, 1);
            }
        }

        return message;
    }

    public static String displayItemsAt(String coordKey)
    {
        List<Item> items = getItemsAt(coordKey);
        String outputMessage = "";

        if (items.isEmpty()) 
            {return outputMessage;}

        else 
        {
            // Outer map: category -> (item name -> count)
            Map<String, Map<Item, Integer>> categoryItemCounts = new TreeMap<>();
            for (Item item : items)
            {
                String category = item.getCategory();

                categoryItemCounts.putIfAbsent(category, new TreeMap<>());

                // Inner map: item name -> count
                Map<Item, Integer> nameCounts = categoryItemCounts.get(category);
                nameCounts.put(item, nameCounts.getOrDefault(item, 0) + 1);
            }

            outputMessage = "\n\nYou found:";

            //Print lines for item and count, sorted by categories
            for (Map.Entry<String, Map<Item, Integer>> entry : categoryItemCounts.entrySet())
            {
                String category = entry.getKey();
                Map<Item, Integer> nameCounts = entry.getValue();

                outputMessage += "\n\n" + category;

                for (Map.Entry<Item, Integer> itemEntry : nameCounts.entrySet())
                {
                    Item currentItem = itemEntry.getKey();
                    Integer count = itemEntry.getValue();

                    if (count > 1)
                    {outputMessage += "\n - " + currentItem.getFullName() + " x" + count + ", " + currentItem.getDescription();}
                    else
                    {outputMessage += "\n - " + currentItem.getFullName() + ", " + currentItem.getDescription();}
                }
            }

            return outputMessage;
        }
    }
}
