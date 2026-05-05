package com.craftenterprise.mmo.item;

import org.bukkit.Material;
import java.util.HashMap;
import java.util.Map;

public final class ItemTemplate {
    private final String id;
    private final String name;
    private final ItemEnums.ItemType type;
    private final ItemEnums.Rarity rarity;
    private final Material material;
    private final int customModelData;
    private final int minLevel;

    // Base stats
    private final int baseDmgMin, baseDmgMax;
    private final int baseDef, baseHp;
    
    // Requirements
    private final int reqStr, reqDex, reqInt, reqDef, reqAgi;

    // Identifications (min, max roll bounds)
    private final Map<ItemEnums.Identification, int[]> ids = new HashMap<>();

    public ItemTemplate(String id, String name, ItemEnums.ItemType type, ItemEnums.Rarity rarity, Material material,
                        int customModelData, int minLevel, int baseDmgMin, int baseDmgMax, int baseDef, int baseHp,
                        int reqStr, int reqDex, int reqInt, int reqDef, int reqAgi) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.rarity = rarity;
        this.material = material;
        this.customModelData = customModelData;
        this.minLevel = minLevel;
        this.baseDmgMin = baseDmgMin;
        this.baseDmgMax = baseDmgMax;
        this.baseDef = baseDef;
        this.baseHp = baseHp;
        this.reqStr = reqStr;
        this.reqDex = reqDex;
        this.reqInt = reqInt;
        this.reqDef = reqDef;
        this.reqAgi = reqAgi;
    }

    public void addId(ItemEnums.Identification id, int min, int max) {
        ids.put(id, new int[]{min, max});
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public ItemEnums.ItemType getType() { return type; }
    public ItemEnums.Rarity getRarity() { return rarity; }
    public Material getMaterial() { return material; }
    public int getCustomModelData() { return customModelData; }
    public int getMinLevel() { return minLevel; }
    public int getBaseDmgMin() { return baseDmgMin; }
    public int getBaseDmgMax() { return baseDmgMax; }
    public int getBaseDef() { return baseDef; }
    public int getBaseHp() { return baseHp; }
    public int getReqStr() { return reqStr; }
    public int getReqDex() { return reqDex; }
    public int getReqInt() { return reqInt; }
    public int getReqDef() { return reqDef; }
    public int getReqAgi() { return reqAgi; }
    public Map<ItemEnums.Identification, int[]> getIds() { return ids; }
}
