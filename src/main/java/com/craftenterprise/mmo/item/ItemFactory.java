package com.craftenterprise.mmo.item;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.Messages;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class ItemFactory {

    private final CraftMMOPlugin plugin;
    private final NamespacedKey keyId;
    private final NamespacedKey keyRolls;

    public ItemFactory(CraftMMOPlugin plugin) {
        this.plugin = plugin;
        this.keyId = new NamespacedKey(plugin, "mmo_id");
        this.keyRolls = new NamespacedKey(plugin, "mmo_rolls");
    }

    public ItemStack create(ItemTemplate t) {
        ItemStack item = new ItemStack(t.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        Messages msg = plugin.services().get(Messages.class);

        // Display name
        meta.displayName(msg.parse(t.getRarity().display + " <white>" + t.getName() + "</white>"));

        // Roll identifications
        Map<ItemEnums.Identification, Integer> rolls = new HashMap<>();
        ThreadLocalRandom rand = ThreadLocalRandom.current();
        
        for (Map.Entry<ItemEnums.Identification, int[]> entry : t.getIds().entrySet()) {
            int min = entry.getValue()[0];
            int max = entry.getValue()[1];
            int rolled = min == max ? min : rand.nextInt(min, max + 1);
            if (rolled != 0) {
                rolls.put(entry.getKey(), rolled);
            }
        }

        // Build lore
        List<String> loreRaw = LoreRenderer.render(t, rolls);
        List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
        for (String line : loreRaw) {
            lore.add(msg.parse(line));
        }
        meta.lore(lore);

        // Custom model data
        if (t.getCustomModelData() > 0) {
            meta.setCustomModelData(t.getCustomModelData());
        }

        // Flags
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
        meta.setUnbreakable(true);

        // NBT
        meta.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, t.getId());
        
        // Serialize rolls to simple string for NBT (e.g. "HEALTH_REGEN_RAW:10,XP_BONUS:5")
        if (!rolls.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            rolls.forEach((id, val) -> sb.append(id.name()).append(":").append(val).append(","));
            meta.getPersistentDataContainer().set(keyRolls, PersistentDataType.STRING, sb.toString());
        }

        item.setItemMeta(meta);
        return item;
    }

    public String getId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
    }
}
