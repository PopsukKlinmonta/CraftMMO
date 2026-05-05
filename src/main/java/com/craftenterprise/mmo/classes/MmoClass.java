package com.craftenterprise.mmo.classes;

import com.craftenterprise.mmo.item.ItemEnums;
import org.bukkit.entity.Player;

public interface MmoClass {
    String getId();
    String getDisplayName();
    ItemEnums.ItemType getWeaponType();
    
    // Spell 1: L-R-L
    String getSpell1Name();
    void castSpell1(Player player, int level);
    
    // Spell 2: R-L-R
    String getSpell2Name();
    void castSpell2(Player player, int level);
    
    // Spell 3: R-R-R
    String getSpell3Name();
    void castSpell3(Player player, int level);
    
    // Spell 4: R-L-L
    String getSpell4Name();
    void castSpell4(Player player, int level);
}
