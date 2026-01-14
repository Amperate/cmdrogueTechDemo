package com.ampr8.cmdrogue.game.enemies;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;

public class Goblin extends Enemy
{
    private boolean bombToss;
    private boolean callingBackup;
    private int backupCounter;

    public Goblin()
    {
        super("Goblin", "slashing", "");

        this.setMaxHealth((int) (Math.round(Math.random() * 15) + 25));
        this.setCurrentHealth(this.getMaxHealth());
        this.setAttack((int) (Math.round(Math.random() * 5) + 10));
    
        this.bombToss = false;
        this.callingBackup = false;
        this.backupCounter = 0;

        this.xpReward = (int) (Math.round(Math.random() * 10) + 15);
        this.goldDrop = (int) (Math.round(Math.random() * 10) + 5);

        if (Math.random() < .10) {
            dropInventory.addItem(Item.getItemFromIndex("gunpowder"), (int) Math.ceil(Math.random() * 3));
        }
    }

    @Override

    public String bombBoom(Player player)
    {
        String message = "";

        if (this.bombToss)
        {
            if (!this.isDead())
                {message += "\n" + getUnitName() + " ducks behind cover as it's bomb goes off in your vicinity!";}

            else
                {message += "\n" + getUnitName() + " is dead, but it's bomb still goes off!";}

            if (!player.getIsDodging())
                {message += player.takeDamage(10 + (int) (Math.random() * 26));}   //10 - 35 damage - (int) does Math.floor innately

            else
                {message += "\nYou hurriedly dodge the " + this.getUnitName() + "'s bomb!";}

            this.bombToss = false;
            this.canAttack = false;
        }

        return message;
    }
    
    public String performAttack(Player player)
    {
        int attackRNG;
        String outputMessage = "";

        if (this.callingBackup) 
        {
            switch (this.backupCounter) {
                case 3 -> {
                    outputMessage = this.getUnitName() + "'s reinforcements have arrived!";
                    //they actually spawn in Combat.xFactorChecker
                    this.setXFactor("goblin spawnx2");
                    this.callingBackup = false;
                    this.backupCounter = 0;
                }
                case 2 -> {
                    this.backupCounter++;
                    outputMessage = "The once distant horn sounding is now not so distant!!";
                }
                default -> {
                    this.backupCounter++;
                    outputMessage = "You hear a distant horn drawing nearer...";
                }
            }

            this.canAttack = true;
        }

        if (this.bombToss)
        {
            outputMessage += this.bombBoom(player);
        }

        if (this.canAttack)
        {
            if (this.xFactorCooldown > 0)
            {attackRNG = (int) (Math.random() * 3); this.xFactorCooldown--;}
            else    
            {
                attackRNG = (int) (Math.random() * 4);
            }
            
            switch (attackRNG)
            {
                case 0:
                    outputMessage += "\n" + getUnitName() + " yells angrily at you.";
                    break;
                case 1:
                    outputMessage += "\n" + getUnitName() + " takes a quick swipe at you!";
                    if (!player.getIsDodging())
                    {outputMessage += player.takeDamage(this.attack);}
                    else
                    {outputMessage +="\nYou dip out of the way of the swipe!";}
                    break;
                case 2:
                    outputMessage += "\n" + getUnitName() + " throws a bomb towards you! It rolls at your feet...";
                    this.bombToss = true;
                    break;
                case 3:
                    outputMessage += "\n" + getUnitName() + " is blowing a horn!";
                    this.callingBackup = true;
                    this.xFactorCooldown = 4;
                    break;
                default:
                    outputMessage += "\nError in " + getUnitName() + "'s attackRNG switch statement";
                    break;
            }
        }

        this.canAttack = true;

        return outputMessage;
    }
}