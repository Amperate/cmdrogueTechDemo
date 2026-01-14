package com.ampr8.cmdrogue.game.items.nodes;

import java.util.List;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.items.Item;

public final class GatheringHandler {
    
    private GatheringHandler() {}

    public static String handleChop(Player player, String coordKey) {

        String message = "";

        Item equipped = player.rightHandWeapon;

        if (equipped == null || !equipped.getFullName().toLowerCase().contains("axe")) {
            return "You need to equip an axe to chop down a tree.";
        }

        List<GatheringNode> nodesHere = GatheringNodes.getNodesAt(coordKey);

        if (nodesHere.isEmpty()) {
            return "There are no trees to chop here.";
        }

        for (GatheringNode node : nodesHere) {
            if (node.getType() == GatheringNodeType.TREE) {
                message += node.gather(player);
                break;
            }
        }

        return message;
    }

    public static String handleMine(Player player, String coordKey) {

        String message = "";

        Item equipped = player.rightHandWeapon;

        if (equipped == null || !equipped.getFullName().toLowerCase().contains("pickaxe")) {
            return "You need to equip a pickaxe to mine an ore vein.";
        }

        List<GatheringNode> nodesHere = GatheringNodes.getNodesAt(coordKey);

        if (nodesHere.isEmpty()) {
            return "There are no ore veins to mine here.";
        }

        for (GatheringNode node : nodesHere) {
            if (node.getType() == GatheringNodeType.ORE_VEIN) {
                message += node.gather(player);
                break;
            }
        }

        return message;
    }

    public static String handleDig(Player player, String coordKey) {

        String message = "";

        Item equipped = player.rightHandWeapon;

        if (equipped == null || !equipped.getFullName().toLowerCase().contains("shovel")) {
            return "You need to equip a shovel to dig up a dirt mound.";
        }

        List<GatheringNode> nodesHere = GatheringNodes.getNodesAt(coordKey);

        if (nodesHere.isEmpty()) {
            return "There are no dirt mounds to dig here.";
        }

        for (GatheringNode node : nodesHere) {
            if (node.getType() == GatheringNodeType.DIRT_MOUND) {
                message += node.gather(player);
                break;
            }
        }

        return message;
    }
}
