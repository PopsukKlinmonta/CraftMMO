package com.craftenterprise.mmo.item;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.storage.Database;
import org.bukkit.Material;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemRegistry implements ServiceRegistry.Service {

    private final CraftMMOPlugin plugin;
    private final Map<String, ItemTemplate> templates = new ConcurrentHashMap<>();
    private ItemFactory factory;

    public ItemRegistry(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        this.factory = new ItemFactory(plugin);
        loadAll();
    }

    public void loadAll() {
        templates.clear();
        Database db = plugin.services().get(Database.class);
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("SELECT * FROM item_templates");
             ResultSet rs = s.executeQuery()) {
            while (rs.next()) {
                Material mat = Material.matchMaterial(rs.getString("material"));
                if (mat == null) {
                    plugin.getLogger().warning("Item '" + rs.getString("id") + "' has unknown material '"
                            + rs.getString("material") + "', skipped.");
                    continue;
                }
                ItemTemplate t = new ItemTemplate(
                    rs.getString("id"),
                    rs.getString("name"),
                    ItemEnums.ItemType.valueOf(rs.getString("type")),
                    ItemEnums.Rarity.valueOf(rs.getString("rarity")),
                    mat,
                    rs.getInt("custom_model_data"),
                    rs.getInt("min_level"),
                    rs.getInt("base_dmg_min"), rs.getInt("base_dmg_max"),
                    rs.getInt("base_def"), rs.getInt("base_hp"),
                    rs.getInt("req_str"), rs.getInt("req_dex"), rs.getInt("req_int"),
                    rs.getInt("req_def"), rs.getInt("req_agi")
                );
                // Parse json_extra column for identifications: "NAME=min..max;NAME=min..max"
                String extra = rs.getString("json_extra");
                if (extra != null && !extra.isEmpty()) {
                    for (String part : extra.split(";")) {
                        String[] kv = part.split("=", 2);
                        if (kv.length != 2) continue;
                        String[] range = kv[1].split("\\.\\.", 2);
                        try {
                            ItemEnums.Identification idEnum = ItemEnums.Identification.valueOf(kv[0].trim());
                            int mn = Integer.parseInt(range[0].trim());
                            int mx = range.length > 1 ? Integer.parseInt(range[1].trim()) : mn;
                            t.addId(idEnum, mn, mx);
                        } catch (IllegalArgumentException ex) {
                            plugin.getLogger().warning("Item '" + t.getId() + "' invalid identification: " + part);
                        }
                    }
                }
                templates.put(t.getId(), t);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        plugin.getLogger().info("Loaded " + templates.size() + " items.");
    }

    public ItemTemplate get(String id) { return templates.get(id); }
    public ItemFactory getFactory() { return factory; }
    
    // Test data seeder
    public void seedTestData() {
        if (!templates.isEmpty()) return;
        ItemTemplate t = new ItemTemplate("test_sword", "Oak Wood Spear", ItemEnums.ItemType.SPEAR,
            ItemEnums.Rarity.NORMAL, Material.WOODEN_SHOVEL, 0, 1, 3, 5, 0, 0, 0, 0, 0, 0, 0);
        t.addId(ItemEnums.Identification.XP_BONUS, 2, 5);
        templates.put(t.getId(), t);
    }
}
