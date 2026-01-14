package com.ampr8.cmdrogue.game.enemies;

import com.ampr8.cmdrogue.game.characters.Characters;
import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;

public abstract class Enemy{
    protected String name;
    protected String unitName;
    protected int maxHealth;
    protected int currentHealth;
    protected int attack;
    protected String weakness1;
    protected String weakness2;
    protected boolean canAttack;
    protected String xFactor = "";
    protected int xFactorCooldown = 0;
    protected int goldDrop;
    protected int xpReward;

    protected Inventory dropInventory = new Inventory();

    public Enemy(String name, String weakness1, String weakness2) {
        this.name = name;
        this.unitName = name + " 1";
        this.weakness1 = weakness1;
        this.weakness2 = weakness2;
        this.canAttack = true;
    }

    public String getName() {return this.name;}
    public String getUnitName() {return this.unitName;}
    public int getMaxHealth() {return maxHealth;}
    public int getCurrentHealth() {return currentHealth;}
    public int getAttack() {return attack;}
    public String getWeakness1() {return weakness1;}
    public String getWeakness2() {return weakness2;}
    public String getXFactor() {return xFactor;}
    public int getXpReward() {return xpReward;}
    public Inventory getDropInventory() {return dropInventory;}

    public void setName(String newName) {name = newName;}
    public void setUnitName(String newUnitName) {unitName = newUnitName;}
    public void setMaxHealth(int newMaxHealth) {maxHealth = newMaxHealth;}
    public void setCurrentHealth(int newCurrentHealth) {currentHealth = newCurrentHealth;}
    public void setAttack(int newAtk) {attack = newAtk;}
    public void setXFactor(String newXFactor) {xFactor = newXFactor;}
    public void setXFactorCooldown(int newCooldown) {xFactorCooldown = newCooldown;}

    public String performAttack(Player player) {return "";}

    //bombBoom for goblin
    public String bombBoom(Player player) {return "";}

    public void addHealth(int health)
    {
        this.currentHealth += health;
        if (this.currentHealth > this.maxHealth)
        { this.currentHealth = this.maxHealth; }
    }

    public String takeDamage(int damage, String damageType, Characters character) 
    {
        int totalDamage = 0;
        String message = "";
        Player player = null;

        if (getWeakness1().equals(damageType) || getWeakness2().equals(damageType))
        {
            //supports a double weakness for an enemy later
            if (getWeakness1().equals(damageType) && getWeakness2().equals(damageType))
            {totalDamage = damage * 4; currentHealth -= totalDamage;}

            else
            {totalDamage = damage * 2; currentHealth -= totalDamage;}
        }
        else 
        {totalDamage = damage; currentHealth -= damage;}

        message += unitName + " takes " + totalDamage + " damage!";

        if (currentHealth <= 0)
        {
            //temporary patch but in future will need to support NPC party members too
            if (character instanceof Player)
                {player = (Player) character;}

            player.addEnemyToKillCounterMap(this);

            if (this.getName().equalsIgnoreCase("goblin"))
                {this.bombBoom(player);}
            
            Enemies.removeEnemy(player.getX(), player.getY(), this);
            message += "\n" + getUnitName() + " has been defeated!";

            message += " " + checkCombatDrops(player) + "\n";

            if (this.getName().equals("Bandit"))
                {
                    if (this.getXFactor().equals("disbelief"))
                        {message += "\n'" + CMDRogue.italicizeString("What a world...", player) + "'\n";}
                }
        }

        return message;
    }

    public boolean isDead() 
    {
        return currentHealth <= 0;
    }

    public String checkCombatDrops(Player player)
    {
        String message = "";

        //enemy-specific drops first
        if (this.getName().equalsIgnoreCase("goblin"))
        {
            int clothCount = (int)(Math.floor(Math.random() * 2) + 1);
            
            for (int i=0; i < clothCount; i++)
                {ItemMap.addItemToMap(player.getX() + "," + player.getY(), Item.getItemFromIndex("cloth"));
                 message = "It dropped " + clothCount + " cloth!";}
        }

        else if (getName().equalsIgnoreCase("slime"))
        {
            int gelCount = (int) (Math.round(Math.random() * 2));

            for (int i = 0; i < gelCount; i++)
                {ItemMap.addItemToMap(player.getX() + "," + player.getY(), Item.getItemFromIndex("Slime Gel"));
                 message = "It dropped " + gelCount + " gel!";}
        }

        //then universal drops future
        else if (!dropInventory.getItems().isEmpty())
        {
            for (Item item : dropInventory.getItems().keySet())
            {
                int itemCount = dropInventory.getItems().get(item);

                for (int i = 0; i < itemCount; i++)
                {
                    ItemMap.addItemToMap(player.getX() + "," + player.getY(), item);
                }

                message += "\nIt dropped " + itemCount + " " + item.getFullName() + (itemCount > 1 ? "s!" : "!");
            }
        }

        //then we get the monies!!
        if (this.goldDrop > 0)
        {
            player.getInventory().addGoldToThis(this.goldDrop);
            message += "\nYou got " + this.goldDrop + " gold!";
        }

        //and the XP!!
        if (this.xpReward > 0)
        {
            message += player.addXP(this.xpReward);
        }

        return message;
    }
}