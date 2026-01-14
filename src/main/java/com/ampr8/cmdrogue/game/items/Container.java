package com.ampr8.cmdrogue.game.items;

import java.util.ArrayList;
import java.util.HashMap;

import com.ampr8.cmdrogue.game.characters.Player;

public class Container {

    private String name;
    private String type;
    private Inventory contents;

    private static HashMap<String, ArrayList<Container>> containerMap = new HashMap<>();



    public Container(String name, String type)
    {
        this.name = name;
        this.type = type;

        this.contents = new Inventory();
    }

    public String getName() {return name;}
    public String getType() {return type;}
    public Inventory getContents() {return contents;}

    public static ArrayList<Container> getContainersAt(String coordKey)
        {return containerMap.getOrDefault(coordKey, new ArrayList<Container>());}

    public static void setContainersAt(String coordKey, ArrayList<Container> containers)
        {containerMap.put(coordKey, containers);}

    public static Container getContainerAt(String coordKey, String containerName)
    {
        Container returnContainer = null;

        ArrayList<Container> containersHere = getContainersAt(coordKey);

        for (Container currentContainer : containersHere)
        {
            if (currentContainer.getName().equals(containerName))
            {return currentContainer;}
        }

        return returnContainer;
    }
    
    //berry bush spawning and containers!
    public static ArrayList<String> potentialBerryBushSpawns = new ArrayList<>();
    public static ArrayList<String> potentialMushroomLogSpawns = new ArrayList<>();

    static
    {
        potentialBerryBushSpawns.add("0,0");
        potentialBerryBushSpawns.add("0,2");
        potentialBerryBushSpawns.add("0,3");
        potentialBerryBushSpawns.add("1,0");
        potentialBerryBushSpawns.add("3,0");
        potentialBerryBushSpawns.add("4,3");

        potentialMushroomLogSpawns.add("0,0");
        potentialMushroomLogSpawns.add("0,2");
        potentialMushroomLogSpawns.add("0,3");
        potentialMushroomLogSpawns.add("3,0");
        potentialMushroomLogSpawns.add("4,0");
        potentialMushroomLogSpawns.add("4,3");
    }



    public static String spawnContainers(Player player)
    {
        String message = "";

        int scarletBerryBushCount = (int) (Math.random() * (2 + Math.floor(player.getDayCounter() / 5)) + 3);
        int mushroomLogCount = (int) (Math.random() * (3 + Math.floor(player.getDayCounter() / 2)) + 2);

        int largestCount = Math.max(scarletBerryBushCount, mushroomLogCount);

        for (int i = 0; i < largestCount; i++)
        {
            int locationRNG = (int) (Math.round(Math.random() * 5));
            String currentCoordKey = "";

            if (i < scarletBerryBushCount)
            {
                currentCoordKey = potentialBerryBushSpawns.get(locationRNG);
            
                ArrayList<Container> preExistingContainers = containerMap.getOrDefault(currentCoordKey, new ArrayList<>());
                
                Container newScarletBush = new Container("Scarlet Berry Bush", "berry bush");
                newScarletBush.getContents().addItem(Item.getItemFromIndex("Scarlet Berry"), (int) (Math.ceil(Math.random() * 3) + 2)); //spawn 2-5 berries per bush
                preExistingContainers.add(newScarletBush); //this threw Cannot invoke "java.util.ArrayList.add(Object)" because "<local6>" is null
                containerMap.put(currentCoordKey, preExistingContainers);

                message += "\nDEBUG: spawning berry bush at " + currentCoordKey;
            }

            if (i < mushroomLogCount)
            {
                currentCoordKey = potentialMushroomLogSpawns.get(locationRNG);

                ArrayList<Container> preExistingContainers = containerMap.getOrDefault(currentCoordKey, new ArrayList<>());

                Container newMushroomLog = new Container("Mushroom Log", "log");
                newMushroomLog.getContents().addItem(Item.getItemFromIndex("Woodscale Mushroom"), (int) (Math.round(Math.random() * 2) + 1)); //spawn 1-3 mushrooms per log
                preExistingContainers.add(newMushroomLog);
                containerMap.put(currentCoordKey, preExistingContainers);

                message += "\nDEBUG: spawning mushroom log at " + currentCoordKey + "...";
            }
        }

        return message;
    }
}
