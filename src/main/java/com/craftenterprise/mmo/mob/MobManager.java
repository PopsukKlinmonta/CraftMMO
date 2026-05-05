package com.craftenterprise.mmo.mob;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.Messages;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.currency.EmeraldEconomy;
import com.craftenterprise.mmo.profile.ExpManager;
import com.craftenterprise.mmo.profile.ProfileManager;
import com.craftenterprise.mmo.storage.Database;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MobManager implements ServiceRegistry.Service, Listener {

    private final CraftMMOPlugin plugin;
    private final Map<String, MobTemplate> templates = new ConcurrentHashMap<>();
    private final NamespacedKey keyId;
    private ExpManager expManager;

    public MobManager(CraftMMOPlugin plugin) {
        this.plugin = plugin;
        this.keyId = new NamespacedKey(plugin, "mmo_mob_id");
    }

    @Override
    public void start() {
        this.expManager = new ExpManager(plugin);
        loadAll();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void loadAll() {
        templates.clear();
        Database db = plugin.services().get(Database.class);
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("SELECT * FROM mob_templates");
             ResultSet rs = s.executeQuery()) {
            while (rs.next()) {
                Material mat = null;
                if (rs.getString("helmet_material") != null) {
                    mat = Material.matchMaterial(rs.getString("helmet_material"));
                }
                MobTemplate t = new MobTemplate(
                    rs.getString("id"),
                    rs.getString("name"),
                    org.bukkit.entity.EntityType.valueOf(rs.getString("entity_type")),
                    rs.getInt("level"),
                    rs.getDouble("health"),
                    rs.getDouble("damage"),
                    rs.getDouble("defense"),
                    rs.getInt("xp_reward"),
                    rs.getInt("em_reward"),
                    mat,
                    rs.getInt("helmet_cmd")
                );
                templates.put(t.getId(), t);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        
        // Seed test data if empty
        if (templates.isEmpty()) {
            MobTemplate t = new MobTemplate("goblin", "Goblin", org.bukkit.entity.EntityType.ZOMBIE,
                1, 20.0, 5.0, 0.0, 10, 2, Material.LEATHER_HELMET, 0);
            templates.put(t.getId(), t);
        }
        
        plugin.getLogger().info("Loaded " + templates.size() + " mobs.");
    }

    public Entity spawn(MobTemplate t, Location loc) {
        // Must be called on region thread
        Entity e = loc.getWorld().spawnEntity(loc, t.getEntityType());
        e.getPersistentDataContainer().set(keyId, PersistentDataType.STRING, t.getId());
        
        Messages msg = plugin.services().get(Messages.class);
        Component name = msg.parse("<gray>[Lv. " + t.getLevel() + "]</gray> <red>" + t.getName() + "</red>");
        e.customName(name);
        e.setCustomNameVisible(true);

        if (e instanceof LivingEntity le) {
            le.getAttribute(Attribute.MAX_HEALTH).setBaseValue(t.getHealth());
            le.setHealth(t.getHealth());
            
            if (t.getHelmetMaterial() != null) {
                ItemStack helm = new ItemStack(t.getHelmetMaterial());
                if (t.getHelmetCmd() > 0) {
                    ItemMeta meta = helm.getItemMeta();
                    meta.setCustomModelData(t.getHelmetCmd());
                    helm.setItemMeta(meta);
                }
                le.getEquipment().setHelmet(helm);
            }
        }
        
        // If it's an armor stand, configure it for visual-only or stationary mob
        if (e instanceof ArmorStand as) {
            as.setBasePlate(false);
            as.setArms(true);
        }
        
        return e;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof LivingEntity target) {
            String id = target.getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
            if (id != null) {
                MobTemplate t = templates.get(id);
                if (t != null) {
                    // Apply custom defense mitigation (MVP: flat reduction)
                    double dmg = Math.max(1.0, e.getDamage() - t.getDefense());
                    e.setDamage(dmg);
                }
            }
        }
        
        if (e.getDamager() instanceof Player p) {
            // Apply player custom weapon damage
            // MVP: We rely on base vanilla damage + custom spell damage for now
        } else if (e.getDamager() instanceof LivingEntity attacker) {
            String id = attacker.getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
            if (id != null) {
                MobTemplate t = templates.get(id);
                if (t != null) {
                    e.setDamage(t.getDamage());
                }
            }
        }
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        String id = e.getEntity().getPersistentDataContainer().get(keyId, PersistentDataType.STRING);
        if (id == null) return;
        
        MobTemplate t = templates.get(id);
        if (t == null) return;

        e.getDrops().clear();
        e.setDroppedExp(0);

        Player killer = e.getEntity().getKiller();
        if (killer != null) {
            // Give XP
            ProfileManager pm = plugin.services().get(ProfileManager.class);
            expManager.addXp(killer, pm.get(killer.getUniqueId()), t.getXpReward());
            
            // Give Emeralds (Physical drop for WynnCraft feel)
            if (t.getEmReward() > 0) {
                EmeraldEconomy eco = plugin.services().get(EmeraldEconomy.class);
                eco.givePhysicalBalance(killer, t.getEmReward());
            }
        }
    }
}
