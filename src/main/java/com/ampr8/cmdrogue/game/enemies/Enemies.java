package com.ampr8.cmdrogue.game.enemies;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ampr8.cmdrogue.game.characters.Player;
import com.ampr8.cmdrogue.game.core.CMDRogue;

public class Enemies {

    private static HashMap<String, ArrayList<Enemy>> enemyMap = new HashMap<>();
    private static int populationLimit = 12;

    private static HashMap<String, Integer> enemySortRanks = new HashMap<>();
 
    static
    {
        enemySortRanks.put("Slime", 1);
        enemySortRanks.put("Goblin", 2);
        enemySortRanks.put("Bandit", 3);
        enemySortRanks.put("Troll", 4);
    }

    public static int getPopulationLimit() {return populationLimit;}
    public static void setPopulationLimit(int newPopLimit) {populationLimit = newPopLimit;}

    public static HashMap<String, Integer> getEnemySortRanks() {return enemySortRanks;}

    public static ArrayList<Enemy> getEnemiesAt(int x, int y) 
    {
        String key = x + "," + y;
        return enemyMap.getOrDefault(key, new ArrayList<>());
    }

    public static Enemy getFirstEnemyAt(int x, int y) 
    {
        List<Enemy> enemies = getEnemiesAt(x, y);
        return enemies.isEmpty() ? null : enemies.get(0);
    }

    public static Enemy getFirstEnemyFromType(String enemyName, int x, int y)
    {
        ArrayList<Enemy> enemiesHere = getEnemiesAt(x, y);
        
        for (Enemy enemy : enemiesHere)
        {
            if (enemy.getName().equalsIgnoreCase(enemyName))
                {return enemy;}
        }

        return null;
    }

    public static Enemy getEnemyByName(String unitName, int x, int y) 
    {
        List<Enemy> listEnemies = getEnemiesAt(x, y);
        boolean nameMatch = false;
        Enemy targetEnemy = null;

        for (Enemy listEnemy : listEnemies)
        {
            if (listEnemy.getUnitName().equalsIgnoreCase(unitName) ||
                listEnemy.getName().equalsIgnoreCase(unitName))
            {
                nameMatch = true;
                targetEnemy = listEnemy;
            }
        }

        if (nameMatch)
        {return targetEnemy;}

        else
        {return null;}

    }

    public static boolean isEnemyAt(int x, int y) 
    {
        List<Enemy> enemies = getEnemiesAt(x, y);
        return enemies != null && !enemies.isEmpty();
    }

    public static void removeEnemy(int x, int y, Enemy target) 
    {
        String key = x + "," + y;
        List<Enemy> enemies = enemyMap.get(key);
        if (enemies != null) {
            enemies.remove(target);
            if (enemies.isEmpty()) {
                enemyMap.remove(key);
            }
        }
    }

    public static void clearEnemiesAt(int x, int y) 
    {
        String key = x + "," + y;
        enemyMap.remove(key);
    }

    public static void clearAllEnemies() 
    {
        enemyMap.clear();
    }

    public static void spawnEnemy(int x, int y, Enemy enemy) 
    {
        String key = x + "," + y;
        enemyMap.computeIfAbsent(key, k -> new ArrayList<>()).add(enemy);
    }

    public static String[] spawnEnemies(int population, Player player)
    {
        int remainingPopulation = population;
        int populationLimitIncreaser = population;
        int lastEnemyTypeCount = 0;
        String lastEnemyType = "";
        String message = "";
        
        while (remainingPopulation > 0)
        {
            int x = (int) Math.round(Math.random() * 4);
            int y = (int) Math.round(Math.random() * 4);
            int enemyTypeNumber = (int) Math.round(Math.random() * 100);
            Enemy enemyToSpawn;
            int cost;

            if (enemyTypeNumber <= 40)
            {
                enemyToSpawn = new Slime();
                cost = 1;
                if (lastEnemyType.equals(enemyToSpawn.getName()) && lastEnemyTypeCount >= 3)
                {continue;}
            }

            else if (enemyTypeNumber <= 70)
            {
                enemyToSpawn = new Goblin();
                cost = 3;
                if (lastEnemyType.equals(enemyToSpawn.getName()) && lastEnemyTypeCount >= 3)
                {continue;}
            }

            else if (enemyTypeNumber <= 85)
            {
                enemyToSpawn = new Bandit();
                cost = 5;
                if (lastEnemyType.equals(enemyToSpawn.getName()) && lastEnemyTypeCount >= 3)
                {continue;}
            }

            else
            {
                enemyToSpawn = new Troll();
                cost = 10;
            }

            message += "\nDEBUG: system trying to spawn new " + enemyToSpawn.getName();

            if (cost <= remainingPopulation)
            {
                if ((x == player.getX() && y == player.getY()) || //if in player tile
                    (x == 2 && y == 3)) //or if on murphy's
                    {message += "\nTile contains player. Skipping...";}

                else 
                {
                   List<Enemy> currentTileEnemies = Enemies.getEnemiesAt(x, y);
                   for (Enemy enemy : currentTileEnemies)
                    {
                        if (enemy.getName().equals(enemyToSpawn.getName()))
                        {
                            int unitCount = 1;
                            for (Enemy e : currentTileEnemies)
                            {
                                if (e.getName().equals(enemyToSpawn.getName()))
                                {unitCount++;}
                            }

                            enemyToSpawn.setUnitName(enemyToSpawn.getName() + " " + unitCount);
                            message += "\nDuplicate enemy " + enemy.getName() + " found (" + enemy.getUnitName() + "), setting newly spawned unit's unitName to " + enemyToSpawn.getUnitName();
                        }
                    }

                    spawnEnemy(x, y, enemyToSpawn);
                    message += "\n\nSpawning new enemy " + enemyToSpawn.getUnitName() + " at " + x + "," + y + "...";
                    remainingPopulation -= cost;
                }
            }

            else {message += "\nNot enough population left for enemy type " + enemyToSpawn.getName() + " to spawn. Population: " + remainingPopulation + ", Cost: " + cost;}
        }

        message += "\n\n\nAll enemies spawned. Remaining population: " + remainingPopulation + " New EnemyPopulation: "+ populationLimitIncreaser + "\n\n";

        populationLimitIncreaser += (int) (Math.random() * 5 + player.getDayCounter());

        //now time to sort enemy list! 
        //future does this mean I can do away with sort logic for displaying? somwhat at least?
        for (Map.Entry<String, ArrayList<Enemy>> entry : enemyMap.entrySet())
        {
            ArrayList<Enemy> enemiesHere = entry.getValue();

            enemiesHere.sort((a, b) ->
            {
                int aEnemyRank = enemySortRanks.getOrDefault(a.getName(), Integer.MAX_VALUE);
                int bEnemyRank = enemySortRanks.getOrDefault(b.getName(), Integer.MAX_VALUE);

                return Integer.compare(aEnemyRank, bEnemyRank);
            });
        }

        if (!CMDRogue.isDebugMode())
        {
            message = "";
        }

        return new String[] {Integer.toString(populationLimitIncreaser), message};
    }

}