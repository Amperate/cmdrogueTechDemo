package com.ampr8.cmdrogue.game.enemies;

import java.util.ArrayList;

import com.ampr8.cmdrogue.game.characters.Effect;
import com.ampr8.cmdrogue.game.characters.Player;

public class Troll extends Enemy
{
    private boolean roaring = false;
    private boolean grabbedBoulder = false;
    private int boulderWait = 0;
    private boolean healCharging = false;
    private int healChargeCounter = 0;
    private int healsAvailable = 3;

    public Troll()
    {
        super("Troll", "fire", "piercing");

        this.setMaxHealth((int) (Math.round(Math.random() * 50) + 100));
        this.setCurrentHealth(this.getMaxHealth());
        this.setAttack((int) (Math.round(Math.random() * 5) + 20));

        this.roaring = false;
        this.grabbedBoulder = false;
        this.boulderWait = 0;
        this.healCharging = false;
        this.healChargeCounter = 0;

        this.xpReward = (int) (Math.round(Math.random() * 20) + 50);
        this.goldDrop = (int) Math.ceil((Math.random() * 75) + 175);
    }
    
    @Override
    public String performAttack(Player player)
    {
        ArrayList<Integer> availableAttacks = new ArrayList<>();
        int chosenAttack;
        String outputMessage = "";

        //only roar if not already roaring
        if (!roaring) 
            {availableAttacks.add(0);}

        availableAttacks.add(1); // Basic swing
        availableAttacks.add(2); // Boulder smash

        // Heal only if health is low
        if (this.currentHealth <= 60 && healsAvailable > 0 && !healCharging) 
            {availableAttacks.add(3);}


        chosenAttack = availableAttacks.get((int)(Math.random() * availableAttacks.size()));

        if (this.grabbedBoulder)
        {
            if ((Math.random() * boulderWait) <= .5)
            {
                outputMessage = getUnitName() + " pulls its arm back further with the boulder in hand...";

                if (boulderWait > 3) 
                    {outputMessage += "\nHow long IS this thing's arm?!";}
                
                boulderWait++;
                return outputMessage;
            }

            else
            {
                outputMessage = getUnitName() + " hurls the boulder at you!";

                if (!player.getIsDodging())
                    {outputMessage += player.takeDamage(this.attack * 2 + (boulderWait * 5));}   //need to nerf this in the future Jeremy thats a 1 hit ko on a random attack champ like what are you doin bruh

                else
                    {outputMessage += "\nThe boulder sails past you and destroys a nearby tree!";}

                this.grabbedBoulder = false;
                this.boulderWait = 0;
                return outputMessage;
            }
        }

        else if (this.healCharging)
        {
            int healDelayRNG = (int)(Math.round(Math.random() * 2) + 2);

            if (this.healChargeCounter >= healDelayRNG)
            {
                outputMessage = getUnitName() + " healed itself! Darn the blasted thing!";
                this.addHealth((int) Math.round(Math.random() * 31) + 30);
                healCharging = false;
                healChargeCounter = 0;
                healsAvailable--;
                return outputMessage;       
            }

            else
            {
                outputMessage = getUnitName() + " keeps kneeling... energy is gathering around it...";
                healChargeCounter++;
            }
        }

        else 
        {
            switch (chosenAttack)
            {
                case 0:
                    this.roaring = true;

                    outputMessage = getUnitName() + " unleashes a terrifying roar! You feel your strength falter...";
                    outputMessage += "\n" + player.addEffect(new Effect("Troll Terror", "Fear makes your strength falter. (1/2 Strength)", 3, false));
                    
                    break;
                case 1:
                    outputMessage = getUnitName() + " swings at you with its massive arm!";

                    if (!player.getIsDodging()) 
                        {outputMessage += player.takeDamage(this.attack);}

                    else
                        {outputMessage += "\nYou dodge in a panic and scramble back to your feet!";}

                    break;
                case 2:
                    outputMessage = getUnitName() + " grabs a nearby boulder...";
                    this.grabbedBoulder = true;
                    break;
                case 3:
                    outputMessage = getUnitName() + " kneels down... it's preparing to heal itself!";
                    this.healCharging = true;
                    break;
                default:
                    outputMessage = "Error in " + getUnitName() + "'s attackRNG switch statement";
                    break;
            }
        }

        return outputMessage;
    }
}