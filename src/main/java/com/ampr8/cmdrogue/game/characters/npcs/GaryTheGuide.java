package com.ampr8.cmdrogue.game.characters.npcs;

import java.util.ArrayList;

import com.ampr8.cmdrogue.game.characters.Player;

public class GaryTheGuide extends NPCs {

    private boolean firstEncounter = true;

    private boolean askedGeneralAdvice = false;
    private boolean askedAboutMonsters = false;
    private boolean askedCombatTips = false;

    public GaryTheGuide() {
        super(new String[] {"Gary", "the", "Guide"});
    }

    @Override
    public String encounterNPC(Player player) {
        super.encounterNPC(player);

        String message = "";

        if (firstEncounter) {
            message = "Gary the Guide smiles warmly as you approach him." +
                         "\n'Hello there, adventurer! I am Gary, your guide through these treacherous lands.'" +
                         "\n'It seems a plight of monsters and bandits has taken over the land! Not really sure why, but only you can defeat them!'" +
                         "\n'I can offer you advice and tips to help you on your journey. Feel free to ask me anything!'" +
                         "\n\nGary seems eager to help you. What would you like to do?";
            
            firstEncounter = false;
        }

        else {
            message = "Gary the Guide nods as you approach him again." +
                         "\n'Welcome back, adventurer! How can I assist you on your journey today?'" +
                         "\n\nGary is ready to offer more advice. What would you like to do?";
        }

        super.encounterNPC(player);

        return message;
    }

    @Override
    public ArrayList<String> dialoguePrompter(Player player, ArrayList<String> otherNPCDialogueChoices) {
        ArrayList<String> garyDialogueOptions = new ArrayList<>();

        if (!askedGeneralAdvice) {garyDialogueOptions.add("Ask Gary for general advice on surviving in the world.");}
        if (!askedAboutMonsters) {garyDialogueOptions.add("Ask why monsters and bandits have taken over the land.");}
        if (!askedCombatTips) {garyDialogueOptions.add("Request tips on combat and dealing with enemies.");}

        garyDialogueOptions = super.dialoguePrompter(player, garyDialogueOptions);

        ArrayList<String> passedOtherChoices = new ArrayList<>();

        if (NPCs.getNPCListHere(player.getX(), player.getY()).size() > 1)
        {
            for (String entry : otherNPCDialogueChoices)
                {passedOtherChoices.add(entry);}
        }

        for (String entry : garyDialogueOptions)
            {passedOtherChoices.add(entry);}

        return passedOtherChoices;
    }

    @Override
    public String[] processPlayerDialogueChoice(int inputNumber, Player player, ArrayList<NPCs> npcsHere) {
        String[] superResults = super.processPlayerDialogueChoice(inputNumber, player, npcsHere);

        String rawChoice = superResults[0];
        boolean thisIsTarget = Boolean.parseBoolean(superResults[1]);

        String outputMessage = "";

        if (thisIsTarget) {
            switch (rawChoice) {
                case "Ask Gary for general advice on surviving in the world.":
                    outputMessage = "\n\nGary strokes his chin thoughtfully." +
                                    "\n'This was once a peaceful land, but lately monsters and bandits have taken over.'" +
                                    "\n'We have tried to beat them back, but as soon as we're all asleep, they appear again!'" +
                                    "\n'We need a brave adventurer like you to help us reclaim our home.'" +
                                    "\n\n'As for surviving out there, here are a few tips:'" +
                                    "\n'Always keep an eye on your surroundings. Danger can lurk around any corner.'" +
                                    "\n'Gather resources whenever you can, and don't hesitate to retreat if things get too dangerous.'" +
                                    "\n'Remember, every adventurer has their own style. Find what works best for you and stick with it.'" + 
                                    "\n'And try to find a weapon before nightfall! Good luck out there!'";

                    askedGeneralAdvice = true;

                    askedAboutMonsters = false;
                    askedCombatTips = false;
                    
                    break;

                case "Ask why monsters and bandits have taken over the land.":
                    outputMessage = "\n\nGary sighs deeply." +
                                    "\n'It's a mystery to us all. Some say it's a curse, others believe it's the work of a dark sorcerer.'" +
                                    "\n'All we know is that one day, they just appeared out of nowhere, and we've been struggling to survive ever since.'" +
                                    "\n'Our villages have been overrun, and many brave souls have fallen trying to defend them.'" +
                                    "\n'We can only hope that with your help, we can drive them back and restore peace to our land.'";

                    askedAboutMonsters = true;

                    askedGeneralAdvice = false;
                    askedCombatTips = false;

                    break;

                case "Request tips on combat and dealing with enemies.":
                    outputMessage = "\n\nGary nods seriously." +
                                    "\n'Combat is all about strategy and timing. Always try to understand your enemy's weaknesses before engaging.'" +
                                    "\n'In general, you'll want to focus one enemy at a time, rather than spreading your attacks thinly across multiple foes.'" +
                                    "\n'And remember, sometimes the best fight is the one you avoid. Know when to stand your ground and when to retreat.'";
                    
                    askedCombatTips = true;

                    askedGeneralAdvice = false;
                    askedAboutMonsters = false;
                    break;

                default:
                    outputMessage = "";
                    break;
            }
        }

        return new String[] {outputMessage, Boolean.toString(thisIsTarget)};
    }
}
