package com.ampr8.cmdrogue.game.items.nodes;

import java.util.Map;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;

public final class DirtNode extends GatheringNode {

    private Inventory buriedItems;
    private final int MAX_BURIED_ITEMS = (int) Math.round(Math.random() * 2 + 3);

    public DirtNode(String id, 
                    String coordKey, 
                    String displayName, 
                    int remainingUses) {

        super(
            id, 
            coordKey, 
            GatheringNodeType.DIRT_MOUND, 
            displayName, 
            remainingUses);

        buriedItems = new Inventory();
        buryRandomizedItems();
    }

    public Inventory getBuriedItems() {
        return buriedItems;
    }

    public void buryRandomizedItems() {

        for (int i = 0; i < MAX_BURIED_ITEMS; i++) {

            final int RNG = (int) Math.round(Math.random() * 8);

            String itemName = "";
            int quantity = 1;
            boolean goldSpawn = false;
            boolean rareItemSpawn = false;

            switch (RNG) {
                case 0 -> { 
                    goldSpawn = true;
                    quantity = (int) (Math.random() * 50 + 25);
                }

                case 1 -> {
                    itemName = "Cloth";
                    quantity = (int) (Math.random() * 2 + 1);
                }

                case 2 -> {
                    itemName = "Empty Bottle";
                    quantity = (int) (Math.random() * 2 + 1);
                }

                case 3 -> {
                    itemName = "Gunpowder";
                    quantity = (int) (Math.random() * 3 + 2);
                }

                case 4 -> {
                    itemName = "Iron Ore";
                    quantity = (int) (Math.random() * 3 + 1);
                }

                case 5 -> {
                    itemName = "Niter Ore";
                    quantity = (int) (Math.random() * 2 + 1);
                }

                case 6 -> {
                    itemName = "Woodcutter's Axe";
                }

                case 7 -> {
                    itemName = "Iron Pickaxe";
                }

                case 8 -> {
                    rareItemSpawn = true;
                }
            }

            if (rareItemSpawn) {
                final int rareRNG = (int) Math.ceil(Math.random() * 100);

                if (rareRNG > 75) {
                    final int potionRNG = (int) Math.round(Math.random() * 5);

                    switch (potionRNG) {
                        case 0 -> itemName = "Small Healing Potion";
                        case 1 -> itemName = "Lifebud Nectar";
                        case 2 -> itemName = "Stormbolt Plasma";
                        case 3 -> itemName = "Steeldew Brew";
                        case 4 -> itemName = "Coltblood Tonic";
                        case 5 -> itemName = "Stardrop Philter";
                    }
                }

                else if (rareRNG > 50) {
                    itemName = "Steel Sword";
                }

                else {
                    itemName = "Rusty Key";
                }
            }

            else if (goldSpawn) {
                buriedItems.addGoldToThis(quantity);
            }

            if (!itemName.isEmpty()) {
                buriedItems.addItem(Item.getItemFromIndex(itemName), quantity);
            }
        }
    }

    @Override
    protected String performGather(Player player) {
        StringBuilder sb = new StringBuilder();

        int goldHere = buriedItems.getGoldCount();

        if (goldHere > 0) {
            player.getInventory().addGoldToThis(goldHere);
            buriedItems.removeGoldFromThis(goldHere);
            sb.append("You dig into the dirt mound and find ")
              .append(goldHere)
              .append(" gold coins!\n");
        }

        Map<Item, Integer> itemsMap = buriedItems.getItems();

        if (itemsMap.isEmpty()) {
            sb.append("You dig into the dirt mound but find nothing else of value.\n");
            return sb.toString();
        }

        else {
            for (var entry : itemsMap.entrySet()) {
                Item item = entry.getKey();
                int quantity = entry.getValue();

                player.getInventory().addItem(item, quantity);

                sb.append("You dig into the dirt mound and find ")
                  .append(quantity)
                  .append(" ")
                  .append(item.getFullName())
                  .append(quantity > 1 ? "s" : "")
                  .append("!\n");
            }

            buriedItems.getItems().clear();
        }

        return sb.toString();
    }
    
}
