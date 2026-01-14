package com.ampr8.cmdrogue.game.engine.helpers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;
import com.ampr8.cmdrogue.game.enemies.Combat;
import com.ampr8.cmdrogue.game.enemies.Enemies;
import com.ampr8.cmdrogue.game.enemies.Enemy;
import com.ampr8.cmdrogue.game.engine.GameState;
import com.ampr8.cmdrogue.game.items.Item;

@Component
public class CombatUiHelper {

    public void checkForEnemiesWeb(GameState state, Player player) {
        String[] enemyCheck = CMDRogue.checkForEnemies(player);
        boolean enemiesPresent = Boolean.parseBoolean(enemyCheck[0]);

        if (!enemiesPresent) {
            player.setInCombat(false);
            state.setWorldState(GameState.WorldState.EXPLORING);
            closeAttackMenu(state);
            return;
        }

        player.setInCombat(true);
        state.setWorldState(GameState.WorldState.COMBAT);
        openAttackMenu(state);

        String encounterMessage = enemyCheck[1];
        if (encounterMessage != null && !encounterMessage.isEmpty()) {
            OutputHelper.appendLog(encounterMessage);
        }

        String enemyDisplay = Combat.displayEnemiesStatus(player);
        state.setEnemyDisplay(enemyDisplay);
        if (enemyDisplay != null && !enemyDisplay.isEmpty()) {
            OutputHelper.appendLog(enemyDisplay);
        }
    }

    public void openAttackMenu(GameState state) {
        Player player = state.getPlayer();

        List<String> moves = Combat.getValidMoves(player);

        if (moves == null || moves.isEmpty()) {
            OutputHelper.appendLog("You have no valid moves to perform!");
            closeAttackMenu(state);
            return;
        }

        state.setAttackOptions(moves);
        state.setBaseMenu(GameState.MenuState.ATTACK);
    }

    public static boolean prepareAttack(GameState state, String move) {
        Player player = state.getPlayer();

        boolean exitedCombat = false;
        boolean throwing = false;

        move = move.trim().toLowerCase();

        List<Enemy> enemiesHere = Enemies.getEnemiesAt(player.getX(), player.getY());

        if (move.equalsIgnoreCase("throw")) {
            move = "throw " + state.getPendingThrowItemName();
            throwing = true;
        }

        if (enemiesHere.isEmpty()) {
            OutputHelper.appendLog("There are no enemies here to target.");
            player.setInCombat(false);
            closeAttackMenu(state);
            return true;
        }

        List<String> targets = new ArrayList<>();
        for (Enemy enemy : enemiesHere) {
            if (!enemy.isDead()) {
                targets.add(enemy.getUnitName());
            }
        }

        if (targets.isEmpty()) {
            OutputHelper.appendLog("There are no valid targets to attack.");
            player.setInCombat(false);
            closeAttackMenu(state);
            return true;
        }

        // dodging and using needs no target designation
        if (targets.size() > 1 && 
            (move.equals("dodge") ||
             move.startsWith("use"))) {

            exitedCombat = processAttack(state, move);
            return exitedCombat;
        }

        if (targets.size() == 1) {
            // Only one target, skip target menu

            exitedCombat = processAttack(state, move);

            if (throwing &&
                state.getPendingThrowItemName() != null) {

                    if (state.getPendingThrowItemName().equalsIgnoreCase("throwing knife") ||
                        state.getPendingThrowItemName().equalsIgnoreCase("handmade bomb")) {
                        
                        state.setPendingThrowItemName(null);
                        state.closeMenu();
                }
            }
        
            return exitedCombat;
        }

        if (throwing) {state.closeMenu();}

        state.setPendingAttackMove(move);
        state.setTargetOptions(targets);
        state.openMenu(GameState.MenuState.TARGET);

        return exitedCombat;
    }

    public void resolveTargetChoice(GameState state, String targetName) {

        String attackMove = state.getPendingAttackMove();
        if (attackMove == null || attackMove.isBlank()) {
            return;
        }

        String rawInput = attackMove + " " + targetName;

        if (attackMove.startsWith("throw")) {
            rawInput = "throw " + state.getPendingThrowItemName() + " at " + targetName;
        }

        state.closeMenu();
        processAttack(state, rawInput);

        state.setPendingAttackMove(null);
        state.setPendingThrowItemName(null);
    }


    private static boolean processAttack(GameState state, String rawInput) {
        Player player = state.getPlayer();
        boolean exitedCombat = false;

        String[] result = Combat.processCombatTurn(rawInput, 
                                                        player, 
                                                        null, 
                                                        player.getCurrentTime(), 
                                                        player.getDayCounter(), 
                                                        player.getDayStage(), 
                                                        player.getX() + "," + player.getY(), 
                                                        state.getHistoryLog());
        OutputHelper.log(result[0]);

        if (player.getCurrentHealth() <= 0) {
            DeathHelper.onPlayerDeath(state);
            return true;
        }

        String enemiesStatus = Combat.displayEnemiesStatus(player);
        if (enemiesStatus != null && !enemiesStatus.isEmpty()) {
            OutputHelper.appendLog(enemiesStatus);
        }
        
        if (result[1] != null && !result[1].isBlank()) {
            String[] removedItems = result[1].split(",");
            for (String itemName : removedItems) {
                Item removedItem = player.getInventory().getItemByName(itemName);
                if (removedItem != null)
                    {player.getInventory().removeItem(removedItem, 1);}
            }
        }

        if (Enemies.getEnemiesAt(player.getX(), player.getY()).isEmpty()) {

            player.setInCombat(false);
            closeAttackMenu(state);

            OutputHelper.appendLog("All is now relatively calm, not a hostile creature in sight.");
            
            exitedCombat = true;
        }
        
        return exitedCombat;
    }

    public void cancelTargetSelection(GameState state) {
        state.closeMenu();
        state.setPendingAttackMove(null);
        state.setPendingThrowItemName(null);
    }

    private static void closeAttackMenu(GameState state) {
        state.closeMenu();
        state.setBaseMenu(GameState.MenuState.ADVENTURE);
        state.setWorldState(GameState.WorldState.EXPLORING);
    }
}
