package com.ampr8.cmdrogue.game.enemies;

import com.ampr8.cmdrogue.game.characters.Player;
public class Slime extends Enemy {

    private boolean isJumping;

    public Slime() 
        {
            super("Slime", "fire", "");
    
            this.setMaxHealth((int) (Math.round(Math.random() * 10) + 20));
            this.setCurrentHealth(this.getMaxHealth());
            this.setAttack((int) (Math.round(Math.random() * 5) + 5));
    
            this.isJumping = false;

            this.xpReward = (int) (Math.round(Math.random() * 5) + 10);
            this.goldDrop = (int) (Math.round(Math.random() * 5) + 5);
        }

    @Override
    public String performAttack(Player player) 
    {
        int attackRNG = 0;
        String outputMessage = "";

        //limit attackRNG range if health too low to split
        if (currentHealth == 1) 
            {attackRNG = (int) (Math.random() * 3);}

        else 
            {attackRNG = (int) (Math.random() * 4);}

        //process jump attack
        if (this.isJumping)
        {
            outputMessage = getUnitName() + " comes crashing down on you!";
            boolean dodged = player.getIsDodging();
            if (!dodged)
                {outputMessage += player.takeDamage(this.attack * 2);}

            else
                {outputMessage +="\nYou safely dodge " + this.getUnitName() + "'s high jump!";}
            this.isJumping = false;
        }

        else
        {
            switch (attackRNG)
            {
                case 0:
                    outputMessage = getUnitName() + " blurbs menacingly.";
                    break;
                case 1:
                    outputMessage = getUnitName() + " jumps at you suddenly!";
                    if (!player.getIsDodging())
                        {outputMessage += player.takeDamage(this.attack) + "\n";}

                    else
                        {outputMessage += "\nYou swiftly dodge the sudden attack!";}

                    break;
                case 2:
                    outputMessage = getUnitName() + " jumps high into the air above you...";
                    this.isJumping = true;
                    break;
                case 3:
                    outputMessage = "Wh-what?! " + getUnitName() + " is splitting!";
                    this.setXFactor("slime split");
                    break;
                default:
                    outputMessage = "Error in " + getUnitName() + "'s attackRNG switch statement";
                    break;
            }
        }

        return outputMessage;
    }
}
