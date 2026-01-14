package com.ampr8.cmdrogue.game.items.crafting;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.items.Inventory;
import com.ampr8.cmdrogue.game.items.Item;

public final class SmeltingHandler {
    
    private SmeltingHandler() {
        // Prevent instantiation
    }

    public static String handleSmelt(Player player, String coordKey, String[] inputParts) {
        
        if (!coordKey.equals(CMDRogue.FURNACE_COORDKEY)) {
            return "There is no furnace here to smelt items.\n";
        }

        if (inputParts.length < 2) {
            return "Specify the item you want to smelt. Usage: smelt [item name]\n";
        }

        String quantity = "1";
        StringBuilder itemNameBuilder = new StringBuilder();

        if (inputParts.length == 2) {
            itemNameBuilder.append(inputParts[1]);
        }

        else if (inputParts.length >= 3) {
            String last = inputParts[inputParts.length - 1];
            if (CMDRogue.checkIsNumber(last) ||
                last.equals("all")) {

                if (last.equals("all")) {
                    quantity = "all"; // Indicate smelting all available
                } else {
                    quantity = last;
                }

                for (int i = 1; i < inputParts.length - 1; i++) {
                    itemNameBuilder.append(inputParts[i]).append(" ");
                }
            } 
            
            else{
                for (int i = 1; i < inputParts.length; i++) {
                    itemNameBuilder.append(inputParts[i]).append(" ");
                }
            }
        }

        if (!quantity.equals("all") && Integer.parseInt(quantity) <= 0) {
            return "Quantity to smelt must be at least 1.\n";
        }

        String constructedItemName = itemNameBuilder.toString().trim();
        
        if (!constructedItemName.equalsIgnoreCase("iron bar") &&
            !constructedItemName.equalsIgnoreCase("iron bars") &&
            !constructedItemName.equalsIgnoreCase("iron") &&
            !constructedItemName.equalsIgnoreCase("gunpowder")) {
             return "You're not sure how to smelt " + constructedItemName + ".\n" +
                    "Try 'smelt iron', 'smelt iron bar 5', or 'smelt iron bars all'.\n";
        }

        if (constructedItemName.equalsIgnoreCase("gunpowder")) {
            return smeltGunpowder(player, quantity);
        }

        else {
            return smeltIronBars(player, quantity);
        }
    }

        public static int getMaxSmeltableQuantity(Player player, String itemName) {

        if (player == null || itemName == null) {
            return 0;
        }

        String lower = itemName.toLowerCase();
        Inventory inv = player.getInventory();

        // Iron bars: 2 Iron Ore + 1 Wood Log per bar
        if (lower.equals("iron") ||
            lower.equals("iron bar") ||
            lower.equals("iron bars")) {

            final int ORE_PER_BAR = 2;
            final int WOOD_PER_BAR = 1;

            int currentOre = Integer.parseInt(inv.getItemCount("Iron Ore", "int"));
            int currentWood = Integer.parseInt(inv.getItemCount("Wood Log", "int"));

            int maxByOre = currentOre / ORE_PER_BAR;
            int maxByWood = currentWood / WOOD_PER_BAR;

            return Math.max(0, Math.min(maxByOre, maxByWood));
        }

        // Gunpowder: 3 Niter Ore + 2 Wood Log per unit
        if (lower.equals("gunpowder")) {
            final int NITER_PER_GUNPOWDER = 3;
            final int WOOD_PER_GUNPOWDER = 2;

            int currentNiter = Integer.parseInt(inv.getItemCount("Niter Ore", "int"));
            int currentWood  = Integer.parseInt(inv.getItemCount("Wood Log", "int"));

            int maxByNiter = currentNiter / NITER_PER_GUNPOWDER;
            int maxByWood  = currentWood  / WOOD_PER_GUNPOWDER;

            return Math.max(0, Math.min(maxByNiter, maxByWood));
        }

        return 0;
    }


    private static String smeltIronBars(Player player, String quantity) {
        
        final int ORE_PER_BAR = 2;
        final int WOOD_PER_BAR = 1;

        int intQuantity = 1;

        if (quantity.equals("all")) {
            intQuantity = Integer.MAX_VALUE;
        }

        else {
            intQuantity = Integer.parseInt(quantity);
        }

        int totalOreNeeded = ORE_PER_BAR * intQuantity;
        int totalWoodNeeded = WOOD_PER_BAR * intQuantity;

        Inventory inv = player.getInventory();

        Item ironOre = Item.getItemFromIndex("Iron Ore");
        Item woodLog = Item.getItemFromIndex("Wood Log");
        Item ironBar = Item.getItemFromIndex("Iron Bar");

        int currentOre = Integer.parseInt(inv.getItemCount("Iron Ore", "int"));
        int currentWood = Integer.parseInt(inv.getItemCount("Wood Log", "int"));

        if (!quantity.equals("all") && currentOre < totalOreNeeded) {
            return "You don't have enough iron ore to smelt " + intQuantity + " iron bar"
                   + (intQuantity == 1 ? "." : "s.") + "\n" +
                   "You need " + totalOreNeeded + " iron ore but only have " + currentOre + ".\n";
        }

        if (!quantity.equals("all") && currentWood < totalWoodNeeded) {
            return "You don't have enough wood logs to smelt " + intQuantity + " iron bar"
                   + (intQuantity == 1 ? "." : "s.") + "\n" +
                   "You need " + totalWoodNeeded + " wood logs but only have " + currentWood + ".\n";
        }

        if (quantity.equals("all")) {
            int maxByOre = currentOre / ORE_PER_BAR;
            int maxByWood = currentWood / WOOD_PER_BAR;

            intQuantity = Math.min(maxByOre, maxByWood);

            totalOreNeeded = ORE_PER_BAR * intQuantity;
            totalWoodNeeded = WOOD_PER_BAR * intQuantity;
        }

        inv.removeItem(ironOre, totalOreNeeded);
        inv.removeItem(woodLog, totalWoodNeeded);
        inv.addItem(ironBar, intQuantity);

        StringBuilder sb = new StringBuilder();
        sb.append("You feed ").append(totalWoodNeeded)
          .append(" piece").append(totalWoodNeeded == 1 ? "" : "s")
          .append(" of wood into the furnace and heap in ")
          .append(totalOreNeeded).append(" iron ore.\n");

        sb.append("After a short while, you draw out ")
          .append(intQuantity).append(" iron bar")
          .append(intQuantity == 1 ? "" : "s")
          .append(" from the glowing crucible.");

        return sb.toString();
    }

    private static String smeltGunpowder(Player player, String quantity) {

        final int NITER_PER_GUNPOWDER = 3;
        final int WOOD_PER_GUNPOWDER = 2;

        int intQuantity = 1;

        if (quantity.equals("all")) {
            intQuantity = Integer.MAX_VALUE;
        }

        else {
            intQuantity = Integer.parseInt(quantity);
        }

        int totalNiterNeeded = NITER_PER_GUNPOWDER * intQuantity;
        int totalWoodNeeded = WOOD_PER_GUNPOWDER * intQuantity;

        Inventory inv = player.getInventory();

        Item niter = Item.getItemFromIndex("Niter Ore");
        Item woodLog = Item.getItemFromIndex("Wood Log");
        Item gunpowder = Item.getItemFromIndex("Gunpowder");

        int currentNiter = Integer.parseInt(inv.getItemCount("Niter Ore", "int"));
        int currentWood = Integer.parseInt(inv.getItemCount("Wood Log", "int"));

        if (!quantity.equals("all") && currentNiter < totalNiterNeeded) {
            return "You don't have enough niter ore to smelt " + intQuantity + " gunpowder"
                   + (intQuantity == 1 ? "." : "s.") + "\n" +
                   "You need " + totalNiterNeeded + " niter ore but only have " + currentNiter + ".\n";
        }

        if (!quantity.equals("all") && currentWood < totalWoodNeeded) {
            return "You don't have enough wood logs to smelt " + intQuantity + " gunpowder"
                   + (intQuantity == 1 ? "." : "s.") + "\n" +
                   "You need " + totalWoodNeeded + " wood logs but only have " + currentWood + ".\n";
        }

        if (quantity.equals("all")) {
            intQuantity = Math.min(currentNiter / NITER_PER_GUNPOWDER, currentWood / WOOD_PER_GUNPOWDER);
            totalNiterNeeded = NITER_PER_GUNPOWDER * intQuantity;
            totalWoodNeeded = WOOD_PER_GUNPOWDER * intQuantity;
        }

        inv.removeItem(niter, totalNiterNeeded);
        inv.removeItem(woodLog, totalWoodNeeded);
        inv.addItem(gunpowder, intQuantity);

        StringBuilder sb = new StringBuilder();
        sb.append("You feed ").append(totalWoodNeeded)
          .append(" piece").append(totalWoodNeeded == 1 ? "" : "s")
          .append(" of wood into the furnace and heap in ")
          .append(totalNiterNeeded).append(" niter ore.\n");

        sb.append("After a short while, you draw out ")
          .append(intQuantity).append(" gunpowder")
          .append(" from the furnace.");

        return sb.toString();
    }
}