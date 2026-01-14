package com.ampr8.cmdrogue.game.items.nodes;

import com.ampr8.cmdrogue.game.characters.Player;

public abstract class GatheringNode {
    
    protected final String id;
    protected final String coordKey;
    protected final GatheringNodeType type;
    protected final String displayName;
    protected int remainingUses;

    public GatheringNode(String id, String coordKey, GatheringNodeType type, String displayName, int remainingUses) {
        this.id = id;
        this.coordKey = coordKey;
        this.type = type;
        this.displayName = displayName;
        this.remainingUses = remainingUses;
    }

    public String getId() {return id;}
    public String getCoordKey() {return coordKey;}
    public GatheringNodeType getType() {return type;}
    public String getDisplayName() {return displayName;}
    public int getRemainingUses() {return remainingUses;}

    public boolean isDepleted() {
        return remainingUses <= 0;
    }

    public String gather(Player player) {
        
        remainingUses--;

        String message = performGather(player);

        if (isDepleted()) {
            GatheringNodes.removeNode(this);
            
            switch(type) {
                case TREE -> message += "\nThe tree has been completely harvested.";
                case DIRT_MOUND -> message += "\nThe dirt mound has been completely harvested.";
                case ORE_VEIN -> message += "\nThe ore vein has been completely harvested.";
            }
        }
        return message;
    }

    protected abstract String performGather(Player player);
}
