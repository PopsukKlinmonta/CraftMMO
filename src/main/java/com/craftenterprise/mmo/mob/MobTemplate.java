package com.craftenterprise.mmo.mob;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public final class MobTemplate {
    private final String id;
    private final String name;
    private final EntityType entityType;
    private final int level;
    private final double health;
    private final double damage;
    private final double defense;
    private final int xpReward;
    private final int emReward;
    
    // For visual representation (ArmorStand head or Zombie helmet)
    private final Material helmetMaterial;
    private final int helmetCmd;

    public MobTemplate(String id, String name, EntityType entityType, int level, double health, double damage, double defense,
                       int xpReward, int emReward, Material helmetMaterial, int helmetCmd) {
        this.id = id;
        this.name = name;
        this.entityType = entityType;
        this.level = level;
        this.health = health;
        this.damage = damage;
        this.defense = defense;
        this.xpReward = xpReward;
        this.emReward = emReward;
        this.helmetMaterial = helmetMaterial;
        this.helmetCmd = helmetCmd;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public EntityType getEntityType() { return entityType; }
    public int getLevel() { return level; }
    public double getHealth() { return health; }
    public double getDamage() { return damage; }
    public double getDefense() { return defense; }
    public int getXpReward() { return xpReward; }
    public int getEmReward() { return emReward; }
    public Material getHelmetMaterial() { return helmetMaterial; }
    public int getHelmetCmd() { return helmetCmd; }
}
