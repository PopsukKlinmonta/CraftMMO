package com.craftenterprise.mmo.profile;

import java.util.UUID;

public final class PlayerProfile {
    private final UUID uuid;
    private String name;
    private String playerClass; // WARRIOR, MAGE, etc. (null if not chosen)
    private int level;
    private int xp;
    private int soulPoints;
    
    // Stats
    private int strPoints;
    private int dexPoints;
    private int intPoints;
    private int defPoints;
    private int agiPoints;
    private int skillPointsTotal;
    
    private long lastSeen;
    private final long createdAt;

    public PlayerProfile(UUID uuid, String name, String playerClass, int level, int xp, int soulPoints,
                         int strPoints, int dexPoints, int intPoints, int defPoints, int agiPoints,
                         int skillPointsTotal, long lastSeen, long createdAt) {
        this.uuid = uuid;
        this.name = name;
        this.playerClass = playerClass;
        this.level = level;
        this.xp = xp;
        this.soulPoints = soulPoints;
        this.strPoints = strPoints;
        this.dexPoints = dexPoints;
        this.intPoints = intPoints;
        this.defPoints = defPoints;
        this.agiPoints = agiPoints;
        this.skillPointsTotal = skillPointsTotal;
        this.lastSeen = lastSeen;
        this.createdAt = createdAt;
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPlayerClass() { return playerClass; }
    public void setPlayerClass(String playerClass) { this.playerClass = playerClass; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getSoulPoints() { return soulPoints; }
    public void setSoulPoints(int soulPoints) { this.soulPoints = soulPoints; }

    public int getStrPoints() { return strPoints; }
    public void setStrPoints(int strPoints) { this.strPoints = strPoints; }
    public int getDexPoints() { return dexPoints; }
    public void setDexPoints(int dexPoints) { this.dexPoints = dexPoints; }
    public int getIntPoints() { return intPoints; }
    public void setIntPoints(int intPoints) { this.intPoints = intPoints; }
    public int getDefPoints() { return defPoints; }
    public void setDefPoints(int defPoints) { this.defPoints = defPoints; }
    public int getAgiPoints() { return agiPoints; }
    public void setAgiPoints(int agiPoints) { this.agiPoints = agiPoints; }

    public int getSkillPointsTotal() { return skillPointsTotal; }
    public void setSkillPointsTotal(int skillPointsTotal) { this.skillPointsTotal = skillPointsTotal; }
    
    public int getUnspentSkillPoints() {
        return skillPointsTotal - (strPoints + dexPoints + intPoints + defPoints + agiPoints);
    }

    public long getLastSeen() { return lastSeen; }
    public void setLastSeen(long lastSeen) { this.lastSeen = lastSeen; }
    public long getCreatedAt() { return createdAt; }
}
