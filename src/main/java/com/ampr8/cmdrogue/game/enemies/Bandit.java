package com.ampr8.cmdrogue.game.enemies;

import com.ampr8.cmdrogue.game.characters.Effect;
import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;

public class Bandit extends Enemy 
{

    private int bottleSweatCounter;
    private int swordSweatCounter;
    private boolean bottleRage;
    private boolean seething;
    private boolean chargingAxe;
    private int axeChargeCounter;
    private boolean disbelief;

    public Bandit()
    {
        super("Bandit", "fire", "blunt");

        this.setMaxHealth((int) (Math.round(Math.random() * 30) + 40));
        this.setCurrentHealth(this.getMaxHealth());
        this.setAttack((int) (Math.round(Math.random() * 5) + 15));

        this.bottleSweatCounter = 0;
        this.swordSweatCounter = 0;
        this.bottleRage = false;
        this.seething = false;
        this.chargingAxe = false;
        this.axeChargeCounter = 0;
        this.disbelief = false;

        this.xpReward = (int) (Math.round(Math.random() * 15) + 20);
        this.goldDrop = (int) Math.ceil(Math.random() * 35 + 15);

        if (Math.random() < .25) {
            dropInventory.addItem(Item.getItemFromIndex("gunpowder"), (int) Math.ceil(Math.random() * 3));
        }
    }

    public boolean getDisbelief() {return this.disbelief;}

    public String disbeliefFlavorText(Player player)
    {
        String message = "";

        if (player.getIsWaiting())
            {message = "'Well, what are you waiting for? Do it...'";}
        
        else
        {
            int RNG = (int)(Math.random() * 10);

            switch (RNG)
            {
                case 0:
                    message = "'How... how could this happen? To me?!'";
                    break;
                case 1:
                    message = "'But my mom said... that I was special...'";
                    break;
                case 2:
                    message = "'My dearest family... how I have let you down...'";
                    break;
                case 3:
                    message = "'No one could steer me right but mama tried, mama tried...'";
                    break;
                case 4:
                    message = "'Don't let your babies grow up to be cowboys...'";
                    break;
                case 5:
                    message = "'What am I even fighting for...'";
                    break;
                case 6:
                    message = "'If I'm not the best... then what am I??'";
                    break;
                case 7:
                    message = "'How many years... and what gained from it...'";
                    break;
                case 8:
                    message = "'Those that I killed... they're waiting for me...'";
                    break;
                case 9:
                    message = "'And to think... one week from retirement...'";
                    break;
                default:
                    message = "Error in disbelief message rng";
                    break;
            }
        }

        return message;
    }

    @Override

    public String performAttack(Player player)
    {
        this.canAttack = true;
        int attackRNG = (int) (Math.floor(Math.random() * 4));
        String outputMessage = "";

        if (this.disbelief)
        {
            this.setXFactor("disbelief"); //need this for Enemy.takeDamage to display bonus message
            outputMessage = getUnitName() + " mumbles quietly to themselves, tears falling down their face.";
            outputMessage += "\n" + disbeliefFlavorText(player);
            return outputMessage;
        }

        else if (bottleSweatCounter > 0)
        {
            switch (bottleSweatCounter)
            {
                case 0:
                    break;
                case 1:
                    outputMessage = getUnitName() + " takes a gulp from another bottle and hurls it at you!";
                    if (!player.getIsDodging()) 
                    {player.takeDamage((int)Math.round(this.attack)); bottleSweatCounter = 0;} //increased attack from anger
                    else
                    {
                        outputMessage += "\nAgain you lean cooly to the side as the bottle zips by!\n" + this.getUnitName() + " is taken aback. They've never missed two bottle throws before..."; 
                        bottleSweatCounter++;
                    }

                    break;
                case 2:
                    outputMessage = getUnitName() + " whips out two bottles, downs them with a slight falter, throws them both at you belching!";
                    if (!player.getIsDodging()) 
                    {player.takeDamage((int)Math.round(this.attack * 2)); bottleSweatCounter = 0;} //increased attack from anger
                    else
                    {
                        outputMessage += "\nBoth bottles crash behind you and " + getUnitName() + " draws its sword, raising it high and charging at you drunkenly!"; 
                        swordSweatCounter = 1; 
                        bottleSweatCounter = 0;
                        this.bottleRage = true;
                    }
                    break;
            }
            this.canAttack = false;
        }

        else if (swordSweatCounter > 0)
        {
            switch (swordSweatCounter)
            {
                case 1:
                    outputMessage = getUnitName() + " yells and swings with their sword!";
                    if (!player.getIsDodging()) 
                    {
                        player.takeDamage((int)Math.round(this.attack * 2)); 
                        swordSweatCounter = 0; 
                        outputMessage += "\n" + getUnitName() + " taunts you, saying 'Gotta be quicker than that!'";     //lame taunt need to fix
                    }

                    else
                    {
                        outputMessage = "You dodge the " + getUnitName() + "'s sword with ease!";

                        outputMessage += "\n'You... you will regret the day you made a mockery of ME!' " + getUnitName() + " screams, as they pull out a battleaxe..."; 
                        this.chargingAxe = true;
                        swordSweatCounter = 0;

                        if (this.bottleRage) 
                        {
                            this.seething = true;
                            bottleRage = false;
                        }
                    }

                    this.canAttack = false;

                    break;
                case 2:
                    outputMessage = getUnitName() + " trips on approach then slices their sword!";
                    if (!player.getIsDodging()) 
                    {
                        player.takeDamage((int)Math.round(this.attack * 2)); 
                        swordSweatCounter = 0; 
                        outputMessage += "\n'HAH!' " + getUnitName() + " says laughing, 'You can't dodge forever, *belch* coward!'";
                    }
                    else
                    {
                        outputMessage += "\nYou deftly dodge again!";

                        outputMessage += "\n" + getUnitName() + " roars 'RRRRAAAAGH! AGAIN! YOU CANNOT DODGE AGAIN!'"; 
                        this.chargingAxe = true;
                        swordSweatCounter = 0;

                        if (this.bottleRage) 
                        {
                            this.seething = true;
                            bottleRage = false;
                        }
                    }

                    this.canAttack = false;

                    break;
                case 3:
                    outputMessage = getUnitName() + " yells mightily and swings hard with their sword!";
                    if (!player.getIsDodging()) 
                    {
                        player.takeDamage((int)Math.round(this.attack * 3)); 
                        swordSweatCounter = 0; 
                        outputMessage += "\n'HAH!' " + getUnitName() + " says laughing, 'You can't dodge forever, coward!'";
                    }
                    else
                    {
                        outputMessage += "\nYou swiftly dip out of the way again!\nYou see veins bulging on " + getUnitName() + "'s head.";

                        outputMessage += "\n'YOU... you will regret the day you made a mockery of ME!!!' " + getUnitName() + " screams, as they pull out a battleaxe..."; 
                        this.chargingAxe = true;
                        swordSweatCounter = 0;

                        if (this.bottleRage) 
                        {
                            this.seething = true;
                            bottleRage = false;
                        }
                    }

                    this.canAttack = false;

                    break;
                default:
                    outputMessage = getUnitName() + " is struck with amnesia! (error in swordSweat switch statement)";
                    this.canAttack = true;
            }
        }

        else if (this.chargingAxe && (this.axeChargeCounter == 0))
        {
            outputMessage = getUnitName() + " is pulling their battleaxe back far...";
            this.canAttack = false;
            this.axeChargeCounter++;

            if (this.seething)
            {
                outputMessage += "\n" + getUnitName() + " screams with a slur 'YOU! WILL! BLEED!!!'";
            }
        }

        else if (this.chargingAxe && (this.axeChargeCounter == 1))
        {
            if (this.seething)
            {
                outputMessage = getUnitName() + " swings at you with terrible force!!";
                if (!player.getIsDodging())
                {
                    outputMessage += "\n" + player.takeDamage((int)Math.round(this.attack * 2));
                    outputMessage += "\n" + player.addEffect(new Effect("bleeding", "Blood seeps from your wounds, degrading health over time", 3, true));
                    outputMessage += "\nYour wounds are bleeding...";
                    this.canAttack = false;
                }

                else
                {
                    this.disbelief = true;
                    outputMessage += "\n" + getUnitName() + " falls to their knees, mouth agape.";
                    this.canAttack = false;
                }
            }

            else
            {
                outputMessage = getUnitName() + " cleaves you mightily!";
                if (!player.getIsDodging()) 
                {
                    player.takeDamage((int)Math.round(this.attack * 2));
                    outputMessage += "\n" + player.addEffect(new Effect("bleeding", "Blood seeps from your wounds, degrading health over time", 3, true));
                }

                else
                    {outputMessage += "\nThe battleaxe slices the air in front of you as you lean back just in time!\n" + getUnitName() + " curses quietly.";}

                this.chargingAxe = false;
                this.axeChargeCounter = 0;
                this.canAttack = false;
            }
        }

        if (this.canAttack)
        {
            switch (attackRNG)
            {
                case 0:
                    outputMessage = getUnitName() + " takes a swig from a bottle, then throws it at you!";
                    if (!player.getIsDodging()) 
                        {outputMessage += "\n" + player.takeDamage((int)Math.round(this.attack * .5));}

                    else
                    {
                        outputMessage += "\nYou lean cooly to the side and the bottle smashes behind you!\n" + this.getUnitName() + " looks confused.\nThey grab another bottle..."; 
                        bottleSweatCounter++;
                    }

                    break;
                case 1:
                    outputMessage = getUnitName() + " throws a knife at you!";
                    if (!player.getIsDodging()) 
                    {
                        outputMessage += "\n" + player.takeDamage((int)Math.round(this.attack * .75));
                    }

                    else
                    {
                        outputMessage += "\nYou lean out of the way and the knife clangs to the ground beside you.";
                    }

                    ItemMap.addItemToMap(player.getX() + "," + player.getY(), Item.getItemFromIndex("throwing knife"));
                    break;
                case 2:
                    outputMessage = getUnitName() + " slices at you with their sword!";
                    if (!player.getIsDodging()) 
                        {outputMessage += "\n" + player.takeDamage((int)Math.round(this.attack * 1.25));}

                    else
                    {
                        outputMessage += "\nYou valiantly jump out of the way of it's sword!\n" + getUnitName() + " is stunned. No one is quick enough to dodge their sword!\nThey angrily raise their sword to strike again!"; 
                        swordSweatCounter++;
                        bottleRage = true; //shortcut to disbelief, seems a little too unlikely to happen with just the bottle dodge
                    }

                    break;
                case 3:
                    outputMessage = getUnitName() + " is grabbing their battleaxe...";
                    this.chargingAxe = true;
                    break;
                default:
                    outputMessage = "Error in " + getUnitName() + "'s attackRNG switch statement";
                    break;
            }
        }

        return outputMessage;
    }
}