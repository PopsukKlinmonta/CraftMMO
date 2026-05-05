package com.craftenterprise.mmo.storage;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.ServiceRegistry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Locale;

/**
 * Imports human-friendly YAML files (items.yml, mobs.yml, regions.yml) from the
 * plugin data folder into the SQLite database via UPSERT. Runs at startup BEFORE
 * the in-memory registries (ItemRegistry, MobManager, RegionManager) so they will
 * pick the freshly-imported rows on their first SELECT.
 *
 * If a YAML file is missing on disk, the default packaged resource is copied first
 * (mirrors {@link org.bukkit.plugin.java.JavaPlugin#saveDefaultConfig()} behaviour).
 *
 * Re-importing is idempotent: rows are upserted by primary key (id / name).
 */
public final class YamlImporter implements ServiceRegistry.Service {

    private final CraftMMOPlugin plugin;

    public YamlImporter(CraftMMOPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void start() throws Exception {
        ensureFile("items.yml");
        ensureFile("mobs.yml");
        ensureFile("regions.yml");

        int items = importItems(new File(plugin.getDataFolder(), "items.yml"));
        int mobs = importMobs(new File(plugin.getDataFolder(), "mobs.yml"));
        int regions = importRegions(new File(plugin.getDataFolder(), "regions.yml"));

        plugin.getLogger().info("YAML import complete: " + items + " items, "
                + mobs + " mobs, " + regions + " regions upserted into DB.");
    }

    /** Public so /mmo reload can call it before re-loading the in-memory registries. */
    public void importAll() {
        try { start(); } catch (Exception e) { e.printStackTrace(); }
    }

    private void ensureFile(String resourceName) throws IOException {
        File out = new File(plugin.getDataFolder(), resourceName);
        if (out.exists()) return;
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        try (InputStream in = plugin.getResource(resourceName)) {
            if (in == null) {
                plugin.getLogger().warning("Default resource not found: " + resourceName + " (will be empty).");
                Files.write(out.toPath(), new byte[0]);
                return;
            }
            Files.copy(in, out.toPath());
            plugin.getLogger().info("Wrote default " + resourceName + " to plugin data folder.");
        }
    }

    // ------------------------------------------------------------------
    // ITEMS
    // ------------------------------------------------------------------
    private int importItems(File f) {
        if (!f.exists() || f.length() == 0) return 0;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        ConfigurationSection root = y.getConfigurationSection("items");
        if (root == null) return 0;

        Database db = plugin.services().get(Database.class);
        int count = 0;
        String sql = """
                INSERT INTO item_templates (id, name, type, rarity, material, custom_model_data,
                    min_level, base_dmg_min, base_dmg_max, base_def, base_hp,
                    req_str, req_dex, req_int, req_def, req_agi, json_extra)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                ON CONFLICT(id) DO UPDATE SET
                  name=excluded.name, type=excluded.type, rarity=excluded.rarity,
                  material=excluded.material, custom_model_data=excluded.custom_model_data,
                  min_level=excluded.min_level,
                  base_dmg_min=excluded.base_dmg_min, base_dmg_max=excluded.base_dmg_max,
                  base_def=excluded.base_def, base_hp=excluded.base_hp,
                  req_str=excluded.req_str, req_dex=excluded.req_dex, req_int=excluded.req_int,
                  req_def=excluded.req_def, req_agi=excluded.req_agi,
                  json_extra=excluded.json_extra
                """;

        try (Connection c = db.conn(); PreparedStatement s = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            for (String id : root.getKeys(false)) {
                ConfigurationSection sec = root.getConfigurationSection(id);
                if (sec == null) continue;

                s.setString(1, id);
                s.setString(2, sec.getString("name", id));
                s.setString(3, sec.getString("type", "WAND").toUpperCase(Locale.ROOT));
                s.setString(4, sec.getString("rarity", "NORMAL").toUpperCase(Locale.ROOT));
                s.setString(5, sec.getString("material", "WOODEN_SWORD").toUpperCase(Locale.ROOT));
                s.setInt(6, sec.getInt("custom-model-data", 0));
                s.setInt(7, sec.getInt("min-level", 1));

                ConfigurationSection base = sec.getConfigurationSection("base");
                int dmgMin = 0, dmgMax = 0, def = 0, hp = 0;
                if (base != null) {
                    dmgMin = base.getInt("damage-min", 0);
                    dmgMax = base.getInt("damage-max", 0);
                    def = base.getInt("defense", 0);
                    hp = base.getInt("health", 0);
                }
                s.setInt(8, dmgMin);
                s.setInt(9, dmgMax);
                s.setInt(10, def);
                s.setInt(11, hp);

                ConfigurationSection req = sec.getConfigurationSection("requirements");
                int rStr = 0, rDex = 0, rInt = 0, rDef = 0, rAgi = 0;
                if (req != null) {
                    rStr = req.getInt("str", 0);
                    rDex = req.getInt("dex", 0);
                    rInt = req.getInt("int", 0);
                    rDef = req.getInt("def", 0);
                    rAgi = req.getInt("agi", 0);
                }
                s.setInt(12, rStr);
                s.setInt(13, rDex);
                s.setInt(14, rInt);
                s.setInt(15, rDef);
                s.setInt(16, rAgi);

                // Encode identifications block as a tiny JSON-ish string for now.
                // Each entry: NAME=min..max separated by ;
                ConfigurationSection ids = sec.getConfigurationSection("identifications");
                StringBuilder json = new StringBuilder();
                if (ids != null) {
                    for (String key : ids.getKeys(false)) {
                        ConfigurationSection r = ids.getConfigurationSection(key);
                        int mn, mx;
                        if (r != null) {
                            mn = r.getInt("min", 0);
                            mx = r.getInt("max", mn);
                        } else {
                            // Allow shorthand:  XP_BONUS: 5   or   XP_BONUS: [3, 7]
                            Object raw = ids.get(key);
                            if (raw instanceof Number n) {
                                mn = mx = n.intValue();
                            } else if (raw instanceof java.util.List<?> list && list.size() == 2
                                       && list.get(0) instanceof Number a && list.get(1) instanceof Number b) {
                                mn = a.intValue();
                                mx = b.intValue();
                            } else {
                                continue;
                            }
                        }
                        if (json.length() > 0) json.append(';');
                        json.append(key.toUpperCase(Locale.ROOT)).append('=').append(mn).append("..").append(mx);
                    }
                }
                s.setString(17, json.length() == 0 ? null : json.toString());

                s.addBatch();
                count++;
            }
            s.executeBatch();
            c.commit();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to import items.yml: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }

    // ------------------------------------------------------------------
    // MOBS
    // ------------------------------------------------------------------
    private int importMobs(File f) {
        if (!f.exists() || f.length() == 0) return 0;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        ConfigurationSection root = y.getConfigurationSection("mobs");
        if (root == null) return 0;

        Database db = plugin.services().get(Database.class);
        int count = 0;
        String sql = """
                INSERT INTO mob_templates (id, name, entity_type, level, health, damage, defense,
                    xp_reward, em_reward, helmet_material, helmet_cmd, json_extra)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                ON CONFLICT(id) DO UPDATE SET
                  name=excluded.name, entity_type=excluded.entity_type, level=excluded.level,
                  health=excluded.health, damage=excluded.damage, defense=excluded.defense,
                  xp_reward=excluded.xp_reward, em_reward=excluded.em_reward,
                  helmet_material=excluded.helmet_material, helmet_cmd=excluded.helmet_cmd,
                  json_extra=excluded.json_extra
                """;

        try (Connection c = db.conn(); PreparedStatement s = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            for (String id : root.getKeys(false)) {
                ConfigurationSection sec = root.getConfigurationSection(id);
                if (sec == null) continue;

                s.setString(1, id);
                s.setString(2, sec.getString("name", id));
                s.setString(3, sec.getString("entity-type", "ZOMBIE").toUpperCase(Locale.ROOT));
                s.setInt(4, sec.getInt("level", 1));
                s.setDouble(5, sec.getDouble("health", 20.0));
                s.setDouble(6, sec.getDouble("damage", 2.0));
                s.setDouble(7, sec.getDouble("defense", 0.0));
                s.setInt(8, sec.getInt("xp-reward", 5));
                s.setInt(9, sec.getInt("emerald-reward", 1));

                String helm = sec.getString("helmet");
                if (helm != null) s.setString(10, helm.toUpperCase(Locale.ROOT));
                else s.setNull(10, java.sql.Types.VARCHAR);
                s.setInt(11, sec.getInt("helmet-cmd", 0));
                s.setString(12, null);

                s.addBatch();
                count++;
            }
            s.executeBatch();
            c.commit();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to import mobs.yml: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }

    // ------------------------------------------------------------------
    // REGIONS
    // ------------------------------------------------------------------
    private int importRegions(File f) {
        if (!f.exists() || f.length() == 0) return 0;
        YamlConfiguration y = YamlConfiguration.loadConfiguration(f);
        ConfigurationSection root = y.getConfigurationSection("regions");
        if (root == null) return 0;

        Database db = plugin.services().get(Database.class);
        int count = 0;
        String sql = """
                INSERT INTO regions (name, world, min_x, min_y, min_z, max_x, max_y, max_z,
                    min_level, max_level, title, subtitle, music)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
                ON CONFLICT(name) DO UPDATE SET
                  world=excluded.world, min_x=excluded.min_x, min_y=excluded.min_y, min_z=excluded.min_z,
                  max_x=excluded.max_x, max_y=excluded.max_y, max_z=excluded.max_z,
                  min_level=excluded.min_level, max_level=excluded.max_level,
                  title=excluded.title, subtitle=excluded.subtitle, music=excluded.music
                """;

        try (Connection c = db.conn(); PreparedStatement s = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            for (String name : root.getKeys(false)) {
                ConfigurationSection sec = root.getConfigurationSection(name);
                if (sec == null) continue;

                ConfigurationSection min = sec.getConfigurationSection("min");
                ConfigurationSection max = sec.getConfigurationSection("max");
                if (min == null || max == null) {
                    plugin.getLogger().warning("Region '" + name + "' missing min/max bounds, skipped.");
                    continue;
                }

                s.setString(1, name);
                s.setString(2, sec.getString("world", "world"));
                s.setInt(3, min.getInt("x"));
                s.setInt(4, min.getInt("y"));
                s.setInt(5, min.getInt("z"));
                s.setInt(6, max.getInt("x"));
                s.setInt(7, max.getInt("y"));
                s.setInt(8, max.getInt("z"));
                s.setInt(9, sec.getInt("min-level", 1));
                s.setInt(10, sec.getInt("max-level", 110));
                s.setString(11, sec.getString("title"));
                s.setString(12, sec.getString("subtitle"));
                s.setString(13, sec.getString("music"));

                s.addBatch();
                count++;
            }
            s.executeBatch();
            c.commit();
            c.setAutoCommit(true);
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to import regions.yml: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }
}
