package com.craftenterprise.mmo.region;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.Messages;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.storage.Database;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class RegionManager implements ServiceRegistry.Service, Listener {

    private final CraftMMOPlugin plugin;
    private final List<Region> regions = new CopyOnWriteArrayList<>();
    private final Map<UUID, Region> playerRegions = new ConcurrentHashMap<>();

    public RegionManager(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        loadAll();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public void loadAll() {
        regions.clear();
        Database db = plugin.services().get(Database.class);
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("SELECT * FROM regions");
             ResultSet rs = s.executeQuery()) {
            while (rs.next()) {
                regions.add(new Region(
                    rs.getString("name"),
                    rs.getString("world"),
                    rs.getInt("min_x"), rs.getInt("min_y"), rs.getInt("min_z"),
                    rs.getInt("max_x"), rs.getInt("max_y"), rs.getInt("max_z"),
                    rs.getInt("min_level"), rs.getInt("max_level"),
                    rs.getString("title"), rs.getString("subtitle"), rs.getString("music")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        plugin.getLogger().info("Loaded " + regions.size() + " regions.");
    }

    public void addRegion(Region r) {
        Database db = plugin.services().get(Database.class);
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("""
                 INSERT INTO regions (name, world, min_x, min_y, min_z, max_x, max_y, max_z, min_level, max_level, title, subtitle, music)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                 ON CONFLICT(name) DO UPDATE SET
                   world=excluded.world, min_x=excluded.min_x, min_y=excluded.min_y, min_z=excluded.min_z,
                   max_x=excluded.max_x, max_y=excluded.max_y, max_z=excluded.max_z,
                   min_level=excluded.min_level, max_level=excluded.max_level,
                   title=excluded.title, subtitle=excluded.subtitle, music=excluded.music
                 """)) {
            s.setString(1, r.getName());
            s.setString(2, r.getWorld());
            s.setInt(3, r.getMinX()); s.setInt(4, r.getMinY()); s.setInt(5, r.getMinZ());
            s.setInt(6, r.getMaxX()); s.setInt(7, r.getMaxY()); s.setInt(8, r.getMaxZ());
            s.setInt(9, r.getMinLevel()); s.setInt(10, r.getMaxLevel());
            s.setString(11, r.getTitle()); s.setString(12, r.getSubtitle()); s.setString(13, r.getMusic());
            s.executeUpdate();
            regions.removeIf(old -> old.getName().equals(r.getName()));
            regions.add(r);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Region getRegionAt(Location loc) {
        for (Region r : regions) {
            if (r.contains(loc)) return r;
        }
        return null;
    }

    public List<Region> getRegionsAt(Location loc) {
        List<Region> list = new ArrayList<>();
        for (Region r : regions) {
            if (r.contains(loc)) list.add(r);
        }
        return list;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (!e.hasChangedBlock()) return;
        Player p = e.getPlayer();
        Region current = getRegionAt(e.getTo());
        Region previous = playerRegions.get(p.getUniqueId());

        if (current != previous) {
            if (current != null) {
                playerRegions.put(p.getUniqueId(), current);
                Messages msg = plugin.services().get(Messages.class);
                if (current.getTitle() != null && plugin.getConfig().getBoolean("region.show-title-on-enter", true)) {
                    p.sendTitle(
                        msg.parse(current.getTitle()).toString(), // Simple string fallback for now, MiniMessage title API is better but needs Audience
                        current.getSubtitle() != null ? msg.parse(current.getSubtitle()).toString() : "",
                        10, 70, 20
                    );
                    // Better approach with Adventure Audience:
                    p.showTitle(net.kyori.adventure.title.Title.title(
                        msg.parse(current.getTitle()),
                        current.getSubtitle() != null ? msg.parse(current.getSubtitle()) : net.kyori.adventure.text.Component.empty()
                    ));
                }
                // TODO: ambient music via packet or playsound
            } else {
                playerRegions.remove(p.getUniqueId());
            }
        }
    }
}
