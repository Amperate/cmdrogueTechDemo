package com.ampr8.cmdrogue.game.items.nodes;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;

public class TreeNode extends GatheringNode {
    
    public TreeNode(String id, String coordKey, String displayName, int remainingUses) {
        super(id, coordKey, GatheringNodeType.TREE, displayName, remainingUses);
    }

    @Override
    protected String performGather(Player player) {
        
        StringBuilder sb = new StringBuilder();
        sb.append("You swing you axe at the tree...\n");

        Item log = Item.getItemFromIndex("Wood Log");

        int logsGained = 1 + (int)(Math.random() * 3);

        if (log != null) {

            player.getInventory().addItem(log, logsGained);
            sb.append("You gather ").append(logsGained).append(" ")
              .append(log.getFullName())
              .append(logsGained == 1 ? "" : "s")
              .append(" from the tree.\n");
        }

        return sb.toString();
    }
}
