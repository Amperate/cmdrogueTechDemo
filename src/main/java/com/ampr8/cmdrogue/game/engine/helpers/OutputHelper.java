package com.ampr8.cmdrogue.game.engine.helpers;

import com.ampr8.cmdrogue.game.engine.GameState;

public class OutputHelper {
    
    private static GameState state;

    public static void setGameState(GameState gameState) {
        state = gameState;
    }

    public static void log(String message) {
        state.addHistoryEntry(message);
    }

    public static void appendLog(String message) {
        state.updateHistoryEntry(message, true);
    }
}
