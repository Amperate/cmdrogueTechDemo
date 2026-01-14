package com.ampr8.cmdrogue.game.items.nodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GatheringNodes {
    
    private static final Map<String, List<GatheringNode>> nodeMap = new HashMap<>();
    private static int treeNodeCount = 4;
    private static int oreNodeCount = 3;
    private static int dirtNodeCount = 2;

    //prevent instantiation
    private GatheringNodes() {}

    public static List<GatheringNode> getNodesAt(String coordKey) {
        return nodeMap.getOrDefault(coordKey, new ArrayList<>());
    }

    public static void clearAll() {
        nodeMap.clear();
    }

    public static void addNode(GatheringNode node) {
        nodeMap.computeIfAbsent(node.getCoordKey(), k -> new ArrayList<>()).add(node);
    }

    public static void removeNode(GatheringNode node) {
        List<GatheringNode> nodesAtCoord = nodeMap.get(node.getCoordKey());
        if (nodesAtCoord != null) {
            nodesAtCoord.remove(node);
            if (nodesAtCoord.isEmpty()) {
                nodeMap.remove(node.getCoordKey());
            }
        }
    }

    public static String displayNodesAt(String coordKey) {

        List<GatheringNode> nodesHere = getNodesAt(coordKey);
        if (nodesHere.isEmpty()) {
            return "";
        }

        int treeCount = 0;
        int ironVeinCount = 0;
        int niterVeinCount = 0;
        int dirtMoundCount = 0;

        // Look at actual nodes, not just the enum
        for (GatheringNode node : nodesHere) {
            if (node.getType() == GatheringNodeType.TREE) {
                treeCount++;
            } else if (node.getType() == GatheringNodeType.ORE_VEIN) {
                if (node instanceof IronOreNode) {
                    ironVeinCount++;
                } else if (node instanceof NiterOreNode) {
                    niterVeinCount++;
                } else {
                    // fallback for any future ore type
                    ironVeinCount++; // or track a generic "unknown ore" bucket
                }
            } else if (node.getType() == GatheringNodeType.DIRT_MOUND) {
                dirtMoundCount++;
            }
        }

        StringBuilder sb = new StringBuilder();

        // Trees
        if (treeCount > 0) {
            if (treeCount == 1) {
                sb.append("A sturdy tree stands nearby. You could chop it down with an axe...\n");
            } else {
                sb.append("You see ")
                       .append(treeCount)
                       .append(" trees clustered here. An axe could gather some wood from them.\n");
            }
        }

        int totalOreVeins = ironVeinCount + niterVeinCount;
        if (totalOreVeins > 0) {
            if (ironVeinCount > 0 && niterVeinCount > 0) {

                sb.append("You spot ")
                       .append(ironVeinCount)
                       .append(ironVeinCount == 1 ? " iron ore vein" : " iron ore veins")
                       .append(" and ")
                       .append(niterVeinCount)
                       .append(niterVeinCount == 1 ? " niter ore vein" : " niter ore veins")
                       .append(" embedded in the rock. A pickaxe could break some ore free...\n");
            } else if (ironVeinCount > 0) {

                if (ironVeinCount == 1) {
                    sb.append("An iron ore vein juts out of the ground. You could mine it with a pickaxe...\n");
                } else {
                    sb.append("There are ")
                           .append(ironVeinCount)
                           .append(" iron ore veins here. A pickaxe could extract some ore from them.\n");
                }
            } else {
                if (niterVeinCount == 1) {
                    sb.append("A pale niter ore vein streaks through the stone. You could mine it with a pickaxe...\n");
                } else {
                    sb.append("There are ")
                           .append(niterVeinCount)
                           .append(" niter ore veins here. A pickaxe could extract some ore from them.\n");
                }
            }
        }

        if (dirtMoundCount > 0) {
            if (dirtMoundCount == 1) {
                sb.append("A dirt mound is piled here. You could dig into it with a shovel...\n");
            } else {
                sb.append("There are ")
                       .append(dirtMoundCount)
                       .append(" dirt mounds here. A shovel could dig into them...\n");
            }
        }

        return sb.toString();
    }


    private static final List<String> potentialTreeSpawns = new ArrayList<>();
    private static final List<String> potentialOreSpawns = new ArrayList<>();
    private static final List<String> potentialDirtSpawns = new ArrayList<>();

    static {
        potentialTreeSpawns.add("0,0");
        potentialTreeSpawns.add("1,0");
        potentialTreeSpawns.add("3,0");
        potentialTreeSpawns.add("1,1");
        potentialTreeSpawns.add("1,2");
        potentialTreeSpawns.add("0,2");
        potentialTreeSpawns.add("4,2");
        potentialTreeSpawns.add("0,3");
        potentialTreeSpawns.add("4,3");

        potentialOreSpawns.add("0,4");
        potentialOreSpawns.add("1,1");
        potentialOreSpawns.add("3,1");
        potentialOreSpawns.add("0,2");
        potentialOreSpawns.add("1,3");
        potentialOreSpawns.add("1,4");

        potentialDirtSpawns.add("1,0");
        potentialDirtSpawns.add("0,2");
        potentialDirtSpawns.add("3,3");
        potentialDirtSpawns.add("4,3");

    }

    public static void instantiateGatheringNodes() {

        for (int i = 0; i < treeNodeCount; i++) {
            int randomIndex = (int) (Math.random() * potentialTreeSpawns.size());
            String coordKey = potentialTreeSpawns.get(randomIndex);
            TreeNode treeNode = new TreeNode("TreeNode_" + i, coordKey, "Old Tree", 2 + (int)(Math.random() * 2));
            addNode(treeNode);            
        }

        treeNodeCount += (int) (Math.random() * 3);

        for (int i = 0; i < oreNodeCount; i++) {
            int randomIndex = (int) (Math.random() * potentialOreSpawns.size());
            String coordKey = potentialOreSpawns.get(randomIndex);
            OreNode oreNode;

            if (Math.random() < 0.75) {
                oreNode = new IronOreNode("IronOreNode_" + i, coordKey, "Iron Ore Vein", 2 + (int)(Math.random() * 4));
            } else {
                oreNode = new NiterOreNode("NiterOreNode_" + i, coordKey, "Niter Ore Vein", 3 + (int)(Math.random() * 3));
            }

            addNode(oreNode);            
        }

        oreNodeCount += (int) (Math.random() * 2);

        for (int i = 0; i < dirtNodeCount; i++) {
            int randomIndex = (int) (Math.random() * potentialDirtSpawns.size());
            String coordKey = potentialDirtSpawns.get(randomIndex);
            DirtNode dirtNode = new DirtNode("DirtNode_" + i, coordKey, "Dirt Mound", 1);
            addNode(dirtNode);            
        }
    }
}
