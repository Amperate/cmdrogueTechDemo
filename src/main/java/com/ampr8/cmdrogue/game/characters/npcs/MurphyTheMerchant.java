package com.ampr8.cmdrogue.game.characters.npcs;

import java.util.ArrayList;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;

public class MurphyTheMerchant extends NPCs {

    //conversational determinant variables! the basic ones anyway
    private int windowShoppingCount = 0;
    private boolean askedAboutMatey = false;
    private boolean rudePlayer = false;

    //Maybe-smartass conversational variables!
    private boolean nonCommittalAnswer = false;
    private boolean ignorantAnswer = false;
    private boolean dontCallMeAKid = false;
    private boolean keepAccentOr = false;
    private boolean dropTheAct = false;
    private int actDroppedCounter = 0;

    //weird wordplay conversational variables!
    private boolean askedWhat = false;
    private boolean what = false;
    private boolean whatWasThat = false;
    private boolean dontWhatMe = false;
    private boolean keepSayingAwfulRhyme = false;
    private int rhymeCounter = 0;

    //only customer conversational variables!
    private boolean youreMyOnlyCustomer = false;
    private boolean stuckWithYou = false;

    public MurphyTheMerchant()
    {
        super(new String[] {"Murphy", "the", "Merchant"});

        setMerchant(true);

        Inventory shopInventory = getInventory();

        shopInventory.addGoldToThis(2000);

        shopInventory.addItem(Item.getItemFromIndex("Skunky Old Chest"), 1);
        shopInventory.addItem(Item.getItemFromIndex("Wooden Boomerang"), 1);
        shopInventory.addItem(Item.getItemFromIndex("Woodcutter's Axe"), 1);
        shopInventory.addItem(Item.getItemFromIndex("Iron Pickaxe"), 1);
        shopInventory.addItem(Item.getItemFromIndex("Gravekeeper's Shovel"), 1);


        //Limitless Shop inventory items!!
        //add them to normal inventory list (future unsure if necessary)
        shopInventory.addItem(Item.getItemFromIndex("Empty Bottle"), 1);
        shopInventory.addItem(Item.getItemFromIndex("Throwing Knife"), 1);

        //now add them to the limitless list!
        shopInventory.addItemLimitless(Item.getItemFromIndex("Empty Bottle"));
        shopInventory.addItemLimitless(Item.getItemFromIndex("Throwing Knife"));
    }


    @Override
    public String encounterNPC(Player player)
    {
        String message = "\n\n";

        //big if statement for Piratey dialogue
        if (!dropTheAct)
        {
            if (player.getEncountersWith(this) > 0)
            {
                if (justDidBusiness)
                {
                    if (didGoodBusiness)
                    {
                        message += "'" + CMDRogue.italicizeString("Way, hey, and up she rises,", player) + "'" +
                                   "'" + CMDRogue.italicizeString("Way, hey, and up she ri-,", player) + "'" +
                                   "\nMurphy hastily puts away the money he was counting." + 
                                   "\n'Burnin' barnacles! Back already? D'ja forget somethin'? Oh, tell me ya did, heh heheh...'";
                    }

                    else
                        {message += "'Ahoy there, str- Ahoy! It be ye who wandered into me shop! Yer eyes keen for more plunder?'";}
                }

                else if (didBusiness)
                {
                    if (didGoodBusiness)
                        {message += "'Welcome back, me heartiest matey! Always good to see you walk by!'";}

                    else
                        {message += "'Ahoy there, adventurer! Any new booty ye wish to trade with?'";}
                }

                else
                {
                    if (windowShoppingCount > 3)
                    {
                        message += "'Ahoy ther- wait a minute. I've seen you before. So. Here to waste me time again?'";
                        //need output for if leave chosen post this instance he says "Thought so" or something future
                        //but it wont happen here past Jeremy
                    }

                    else if (windowShoppingCount > 1)
                        {message += "'Ahoy there, stranger! What say ye have a look at me wares? Say, but have I seen ye before stranger?'";}

                    else    //this totally will happen if the player has previously entered Murphy's tile and not traded
                        {message += "'Ahoy there! What say ye have a look at me wares, that is if ye've the coin and time?'";}
                }
            }

            else if (met)
                {message += "Yo ho ho and good " + player.getDayStage() + " to ya, adventurer! Care for a gander at me coffer's contents?";}

            //1st encounter message
            else if (!met)
                {message += "'Ahoy there, stranger! What say ye have a look at me wares, that is if ye've the coin and time?'";}

        }


        //Murphy dialogue... minus the pirate-ness
        else if (dropTheAct)
        {
            if (keepSayingAwfulRhyme)
            {
                message += "'Hello there! Care for a ware for a share?'";
                rhymeCounter++;
            }

            else if (justDidBusiness)
            {
                if (justDidGoodBusiness)
                {
                    message += "Murphy hastily puts away the money he was counting." + 
                               "\n'Oh, I thought you'd left. Was there something else you wanted to trade, perhaps?'";
                }
                else
                {
                    message += "'Ahoy there, str- oh. It's you. Need something else, then?'";
                }
            }
            else if (didBusiness)
            {
                if (didGoodBusiness)
                    {message += "'Welcome back, my good friend! Always good to see you around!'";}

                else
                {
                    message += "'Hello there! Care for a ware for a share?'";
                    if (!askedWhat)
                        {what = true; askedWhat = true;}
                }
            }
            else
            {
                if (windowShoppingCount > 3)
                {
                    message += "'Ahoy ther- oh great. It's you.'" + 
                               "\nSo. Here to waste my time again?'";
                    //need output for if leave chosen post this instance he says "Thought so" or something
                }
                else if (windowShoppingCount > 1)
                    {message += "'Hey, so, it's been a little while since you bought something... I was hopin maybe you could change that...'";}

                else
                    {message += "'Ahoy there, stranger! What say ye have a look at me wares, that is if ye've the coin and time?'";}

                actDroppedCounter++;
            }
        }

        super.encounterNPC(player);     //add NPC encounter to encounterMap on player object

        return message;
    }

    public ArrayList<String> dialoguePrompter(Player player, ArrayList<String> otherNPCDialogueChoices)
    {
        ArrayList<String> dialogueChoicesList = new ArrayList<>();
        //do NOT add otherNPCDialogueChoices to this list - the above list is reserved for this only

        if (!player.trading)
        {

            if (player.getEncountersWith(this) > 1)
            {
                //Maybe-smartass conversational chain
                if(nonCommittalAnswer)
                    {dialogueChoicesList.add("I don't know"); nonCommittalAnswer = false;}
                else if(ignorantAnswer)
                    {dialogueChoicesList.add("Don't call me a kid. And what happened to your accent?"); ignorantAnswer = false;}
                else if(dontCallMeAKid)
                    {dialogueChoicesList.add("See. Right there. Your dialect is so inconsistent. Why do you insist on doing it?"); dontCallMeAKid = false;}
                else if (keepAccentOr)
                {
                    dialogueChoicesList.add("Yes - please, just talk normally for Pete's sake.");
                    dialogueChoicesList.add("No, I kinda like the accent after all.");
                    dialogueChoicesList.add("Maybe");
                    keepAccentOr = false;
                }
                //weird rhyming conversation chain
                else if (what)
                    {dialogueChoicesList.add("What"); what = false;}

                else if (whatWasThat)
                {
                    dialogueChoicesList.add("What was that?");
                    dialogueChoicesList.add("Nevermind.");

                    whatWasThat = false;
                }
                else if (dontWhatMe)
                    {dialogueChoicesList.add("That's awful rhyme you just said. Never say that again.");
                     dontWhatMe = false;}
                else if (rhymeCounter >= 5)
                    {dialogueChoicesList.add("When are you gonna let that rhyme go, man?");}


                else if (actDroppedCounter >= 8)
                    {dialogueChoicesList.add("You know, I kinda miss the pirate speak.");}


                else if (youreMyOnlyCustomer)
                {dialogueChoicesList.add("I'm your only customer?");
                 dialogueChoicesList.add("No, that's not how it works.");}

                else if (stuckWithYou)
                {
                    dialogueChoicesList.add("What do you mean? I'm not so bad.");
                    dialogueChoicesList.add("Point taken.");
                }

                //done business dependent stuff!
                else if (didBusiness)
                {
                    if (didGoodBusiness)
                    {
                        if (!dropTheAct) //if pirate accent active
                        {
                            if (!askedAboutMatey)
                                {dialogueChoicesList.add("Matey? Are we friends now?");}
                        }
                        else
                        {
                            if (!askedAboutMatey)
                                {dialogueChoicesList.add("Friend? We friends now or somethin'?");}
                        }
                    }
                }
                else if (windowShoppingCount > 3)
                {
                    //So. Here to waste me/my time again?
                    //OR
                    //Say, but have I seen ye/you before?
                    dialogueChoicesList.add("Yes");
                    dialogueChoicesList.add("No");
                    dialogueChoicesList.add("Maybe...");
                }

                else if (!met)
                    {dialogueChoicesList.add("Hello, it's nice to meet you.");}
                    
            }

            else if (!met) //first time meeting Murphy
                {dialogueChoicesList.add("Hello, it's nice to meet you.");}
        }

        //insert RNG for chance of conversational questions and then subsequent RNG to select question here and add to list

        //call super and pass this.dialogueChoicesList for universal semi-final step of this.dialoguePrompter
        dialogueChoicesList = super.dialoguePrompter(player, dialogueChoicesList);


        //future unsure if i can modularize this bit into the super...
        //maybe i could make an NPCS method that combines the two lists so its not so repetitive at least

        ArrayList<String> passedOtherChoices = new ArrayList<>();   //seems silly but...

        if (NPCs.getNPCListHere(player.getX(), player.getY()).size() > 1)
        {
            //need to separate lists so super can handle ONLY this NPC's dialogue
            for (String entry : otherNPCDialogueChoices)
                {passedOtherChoices.add(entry);}
        }

        for (String entry : dialogueChoicesList)
            {passedOtherChoices.add(entry);}

        return passedOtherChoices;
    }

    public String[] processPlayerDialogueChoice(int inputNumber, Player player, ArrayList<NPCs> NPCsHere)
    {
        String[] superParts = super.processPlayerDialogueChoice(inputNumber, player, NPCsHere);
        String rawChoice = superParts[0].trim();
        boolean thisIsTarget = Boolean.parseBoolean(superParts[1]);
        boolean talking = true;

        String outputMessage = "";

        if (thisIsTarget)
        {
            String replyMessage = "\n\n";

            if (rawChoice.equals("Trade"))
                {player.trading = true;
                 this.trading = true;
                 talking = false;}

            else if (rawChoice.trim().equalsIgnoreCase("Hello, it's nice to meet you."))
                {replyMessage += "'Argg, and you too! Especially if ye be willin' to trade...'";
                 met = true;}

            else if (rawChoice.equals("Matey? Are we friends now?"))
                {replyMessage += "'Oh, if I were still sailin' ye'd surely be me first mate! Ahahahaa! Now enough jabbering..." +
                                 "\nAm I right in thinking ye've more business to do with me?'";}

            //and so begins the friend conversation stuff
            else if (rawChoice.equals("Friend? We friends now or somethin'?"))
                {replyMessage += "'W-well, I mean - you're my only customer, and you've bought alot of stuff now... so yeah.'" + 
                                 "\n'Isn't that how it works?'";
                 youreMyOnlyCustomer = true;}

            else if (rawChoice.equals("No, that's not how it works."))
            {replyMessage += "'" + CMDRogue.italicizeString("Wheeeeeew...", player) + " yeah someone hurt you alright.'" +
                             "\n\n'All joking aside; if that's truly the case, then I hope the damage heals in time.'" + 
                             "\n'So, here to trade?'";}

            else if (rawChoice.equals("I'm your only customer?"))
            {
                replyMessage += "'Yep. Been here I don't know how long now. I see other people go into plenty of other shops.'" + 
                                "\n'Into " + CMDRogue.italicizeString("other", player) + "pirate themed general goods shops even...'" + 
                                "\nBut no one whatsoever walks up here except you.";
                             
                if (rudePlayer)
                {
                    replyMessage += "\n\n'I just don't understand...'" + 
                                     "\n'Why I'm stuck with only " + CMDRogue.italicizeString("you", player) +".'";

                    stuckWithYou = true;
                }

                else if (didGoodBusiness)
                    {replyMessage += "\n'And I manage to live off of your patronage alone. Thanks for doing that.'";}

                else 
                    {replyMessage += "\n'And I've held worse company.'";}
            }

            else if (rawChoice.equals("Point taken."))
            {
                replyMessage += "'Well, at least you understand you've been kind of a jerk.'" + 
                                "\n'Now if you could just work on changing..." + 
                                "\n'Well, you might even get a discount.'" + 
                                "\n\nSo, care to buy something?";
            }

            else if (rawChoice.equals("What do you mean? I'm not so bad."))
            {
                replyMessage += "Murphy gives you a flat stare. He seems to be at a new level of fed up with your act." + 
                                "\n'If you honestly think you've done nothing wrong to me, then you must think me a joke and I've little else to say to a joke like you.'" +
                                "\n'You can say goodbye to any hope of a discount now.'" + 
                                "\n'But we can still trade, you know if you ever get around to it.'";

                cumulativeBusinessDiscountGoal = cumulativeBusinessDiscountGoal * 10;
            }

            else if (rawChoice.equals("Yes"))
            {
                //Say, have I seen ye before? - yes
                if (!dropTheAct && windowShoppingCount > 1 && windowShoppingCount <= 3)
                    {replyMessage += "'Right. Well, er- thought so.'\n'Now - what can I do for ye?'";}

                //So. Here to waste me time again? - yes
                else if (!dropTheAct && windowShoppingCount > 3)
                {
                    replyMessage += "'Oh, sure. Pick on the old sailor... and why? Haven't ye somethin' better to dawdle with?'" + 
                                 "\n'Who hurt ye?'" + 
                                 "\n'Or are ye going to trade after all?'";         
                }

                else if (dropTheAct)
                {
                    replyMessage += "'" + CMDRogue.italicizeString("Great.", player) + " Why don't you just wander off somewhere else with that attitude?'" + 
                                    "\n'Or do you actually wanna trade this time?'";
                }
            }

            else if (rawChoice.equals("No"))
            {
                //Say, but have I seen ye before stranger? - no
                if (windowShoppingCount > 1 && windowShoppingCount <= 3)
                    {replyMessage += "'Argh, but I could've sworn... be that as it may, have ye anythin' to trade?'";}

                //wasting time line - no
                else if (windowShoppingCount > 3 && getDiscount())
                {
                    replyMessage += "'Argh, but ye used to be such a good customer before... surely, there's somethin' here that'd catch yer eye?'";

                    getInventory().addItem(Item.getItemFromIndex("Lifebud Nectar"), 5);
                    getInventory().addItem(Item.getItemFromIndex("Stormbolt Plasma"), 5);
                    getInventory().addItem(Item.getItemFromIndex("Steeldew Brew"), 5);
                    getInventory().addItem(Item.getItemFromIndex("Coltblood Tonic"), 5);
                    getInventory().addItem(Item.getItemFromIndex("Stardrop Philter"), 5);
                }

                else if (windowShoppingCount > 3)
                {
                    replyMessage += "'Arrg... but I've yet to see ye do elsewise around me shop... " + 
                                    "\nBut now, surely there's somethin what's caught yer good eye?'";

                    
                    getInventory().addItem(Item.getItemFromIndex("handmade bomb"), 1);
                    getInventory().addItemLimitless(Item.getItemFromIndex("handmade bomb"));
                }
            }


            //SO BEGINS the Maybe-smartass conversation chain
            else if (rawChoice.equals("Maybe..."))
            {
                //and again, seen ye before - maybe
                if (windowShoppingCount > 1 && windowShoppingCount <= 3)
                    {
                        replyMessage += "'Maybe? What type of non-committal answer be that?'";
                        nonCommittalAnswer = true;
                    }
                //wasting time line - maybe
                else if (windowShoppingCount > 3)
                    {replyMessage += "'Nay, ye can't fool me stranger. I know a face once I know they're not likely buyin' a thing'.\n'Always a chance for change though, eh? Heh heh heh...'";}

            }

            else if (rawChoice.equals("I don't know"))
            {
                replyMessage += "'Maybe? I don't know? How bout SO - you wanna buy somethin' or not kid?'";
                ignorantAnswer = true;
            }

            else if (rawChoice.equals("Don't call me a kid. And what happened to your accent?"))
            {
                replyMessage += "'Argh for all the... me mouth speaks as me eyes see, lad. Ye are what ye be, there's no shame in that.'\n'Shame in denial, may be.'\n'What accent?'";
                dontCallMeAKid = true;
            }

            else if (rawChoice.equals("See. Right there. Your dialect is so inconsistent. Why do you insist on doing it?"))
            {
                replyMessage += "'I can't but help it lad, 'twas the way I was made...'" + 
                                "\n'But if you truly insist, I can stop doing the pirate act.'";
                keepAccentOr = true;
            }

            else if (rawChoice.equals("Yes - please, just talk normally for Pete's sake."))
            {
                replyMessage += "Yeah, it gets kinda hard to do after a while..." + 
                                "\nSo, are you gonna buy something, or...";

                dropTheAct = true;
            }

            else if (rawChoice.equals("No, I kinda like the accent after all."))
            {
                replyMessage += "'ARGGH! I DO TOO!... and I could use the practice... Matey.'" + 
                                "\nFeast yer eyes on me wares; there's always a ripe trinket for a crew member's pluckin' in me shop!";

                setDiscount(true);
            }

            else if (rawChoice.equals("Maybe"))
            {
                replyMessage += "..." + 
                                "\nYou can't tell whether Murphy is angry or disappointed with you." + 
                                "\n\n'Well now we're right back where we started, aren't we?'";

            }


            //weird rhyming conversation chain!! all non-pirate!
            else if (rawChoice.equals("What"))
            {
                replyMessage += "'What?'";
                whatWasThat = true;
            }

            else if (rawChoice.equals("Nevermind."))
                {replyMessage += "O-okay... did you wanna buy something?";}

            else if (rawChoice.equals("What was that?"))
            {
                replyMessage += "What was what?";
                dontWhatMe = true;
            }

            else if (rawChoice.equals("That's awful rhyme you just said. Never say that again."))
            {
                replyMessage += "'Okay listen bub, you don't tell me what to do, alright?'" + 
                                "\n'I already stopped the accent for you.'" + 
                                "\n''Care for a ware for a share' happens to be a new slogan of mine and I don't give a rats rear end what you say about it.'";
                keepSayingAwfulRhyme = true;
                rudePlayer = true;
            }

            else if (rawChoice.equals("When are you gonna let that rhyme go, man?"))
            {
                replyMessage += "'Yeah, I guess it is pretty bad after all...'";
                keepSayingAwfulRhyme = false;
                rhymeCounter = 0;
            }
            //room for new awful rhyme later?


            //bring back the pirate speak?
            else if (rawChoice.equals("You know, I kinda miss the pirate speak."))
            {
                replyMessage += "ARRGGHH! I was hopin' ye'd say those words, landlubber! It's good to be back..." + 
                                "\nSurely ye've new treasure to barter with me, seein' as how we've chatted some now...";
            }

            outputMessage += replyMessage;
        }

        if (talking)
        {
            this.conversing = true;
            player.conversing = true;
        }

        return new String[] {outputMessage, Boolean.toString(thisIsTarget)};
    }

    public ArrayList<String> showTradingScreen(Player player, boolean initiatingTrading)
    {
        ArrayList<String> finalTradingOutput = new ArrayList<>();

        player.boughtSomething = false;

        if (CMDRogue.isDebugMode()) {
            finalTradingOutput.add("DEBUG: if this shows up, it's the if statement");
        }

        if (initiatingTrading)
        {
            if (CMDRogue.isDebugMode()) {
                finalTradingOutput.add("DEBUG: if THIS shows up, it's the if and else if AND IT IS");
            }


            //discount message case && apply discount to price modifiers
            if (didGoodBusiness)
                {finalTradingOutput.add("'All me plunder, and all at a discount for a member of the crew!'");
                 this.setBuyPriceModifier(1.5);
                 this.setSellPriceModifier(1.25);}

            else if (met)   //player has met merchant before
            {
                if (didBusiness)
                {finalTradingOutput.add("Always like a return customer, that I do as much as sailin' the seas!'");
                 finalTradingOutput.add("'Anything strike your fancy?'");}

                else if (windowShoppingCount >= 1) 
                {
                    if (!(windowShoppingCount > 3))
                        {finalTradingOutput.add("'Sure as the seven seas, somethin' here's a-calling ye by name...'");
                         finalTradingOutput.add("'Why, I picked up a " + getInventory().getRandomItem().getName() + " on the last sailin trip, and it saved me life. Swear by me hat it's true.'");
                         finalTradingOutput.add("'Tis surely a lifesaver in dire times, all for a reasonable price...'");}

                    else
                        {finalTradingOutput.add("Arrgg... ye know the story, just buy somethin' this time...");}
                }

                else
                    {finalTradingOutput.add("Fine stock to choose from, so what's caught yer eye today, landlubber?");}
            }

            //1st time in the shop case
            else
            {
                finalTradingOutput.add("'Have a look, take a gander at you lesiure; but be wary of breaking a pirate's treasure!'");
            }

            finalTradingOutput.add("DEBUG: if this shows its the elses");

            //spacing post intro dialogue
            finalTradingOutput.add("");
        }



        //call super for generic Shop output list
        ArrayList<String> superList = super.showTradingScreen(player, initiatingTrading);

        for (String entry : superList)
            {finalTradingOutput.add(entry);}

        //should anything go after the shop input? maybe spaces??

        return finalTradingOutput;
    }

    public String[] doBusinessWithPlayer(String itemName, String playerBuyingOrSelling, Player player, NPCs target, String quantityBought)
    {
        //NPCs.sellItemToPlayer returns {message, clearOutput, didBusiness, didGoodBusiness}
        String[] superParts = super.doBusinessWithPlayer(itemName, playerBuyingOrSelling, player, this, quantityBought);

        String message = superParts[0] + "\n";

        if (justDidGoodBusiness) 
        {
            didGoodBusiness = true;

            if (!dropTheAct)
                {message += "\nOhoho! Good business today! Well, I'll be sure as the winds' force to have more items in stock next time you're here...";}

            else
                {message += "\n'Hot dog! Thanks for the business... I'm sure I'll have some new stuff next time you're here...'";}
        }

        else if (justDidBusiness)
        {
            didBusiness = true;

            if (!dropTheAct)
                {message += "\n'A good deal it is then! A pirate's treasure coffer is never too full!" + "\n" + CMDRogue.italicizeString("Keh keh keh...'", player);}

            else
                {message += "\nCool, well I hope you like it. Thanks.";}
        }

        message += "\n";
    
        //returns {message, clearOutput}
        return new String[] {message, superParts[1]};
    }

    public String shopGoodbyeMessage(Player player)
    {
        String message = "";

        //need stuff for if discount
        if (!dropTheAct)
        {
            if (justDidGoodBusiness)
            {
                message += "'Yar har-har! Thanks for the ripe plunder matey, I'll be sure to keep the best saved for ye, heh heh heh.'" + 
                           "\n\n'" + CMDRogue.italicizeString("What do ya do with a drunken sailor?", player) + "'" + 
                           "\n'" + CMDRogue.italicizeString("What do ya do with a drunken sailor?", player) + "'" + 
                           "\n'" + CMDRogue.italicizeString("What do ya do with a drunken sailor early in the morning...", player) + "'";
            }

            else if (justDidBusiness)
            {
                message += "'Aye, always a pleasure doin' business with fine folk. Watch yerself out there.'";
            }

            else if (didGoodBusiness)
            {
                message += "'That's it?'\n'I mean-'\n'Argg, 'twas hopin there'd plunder the size of that grand exchange past...'";
            }

            else if (didBusiness)
            {
                message += "'Argg, so ye be afeared of buyin' now, or?'";
            }

            else if (windowShoppingCount > 1 && windowShoppingCount <= 3)
            {
                message += "";
            }

            else if (windowShoppingCount > 3)
            {
                message += "'Can ye promise me something, landlubber?' \n'Can ye buy somethin' next time ye seen me wares?'";
            }

            else //probably first time case
            {
                message += "'Argg, but surely next time there'll be a treasure what gets yer attention...'";
            }
        }   

        else
        {
            if (justDidGoodBusiness)
            {
                message += "\n'Gonna be doing quite alright for awhile now, thanks to you. Be careful out there.'";
            }

            else if (justDidBusiness)
            {
                message += "\n'Right, well that's everything sorted. Thanks again for the business!'";
            }

            else if (didGoodBusiness)
            {
                message += "\n'Yet another fine transaction of yours to record. Godspeed to you, brave adventurer.'";
            }

            else if (didBusiness)
            {
                message += "\n'A return customer is a happy customer, no? See you around!'";
            }

            else if (windowShoppingCount == 1)
            {
                message += "\n'Where're you goin? Was it something I said?'";
            }

            else if (windowShoppingCount > 1 && windowShoppingCount <= 3)
            {
                message += "\n'Does that mean you'll buy something next time then?'";
            }

            else if (windowShoppingCount > 3)
            {
                message += "\n'And there they go again. You'll need me soon enough, just you watch.'" + 
                           "\n'And I'll just laugh and laugh...'" + 
                           "\n\n'Or maybe not.' \n'" + CMDRogue.italicizeString("You'll see.", player) + "'";
            }

            //else would be first time case 
            //BUT if dropTheAct then this aint the first time therefore this never happens (probably)
        }

        return message;
    }
}
