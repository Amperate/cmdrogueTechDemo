package com.ampr8.cmdrogue.game.characters;

import java.util.ArrayList;

import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.enemies.Enemy;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;

public class Characters {

    private String name;
    private int maxHealth;
    private int currentHealth;
    private int attack;
    private int tempAttack;
    private int defense; //percent damage negation from attacks
    private int armorPoints = 0;
    private int maxStamina;
    private int currentStamina;
    private boolean hasMagic;
    private int maxMana;
    private int currentMana;

    //equipment stuff
    //in future make leftHandWeapon, helmet, facewear, necklace, arms, rings x4-10?, legs, boots
    public Item rightHandWeapon = null;
    public Item chestEquipment = null;

    private int x;
    private int y;

    private boolean inCombat = false;
    public boolean conversing = false;
    public boolean leaving = false;

    public boolean trading = false;
    public boolean justDidBusiness = false;
    public boolean justDidGoodBusiness = false;

    Inventory inventory = new Inventory();
    public ArrayList<Effect> activeEffects = new ArrayList<>();

    //cheats for everyone!!
    public boolean tireless = false;
    public boolean invincible = false;
    public boolean sleepy = false;
    
    public String getName() {return name;}
    public int getMaxHealth() {return maxHealth;}
    public int getCurrentHealth() {return currentHealth;}
    public int getAttack() {return attack;}
    public int getTempAttack() {return tempAttack;}
    public int getDefense() {return defense;}
    public int getArmorPoints() {return armorPoints;}
    public int getMaxStamina() {return maxStamina;}
    public int getCurrentStamina() {return currentStamina;}
    public boolean getHasMagic() {return hasMagic;}
    public int getMaxMana() {return maxMana;}
    public int getCurrentMana() {return currentMana;}
    public Inventory getInventory() {return inventory;}
    public int getX() {return x;}
    public int getY() {return y;}
    public boolean getInCombat() {return inCombat;}

    public void setName(String newName) {name = newName;}
    public void setMaxHealth(int newMax) {maxHealth = newMax;}
    public void setCurrentHealth(int newHealth) {currentHealth = newHealth;}
    public void setAttack(int howStronk) {attack = howStronk;}
    public void setTempAttack(int newAttack) {tempAttack = newAttack;}
    public void resetTempAttack() {tempAttack = attack;}
    public void setDefense(int newDefense) {defense = newDefense;}
    public void setArmorPoints(int newArmor) {armorPoints = newArmor;}
    public void setMaxStamina(int stam) {maxStamina = stam;}
    public void setCurrentStamina(int howTiredAreYouTho) {currentStamina = howTiredAreYouTho;}
    public void resetCurrentStamina() {currentStamina = maxStamina;}
    public void setHasMagic(boolean haveYouLearnedTheWaysYoungOne) {hasMagic = haveYouLearnedTheWaysYoungOne;}
    public void setMaxMana(int mananas) {maxMana = mananas;}
    public void setCurrentMana(int whatsInTheTank) {currentMana = whatsInTheTank;}
    public void setX(int newX) {x = newX;}
    public void setY(int newY) {y = newY;}
    public void setInCombat(boolean throwHands) {inCombat = throwHands;}

    public Characters(String name)
        {setName(name);}

    //stub method to be overridden in Player class
    public String[] useStamina(int spentStamina) {return new String[] {};}

    public boolean canAfford(int price)
    {
        if (price > this.getInventory().getGoldCount())
            {return false;}

        else
            {return true;}
    }

    public void giveGoldTo(int givenGold, Characters receivingCharacter)
        {this.inventory.removeGoldFromThis(givenGold);
            receivingCharacter.inventory.addGoldToThis(givenGold);
        
            if (CMDRogue.isDebugMode()) {
                System.out.println("Giving " + givenGold + " gold from " + this.getName() + " to " + receivingCharacter.getName() + ".");
            }
        }

    //couple this where called with either: another giveItemTo for bartering || giveGoldTo()
    public String giveItemTo(Item itemToTrade, int count, Characters receivingChar) 
    {
        String message = "";
        
        this.getInventory().removeItem(itemToTrade, count);
        receivingChar.getInventory().addItem(itemToTrade, count);
        
        message += "\n\n" + this.getName() + " gave " + count + " " + itemToTrade.getName() + "s to " + receivingChar.getName() + ".";
        
        return message;
    }

    public int heal(int amount)
    {
        int actualHeal = amount;

        if (amount + getCurrentHealth() > getMaxHealth())
        {
            actualHeal = amount - ((amount + getCurrentHealth()) - getMaxHealth());
            setCurrentHealth(getMaxHealth());
        }

        else
            {setCurrentHealth(getCurrentHealth() + amount);}

        return actualHeal;
    }

    public int restoreStamina(int passedStaminaIncrease)
    {
        if (passedStaminaIncrease + getCurrentStamina() > getMaxStamina())
        {
            resetCurrentStamina();
            return (100 - ((passedStaminaIncrease + getCurrentStamina()) - getMaxStamina()));
        }

        else
            {return passedStaminaIncrease;}
    }

    public String takeDamage(int damage)
    {
        String message = "";

        if (invincible)
            {
                int invulnRNG = (int) Math.floor(Math.random() * 10);

                message += "\n";

                switch (invulnRNG)
                {
                    case 0:
                        message = getName() + " has not a scratch from it!";
                        break;
                    
                    case 1:
                        message = getName() + " laughs at the thought of pain!";
                        break;
                    
                    case 2:
                        message = "It's not very effective...";
                        break;
                    
                    case 3:
                        message = "It's no use!!!";
                        break;
                    
                    case 4:
                        message = getName() + " takes the blow without a wince!";
                        break;

                    case 5:
                        message = getName() + " yawns at the hopeless attack!";
                        break;

                    case 6:
                        message = "Oooh, " + getName() + " almost felt that one! Almost.";
                        break;
                    
                    case 7:
                        message = "It's the cheat that can't be beat, " + getName() + " is in the invincible seat!";
                        break;
                    
                    case 8:
                        message = "Pain is but a memory for " + getName() + "!";
                        break;
                    
                    case 9:
                        message = "Resistance to " + getName() + " is futile!";
                        break;
                    
                    default:
                        message = "oop, something went wrong with invulnRNG";
                        break;
                }
            }
        
        else
        {
            int damageTaken = (int) Math.round(damage * ((100.0 - armorPoints) / 100.0) - defense);
            damageTaken = Math.max(0, damageTaken);
            if (CMDRogue.isDebugMode()) {message += "\nDEBUG: raw damage is " + damage + ", armorPoints is " + armorPoints + ", defense is " + defense + ", damageTaken is " + damageTaken;}
            setCurrentHealth(getCurrentHealth() - damageTaken);
            message += "\n" + getName() + " took " + damageTaken + " damage!";
        }
        
        return message;
    }

    public String hitMultipleTargets(String itemOrMoveName, int damage, String damageType, Enemy initialTarget, ArrayList<Enemy> enemiesHere)
    {
        String message = "";
        int initialTargetIndex = enemiesHere.indexOf(initialTarget);
        int targetEnemiesToHit = 2;
        int firstEnemyHitIndex = initialTargetIndex;
        int damageDealt = damage;
        ArrayList<Enemy> enemiesAlreadyHit = new ArrayList<>();

        //discern how many targets to hit via itemFullName
        switch (itemOrMoveName)
        {
            case "Wooden Boomerang":
                targetEnemiesToHit = 8;
                message += "You throw your wooden boomerang at " + initialTarget.getUnitName() + "!";               
                break;
            
            case "Handmade Bomb":
                message += "\nYou throw your handmade bomb at " + initialTarget.getUnitName() + "!" + 
                           "\nThe explosion damages the target and surrounding enemies!\n";
                return message + hitBombCluster(damage, damageType, initialTarget, enemiesHere);                

            default:
                message += "Error: itemOrMoveName not recognized in hitMultipleTargets switch statement...";
                break;
        }

        if (firstEnemyHitIndex < 0)
        {
            if (enemiesHere.size() <= targetEnemiesToHit)
            {firstEnemyHitIndex = 0;}
            
            else if (enemiesHere.size() > targetEnemiesToHit)
                {firstEnemyHitIndex = enemiesHere.size() + firstEnemyHitIndex;} //addition here because we're dealing with a negative number in firstEnemyHitIndex 
                                                                                //and we want to take away the difference from the last entry of enemiesHere

            else
                {message += "\nERROR: something went wrong in hitMultipleTargets!";}
        }

        int lastEnemyHitIndex = firstEnemyHitIndex + (targetEnemiesToHit - 1);

        if ((lastEnemyHitIndex + 1) > enemiesHere.size())
        {
            if (enemiesHere.size() <= targetEnemiesToHit)
                {lastEnemyHitIndex = enemiesHere.size() - 1;}

            else
                {lastEnemyHitIndex = (targetEnemiesToHit) - (2 + (enemiesHere.size() - 1) - firstEnemyHitIndex);} //my precious wraparound formula
        }

        for (int i = firstEnemyHitIndex; i < enemiesHere.size(); i++)
        {
            Enemy currentEnemy = enemiesHere.get(i);

            if (itemOrMoveName.equals("Wooden Boomerang") && !currentEnemy.equals(initialTarget))
                {damageDealt = (int) Math.round(Math.random() * 5 + attack / 2);
                 message += "\nThe boomerang keeps going and hits " + currentEnemy.getUnitName() + "!";}

            if (!enemiesAlreadyHit.contains(currentEnemy))
            {
                enemiesAlreadyHit.add(currentEnemy);
                message += "\n" + currentEnemy.takeDamage(damageDealt, damageType, this) + "\n";

                if (enemiesAlreadyHit.size() != targetEnemiesToHit && 
                    i == (enemiesHere.size() - 1) &&
                    enemiesAlreadyHit.size() != enemiesHere.size())  //if end of list but could still chain...

                    {if (CMDRogue.isDebugMode()) {message += "DEBUG: if woodenBoomerangHitCounter != 8 && i == (enemiesHere.size() - 1) statement entered";}
                     i = -1;} //...set i to negative one so that when it increases at the end of this loop, the beginning of the next go-thru will be i = 0

                else if (enemiesAlreadyHit.size() != 8 && //future not sure if this is needed honestly but i be saying that and be horribly wrong sometimes
                         i == (enemiesHere.size() - 1)) //else if end of list but hit everyone possible
                    {if (CMDRogue.isDebugMode()) {message += "DEBUG: if this shows up, something must happen at line 280 in characters";}}

                else if (enemiesAlreadyHit.size() == targetEnemiesToHit) //target hitcount reached, exit loop
                    {break;}
            }

            else //if enemy already hit check exit loop conditions
            {
                if (enemiesAlreadyHit.size() == enemiesHere.size()) 
                    {break;}
            }
        }

        return message;
    }

    private String hitBombCluster(int damage,
                                  String damageType,
                                  Enemy initialTarget,
                                  ArrayList<Enemy> enemiesHere)
    {
        StringBuilder message = new StringBuilder();

        int n = enemiesHere.size();
        if (n == 0) {
            return "You throw a bomb into empty space. It explodes harmlessly.";
        }

        int targetIndex = enemiesHere.indexOf(initialTarget);
        if (targetIndex == -1) {
            // Failsafe: if something got weird, just treat index 0 as center
            targetIndex = 0;
        }

        // Max 5 enemies hit (target + 4 neighbors), but never more than exist
        int enemiesToHitCount = Math.min(5, n);

        // Offsets around the target, in the order you described:
        // target, left, right, left2, right2
        int[] offsets = {-2, -1, 0, 1, 2};

        ArrayList<Enemy> enemiesToHit = new ArrayList<>();

        for (int off : offsets) {
            if (enemiesToHit.size() >= enemiesToHitCount) {
                break;
            }

            // Wraparound index: handle negatives cleanly
            int idx = targetIndex + off;
            // true modulo for negative values
            idx = ((idx % n) + n) % n;

            Enemy currentEnemy = enemiesHere.get(idx);
            if (!enemiesToHit.contains(currentEnemy)) {
                enemiesToHit.add(currentEnemy);
            }
        }

        // Now actually apply damage to the snapshot list
        for (Enemy enemy : enemiesToHit) {
            message.append("\n")
                   .append(enemy.takeDamage(damage, damageType, this))
                   .append("\n");
        }

        return message.toString();
    }


    public String[] processThrowing(Item item, Enemy targetEnemy)
    {
        String message = "";
        boolean canAfford = false;
        ArrayList<Enemy> enemiesHere = Enemies.getEnemiesAt(x, y);

        if (item.getSubCategory().equals("single-target"))
        {
            String[] thrownItemStats = throwingItemDamage(item);
            int damage = Integer.parseInt(thrownItemStats[0]);
            String damageType = thrownItemStats[1];
            int staminaCost = Integer.parseInt(thrownItemStats[2]);
            message += "\n" + thrownItemStats[3];

            String[] staminaObject = useStamina(staminaCost);
            canAfford = Boolean.parseBoolean(staminaObject[0]);
            message += "\n" + staminaObject[1];

            if (canAfford)
            {
                getInventory().removeItem(item, 1);
                message = "You throw your " + item.getName() + " at " + targetEnemy.getUnitName() + "!";
                ItemMap.addItemToMap(getX() + "," + getY(), item);

                message += targetEnemy.takeDamage(damage, damageType, this);
            }
        }

        else
        {

            String[] thrownItemStats = throwingItemDamage(item);
            int damage = Integer.parseInt(thrownItemStats[0]);
            String damageType = thrownItemStats[1];
            int staminaCost = Integer.parseInt(thrownItemStats[2]);
            message += "\n" + thrownItemStats[3];

            String[] staminaObject = useStamina(staminaCost);
            canAfford = Boolean.parseBoolean(staminaObject[0]);
            message += "\n" + staminaObject[1];

            switch (item.getFullName())
            {
                case "Wooden Boomerang":
                    message += hitMultipleTargets(item.getFullName(), damage, damageType, targetEnemy, enemiesHere) + "\n";
                    break;

                case "Handmade Bomb":
                    message += hitMultipleTargets(item.getFullName(), damage, damageType, targetEnemy, enemiesHere) + "\n";
                    break;

                default:
                    message = "ERROR in processThrowing item.getFullName() switch statement";
                    break;
            }
        }

        return new String[] {message, Boolean.toString(canAfford)};
    }

    public String[] throwingItemDamage(Item item)
    {
        int damage = 0;
        String damageType = "";
        int staminaCost = 0;

        String message = "";

        switch (item.getFullName())
        {
            case "Throwing Knife":
                damage = 15;
                damageType = "piercing";
                //no stamina cost for throwing knife 
                break;
            case "Rusty Sword":
                damage = 25;
                damageType = "piercing";
                staminaCost = 15;
                break;
            case "Makeshift Club":
                damage = 30;
                damageType = "blunt";
                staminaCost = 20;
                break;
            case "Wooden Boomerang":
                damage = (int) Math.round(Math.random() * 9 + attack); //Higher damage for first boomerang hit
                damageType = "blunt";
                staminaCost = 10;
                break;

            case "Handmade Bomb":
                damage = (int) Math.round(Math.random() * 14 + 15);
                damageType = "explosive";
                //no stamina cost for bombs
                break;
            
            default:
                message = "You don't have " + item.getName() + " to throw!";
                break;
        }

        return new String[] {Integer.toString(damage), damageType, Integer.toString(staminaCost), message};
    }

    
    //Equip weapon stuff
    public boolean isEquipped(Item item)
    {
        if (rightHandWeapon != null)
        {
            if (rightHandWeapon.equals(item))
                {return true;}
        }

        if (chestEquipment != null)
        {
            if (chestEquipment.equals(item))
                {return true;}
        }

        return false;
    }

    public String equipItem(Item item) 
    {
        String message = "";
        boolean success = false;

        if (item != null)
        {
            if (isEquipped(item))
            {
                message = getName() + " already has " + item.getFullName() + " equipped!";
                return message;
            }

            else
            {
                switch (item.getFullName())
                {
                    //right hand weapons and subsequent logic for them
                    case "Rusty Sword":
                    case "Iron Sword":
                    case "Steel Sword":
                    case "Makeshift Club":
                    case "Woodcutter's Axe":
                    case "Iron Pickaxe":
                    case "Gravekeeper's Shovel":
                        if (rightHandWeapon != null)
                        {message = unequipItem(rightHandWeapon);}
                        rightHandWeapon = item;
                        success = true;
                        break;

                    //chest armor section!!
                    case "Steel Plate Armor":
                        armorPoints += 25;

                    //future cases for other armor, different defense points being what they are

                        chestEquipment = item;
                        success = true;
                        break;

                    default:
                        message = "ERROR: unrecognized item.fullName passed to equipItem switch case";
                        break;
                }

                message += (success) ? "\n\n" + getName() + " equips their " + item.getFullName() + "!" : "";
            }
        }

        else
            {message = "Error: item passed to equipItem is null";}

        if (success) {
            getInventory().removeItem(item, 1);
        }

        return message;
    }

    public String unequipItem(Item item) 
    {
        String message = "";
        boolean unequipped = false;

        if (isEquipped(item))
        {
            if (rightHandWeapon.equals(item))
                {rightHandWeapon = null;
                 unequipped = true;}

            else if (chestEquipment.equals(item))
                {chestEquipment = null;
                 unequipped = true;}

            //future other equipment ifs go here

            if (unequipped)
                {getInventory().addItem(item, 1);
                 message = getName() + " unequipped their " + item.getFullName() + "...";}

            if (item.getCategory().equals("armor"))
            {
                switch (item.getFullName()) {
                    case "Steel Plate Armor":
                        armorPoints -= 25;
                        break;

                    default:
                        break;
                }
            }
        }

        else
        {message = getName() + " has no " + item.getName() + " equipped to unequip!";}

        return message;
    }

    public String[] useItemStarter(String userInput)
    {
        String message;

        String[] inputParts = userInput.split(" ");
        boolean removeItem = false;
        Item useItem;
        Item targetItem = null;
        int itemsUsedQuantity = 1;

        if (inputParts.length > 2)
        {
            //decipher and construct item names, with key phrase "on" being cutoff for first item
            boolean allQuantityCase = false;
            String constructedUseItemName = "";
            boolean usingOnTarget = false;
            int targetNameStartIndex = 2;
            String constructedTargetItemName = "";

            //useItemName constructor loop
            for (int i = 1; i < inputParts.length; i++)
            {
                if (i == inputParts.length - 1 && inputParts[i].equals("all"))
                {
                    allQuantityCase = true;
                }
                else if (i == inputParts.length - 1 && CMDRogue.checkIsNumber(inputParts[i]))
                {
                    itemsUsedQuantity = Integer.parseInt(inputParts[i]);
                }
                else if (inputParts[i].equalsIgnoreCase("on"))
                {
                    targetNameStartIndex = i + 1;
                    usingOnTarget = true;
                    break;
                }
                else if (i == 1) 
                    {constructedUseItemName = inputParts[1];}
                else if (i > 1)
                    {constructedUseItemName += " " + inputParts[i];}
            }
            if (allQuantityCase)
            {
                itemsUsedQuantity = Integer.parseInt(getInventory().getItemCount(constructedUseItemName, "int"));
            }
            //now get targetItem name
            if (usingOnTarget) {
                for (int i = targetNameStartIndex; i < inputParts.length; i++)
                {
                    if (i == targetNameStartIndex)
                        {constructedTargetItemName = inputParts[i];}
                    else if (i > targetNameStartIndex)
                        {constructedTargetItemName += " " + inputParts[i];}
                }
            }
            //now we get the actual items from the names
            useItem = getInventory().getItemByName(constructedUseItemName);
            targetItem = getInventory().getItemByName(constructedTargetItemName);
            if (useItem != null && targetItem != null)
            {
                String[] useParts = this.useItem(useItem, targetItem, itemsUsedQuantity, this);
                removeItem = Boolean.parseBoolean(useParts[0]);
                message = useParts[1];
            }
            else if (useItem != null)
            {
                String[] useParts = this.useItem(useItem, targetItem, itemsUsedQuantity, this);
                removeItem = Boolean.parseBoolean(useParts[0]);
                message = useParts[1];
            }
            else
            {
                message = "ERROR: null items passed to player.useItem(), are you sure you typed the names right?" 
                                 + "\nYou can use the item's full name, simple name, or category to designate which item to use."
                                 + "\nExamples: 'use small healing potion' or 'use key on skunky old chest' or 'use potion'"
                                 + "\nSyntax: 'use [item name] [quantity]' OR '[item name] on [target item name]'";
                return new String[] {message, "false"};
            }
        }
        else
        {
            String inputItemString = userInput.substring(4).trim();
            useItem = this.getInventory().getItemByName(inputItemString);

            if (useItem == null)
            {
                message = "You don't have " + inputItemString + " to use!";
                return new String[] {message, "false"};
            }

            String[] useObject = this.useItem(useItem, null, 1, this);
            removeItem = Boolean.parseBoolean(useObject[0]);
            message = useObject[1];
        }

        if (removeItem) //if item was found and used
        {
            int quantityRemoved = this.getInventory().removeItem(useItem, itemsUsedQuantity);
            if (CMDRogue.isDebugMode()) {message += "\nDEBUG: removed " + quantityRemoved + " " + useItem.getName() + "(s) from inventory after use.\n";}
            if (targetItem != null)
                {this.getInventory().removeItem(targetItem, 1);}
        }

        return new String[] {message, "true"};
    }

    public String[] useItem(Item usedItem, Item targetItem, int useQuantity, Characters usingCharacter)
    {
        boolean removeItem = true;
        String message = "";

        if (usedItem == null)
        {message = "Error: null item passed for useItem";}

        else if (targetItem == null)
        {
            String useItemName = usedItem.getFullName();

            if (usedItem.getSubCategory().equalsIgnoreCase("potion"))
            {
                for (int i = 1; i <= useQuantity; i++)
                {
                    String[] potionParts = usedItem.potionPicker(usingCharacter);
                    message += potionParts[0];

                    removeItem = Boolean.parseBoolean(potionParts[1]);
                }
            }

            else if (usedItem.getFullName().equalsIgnoreCase("scarlet berry"))
                {heal(2 * useQuantity);
                 message += "You ate " + useQuantity + "  scarlet berry(ies) and healed " + (2 * useQuantity) + " health!";}

            else if (usedItem.getFullName().equalsIgnoreCase("woodscale mushroom")) {
                this.currentStamina += 2 * useQuantity;
                if (this.currentStamina > this.maxStamina) {
                    this.currentStamina = this.maxStamina;
                }
                message = "You consumed " + useQuantity + " woodscale mushroom(s) and restored " + (2 * useQuantity) + " stamina!";
            }

            else if(useItemName.equalsIgnoreCase("improvised bandage"))
            {
                if (hasEffectByName("bleeding"))
                {
                    Effect bleed = getEffect("bleeding");
                    removeEffect(bleed); 
                    message = "Your bandage removes your bleeding!";
                }

                else
                    {message = "Cannot bandage - you are not bleeding!";}
            }
        }

        else
        {
            if (usedItem.getCategory().equalsIgnoreCase("key"))
            {
                if (usedItem.getName().equals("rusty key") && targetItem.getFullName().equalsIgnoreCase("skunky old chest"))
                {
                    usingCharacter.getInventory().removeItem(usedItem, 1);
                    usingCharacter.getInventory().removeItem(targetItem, 1);

                    message = "You opened the skunky old chest with the rusty key!!!"
                    + "\nIn it you find..."
                    + "\n\n- Steel Plate Armor"
                    + "\n- Lifebud Nectar";

                    usingCharacter.getInventory().addItem(Item.getItemFromIndex("Steel Plate Armor"), 1);
                    usingCharacter.getInventory().addItem(Item.getItemFromIndex("lifebud nectar"), 1);

                    message += "\n\nChest contents added to inventory!";
                }
            }
        }

        if (usingCharacter instanceof Player player && 
            useQuantity > 0) {

                player.setUsedItemCount(player.getUsedItemCount() + useQuantity);
            }

        return new String[] {Boolean.toString(removeItem), message};
    }

    public boolean hasEffectByName(String effectName)
    {
        boolean result = false;

        for (Effect effect : activeEffects)
        {
            if (effect.getName().equals(effectName))
                {result = true; continue;}
        }

        return result;
    }

    public Effect getEffect(String effectName)
    {
        Effect returnedEffect = null;

        for (Effect effect : activeEffects)
        {
            if (effect.getName().equals(effectName))
            {returnedEffect = effect;}
        }

        return returnedEffect;
    }

    public String addEffect(Effect addedEffect) 
    {
        boolean found = false;
        String message = "";

        for (int i = 0; i < activeEffects.size(); i++)
        {
            Effect currentEffect = activeEffects.get(i);
            
            if (currentEffect.getName().equals(addedEffect.getName()))
            {
                found = true;

                if (currentEffect.getCanReapply())
                {
                    message += "\nThe effect(s) of " + currentEffect.getName() + " have been re-applied.";
                    currentEffect.increaseDuration(currentEffect.getInitDuration());
                    if (currentEffect.getRemainingDuration() >= 20) {message += "... and it's gonna be here a while.";}
                }

                else
                {
                    message += "\nYou are already under the effect of " + currentEffect.getName() + ", and it cannot increase while active." ;
                }

                break;
            }
        }

        if (!found) 
        {
            activeEffects.add(addedEffect);
            message += "\nYou are now affected by: " + addedEffect.getName();
        }

        return message;
    }

    public String displayActiveEffects() 
    {
        String message = "";

        if (activeEffects.isEmpty()) 
        {
            return message;
        }

        else
        {
            message = "\nActive Effects:";
            for (Effect effect : activeEffects) 
                {message += "\n- " + effect.getName() + " (" + effect.getRemainingDuration() + " turns left): " + effect.getDescription();}
            
            return message;
        }
    }

    public String applyActiveEffects()
    {
        ArrayList<Effect> toRemove = new ArrayList<>();

        String message = "";

        for (int i = 0;  i < activeEffects.size(); i++)
        {
            Effect effect = activeEffects.get(i);
            String name = effect.getName();

            if (effect.isExpired()) 
            {
                toRemove.add(effect);
                message += "\nYou've recovered from the effects of " + effect.getName() + "!";
                continue;
            }

            effect.decrementDuration();

            switch (name.toLowerCase())
            {
                case "troll terror":
                    setTempAttack(getAttack() / 2);
                    message += "\nYour strength fails you as you tremble!";
                    break;
                case "bleeding":
                    message += "\nMore blood seeps from your wounds...";
                    message += "\n" + takeDamage(((int)(getMaxHealth() / 20)));
                    break;
                //other effects to go here
                default:
                    message += "\nError processing effect, name not recognized.";
            }
        }

        activeEffects.removeAll(toRemove);

        return message;
    }
    
    public void removeEffect(Effect effect)
    {
        activeEffects.remove(effect);
    }

    public void removeAllEffects()
    {
        for (int i = 0; i < activeEffects.size(); i++)
        {
            Effect currentEffect = activeEffects.get(i);

            //can edit this later to have an if(combatOnlyEffect) statement to leave the overworld ones, orr can copy this and leave the current one as the all and the new copy as removeCombatEffects()

            activeEffects.remove(currentEffect);
        }
    }

    public String displayCharacterStatus()
    {
        String outputMessage = "\n\n";

        // --- player.name ---
        outputMessage += "\n--- " + this.getName() + " ---";

        boolean tempAtkActive = (getTempAttack() < getAttack()) ? true : false;

        // --- Level ---
        if (this instanceof Player)
        {
            Player player = (Player) this;
            outputMessage += "\nLevel: " + player.getLevel() + " (" + player.getCurrentXP() + " / " + player.getXpToNextLevel() + " XP)";
        }

        //HP: currentHealth / maxHealth
        //... and so on
        outputMessage += "\nHP: " + this.getCurrentHealth() + " / " + this.getMaxHealth() + 
                         "\nStamina: " + this.getCurrentStamina() + " / " + this.getMaxStamina() +
                         "\n\nAttack: ";
        outputMessage += (tempAtkActive) ? (getTempAttack() + " (" + getAttack() + "-" + getTempAttack() + ")") : (getAttack());

        outputMessage += "\nDefense: " + getDefense() + 
                         "\nArmor Rating: " + getArmorPoints();

                         
        if (getHasMagic()) 
            {outputMessage += "\nMana: " + this.getCurrentMana() + " / " + this.getMaxMana();}

        outputMessage += "\n\nGold: " + this.getInventory().getGoldCount();

        String activeEffectsDisplay = displayActiveEffects();

        if (!activeEffectsDisplay.isEmpty())
            {outputMessage += "\n" + activeEffectsDisplay;}

        return outputMessage;
    }
}
