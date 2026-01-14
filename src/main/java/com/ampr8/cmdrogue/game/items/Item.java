package com.ampr8.cmdrogue.game.items;

import java.util.ArrayList;

import com.ampr8.cmdrogue.game.characters.Characters;
import com.ampr8.cmdrogue.game.characters.Player;

public class Item implements Comparable<Item>
{
    private String fullName;
    private String name;
    private String category;
    private String subCategory;
    private String description;
    private double value;
    private boolean usable;

    public Item(String fullItemName, String simpleName, String category, String subCategory, String description, double value, boolean usable) 
    {
        this.fullName = fullItemName;
        this.name = simpleName;
        this.category = category;
        this.subCategory = subCategory;
        this.description = description;
        this.value = value;
        this.usable = usable;
    }

    public String getName() {return name;}
    public String getFullName() {return fullName;}
    public String getCategory() {return category;}
    public String getSubCategory() {return subCategory;}
    public String getDescription() {return description;}
    public double getValue() {return value;}
    public boolean getUsable() {return usable;}

    public void setFullName(String newName) {fullName = newName;}
    public void setDescription(String description) {this.description = description;}
    public void setValue(int value) {this.value = value;}
    public void setUsable(boolean usable) {this.usable = usable;}

    private static ArrayList<Item> itemIndex = new ArrayList<>();

    static 
    {
        //tools!
        itemIndex.add(new Item("Woodcutter's Axe", "axe", "tool", "axe", "A black-iron axe with a snug, sharp head and a sturdy handle.", 75, false));
        itemIndex.add(new Item("Iron Pickaxe", "pickaxe", "tool", "pickaxe", "A reliable and cost-effective tool for most mining jobs.", 100, false));
        itemIndex.add(new Item("Gravekeeper's Shovel", "shovel", "tool", "shovel", "This shovel digs well, and boy has it dug...", 50, false));

        //weapons!
        itemIndex.add(new Item("Rusty Sword", "sword", "weapon", "sword", "A decent weapon, good for slashing and stabbing.", 100, false));
        itemIndex.add(new Item("Iron Sword", "iron sword", "weapon", "sword", "A sturdy iron sword, reliable in most combat situations.", 300, false));
        itemIndex.add(new Item("Steel Sword", "steel sword", "weapon", "sword", "A finely-crafted steel sword, balanced for both cutting and thrusting.", 500, false));
        itemIndex.add(new Item("Makeshift Club", "club", "weapon", "club", "A solid, blunt weapon.", 30, false));
        //throwables!
        itemIndex.add(new Item("Throwing Knife", "knife", "throwable", "single-target","A simple knife that could be thrown.", 20, false));
        itemIndex.add(new Item("Handmade Bomb", "bomb", "throwable", "multi-target", "A bomb capable of significantly damaging up to 5 targets at once", 100, false));
        itemIndex.add(new Item("Wooden Boomerang", "boomerang", "throwable", "multi-target", "Throw for maximum effect.", 200, false));

        //armor!
        itemIndex.add(new Item("Steel Plate Armor", "steel plate", "armor", "chest", "A fine steel chestplate, bearing an insignia you don't recongize.", 2000, false));

        //keys!
        itemIndex.add(new Item("Rusty Key" ,"rusty key", "key", "key", "Unlocks something or another...", 5, false));

        //medicine!
        itemIndex.add(new Item("Improvised Bandage", "bandage", "medicine", "bandage","A bandage that will stop most bleeding", 40, true));
        itemIndex.add(new Item("Small Healing Potion", "potion", "medicine", "potion", "Heals 50 health when used.", 50, true));
        itemIndex.add(new Item("Boreal Vigor", "vigor", "medicine", "potion", "Restores 100 stamina when drank.", 85, true));
        itemIndex.add(new Item("Lifebud Nectar", "nectar", "medicine", "potion", "A powerful concoction that raises maximum health a bit", 1000, true));
        itemIndex.add(new Item("Stormbolt Plasma", "plasma", "medicine", "potion", "A powerful concoction that raises attack a bit", 1500, true));
        itemIndex.add(new Item("Steeldew Brew", "brew", "medicine", "potion", "A powerful concoction that raises defense a bit", 1500, true));
        itemIndex.add(new Item("Coltblood Tonic", "tonic", "medicine", "potion", "A powerful concoction that raises maximum stamina a bit", 750, true));
        itemIndex.add(new Item("Stardrop Philter", "philter", "medicine", "potion", "A powerful concoction that raises maximum mana a bit", 1000, true));

        //materials!
        itemIndex.add(new Item("Empty Bottle", "bottle", "material", "basic","A simple bottle, capable of holding many things...", 10, false));
        itemIndex.add(new Item("Cloth", "cloth", "material", "basic", "A simple piece of cloth that could become many things...", 8, false));
        itemIndex.add(new Item("Slime Gel", "gel", "material", "drop", "A sticky mucosal gel from an enemy slime. Wonder what you can do with it...", 2.5, false));
        itemIndex.add(new Item("Scarlet Berry", "berry", "material", "ingredient", "A wild berry with a tart bite but a sweet aftertaste", 1, true));
        itemIndex.add(new Item("Woodscale Mushroom", "mushroom", "material", "ingredient", "A flaky fungus with a woody taste said to have rejuvenating properties.", 2, true));
        itemIndex.add(new Item("Gunpowder", "gunpowder", "material", "ingredient", "A fine black powder that burns quickly and fiercely. Handle with care.", 5, false));
        itemIndex.add(new Item("Iron Ore", "iron ore", "material", "ore", "A chunk of iron-rich rock. Needs to be crafted into bars at a furnace before use.", 15, false));
        itemIndex.add(new Item("Niter Ore", "niter ore", "material", "ore", "A chunk of niter-rich rock. Needs to be refined into powder at a furnace to use.", 20, false));
        itemIndex.add(new Item("Wood Log", "log", "material", "basic", "A sturdy log cut from a tree. Could be used for crafting or fuel.", 12, false));
        itemIndex.add(new Item("Iron Bar", "iron bar", "material", "bar", "A solid bar of refined iron, ready for crafting.", 50, false));
        

        //other items!
        itemIndex.add(new Item("Skunky Old Chest", "old chest", "chest", "chest", "A chest that has seen the seas and would likely have many stories to tell.", 1000, false));
    }

    public static boolean checkIsItem(String itemFullName)
        {return (itemIndex.contains(getItemFromIndex(itemFullName))) ? true : false;}

    public static Item getItemFromIndex(String itemFullName)
    {
        for (Item item : itemIndex)
        {
            if (item.fullName.equalsIgnoreCase(itemFullName))
                {return item;}
        }

        return null;
    }

    //future move this to potion extension??
    public String[] potionPicker(Characters usingCharacter)
    {
        String message = "";
        String drankPotion = "true";

        //future here also implement the exclamation exaggeration method

        switch (getFullName())
        {
            case "Small Healing Potion":
                int healAmount = usingCharacter.heal(50);
                message = "You restored " + healAmount + " health!\n";
                break;

            case "Boreal Vigor":
                int restoredStaminaAmount = usingCharacter.restoreStamina(100);
                message = "You restored " + restoredStaminaAmount + " stamina!";
                break;

            case "Lifebud Nectar":
                int healthIncrease = (int) Math.round((usingCharacter.getMaxHealth() / 10) * (Math.random() * 2 + 3)); //max health increase a tenth times 3 to 5
                usingCharacter.setMaxHealth(usingCharacter.getMaxHealth() + healthIncrease);
                usingCharacter.setCurrentHealth(usingCharacter.getCurrentHealth() + healthIncrease);
                message += "Your max health increased by " + healthIncrease + "!";
                break;

            case "Stormbolt Plasma":
                int attackIncrease = (int) Math.round((usingCharacter.getAttack() / 4) * (Math.random() + 1)); //1/4 ~ 1/2 attack increase
                usingCharacter.setAttack(usingCharacter.getAttack() + attackIncrease);
                usingCharacter.setTempAttack(usingCharacter.getTempAttack() + attackIncrease);
                message += "Your attack has increased by " + attackIncrease + "!";
                break;

            case "Steeldew Brew":
                int defenseIncrease = (int) Math.round(Math.random() * 5 + 5);
                usingCharacter.setDefense(usingCharacter.getDefense() + defenseIncrease);
                message += "Your defense has increased by " + defenseIncrease + "!";
                break;

            case "Coltblood Tonic":
                int staminaIncrease = (int) Math.round(usingCharacter.getMaxStamina() / 20 + 10);
                boolean updateStamina = false;
                if (usingCharacter.getCurrentStamina() < usingCharacter.getMaxStamina()) {updateStamina = true;} //if in combat...
                usingCharacter.setMaxStamina(usingCharacter.getMaxStamina() + staminaIncrease);
                if (updateStamina) {usingCharacter.setCurrentStamina(usingCharacter.getCurrentStamina() + staminaIncrease);} //add stamina increase to current stamina
                else 
                    {usingCharacter.setCurrentStamina(usingCharacter.getMaxStamina());}

                message += "Your max stamina has increased by " + staminaIncrease + "!";
                break;

            case "Stardrop Philter":

                if (usingCharacter.getHasMagic())
                {
                    int manaIncrease = (int) Math.round((usingCharacter.getMaxMana() / 10) * (Math.random() * 5 + 10));
                    boolean updateMana = false;
                    if (usingCharacter.getCurrentMana() < usingCharacter.getMaxMana()) {updateMana = true;}
                    usingCharacter.setMaxMana(usingCharacter.getMaxMana() + manaIncrease);
                    if (updateMana) {usingCharacter.setCurrentMana(usingCharacter.getCurrentMana() + manaIncrease);}
                }

                else
                {
                    message = "You can't increase your mana because you don't know how to use magic!";
                    drankPotion = "false";
                }

                break;

            default:
                message = "Error processing potion type - potion not recognized.";
                break;
        }

        Player player = null;
        boolean consoleMode = true;
        boolean inCombat = false;

        if (usingCharacter instanceof Player) {
            player = (Player) usingCharacter;
            consoleMode = player.isConsoleMode();
            inCombat = player.getInCombat();

        }

        if (!message.equals("Error processing potion type - potion not recognized.") && consoleMode && !inCombat)
            {message += usingCharacter.displayCharacterStatus() + "\n";}

        return new String[] {message, drankPotion};
    }

    @Override
    public boolean equals(Object obj) 
    {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Item other = (Item) obj;
        return name.equalsIgnoreCase(other.name);
    }

    public int compareTo(Item otherItem) 
        {return this.name.compareToIgnoreCase(otherItem.name);}
}
