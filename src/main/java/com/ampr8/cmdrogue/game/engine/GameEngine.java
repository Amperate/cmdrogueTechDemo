package com.ampr8.cmdrogue.game.engine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.characters.npcs.MurphyTheMerchant;
import com.ampr8.cmdrogue.game.characters.npcs.GaryTheGuide;
import com.ampr8.cmdrogue.game.characters.npcs.NPCs;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.core.CommandHandlers;
import com.ampr8.cmdrogue.game.core.HistoryLog;
import com.ampr8.cmdrogue.game.enemies.Combat;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.engine.helpers.CombatUiHelper;
import com.ampr8.cmdrogue.game.engine.helpers.ItemsHelper;
import com.ampr8.cmdrogue.game.engine.helpers.NpcHelper;
import com.ampr8.cmdrogue.game.engine.helpers.OutputHelper;
import com.ampr8.cmdrogue.game.engine.helpers.DeathHelper;
import com.ampr8.cmdrogue.game.items.Container;
import com.ampr8.cmdrogue.game.items.ItemMap;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNodes;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNodeType;
import com.ampr8.cmdrogue.game.items.nodes.GatheringHandler;
import com.ampr8.cmdrogue.game.items.nodes.GatheringNode;

@Service
public class GameEngine {

    private final GameState state = new GameState(new Player("Hero"));

    private final CombatUiHelper combatUiHelper = new CombatUiHelper();
    private final ItemsHelper itemsHelper = new ItemsHelper(state, this);
    private final NpcHelper npcHelper = new NpcHelper(state);

    public GameState getState() {
        return state;
    }

    // --- MAIN ACTION HANDLER --- takes action string from web controller
    public GameState handleAction(String action, String cheatInput) {
        String cmd = (action == null) ? "" : action;

        if ("cheat_command".equals(action)) {
            handleCheatCommand(cheatInput);
            refreshButtonsAndSuch();
            return state;
        }
        

        switch (cmd) {
            
            case "move_north" -> movePlayer("north");

            case "move_south" -> movePlayer("south");

            case "move_east" -> movePlayer("east");

            case "move_west" -> movePlayer("west");

            case "attack_menu" -> combatUiHelper.openAttackMenu(state);

            case "flee" -> openFleeSubMenu();

            case "flee_cancel" -> state.closeMenu();

            case "flee_north" -> attemptFlee("north");

            case "flee_south" -> attemptFlee("south");

            case "flee_east" -> attemptFlee("east");

            case "flee_west" -> attemptFlee("west");

            case "inventory" -> {
                String message = state.getPlayer().getInventory().showInventory();
                OutputHelper.appendLog(message);
            }

            case "use_item" -> itemsHelper.openUseItemMenu();

            case "use_item_cancel" -> state.clearUseItemMenu();

            case "equip_menu" -> itemsHelper.openEquipItemMenu();

            case "equip_cancel" -> state.setEquipMenuActive(false);

            case "throw_menu" -> itemsHelper.openThrowMenu();

            case "throw_cancel" -> state.clearThrowMenu();

            case "craft_menu" -> itemsHelper.openCraftMenu();

            case "craft_cancel" -> state.clearCraftMenus();

            case "smelt_menu" -> itemsHelper.openSmeltMenu();

            case "smelt_cancel" -> state.clearSmeltMenus();

            case "pickup_menu" -> itemsHelper.openPickupMenu();

            case "pickup_cancel" -> state.closeMenu();

            case "drop_menu" -> itemsHelper.openDropItemMenu();

            case "drop_cancel" -> state.clearDropMenus();

            case "target_cancel" -> {
                combatUiHelper.cancelTargetSelection(state);
                state.clearPendingThrowItem();
            }

            case "trade_cancel" -> npcHelper.cancelTrade();

            case "search_tile" -> searchTileAndAutoLoot();

            case "chop" -> {
                String message = GatheringHandler.handleChop(state.getPlayer(), 
                        state.getPlayer().getX() + "," + state.getPlayer().getY()); //coordKey for handleChop
                OutputHelper.log(message);
                refreshTileOutput("");
            }

            case "dig" -> {
                String message = GatheringHandler.handleDig(state.getPlayer(), state.getPlayer().getX() + "," + state.getPlayer().getY());
                OutputHelper.log(message);
                refreshTileOutput("");
            }

            case "mine" -> {
                String message = GatheringHandler.handleMine(state.getPlayer(), state.getPlayer().getX() + "," + state.getPlayer().getY());
                OutputHelper.log(message);
                refreshTileOutput("");
            }

            case "trade_buy" -> {
                state.setTradeBuyMenuActive(true);
                state.setTradingMenuActive(false);
            }

            case "trade_buy_cancel" -> {
                state.setTradeBuyMenuActive(false);
                state.setTradingMenuActive(true);
            }

            case "trade_sell" -> {
                state.setTradeSellMenuActive(true);
                state.setTradingMenuActive(false);
            }

            case "trade_sell_cancel" -> {
                state.setTradeSellMenuActive(false);
                state.setTradingMenuActive(true);
            }

            case "rest" -> rest();

            case "wait_menu" -> state.setWaitMenuActive(true);

            case "wait_1" -> handleWait(1);

            case "wait_6" -> handleWait(6);

            case "wait_12" -> handleWait(12);

            case "wait_cancel" -> state.setWaitMenuActive(false);

            case "new_game" -> newGame("Hero");

            case "status" -> showStatus();

            case "quit_game" -> quit();

            default -> {
                String message;
                if (cmd.startsWith("combat_move:")) {
                    String move = cmd.substring("combat_move:".length());
                    boolean exitingCombat = combatUiHelper.prepareAttack(state, move);

                    if (exitingCombat) {
                        refreshTileOutput("");
                        state.setWorldState(GameState.WorldState.EXPLORING);
                    }
                }
                else if (cmd.startsWith("target_choice:")) {
                    String target = cmd.substring("target_choice:".length());
                    combatUiHelper.resolveTargetChoice(state, target);
                }
                else if (cmd.startsWith("pickup_choice:")) {
                    String choice = cmd.substring("pickup_choice:".length());
                    itemsHelper.pickupChoice(choice);
                    refreshTileOutput("");
                }
                else if (cmd.startsWith("drop_choice:")) {
                    String choice = cmd.substring("drop_choice:".length());
                    itemsHelper.dropItemChoice(choice);
                }
                else if (cmd.startsWith("throw_choice:")) {
                    String choice = cmd.substring("throw_choice:".length());
                    itemsHelper.throwItem(choice);
                }
                else if (cmd.startsWith("use_choice:")) {
                    String choice = cmd.substring("use_choice:".length());
                    if (choice.equalsIgnoreCase("skunky old chest")) {
                        message =itemsHelper.useSkunkyOldChest(state.getPlayer());
                        OutputHelper.log(message);
                        refreshTileOutput("");
                    } else {
                        itemsHelper.useItem(choice);
                        if (state.getWorldState() == GameState.WorldState.EXPLORING) {refreshTileOutput("");}
                    }

                    List<String> updatedUseOptions = itemsHelper.buildUseItemOptionsFromInventory();
                    state.setUseItemOptions(updatedUseOptions);
                    state.setUsableItemsAvailable(!updatedUseOptions.isEmpty());
                }
                else if (cmd.startsWith("equip_choice:")) {
                    String itemName = cmd.substring("equip_choice:".length());
                    itemsHelper.equipSelectedItem(itemName);
                }
                else if (cmd.startsWith("craft_choice:")) {
                    String itemName = cmd.substring("craft_choice:".length());
                    itemsHelper.prepareCraftQuantity(itemName);
                    refreshTileOutput("");
                }
                else if (cmd.startsWith("smelt_choice:")) {
                    String itemName = cmd.substring("smelt_choice:".length());
                    itemsHelper.prepareSmeltQuantity(itemName);
                }
                else if (cmd.startsWith("trade_buy_choice:")) {
                    String itemName = cmd.substring("trade_buy_choice:".length());
                    state.setPendingTradeItemName(itemName);
                    state.setTradeBuyMenuActive(false);
                    state.setTradeBuyQuantityMenuActive(true);
                }
                else if (cmd.startsWith("trade_sell_choice:")) {
                    String itemName = cmd.substring("trade_sell_choice:".length());
                    state.setPendingTradeItemName(itemName);
                    state.setTradeSellMenuActive(false);
                    state.setTradeSellQuantityMenuActive(true);
                }
                else if (cmd.startsWith("trade_buy_qty:")) {
                    String quantityBought = cmd.substring("trade_buy_qty:".length());

                    npcHelper.handleNpcTrade(quantityBought, "buy");
                }
                else if (cmd.startsWith("trade_sell_qty:")) {
                    String quantitySold = cmd.substring("trade_sell_qty:".length());

                    npcHelper.handleNpcTrade(quantitySold, "sell");
                }
                else if ("drop_one".equals(cmd)) {
                    message = itemsHelper.dropSelected(1);
                    OutputHelper.log(message);
                    refreshTileOutput("");
                }
                else if ("drop_all".equals(cmd)) {
                    message = itemsHelper.dropSelected(0);  // use 0 as “all”, like craft/smelt
                    OutputHelper.log(message);
                    refreshTileOutput("");
                }
                else if ("drop_quantity_cancel".equals(cmd)) {
                    state.clearDropMenus();
                }
                else if ("craft_one".equals(cmd)) {
                    itemsHelper.craftSelected(1);
                    refreshTileOutput("");
                }
                else if ("craft_five".equals(cmd)) {
                    itemsHelper.craftSelected(5);
                    refreshTileOutput("");
                }
                else if ("craft_ten".equals(cmd)) {
                    itemsHelper.craftSelected(10);
                    refreshTileOutput("");
                }
                else if ("craft_all".equals(cmd)) {
                    itemsHelper.craftSelected(0); // 0 = "all" in craftSelected
                    refreshTileOutput("");
                }
                else if ("craft_quantity_cancel".equals(cmd)) {
                    state.clearCraftMenus();
                }
                else if ("smelt_one".equals(cmd)) {
                    itemsHelper.smeltSelected(1);
                    refreshTileOutput("");
                }
                else if ("smelt_five".equals(cmd)) {
                    itemsHelper.smeltSelected(5);
                    refreshTileOutput("");
                }
                else if ("smelt_ten".equals(cmd)) {
                    itemsHelper.smeltSelected(10);
                    refreshTileOutput("");
                }
                else if ("smelt_all".equals(cmd)) {
                    itemsHelper.smeltSelected(0); // 0 = "all" in smeltSelected
                    refreshTileOutput("");
                }
                else if ("smelt_quantity_cancel".equals(cmd)) {
                    state.clearSmeltMenus();
                } 
                else if (cmd.startsWith("npc_talk:")) {
                    String npcFirstName = cmd.substring("npc_talk:".length());
                    npcHelper.handleNpcTalk(npcFirstName);
                }
                else if (cmd.startsWith("conversation_choice:")) {
                    String numStr = cmd.substring("conversation_choice:".length());
                    int choiceIndex = Integer.parseInt(numStr);
                    npcHelper.handleConversationChoice(choiceIndex);
                }
                else if (cmd.equals("conversation_cancel")) {
                    state.setConversationMenuActive(false);
                    state.setBaseMenu(GameState.MenuState.ADVENTURE);
                }
                else {
                    unknownCommand(cmd);
                }
            }

        }

        state.setCurrentTime(CMDRogue.timeWriter(state.getPlayer().getCurrentTime(), state.getPlayer().getDayCounter()));

        refreshButtonsAndSuch();

        return state;
    }

    // --- CORE ACTIONS / LIFECYCLE ---

    public void newGame(String playerName) {
        
        state.setGameOver(false);
        state.start();

        state.getHistory().clear();

        String finalName = (playerName == null || playerName.isBlank()) ? "Hero" : playerName.trim();

        Player fresh = new Player(finalName);

        state.setPlayer(fresh);
        state.getPlayer().setConsoleMode(false);
        state.getHistory().clear();
        Enemies.clearAllEnemies();
        ItemMap.setItemMap(new HashMap<>());
        ItemMap.initiateItemsInMap();

        CMDRogue.initiateEnemies();
        Container.spawnContainers(fresh);
        instantiateNPCs();
        GatheringNodes.instantiateGatheringNodes();

        state.setWorldState(GameState.WorldState.EXPLORING);

        String message = fresh.handlePlayerMovement("", true, false, false);
        OutputHelper.log(message);

        refreshButtonsAndSuch();

        state.setBaseMenu(GameState.MenuState.ADVENTURE);
    }

    public void quit() {
        state.stop();
        OutputHelper.log("You decide to call it a day.");
    }

    // --- WORLD INITIALIZATION HELPERS ---

    private void instantiateNPCs() {
        HashMap<String, ArrayList<NPCs>> NPCMap = NPCs.getNPCMap();

        NPCMap.clear();

        MurphyTheMerchant murphy = new MurphyTheMerchant();
        GaryTheGuide gary = new GaryTheGuide();

        NPCMap.computeIfAbsent("2,3", k -> new ArrayList<>()).add(murphy);
        NPCMap.computeIfAbsent("2,1", k -> new ArrayList<>()).add(gary);
    }

    // --- CORE WORLD INTERACTION HELPERS ---

    private void movePlayer(String direction) {
        Player player = state.getPlayer();
        OutputHelper.log("");

        String message = player.handlePlayerMovement(direction, true, false, false);
        
        OutputHelper.log(message);

        if (player.getEffect("bleeding") != null) {
            String bleedMessage = player.applyActiveEffects();
            OutputHelper.appendLog(bleedMessage);

            if (player.getCurrentHealth() <= 0) {
                DeathHelper.onPlayerDeath(state);
                return;
            }
        }

        combatUiHelper.checkForEnemiesWeb(state, player);
        npcHelper.updateNpcOptionsForCurrentTile();                   
    }

    private void rest() {
        Player player = state.getPlayer();

        String[] restResult = CommandHandlers.handleExploring("rest", player, true, null, Enemies.getPopulationLimit(), state.getHistoryLog());

        OutputHelper.log(restResult[2]);
    }

    private void searchTileAndAutoLoot() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        // Get containers at this tile (berry bushes, logs, future chests, etc.)
        ArrayList<Container> containersHere = Container.getContainersAt(coordKey);

        if (containersHere == null || containersHere.isEmpty()) {
            OutputHelper.appendLog("You don't see anything here worth searching.");
            return;
        }

        String searchResult = player.searchContainers(player.getX() + "," + player.getY());

        Container.setContainersAt(coordKey, new ArrayList<Container>());

        OutputHelper.appendLog(searchResult);

        updateSearchButtonState();
    }

    public void showStatus() {
        Player p = state.getPlayer();

        String status = p.displayCharacterStatus();
        OutputHelper.appendLog(status);
    }

    // --- COMBAT HELPERS ---

    private void openFleeSubMenu() {
        Player player = state.getPlayer();

        if (!player.getInCombat()) {
            OutputHelper.appendLog("You are not in combat and have nothing to flee from.");
            return;
        }

        state.openMenu(GameState.MenuState.FLEE_SUB);
    }

    private void attemptFlee(String direction) {
        Player player = state.getPlayer();

        String input = "flee " + direction;

        String[] fleeResult = Combat.handleFleeLogic(input, 
                                                     player, 
                                                     null, 
                                                     player.getCurrentTime(), 
                                                     player.getDayCounter(),
                                                     player.getDayStage(), 
                                                     player.getX() + "," + player.getY(), 
                                                     state.getHistoryLog());

        String message = fleeResult[0];

        if (Boolean.parseBoolean(fleeResult[1])) {
            OutputHelper.log(message);
            state.setBaseMenu(GameState.MenuState.ADVENTURE);
            state.setWorldState(GameState.WorldState.EXPLORING);
        } else {
            OutputHelper.appendLog(message);
        }        
    }

    private void handleWait(int hours) {
        Player player = state.getPlayer();

        int minutes = hours * 60 - 30; // convert to minutes, subtract default 30 min action time

        String waitCommand = "wait " + minutes;

        String[] waitResult = CommandHandlers.handleExploring(waitCommand, 
                                                              player, 
                                                              true, 
                                                              null, 
                                                              Enemies.getPopulationLimit(), 
                                                              state.getHistoryLog());

        OutputHelper.log(waitResult[2]);

        state.setWaitMenuActive(false);
    }

    // --- UI REFRESH HELPERS ---

    private void refreshButtonsAndSuch() {
        state.updateMoveMap();

        updateRestButtonState();
        updateSearchButtonState();
        updateChopButtonState();
        updateDigButtonState();
        updateMineButtonState();
        updateDropButtonState();
        itemsHelper.updateCraftButtonState();
        itemsHelper.updateSmeltButtonState();
        itemsHelper.buildUseItemOptionsFromInventory();
        itemsHelper.buildEquipOptionsFromInventory();
        itemsHelper.buildThrowOptionsFromInventory();
        npcHelper.updateNpcOptionsForCurrentTile();
    }

    public void refreshTileOutput(String command) {
        Player player = state.getPlayer();

        String tileRefresh = player.handlePlayerMovement(command, false, false, false);
        OutputHelper.appendLog(tileRefresh);

        npcHelper.updateNpcOptionsForCurrentTile();
    }

    private void updateSearchButtonState() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();
        
        boolean hasContainersHere = !Container.getContainersAt(coordKey).isEmpty();
        boolean canSearch = hasContainersHere && !player.getInCombat();
        
        state.setSearchButtonActive(canSearch);
    }

    private void updateRestButtonState() {
        Player player = state.getPlayer();

        int currentTime = player.getCurrentTime();

        boolean isRestTime = currentTime >= 1080 || currentTime <= 360;

        String[] safetyCheck = CMDRogue.restSafetyChecker(player.getX(), player.getY(), player);
        boolean isSafeLocation = Boolean.parseBoolean(safetyCheck[0]);
        state.setRestButtonActive(isRestTime && isSafeLocation);
    }

    private void updateChopButtonState() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        boolean notInCombat = !player.getInCombat();

        boolean hasTrees = false;
        for (GatheringNode node : GatheringNodes.getNodesAt(coordKey)) {
            if (node.getType() == GatheringNodeType.TREE) {
                hasTrees = true;
                break;
            }
        }

        boolean showButton = hasTrees && notInCombat;

        boolean axeEquipped = false;
        if (player.rightHandWeapon != null &&
            player.rightHandWeapon.getFullName().toLowerCase().contains("axe")) {
            axeEquipped = true;
        }

        state.setChopButtonActive(showButton);
        state.setChopAvailable(showButton && axeEquipped);
    }

    private void updateDigButtonState() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        boolean notInCombat = !player.getInCombat();

        boolean hasDiggableNode = false;
        for (GatheringNode node : GatheringNodes.getNodesAt(coordKey)) {
            if (node.getType() == GatheringNodeType.DIRT_MOUND) {
                hasDiggableNode = true;
                break;
            }
        }

        boolean showButton = hasDiggableNode && notInCombat;

        boolean shovelEquipped = false;
        if (player.rightHandWeapon != null &&
            player.rightHandWeapon.getFullName().toLowerCase().contains("shovel")) {
            shovelEquipped = true;
        }

        state.setDigButtonActive(showButton);
        state.setDigAvailable(showButton && shovelEquipped);
    }

    private void updateMineButtonState() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        boolean notInCombat = !player.getInCombat();

        boolean hasMineableNode = false;
        for (GatheringNode node : GatheringNodes.getNodesAt(coordKey)) {
            if (node.getType() == GatheringNodeType.ORE_VEIN) {
                hasMineableNode = true;
                break;
            }
        }

        boolean showButton = hasMineableNode && notInCombat;

        boolean pickaxeEquipped = false;
        if (player.rightHandWeapon != null &&
            player.rightHandWeapon.getFullName().toLowerCase().contains("pickaxe")) {
            pickaxeEquipped = true;
        }

        state.setMineButtonActive(showButton);
        state.setMineAvailable(showButton && pickaxeEquipped);
    }

    private void updateDropButtonState() {
        Player player = state.getPlayer();

        boolean hasItemsToDrop = player.getInventory().getInventorySize() > 0;

        state.setDropButtonActive(hasItemsToDrop);
    }

    // --- MISC HELPERS ---

    private void unknownCommand(String input) {
        String text = (input == null || input.isBlank())
            ? "You hesitate, doing nothing."
            : "You hesitate, unsure what \"" + input + "\" means.";
        OutputHelper.log(text);
    }

    private void handleCheatCommand(String cheatInput) {
        if (cheatInput == null || cheatInput.isBlank()) {
            OutputHelper.log("No cheat command entered.");
            return;
        }

        String raw = cheatInput.trim();

                String[] result = CommandHandlers.handleExploring(
                raw,
                state.getPlayer(),
                true,
                null,
                0,
                state.getHistoryLog()
        );

        if (result != null && result.length > 2) {
            OutputHelper.appendLog(result[2]);
        }
    }
}
