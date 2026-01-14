package com.ampr8.cmdrogue.game.characters.npcs;

import java.util.HashMap;
import java.util.function.Function;

public class NpcHelperMap {
    //prevent instantiation
    private NpcHelperMap() {}

    private static HashMap<String, Function<NPCs, ? extends NPCs>> npcHelperMap = new HashMap<>();

    static {
        npcHelperMap.put("Murphy the Merchant", NpcHelperMap::getMurphyInstance);
        npcHelperMap.put("Gary the Guide", NpcHelperMap::getGaryInstance);
    }

    private static NPCs applyHelper(NPCs npc, String fullNameKey) {
        Function<NPCs, ? extends NPCs> helperFunction = npcHelperMap.get(fullNameKey);

        if (helperFunction == null) {
            return null;
        }

        return helperFunction.apply(npc);
    }

    public static MurphyTheMerchant getMurphy(NPCs npc) {
        NPCs result = applyHelper(npc, "Murphy the Merchant");
        if (result instanceof MurphyTheMerchant) {
            return (MurphyTheMerchant) result;
        }
        
        else return null;
    }

    public static GaryTheGuide getGary(NPCs npc) {
        NPCs result = applyHelper(npc, "Gary the Guide");
        if (result instanceof GaryTheGuide) {
            return (GaryTheGuide) result;
        }
        
        else return null;
    }

    private static MurphyTheMerchant getMurphyInstance(NPCs npc) {
        if (npc instanceof MurphyTheMerchant) {
            return (MurphyTheMerchant) npc;
        }
        else return null;
    }

    private static GaryTheGuide getGaryInstance(NPCs npc) {
        if (npc instanceof GaryTheGuide) {
            return (GaryTheGuide) npc;
        }
        else return null;
    }
}
