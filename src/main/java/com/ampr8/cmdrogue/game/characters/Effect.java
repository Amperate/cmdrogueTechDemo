package com.ampr8.cmdrogue.game.characters;

public class Effect {
    private String name;
    private String description;
    private int initDuration; // in turns
    private int remainingDuration;
    private boolean canReapply;

    public Effect(String name, String description, int initDuration, boolean canReapply) {
        this.name = name;
        this.description = description;
        this.initDuration = initDuration;
        this.remainingDuration = initDuration;
        this.canReapply = canReapply;
        
    }

    public String getName() {return name;}
    public String getDescription() {return description;}
    public int getInitDuration() {return initDuration;}
    public int getRemainingDuration() {return remainingDuration;}
    public boolean getCanReapply() {return canReapply;} 

    public void decrementDuration() {if (remainingDuration > 0) remainingDuration--;}
    public void increaseDuration(int amount) {remainingDuration += amount;}
    public boolean isExpired() {return remainingDuration <= 0;}

}
