package com.ampr8.cmdrogue.game.engine.helpers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.characters.npcs.NPCs;
import com.ampr8.cmdrogue.game.core.CommandHandlers;
import com.ampr8.cmdrogue.game.engine.GameState;
import com.ampr8.cmdrogue.game.items.Item;

public class NpcHelper {

    private final GameState state;

    public NpcHelper(GameState state) {
        this.state = state;
    }

    public void updateNpcOptionsForCurrentTile() {
        List<NPCs> npcsHere = NPCs.getNPCListHere(state.getPlayer().getX(), state.getPlayer().getY());

        state.getNpcOptions().clear();

        if (npcsHere != null && !npcsHere.isEmpty()) {
            for (NPCs npc : npcsHere) {
                state.getNpcOptions().add(npc.getName());
            }
        } else {
            state.setConversationMenuActive(false);
            state.setActiveNpcFullName(null);
            state.getConversationOptions().clear();
        }
    }

    public void handleNpcTalk(String npcFirstName) {
        Player player = state.getPlayer();

        List<NPCs> npcsHere = NPCs.getNPCListHere(player.getX(), player.getY());
        if (npcsHere == null || npcsHere.isEmpty()) {
            OutputHelper.appendLog("There is no one here by that name to talk to.");
            state.setConversationMenuActive(false);
            return;
        }

        NPCs selectedNpc = null;
        for (NPCs npc : npcsHere) {

            String[] fullName = npc.getFullName();

            if (fullName[0].equalsIgnoreCase(npcFirstName)) {
                selectedNpc = npc;
                break;
            }
        }

        if (selectedNpc == null) {
            OutputHelper.appendLog("There is no one here by that name to talk to.");
            state.setConversationMenuActive(false);
            return;
        }

        state.setActiveNpcFullName(String.join(" ", selectedNpc.getFullName()));

        //get list of actual dialogue options from NPC
        List<String> rawDialogueOptions = selectedNpc.dialoguePrompter(player, new ArrayList<>());
        List<String> processedDialogueOptions = new ArrayList<>();
        int optionNumber = 1;

        for (String entry : rawDialogueOptions) {
            processedDialogueOptions.add("[" + optionNumber + "] ");
            optionNumber++;
        }

        state.setConversationOptions(processedDialogueOptions);
        state.setConversationMenuActive(true);
        state.setAdventureMenuActive(false);
    }

    public void handleConversationChoice(int choiceIndex) {

        Player player = state.getPlayer();

        if (!state.isConversationMenuActive()) {
            return;
        }

        //tie in backend logic here
        String[] conversationResults = CommandHandlers.handleExploring(Integer.toString(choiceIndex),
                                                                    player, 
                                                                    true, 
                                                                    null, 
                                                                    0, 
                                                                    state.getHistoryLog());

        if (Boolean.parseBoolean(conversationResults[3])) {
            OutputHelper.log(conversationResults[2]);
        } else {
            OutputHelper.appendLog(conversationResults[2]);
        }

        if (!player.trading) {
            
            List<String> latestOptions = player.lastDialogueOptions;
            
            if (latestOptions != null && !latestOptions.isEmpty()) {
                state.setConversationOptions(latestOptions);
                state.setConversationMenuActive(true);
                state.setAdventureMenuActive(false);
            } else {
                state.setConversationMenuActive(false);
                state.setAdventureMenuActive(true);
            }
        }

        else {
            state.setTradingMenuActive(true);
            state.setConversationMenuActive(false);

            state.getTradeBuyOptions().clear();
            String[] nameObject = state.getActiveNpcFullName().split(" ");
            NPCs activeNpc = NPCs.getNPCHere(player.getX(), player.getY(), nameObject);

            setupTradeOptions(activeNpc, player);
        }
    }

    public void setupTradeOptions(NPCs activeNpc, Player player) {
            state.getTradeBuyOptions().clear();
            HashMap<Item, Integer> buyList = activeNpc.getInventory().getItems();

            for (Map.Entry<Item, Integer> entry : buyList.entrySet())
            {
                state.getTradeBuyOptions().put(entry.getKey().getFullName(), entry.getValue());
            }

            state.getTradeSellOptions().clear();
            HashMap<Item, Integer> sellList = player.getInventory().getItems();

            for (Map.Entry<Item, Integer> entry : sellList.entrySet())
            {
                state.getTradeSellOptions().put(entry.getKey().getFullName(), entry.getValue());
            }
    }

    public void handleNpcTrade(String quantity, String buyOrSell) {

        if (buyOrSell.equals("buy")) {
            if ("back".equals(quantity)) {
                state.setTradeBuyQuantityMenuActive(false);
                state.setTradeBuyMenuActive(true);

                return;
            }
        
            String itemName = state.getPendingTradeItemName();
            String qtyText = quantity; // "1", "5", "10", "all"
        
            String[] purchaseResult = CommandHandlers.handleExploring(
                "buy " + itemName + " " + qtyText,
                state.getPlayer(),
                true,
                null,
                0,
                state.getHistoryLog()
            );

            OutputHelper.log(purchaseResult[2]);
            
            state.setTradeBuyQuantityMenuActive(false);
            state.setTradingMenuActive(true);

            NPCs activeNpc = NPCs.getNPCHere(state.getPlayer().getX(), state.getPlayer().getY(), state.getActiveNpcFullName().split(" "));
            setupTradeOptions(activeNpc, state.getPlayer());

        } else if (buyOrSell.equals("sell")) {
            if ("back".equals(quantity)) {
                state.setTradeSellQuantityMenuActive(false);
                state.setTradeSellMenuActive(true);

                return;
            }
        
            String itemName = state.getPendingTradeItemName();
            String qtyText = quantity;
        
            String[] sellResult = CommandHandlers.handleExploring(
                "sell " + itemName + " " + qtyText,
                state.getPlayer(),
                true,
                null,
                0,
                state.getHistoryLog()
            );

            OutputHelper.log(sellResult[2]);
            
            state.setTradeSellQuantityMenuActive(false);
            state.setTradingMenuActive(true);

            NPCs activeNpc = NPCs.getNPCHere(state.getPlayer().getX(), state.getPlayer().getY(), state.getActiveNpcFullName().split(" "));
            setupTradeOptions(activeNpc, state.getPlayer());
        }
    }

    public void cancelTrade() {
        state.setTradingMenuActive(false);
        state.setConversationMenuActive(true);

        String[] cancelTradeResult = CommandHandlers.handleExploring("leave", 
                                                                state.getPlayer(), 
                                                                true, 
                                                                null, 
                                                                0, 
                                                                state.getHistoryLog());

        OutputHelper.log(cancelTradeResult[2]);
    }
}
