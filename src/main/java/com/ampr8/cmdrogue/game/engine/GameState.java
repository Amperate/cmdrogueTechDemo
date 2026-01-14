package com.ampr8.cmdrogue.game.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.core.HistoryLog;
import com.ampr8.cmdrogue.game.engine.helpers.OutputHelper;
import com.ampr8.cmdrogue.game.items.ItemMap;

public class GameState {

    public enum WorldState {
        EXPLORING,
        COMBAT
    }

    public enum MenuState {
        
        ADVENTURE,

        ATTACK,
        TARGET,
        FLEE_SUB,
        THROW,
        
        PICKUP,
        USE_ITEM,
        EQUIP,
        DROP,
        DROP_QUANTITY,

        CRAFT,
        CRAFT_QUANTITY,
        SMELT,
        SMELT_QUANTITY,

        CONVERSATION,
        TRADING,
        TRADE_BUY,
        TRADE_BUY_QUANTITY,
        TRADE_SELL,
        TRADE_SELL_QUANTITY,

        WAIT
    }

    private WorldState worldState = WorldState.EXPLORING;
    private MenuState menuState = MenuState.ADVENTURE;
    private final Deque<MenuState> menuStateStack = new ArrayDeque<>();

    private Player player;
    private final List<String> history = new ArrayList<>();
    private final HistoryLog historyLog = new HistoryLog();
    private boolean running = true;

    private boolean gameOver = false;

    private boolean restButtonActive = false;
    private boolean searchButtonActive = false;
    private boolean smeltButtonActive = false;
    private boolean chopButtonActive = false;
    private boolean digButtonActive = false;
    private boolean mineButtonActive = false;
    private boolean dropButtonActive = false;
    private boolean throwButtonActive = false;

    private boolean usableItemsAvailable = false;
    private boolean craftableItemsAvailable = false;
    private boolean equippableItemsAvailable = false;
    private boolean smeltableItemsAvailable = false;
    private boolean chopAvailable = false;
    private boolean digAvailable = false;
    private boolean mineAvailable = false;

    private String enemyDisplay;
    private String pendingTradeItemName;
    private String pendingAttackMove;
    public String currentTime = "6:30 am";
    private String pendingCraftItemName;
    private String activeNpcFullName;
    private String pendingSmeltItemName;
    private String pendingDropItemName;
    private String pendingThrowItemName;

    private int maxCraftableQuantity = 0;
    private int maxSmeltableQuantity = 0;
    private int maxDroppableQuantity = 0;

    private final List<String> pickupOptions = new ArrayList<>();
    private List<String> useItemOptions = new ArrayList<>();
    private List<String> equipOptions = new ArrayList<>();
    private List<String> attackOptions = new ArrayList<>();
    private List<String> targetOptions = new ArrayList<>();
    private List<String> npcOptions = new ArrayList<>();
    private List<String> conversationOptions = new ArrayList<>();
    private List<String> dropOptions = new ArrayList<>();
    private List<String> throwOptions = new ArrayList<>();

    private Map<String, Integer> tradeBuyOptions = new HashMap<>();
    private Map<String, Integer> tradeSellOptions = new HashMap<>();
    private final Map<String, Boolean> moveMap = new HashMap<>();
    private Map<String, Integer> craftOptions = new HashMap<>();
    private Map<String, Integer> smeltOptions = new HashMap<>();

    public GameState(Player player) {
        this.player = player;
        player.setConsoleMode(false);
        historyLog.setConsoleMode(false);
        OutputHelper.setGameState(this);
        String message = player.handlePlayerMovement("", true, false, false);
        OutputHelper.log(message);
    }

    // ---------------------------------------------------------------------------------- //
    // --- HELPER METHODS --- //
    // ---------------------------------------------------------------------------------- //

    // --- MENU RESET HELPERS ---

    public void openMenu(MenuState newMenu) {

        if (menuState == newMenu) return;

        menuStateStack.push(menuState);
        menuState = newMenu;
    }

    public void closeMenu() {
        if (!menuStateStack.isEmpty()) {
            menuState = menuStateStack.pop();
        }
    }

    public void setBaseMenu(MenuState baseMenu) {
        menuStateStack.clear();
        menuState = baseMenu;
    }

    public void clearCraftMenus() {
        this.craftOptions.clear();
        this.pendingCraftItemName = null;
        this.maxCraftableQuantity = 0;
        if (menuState == MenuState.CRAFT) {
            closeMenu();
        } else if (menuState == MenuState.CRAFT_QUANTITY) {
            setBaseMenu(MenuState.ADVENTURE);
        }
    }

    public void clearDropMenus() {
        this.dropOptions.clear();
        this.pendingDropItemName = null;
        this.maxDroppableQuantity = 0;
        if (menuState == MenuState.DROP) {
            closeMenu();
        } else if (menuState == MenuState.DROP_QUANTITY) {
            setBaseMenu(MenuState.ADVENTURE);
        }
    }

    public void clearSmeltMenus() {
        this.smeltOptions.clear();
        this.pendingSmeltItemName = null;
        this.maxSmeltableQuantity = 0;
        if (menuState == MenuState.SMELT) {
            closeMenu();
        } else if (menuState == MenuState.SMELT_QUANTITY) {
            setBaseMenu(MenuState.ADVENTURE);
        }
    }

    public void clearUseItemMenu() {
        this.useItemOptions.clear();
        
        if (menuState == MenuState.USE_ITEM) {
            closeMenu();
        }
    }

    public void clearThrowMenu() {
        this.throwOptions.clear();
        closeMenu();
    }

    public void clearPendingThrowItem() {
        this.pendingThrowItemName = null;
    }

    // --- MOVEMENT HELPERS ---

    public void setMoveMap(String direction, boolean value) {
        if (direction != null) {
            this.moveMap.put(direction, value);
        }
    }

    public boolean canMove(String direction) {
        return Boolean.TRUE.equals(moveMap.get(direction));
    }

    private boolean computeCanMove(String direction) {
        if (direction == null) return false;
        String[] blockedObj = player.blockedChecker(direction, player.getX(), player.getY(), false);
        boolean isBlocked = Boolean.parseBoolean(blockedObj[0]);
        return !isBlocked;
    }

    public void updateMoveMap() {
        for (String dir : new String[]{"north","south","east","west"}) {
            moveMap.put(dir, computeCanMove(dir));
        }
    }

    // --- HISTORY LOG HELPERS ---

    public void addHistoryEntry(String entry) {
        historyLog.newEntry(entry);
        displayLastHistoryEntry();
    }

    public void updateHistoryEntry(String update, Boolean writeUpdate) {
        historyLog.updateEntry(update, writeUpdate);
        displayLastHistoryEntry();
    }

    public void refreshFlatHistoryFromLog() {
        history.clear();
        HashMap<Integer, List<String>> logMap = historyLog.getHistoryMap();

        for (int i = logMap.size(); i >= 1; i--) {
            List<String> entryLines = logMap.get(i);
            if (entryLines != null) {
                history.addAll(entryLines);
            }
        }
    }

    public void displayLastHistoryEntry() {
        history.clear();

        List<String> lastEntry = historyLog.getLastEntry();
        if (lastEntry != null) {
            history.addAll(lastEntry);
        }
    }

    // ---------------------------------------------------------------------------------- //
    // --- GETTERS & IS'S --- //
    // ---------------------------------------------------------------------------------- //

    // --- CORE STATE/PLAYER GETTERS ---

    public boolean isGameOver() {
        return gameOver;
    }

    public WorldState getWorldState() {
        return worldState;
    }

    public MenuState getMenuState() {
        return menuState;
    }

    public boolean isExploringWorld() {
        return worldState == WorldState.EXPLORING;
    }

    public boolean isCombatWorld() {
        return worldState == WorldState.COMBAT;
    }


    public boolean isRunning() {
        return running;
    }

    public Player getPlayer() {
        return player;
    }

    public List<String> getHistory() {
        return history;
    }

    public HistoryLog getHistoryLog() {
        return historyLog;
    }

    public Map<String, Boolean> getMoveMap() {
        return moveMap;
    }

    public String getLastMessage() {
        if (history.isEmpty()) {
            return "Welcome to Command Rogue!";
        }
        return history.get(history.size() - 1);
    }

    public int getPlayerHp() {
        return player.getCurrentHealth();
    }

    public int getPlayerMaxHp() {
        return player.getMaxHealth();
    }

    public int getStamina() {
        return player.getCurrentStamina();
    }

    public int getGold() {
        return player.getInventory().getGoldCount();
    }

    public String getCurrentTime() {
        return CMDRogue.timeWriter(player.getCurrentTime(), player.getDayCounter());
    }

    public String getPendingCraftItemName() {
        return pendingCraftItemName;
    }

    public int getMaxCraftableQuantity() {
        return maxCraftableQuantity;
    }

    public String getPendingSmeltItemName() {
        return pendingSmeltItemName;
    }

    public int getMaxSmeltableQuantity() {
        return maxSmeltableQuantity;
    }

    public String getPendingAttackMove() {
        return pendingAttackMove;
    }

    public String getEnemyDisplay() {
        return enemyDisplay;
    }

    public String getPendingTradeItemName() {
        return pendingTradeItemName;
    }

    // --- ACTION & MOVEMENT GETTERS ---

    public boolean isRestButtonActive() {
        return restButtonActive;
    }

    public boolean isSearchButtonActive() {
        return searchButtonActive;
    }

    public boolean isSmeltButtonActive() {
        return smeltButtonActive;
    }

    public boolean isChopButtonActive() {
        return chopButtonActive;
    }

    public boolean isDigButtonActive() {
        return digButtonActive;
    }

    public boolean isMineButtonActive() {
        return mineButtonActive;
    }

    public boolean isDropButtonActive() {
        return dropButtonActive;
    }

    public boolean isChopAvailable() {
        return chopAvailable;
    }

    public boolean isDigAvailable() {
        return digAvailable;
    }

    public boolean isMineAvailable() {
        return mineAvailable;
    }

    public boolean isWaitMenuActive() {
        return menuState == MenuState.WAIT;
    }

    // --- PICKUP/USE/EQUIP GETTERS ---

    public boolean isPickupAvailable() {
        if (player == null) return false;
        String coordKey = player.getX() + "," + player.getY();
        return !ItemMap.getItemsAt(coordKey).isEmpty();
    }

    public List<String> getPickupOptions() {
        return pickupOptions;
    }

    public boolean isUseItemMenuActive() {
        return menuState == MenuState.USE_ITEM;
    }

    public boolean isUsableItemsAvailable() {
        return usableItemsAvailable;
    }

    public List<String> getUseItemOptions() {
        return useItemOptions;
    }

    public boolean isEquippableItemsAvailable() {
        return equippableItemsAvailable;
    }

    public List<String> getEquipOptions() {
        return equipOptions;
    }

    public List<String> getDropOptions() {
        return dropOptions;
    }

    public boolean isDropMenuActive() {
        return menuState == MenuState.DROP;
    }

    public String getPendingDropItemName() {
        return pendingDropItemName;
    }

    public int getMaxDroppableQuantity() {
        return maxDroppableQuantity;
    }

    public boolean isDropQuantityMenuActive() {
        return menuState == MenuState.DROP_QUANTITY;
    }

    public boolean isThrowButtonActive() {
        return throwButtonActive;
    }

    public List<String> getThrowOptions() {
        return throwOptions;
    }

    public String getPendingThrowItemName() {
        return pendingThrowItemName;
    }

    // --- COMBAT/TARGETING GETTERS ---

    public List<String> getAttackOptions() {
        return attackOptions;
    }

    public List<String> getTargetOptions() {
        return targetOptions;
    }

    public String getStaminaCostForMove(String move) {
        switch (move) {
            case "punch":
                return "0";
            case "kick":
                return "5";
            case "uppercut":
                return "15";

            case "slash":
            case "stab":
                return "10";
            
            case "strike":
                return "15";
            case "slam":
                return "20";

            case "chop":
            case "pick":
            case "smack":
                return "15";
        }
        return "0";
    }

    // --- CRAFTING GETTERS ---

    public boolean isCraftQuantityMenuActive() {
        return menuState == MenuState.CRAFT_QUANTITY;
    }

    public boolean isCraftableItemsAvailable() {
        return craftableItemsAvailable;
    }

    public Map<String, Integer> getCraftOptions() {
        return craftOptions;
    }

    public boolean isSmeltMenuActive() {
        return menuState == MenuState.SMELT;
    }

    public boolean isSmeltQuantityMenuActive() {
        return menuState == MenuState.SMELT_QUANTITY;
    }

    public boolean isSmeltableItemsAvailable() {
        return smeltableItemsAvailable;
    }

    public Map<String, Integer> getSmeltOptions() {
        return smeltOptions;
    }

    // --- CONVERSATION/NPC GETTERS ---

    public List<String> getNpcOptions() {
        return npcOptions;
    }
    
    public boolean isConversationMenuActive() {
        return menuState == MenuState.CONVERSATION;
    }

    public String getActiveNpcFullName() {
        return activeNpcFullName;
    }

    public List<String> getConversationOptions() {
        return conversationOptions;
    }

    // --- TRADING GETTERS ---

    public boolean isTradingMenuActive() {
        return menuState == MenuState.TRADING;
    }

    public boolean isTradeBuyMenuActive() {
        return menuState == MenuState.TRADE_BUY;
    }

    public boolean isTradeSellMenuActive() {
        return menuState == MenuState.TRADE_SELL;
    }
    
    public boolean isTradeBuyQuantityMenuActive() {
        return menuState == MenuState.TRADE_BUY_QUANTITY;
    }

    public boolean isTradeSellQuantityMenuActive() {
        return menuState == MenuState.TRADE_SELL_QUANTITY;
    }
    
    public Map<String, Integer> getTradeBuyOptions() {
        return tradeBuyOptions;
    }

    public Map<String, Integer> getTradeSellOptions() {
        return tradeSellOptions;
    }

    // ---------------------------------------------------------------------------------- //
    // --- SETTERS --- //
    // ---------------------------------------------------------------------------------- //

    // CORE STATE/PLAYER SETTERS

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public void setWorldState(WorldState worldState) {
        this.worldState = worldState;
    }

    public void start() {
        this.running = true;
    }

    public void stop() {
        this.running = false;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void setCurrentTime(String time) {
        this.currentTime = time;
    }

    public void setPendingCraftItemName(String pendingCraftItemName) {
        this.pendingCraftItemName = pendingCraftItemName;
    }

    public void setMaxCraftableQuantity(int maxCraftableQuantity) {
        this.maxCraftableQuantity = maxCraftableQuantity;
    }

    public void setPendingSmeltItemName(String pendingSmeltItemName) {
        this.pendingSmeltItemName = pendingSmeltItemName;
    }

    public void setMaxSmeltableQuantity(int maxSmeltableQuantity) {
        this.maxSmeltableQuantity = maxSmeltableQuantity;
    }

    public void setPendingAttackMove(String pendingAttackMove) {
        this.pendingAttackMove = pendingAttackMove;
    }

    public void setEnemyDisplay(String enemyDisplay) {
        this.enemyDisplay = enemyDisplay;
    }

    public void setPendingTradeItemName(String pendingTradeItemName) {
        this.pendingTradeItemName = pendingTradeItemName;
    }

    // --- MOVEMENT & ACTION SETTERS ---

    public void setAdventureMenuActive(boolean adventureMenuActive) {
        if (adventureMenuActive) {
            setBaseMenu(MenuState.ADVENTURE);
        } else if (menuState == MenuState.ADVENTURE) {
            closeMenu();
        }
    }

    public void setRestButtonActive(boolean restButtonActive) {
        this.restButtonActive = restButtonActive;
    }
    
    public void setSearchButtonActive(boolean searchButtonActive) {
        this.searchButtonActive = searchButtonActive;
    }

    public void setSmeltButtonActive(boolean smeltButtonActive) {
        this.smeltButtonActive = smeltButtonActive;
    }

    public void setChopButtonActive(boolean chopButtonActive) {
        this.chopButtonActive = chopButtonActive;
    }

    public void setDigButtonActive(boolean digButtonActive) {
        this.digButtonActive = digButtonActive;
    }

    public void setMineButtonActive(boolean mineButtonActive) {
        this.mineButtonActive = mineButtonActive;
    }

    public void setDropButtonActive(boolean dropButtonActive) {
        this.dropButtonActive = dropButtonActive;
    }

    public void setChopAvailable(boolean chopAvailable) {
        this.chopAvailable = chopAvailable;
    }

    public void setDigAvailable(boolean digAvailable) {
        this.digAvailable = digAvailable;
    }
    
    public void setMineAvailable(boolean mineAvailable) {
        this.mineAvailable = mineAvailable;
    }

    public void setWaitMenuActive(boolean waitMenuActive) {
        if (waitMenuActive) {
            openMenu(MenuState.WAIT);
        } else if (menuState == MenuState.WAIT) {
            closeMenu();
        }
    }

    // --- CRAFTING SETTERS ---

    public void setCraftMenuActive(boolean craftMenuActive) {
        if (craftMenuActive) {
            openMenu(MenuState.CRAFT);
        } else if (menuState == MenuState.CRAFT) {
            closeMenu();
        }
    }

    public void setCraftQuantityMenuActive(boolean craftQuantityMenuActive) {
        if (craftQuantityMenuActive) {
            openMenu(MenuState.CRAFT_QUANTITY);
        } else if (menuState == MenuState.CRAFT_QUANTITY) {
            closeMenu();
        }
    }

    public void setCraftableItemsAvailable(boolean craftableItemsAvailable) {
        this.craftableItemsAvailable = craftableItemsAvailable;
    }

    public void setCraftOptions(Map<String, Integer> craftOptions) {
        this.craftOptions.clear();
        if (craftOptions != null) {
            this.craftOptions.putAll(craftOptions);
        }
    }

    public void setSmeltMenuActive(boolean smeltMenuActive) {
        if (smeltMenuActive) {
            openMenu(MenuState.SMELT);
        } else if (menuState == MenuState.SMELT) {
            closeMenu();
        }
    }

    public void setSmeltQuantityMenuActive(boolean smeltQuantityMenuActive) {
        if (smeltQuantityMenuActive) {
            openMenu(MenuState.SMELT_QUANTITY);
        } else if (menuState == MenuState.SMELT_QUANTITY) {
            closeMenu();
        }
    }

    public void setSmeltableItemsAvailable(boolean smeltableItemsAvailable) {
        this.smeltableItemsAvailable = smeltableItemsAvailable;
    }

    public void setSmeltOptions(Map<String, Integer> smeltOptions) {
        this.smeltOptions.clear();
        if (smeltOptions != null) {
            this.smeltOptions.putAll(smeltOptions);
        }
    }

    // --- PICKUP/USE/EQUIP SETTERS ---

    public void setPickupMenuActive(List<String> options) {
        this.pickupOptions.clear();
        
        if (options != null) {
            this.pickupOptions.addAll(options);
        }

        openMenu(MenuState.PICKUP);
    }

    public void setUseItemMenuActive(List<String> options, boolean active) {
        this.useItemOptions.clear();
        if (options != null) {
            this.useItemOptions.addAll(options);
        }

        if (active) {
            openMenu(MenuState.USE_ITEM);
        } else if (menuState == MenuState.USE_ITEM) {
            closeMenu();
        }
    }

    public void setUsableItemsAvailable(boolean usableItemsAvailable) {
        this.usableItemsAvailable = usableItemsAvailable;
    }

    public void setUseItemOptions(List<String> useItemOptions) {
        this.useItemOptions.clear();
        if (useItemOptions != null) {
            this.useItemOptions.addAll(useItemOptions);
        }
    }

    public void setEquipMenuActive(boolean equipMenuActive) {
        if (equipMenuActive) {
            openMenu(MenuState.EQUIP);
        } else if (menuState == MenuState.EQUIP) {
            closeMenu();
        }
    }
    
    public void setEquippableItemsAvailable(boolean equippableItemsAvailable) {
        this.equippableItemsAvailable = equippableItemsAvailable;
    }

    public void setEquipOptions(List<String> equipOptions) {
        this.equipOptions.clear();
        if (equipOptions != null) {
            this.equipOptions.addAll(equipOptions);
        }
    }

    public void setDropOptions(List<String> dropOptions) {
        this.dropOptions.clear();
        if (dropOptions != null) {
            this.dropOptions.addAll(dropOptions);
        }
    }

    public void setDropMenuActive(boolean dropMenuActive) {
        if (dropMenuActive) {
            openMenu(MenuState.DROP);
        } else if (menuState == MenuState.DROP) {
            closeMenu();
        }
    }

    public void setPendingDropItemName(String pendingDropItemName) {
        this.pendingDropItemName = pendingDropItemName;
    }

    public void setMaxDroppableQuantity(int maxDroppableQuantity) {
        this.maxDroppableQuantity = maxDroppableQuantity;
    }

    public void setDropQuantityMenuActive(boolean dropQuantityMenuActive) {
        if (dropQuantityMenuActive) {
            openMenu(MenuState.DROP_QUANTITY);
        } else if (menuState == MenuState.DROP_QUANTITY) {
            closeMenu();
        }
    }

    public void setThrowButtonActive(boolean throwButtonActive) {
        this.throwButtonActive = throwButtonActive;
    }

    public void setThrowMenuActive(List<String> options) {
        setThrowOptions(options);
        openMenu(MenuState.THROW);
    }

    public void setThrowOptions(List<String> throwOptions) {
        this.throwOptions.clear();
        if (throwOptions != null) {
            this.throwOptions.addAll(throwOptions);
        }
    }

    public void setPendingThrowItemName(String pendingThrowItemName) {
        this.pendingThrowItemName = pendingThrowItemName;
    }

    // --- COMBAT/TARGETING SETTERS ---

    public void setAttackOptions(List<String> attackOptions) {
        this.attackOptions.clear();
        if (attackOptions != null) {
            this.attackOptions.addAll(attackOptions);
        }
    }

    public void setTargetOptions(List<String> targetOptions) {
        this.targetOptions.clear();
        if (targetOptions != null) {
            this.targetOptions.addAll(targetOptions);
        }
    }

    // --- CONVERSATION/NPC SETTERS ---

    public void setNpcOptions(List<String> npcOptions) {
        this.npcOptions.clear();
        if (npcOptions != null) {
            this.npcOptions.addAll(npcOptions);
        }
    }

    public void setConversationMenuActive(boolean conversationMenuActive) {
        if (conversationMenuActive) {
            openMenu(MenuState.CONVERSATION);
        } else if (menuState == MenuState.CONVERSATION) {
            closeMenu();
        }
    }

    public void setActiveNpcFullName(String activeNpcFullName) {
        this.activeNpcFullName = activeNpcFullName;
    }

    public void setConversationOptions(List<String> conversationOptions) {
        this.conversationOptions.clear();
        if (conversationOptions != null) {
            this.conversationOptions.addAll(conversationOptions);
        }
    }

    // --- TRADING SETTERS ---

    public void setTradingMenuActive(boolean tradingMenuActive) {
        if (tradingMenuActive) {
            openMenu(MenuState.TRADING);
        } else if (menuState == MenuState.TRADING) {
            closeMenu();
        }
    }

    public void setTradeBuyMenuActive(boolean tradeBuyMenuActive) {
        if (tradeBuyMenuActive) {
            openMenu(MenuState.TRADE_BUY);
        } else if (menuState == MenuState.TRADE_BUY) {
            closeMenu();
        }
    }

    public void setTradeSellMenuActive(boolean tradeSellMenuActive) {
        if (tradeSellMenuActive) {
            openMenu(MenuState.TRADE_SELL);
        } else if (menuState == MenuState.TRADE_SELL) {
            closeMenu();
        }
    }

    public void setTradeBuyQuantityMenuActive(boolean tradeBuyQuantityMenuActive) {
        if (tradeBuyQuantityMenuActive) {
            openMenu(MenuState.TRADE_BUY_QUANTITY);
        } else if (menuState == MenuState.TRADE_BUY_QUANTITY) {
            closeMenu();
        }
    }

    public void setTradeSellQuantityMenuActive(boolean tradeSellQuantityMenuActive) {
        if (tradeSellQuantityMenuActive) {
            openMenu(MenuState.TRADE_SELL_QUANTITY);
        } else if (menuState == MenuState.TRADE_SELL_QUANTITY) {
            closeMenu();
        }
    }

    public void setTradeBuyOptions(Map<String, Integer> tradeBuyOptions) {
        this.tradeBuyOptions = tradeBuyOptions;
    }

    public void setTradeSellOptions(Map<String, Integer> tradeSellOptions) {
        this.tradeSellOptions = tradeSellOptions;
    } 
}
