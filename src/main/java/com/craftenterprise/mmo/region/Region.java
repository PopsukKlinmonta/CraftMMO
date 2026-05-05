package com.craftenterprise.mmo.region;

import org.bukkit.Location;

public final class Region {
    private final String name;
    private final String world;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;
    private final int minLevel, maxLevel;
    private final String title, subtitle, music;

    public Region(String name, String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                  int minLevel, int maxLevel, String title, String subtitle, String music) {
        this.name = name;
        this.world = world;
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
        this.title = title;
        this.subtitle = subtitle;
        this.music = music;
    }

    public boolean contains(Location loc) {
        if (!loc.getWorld().getName().equals(world)) return false;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public String getName() { return name; }
    public String getWorld() { return world; }
    public int getMinX() { return minX; }
    public int getMinY() { return minY; }
    public int getMinZ() { return minZ; }
    public int getMaxX() { return maxX; }
    public int getMaxY() { return maxY; }
    public int getMaxZ() { return maxZ; }
    public int getMinLevel() { return minLevel; }
    public int getMaxLevel() { return maxLevel; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getMusic() { return music; }
}
