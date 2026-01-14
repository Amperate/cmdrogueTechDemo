package com.ampr8.cmdrogue.game.engine.helpers;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.engine.GameState;

public class DeathHelper {
    public static void onPlayerDeath(GameState state) {
        Player player = state.getPlayer();
        if (state.isGameOver()) return;

        String gameOverMessage = CMDRogue.gameOver(player);
        OutputHelper.appendLog("\n" + gameOverMessage);

        state.setGameOver(true);
        player.setInCombat(false);
        state.setBaseMenu(GameState.MenuState.ADVENTURE);
    }
}
