package com.ampr8.cmdrogue.game.items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Inventory {

    private HashMap<Item, Integer> items;
    private ArrayList<Item> limitlessItems = new ArrayList<>();
    private int goldCount = 0;

    public Inventory() 
        {items = new HashMap<>();}

    public int getGoldCount() {return goldCount;}
    public int getInventorySize() {return items.size();}
    public HashMap<Item, Integer> getItems() {return items;}

    public String getItemCount(String itemName, String needStringOrInt)
    {
        Item decipheredItem = null;

        for (Map.Entry<Item, Integer> entry : items.entrySet())
        {
            if (entry.getKey().getName().equalsIgnoreCase(itemName) ||
                entry.getKey().getFullName().equalsIgnoreCase(itemName) ||
                entry.getKey().getSubCategory().equalsIgnoreCase(itemName))
            
                {decipheredItem = entry.getKey();}
        }

        int itemCount = items.getOrDefault(decipheredItem, 0);
        
        if (limitlessItems.contains(decipheredItem))
        {
            if (needStringOrInt.equals("string"))
                {return "∞";}

            else if (needStringOrInt.equals("int"))
            {
                itemCount = Integer.MAX_VALUE;
                return Integer.toString(itemCount);
            }
        }

        return Integer.toString(itemCount);
    }

    public void addGoldToThis(int gold)
        {goldCount += gold;}

    public void removeGoldFromThis(int gold)
        {goldCount -= gold;}

    public boolean hasEnoughGold(int gold)
        {return gold <= goldCount;}

    public boolean hasItem(String itemName)
        {return items.containsKey(Item.getItemFromIndex(itemName));}

    public void addItem(Item item, int quantity) 
    {
            if (items.containsKey(item))
                {items.put(item, (items.get(item) + quantity));}

            else 
                {items.putIfAbsent(item, quantity);}
    }

    public void addItemLimitless(Item item)
        {limitlessItems.add(item);}

    public int removeItem(Item item, int quantity) 
    {
        if (quantity <= 0) 
            {return 0;}

        // Limitless items: "use" but never remove
        if (limitlessItems.contains(item)) 
            {return quantity;}

        if (!items.containsKey(item)) 
            {return 0;}

        int itemCount = items.get(item);

        // catch trying to remove more than exists in inventory
        int removed = Math.min(quantity, itemCount);
        int newCount = itemCount - removed;

        if (newCount > 0) 
            {items.put(item, newCount);}
        else 
            {items.remove(item);}

        return removed;
    }


    public Item getRandomItem() 
    {
        int rng = (int) (Math.random() * (items.size() - 1));
        int loopCounter = 0;

        for (Map.Entry<Item, Integer> itemEntry : items.entrySet())
        {
            if (loopCounter == rng)
                {return itemEntry.getKey();}

            loopCounter++;
        }

        return null;
    }

    public Item getItemByName(String name) 
    {
        for (Item item : items.keySet()) 
        {
            if (item.getName().equalsIgnoreCase(name) || 
                item.getFullName().equalsIgnoreCase(name) ||
                item.getCategory().equalsIgnoreCase(name) ||
                item.getSubCategory().equalsIgnoreCase(name)) 
                {return item;}
        }

        return null;
    }

    public String showInventory() 
    {
        String message = "";
        
        if (items.isEmpty()) 
            {message = "Your inventory is empty.";}

        else 
        {
            message += "\n\nInventory:";
            for (Item item : items.keySet()) 
            {
                if (items.get(item) > 1)
                    {message += "\n- " + item.getFullName() + " x" + items.get(item) + " (" + item.getCategory() + ") --- " + item.getDescription();}
                
                else if (items.get(item) == 1)
                    {message += "\n- " + item.getFullName() + " (" + item.getCategory() + ") --- " + item.getDescription();}
            }
        }

        message += "\n\nGold: " + goldCount;
        
        return message;
    }
}
