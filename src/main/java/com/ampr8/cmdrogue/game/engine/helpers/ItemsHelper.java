package com.ampr8.cmdrogue.game.engine.helpers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.core.CommandHandlers;
import com.ampr8.cmdrogue.game.engine.GameEngine;
import com.ampr8.cmdrogue.game.engine.GameState;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;
import com.ampr8.cmdrogue.game.items.ItemMap;
import com.ampr8.cmdrogue.game.items.crafting.CraftingHelper;
import com.ampr8.cmdrogue.game.items.crafting.SmeltingHandler;

public class ItemsHelper {

    private final GameState state;
    private final GameEngine engine;

    private final CombatUiHelper combatUiHelper = new CombatUiHelper();

    public ItemsHelper(GameState state, GameEngine engine) {
        this.state = state;
        this.engine = engine;
    }

    public void openPickupMenu() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();
        List<Item> itemsHere = ItemMap.getItemsAt(coordKey);

        if (itemsHere.isEmpty()) {
            OutputHelper.appendLog("There is nothing here to pick up.");
            state.closeMenu();
            return;
        }

        HashMap<Item, Integer> itemCounts = new HashMap<>();

        for (Item item : itemsHere) {
            itemCounts.put(item, itemCounts.getOrDefault(item, 0) + 1);
        }

        ArrayList<String> pickupOptions = new ArrayList<>();
        for (HashMap.Entry<Item, Integer> entry : itemCounts.entrySet()) {
            Item item = entry.getKey();
            Integer count = entry.getValue();
            String label = item.getFullName() + " x" + count;
            pickupOptions.add(label);
        }

        pickupOptions.add("All");

        state.setPickupMenuActive(pickupOptions);
    }

    public void openDropItemMenu() {
        Player player = state.getPlayer();
        Inventory inventory = player.getInventory();
        HashMap<Item, Integer> items = inventory.getItems();

        if (items.isEmpty()) {
            OutputHelper.appendLog("You have nothing to drop.");
            state.clearDropMenus();
            state.getDropOptions().clear();
            return;
        }

        ArrayList<String> dropOptions = new ArrayList<>();
        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            Item item = entry.getKey();
            Integer count = entry.getValue();
            String label = item.getFullName() + " x" + count;
            dropOptions.add(label);
        }

        state.setDropOptions(dropOptions);
        state.setDropMenuActive(true);
    }

    public void pickupChoice(String choiceLabel) {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        if ("All".equalsIgnoreCase(choiceLabel)) {
            String[] pickupResult = CommandHandlers.handleExploring("pick up all", player, true, null, 0, state.getHistoryLog());
            OutputHelper.log(pickupResult[2]);
        }

        else {

            List<Item> itemsHere = ItemMap.getItemsAt(player.getX() + "," + player.getY());

            String[] pickupResult = new String[3];
            int itemCount = 0;

            for (Item item : itemsHere) {
                String fullName = item.getFullName();
                if (choiceLabel.toLowerCase().startsWith(fullName.toLowerCase())) {
                    itemCount++;
                }
            }

            for (int i = 0; i < itemCount; i++) {
                pickupResult = CommandHandlers.handleExploring("pick up " + choiceLabel, player, true, null, 0, state.getHistoryLog());
            }

            OutputHelper.log(pickupResult[2] + " x" + itemCount);
        }

        if (ItemMap.getItemsAt(coordKey).isEmpty()) {
            state.closeMenu();
        } else {
            openPickupMenu();
        }

        buildUseItemOptionsFromInventory();
        buildThrowOptionsFromInventory();
    }

    public void dropItemChoice(String choiceLabel) {
        state.setPendingDropItemName(choiceLabel);
        
        int quantity = Integer.parseInt(state.getPlayer().getInventory().getItemCount(choiceLabel, "int"));
        state.setMaxDroppableQuantity(quantity);

        state.setDropQuantityMenuActive(true);
    }

    public String dropSelected(int count) {
        Player player = state.getPlayer();

        String itemName = state.getPendingDropItemName();
        if (itemName == null || itemName.isBlank()) {
            return "No item selected to drop.";
        }

        String dropCommand;
        if (count <= 0) {
            dropCommand = "drop " + itemName + " all";
        } else {
            dropCommand = "drop " + itemName + " " + count;
        }

        String[] dropResult = CommandHandlers.handleExploring(dropCommand, player, true, null, 0, state.getHistoryLog());

        state.clearDropMenus();

        return dropResult[2];
    }

    public void updateCraftButtonState() {
        Player player = state.getPlayer();

        boolean canCraft = false;

        for (String itemName : CraftingHelper.getCraftableItems()) {
            int possible = CraftingHelper.hasMaterials(itemName, 1, player);
            if (possible > 0) {
                canCraft = true;
                break;
            }
        }

        state.setCraftableItemsAvailable(canCraft);
    }

    public void updateSmeltButtonState() {
        Player player = state.getPlayer();
        String coordKey = player.getX() + "," + player.getY();

        boolean atFurnace   = coordKey.equals(CMDRogue.FURNACE_COORDKEY);
        boolean notInCombat = !player.getInCombat();

        boolean showButton = atFurnace && notInCombat;

        boolean hasSmeltable = false;
        if (showButton) {
            int ironMax = SmeltingHandler.getMaxSmeltableQuantity(player, "iron bar");
            int gunMax  = SmeltingHandler.getMaxSmeltableQuantity(player, "gunpowder");
            hasSmeltable = (ironMax > 0) || (gunMax > 0);
        }

        state.setSmeltButtonActive(showButton);
        state.setSmeltableItemsAvailable(hasSmeltable);
    }

    public void openCraftMenu() {
        Player player = state.getPlayer();

        Map<String, Integer> craftOptions = new HashMap<>();

        for (String itemName : CraftingHelper.getCraftableItemsButtons()) {
            int maxCount = CraftingHelper.hasMaterials(itemName, 10000, player); //arbitrary large number to get max possible
            craftOptions.put(itemName, maxCount);
        }

        state.setCraftOptions(craftOptions);
        state.setCraftMenuActive(true);
        state.setCraftQuantityMenuActive(false);
    }

    public void openSmeltMenu() {
        Player player = state.getPlayer();

        Map<String, Integer> smeltOptions = new HashMap<>();

        int ironMax = SmeltingHandler.getMaxSmeltableQuantity(player, "iron bar");
        int gunMax  = SmeltingHandler.getMaxSmeltableQuantity(player, "gunpowder");

        // Labels are just what the player sees
        smeltOptions.put("Iron Bar", ironMax);
        smeltOptions.put("Gunpowder", gunMax);

        state.setSmeltOptions(smeltOptions);
        state.setSmeltMenuActive(true);
        state.setSmeltQuantityMenuActive(false);
    }

    public void prepareSmeltQuantity(String itemName) {

        Map<String, Integer> smeltOptions = state.getSmeltOptions();

        int maxCount = 0;
        if (smeltOptions != null && smeltOptions.containsKey(itemName)) {
            Integer val = smeltOptions.get(itemName);
            if (val != null) {
                maxCount = val;
            }
        }

        if (CMDRogue.isDebugMode()) System.out.println("Preparing to smelt " + itemName + ", max count: " + maxCount);

        String internalName;
        if ("Iron Bar".equalsIgnoreCase(itemName)) {
            internalName = "iron bar";
        } else if ("Gunpowder".equalsIgnoreCase(itemName)) {
            internalName = "gunpowder";
        } else {
            internalName = itemName.toLowerCase();
        }

        state.setPendingSmeltItemName(internalName);
        state.setMaxSmeltableQuantity(maxCount);
        state.setSmeltQuantityMenuActive(true);
    }


    public void prepareCraftQuantity(String itemName) {
        Player player = state.getPlayer();

        int maxCount = CraftingHelper.hasMaterials(itemName, 10000, player); //arbitrary large number to get max possible

        state.setPendingCraftItemName(itemName);
        state.setMaxCraftableQuantity(maxCount);
        state.setCraftQuantityMenuActive(true);
    }

    public void craftSelected(int count) {
        Player player = state.getPlayer();

        String itemName = state.getPendingCraftItemName();
        if (itemName == null || itemName.isBlank()) {
            return;
        }

        String craftCommand;
        if (count <= 0) {
            craftCommand = itemName + " all";
        } else {
            craftCommand = itemName + " " + count;
        }

        String message = CraftingHelper.craftStarter(craftCommand, player);

        OutputHelper.log(message);

        state.clearCraftMenus();
    }

    public void smeltSelected(int count) {
        Player player = state.getPlayer();

        String itemName = state.getPendingSmeltItemName();
        if (itemName == null || itemName.isBlank()) {
            return;
        }

        StringBuilder cmd = new StringBuilder("smelt ");
        cmd.append(itemName.toLowerCase()); // "iron bar" / "gunpowder"

        String quantityPart;
        if (count <= 0) {
            quantityPart = "all";
        } else {
            quantityPart = Integer.toString(count);
        }

        cmd.append(" ").append(quantityPart);

        String[] inputParts = cmd.toString().trim().split("\\s+");
        String coordKey = player.getX() + "," + player.getY();

        String message = SmeltingHandler.handleSmelt(player, coordKey, inputParts);
        OutputHelper.log(message);

        state.clearSmeltMenus();
    }

    public void useItem(String itemName) {
        
        Player player = state.getPlayer();

        if (player.getInCombat()) {

            if (state.getMenuState() == GameState.MenuState.USE_ITEM) {
                state.closeMenu();
            }

            boolean exitingCombat = CombatUiHelper.prepareAttack(state, "use " + itemName);

            if (exitingCombat) {
                engine.refreshTileOutput("");
                state.setWorldState(GameState.WorldState.EXPLORING);
            }
            
        } else {

            String[] useResult = CommandHandlers.handleExploring("use " + itemName, player, true, null, 0, state.getHistoryLog());
            OutputHelper.log(useResult[2]);
        }

        if (player.getInventory().getItems().isEmpty()) {
            state.setUseItemMenuActive(null, false);
        } else {
            List<String> options = buildUseItemOptionsFromInventory();
            state.setUseItemOptions(options);
        }

        buildUseItemOptionsFromInventory();
    }

    public List<String> buildUseItemOptionsFromInventory() {
        Player player = state.getPlayer();
        List<String> options = new ArrayList<>();

        var inventory = state.getPlayer().getInventory();
        HashMap<Item, Integer> items = inventory.getItems();

        if (items.isEmpty()) {
            state.setUsableItemsAvailable(false);
            return options;
        }

        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            Item item = entry.getKey();
            int count = entry.getValue();

            String baseName = item.getFullName();
            if (baseName == null) {
                continue;
            }

            Item currentItem = player.getInventory().getItemByName(baseName);

            boolean logicallyUsable = currentItem.getUsable();

            if (!logicallyUsable) {
                continue;
            }

            String label = baseName;

            if (count > 1) {
                label += " x" + count;
            }

            options.add(label);
        }

        if (player.getInventory().hasItem("skunky old chest") &&
            player.getInventory().hasItem("rusty key")) {
            options.add("Skunky Old Chest");
        }

        state.setUsableItemsAvailable(!options.isEmpty());

        return options;
    }

    public void openUseItemMenu() {
        List<String> options = buildUseItemOptionsFromInventory();

        if (options.isEmpty()) {
            OutputHelper.appendLog("You have nothing you can use.");
            state.setUseItemMenuActive(options, false);
            return;
        }

        state.setUseItemOptions(options);
        state.setUseItemMenuActive(options, true);

        OutputHelper.appendLog("Use which item?");
    }

    public List<String> buildEquipOptionsFromInventory() {
        Player player = state.getPlayer();
        List<String> options = new ArrayList<>();

        Inventory inv = player.getInventory();
        Map<Item, Integer> items = inv.getItems();

        Item equippedWeapon = player.rightHandWeapon;
        Item equippedArmor  = player.chestEquipment;

        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            Item item = entry.getKey();
            int count = entry.getValue();

            if (item == null || count <= 0) {
                continue;
            }

            String cat = item.getCategory();
            if (cat == null) {
                continue;
            }

            String lowerCat = cat.toLowerCase();

            boolean equippable =
                    "weapon".equals(lowerCat) ||
                    "armor".equals(lowerCat) || 
                    "tool".equals(lowerCat);

            if (!equippable) {
                continue;
            }

            if (java.util.Objects.equals(item, equippedWeapon) ||
                java.util.Objects.equals(item, equippedArmor)) {
                continue;
            }

            String baseName = item.getFullName();
            if (baseName == null || baseName.isBlank()) {
                continue;
            }

            String label = baseName;
            if (count > 1) {
                label += " x" + count;
            }

            options.add(label);
        }

        state.setEquippableItemsAvailable(!options.isEmpty());
        return options;
    }


    public void openEquipItemMenu() {
        List<String> options = buildEquipOptionsFromInventory();

        if (options.isEmpty()) {
            OutputHelper.appendLog("You have nothing you can equip.");
            state.setEquipMenuActive(false);
            return;
        }

        state.setEquipOptions(options);
        state.setEquipMenuActive(true);
    }

    public void equipSelectedItem(String baseName) {
        Player player = state.getPlayer();

        if (baseName == null || baseName.isBlank()) {
            OutputHelper.appendLog("You must choose something to equip.");
            return;
        }

        String commandInput = "equip " + baseName;

        String[] result = CommandHandlers.handleExploring(
                commandInput,
                player,
                true,
                null,
                0,
                state.getHistoryLog()
        );

        if (result != null && result.length > 2 && result[2] != null) {
            OutputHelper.appendLog(result[2]);
        }

        //update combat move buttons immediately
        if (player.getInCombat()) {
            combatUiHelper.openAttackMenu(state);
        }
    }

    public List<String> buildThrowOptionsFromInventory() {
        Player player = state.getPlayer();
        List<String> options = new ArrayList<>();

        var inventory = state.getPlayer().getInventory();
        HashMap<Item, Integer> items = inventory.getItems();

        if (items.isEmpty()) {
            state.setThrowButtonActive(false);
            return options;
        }

        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            Item item = entry.getKey();
            int count = entry.getValue();

            String baseName = item.getFullName();
            if (baseName == null) {
                continue;
            }

            Item currentItem = player.getInventory().getItemByName(baseName);

            // "Logically throwable": category == "throwable"
            boolean logicallyThrowable = 
                currentItem != null 
                && "throwable".equalsIgnoreCase(currentItem.getCategory());

            if (!logicallyThrowable) {
                continue;
            }

            String label = baseName;

            if (count > 1) {
                label += " x" + count;
            }

            options.add(label);
        }

        if (!options.isEmpty()) {
            state.setThrowButtonActive(true);
        } else {
            state.setThrowButtonActive(false);
        }

        return options;
    }

    public void openThrowMenu() {
        List<String> options = buildThrowOptionsFromInventory();

        if (options.isEmpty()) {
            OutputHelper.appendLog("You have nothing you can throw.");
            state.setThrowButtonActive(false);
            return;
        }

        state.setThrowOptions(options);
        state.openMenu(GameState.MenuState.THROW);
    }

    public void throwItem(String itemName) {

        state.setPendingThrowItemName(itemName);

        CombatUiHelper.prepareAttack(state, "throw");
    }

    public String useSkunkyOldChest(Player player) {
        String chestName = "Skunky Old Chest";
        String keyName   = "Rusty Key";

        final Inventory inventory = player.getInventory();

        boolean hasKey   = inventory.hasItem(keyName);
        boolean hasChest = inventory.hasItem(chestName);

        if (!hasChest) {
            return "You don't seem to have the skunky old chest anymore.";
        }

        if (!hasKey) {
            return "The skunky old chest is firmly locked. You probably need a key.";
        }

        // Let the normal use logic do its thing: remove key & chest, give Lifebud, etc.
        String[] useResult = player.useItemStarter("use " + keyName + " on " + chestName);

        return useResult[0];  // message about unlocking & loot
    }
}