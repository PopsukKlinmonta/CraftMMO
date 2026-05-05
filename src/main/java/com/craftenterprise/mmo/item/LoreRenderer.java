package com.craftenterprise.mmo.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class LoreRenderer {

    public static List<String> render(ItemTemplate t, Map<ItemEnums.Identification, Integer> rolls) {
        List<String> lore = new ArrayList<>();
        
        lore.add("<gray>" + t.getType().display + "</gray>");
        lore.add("");

        // Base stats
        if (t.getType().isWeapon) {
            lore.add("<gray>Damage: <white>" + t.getBaseDmgMin() + "-" + t.getBaseDmgMax() + "</white></gray>");
        } else {
            if (t.getBaseHp() > 0) lore.add("<gray>Health: <white>+" + t.getBaseHp() + "</white></gray>");
            if (t.getBaseDef() > 0) lore.add("<gray>Defense: <white>+" + t.getBaseDef() + "</white></gray>");
        }

        // Requirements
        boolean hasReq = t.getMinLevel() > 1 || t.getReqStr() > 0 || t.getReqDex() > 0 ||
                         t.getReqInt() > 0 || t.getReqDef() > 0 || t.getReqAgi() > 0;
        
        if (hasReq) {
            lore.add("");
            if (t.getMinLevel() > 1) lore.add("<gray>Lv. Min: <white>" + t.getMinLevel() + "</white></gray>");
            if (t.getReqStr() > 0) lore.add("<gray>Strength Min: <white>" + t.getReqStr() + "</white></gray>");
            if (t.getReqDex() > 0) lore.add("<gray>Dexterity Min: <white>" + t.getReqDex() + "</white></gray>");
            if (t.getReqInt() > 0) lore.add("<gray>Intelligence Min: <white>" + t.getReqInt() + "</white></gray>");
            if (t.getReqDef() > 0) lore.add("<gray>Defense Min: <white>" + t.getReqDef() + "</white></gray>");
            if (t.getReqAgi() > 0) lore.add("<gray>Agility Min: <white>" + t.getReqAgi() + "</white></gray>");
        }

        // Identifications
        if (!rolls.isEmpty()) {
            lore.add("");
            for (Map.Entry<ItemEnums.Identification, Integer> e : rolls.entrySet()) {
                ItemEnums.Identification id = e.getKey();
                int val = e.getValue();
                String sign = val > 0 ? "+" : "";
                String pct = id.isRaw ? "" : "%";
                String color = val > 0 ? "<green>" : "<red>";
                lore.add(color + sign + val + pct + " " + id.display + "</color>");
            }
        }

        return lore;
    }
}
