package com.ampr8.cmdrogue.game.items.nodes;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;

public class OreNode extends GatheringNode {
    private final String oreName;
    private final String oreItemId;

    public OreNode(String id, 
                   String coordKey, 
                   String displayName, 
                   int remainingUses, 
                   String oreName, 
                   String oreItemId) {

        super(
            id, 
            coordKey, 
            GatheringNodeType.ORE_VEIN, 
            displayName, 
            remainingUses);

        this.oreName = oreName;
        this.oreItemId = oreItemId;
    }

    @Override
    protected String performGather(Player player) {
        
        StringBuilder sb = new StringBuilder();
        sb.append("You swing your pickaxe against the ")
          .append(oreName)
          .append(" vein...\n");

        Item oreItem = Item.getItemFromIndex(oreItemId);
        int oresGained = 1 + (int)(Math.random() * 4);

        if (oreItem != null) {
            player.getInventory().addItem(oreItem, oresGained);
            sb.append("You gather ").append(oresGained).append(" ")
              .append(oreItem.getFullName())
              .append(oresGained == 1 ? "" : "s")
              .append(" from the vein.\n");
        }

        return sb.toString();
    }
}
