package com.craftenterprise.mmo.profile;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.FoliaScheduler;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.storage.Database;
import com.craftenterprise.mmo.storage.dao.ProfileDao;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileManager implements ServiceRegistry.Service, Listener {

    private final CraftMMOPlugin plugin;
    private final Map<UUID, PlayerProfile> cache = new ConcurrentHashMap<>();
    private ProfileDao dao;
    private FoliaScheduler sched;

    public ProfileManager(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        this.dao = new ProfileDao(plugin.services().get(Database.class));
        this.sched = plugin.services().get(FoliaScheduler.class);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        
        // Auto-save task
        sched.runGlobalTimer(this::saveAll, 6000, 6000); // 5 mins
    }

    @Override
    public void stop() {
        saveAll();
    }

    public PlayerProfile get(UUID uuid) { return cache.get(uuid); }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        try {
            PlayerProfile p = dao.load(e.getUniqueId(), e.getName());
            cache.put(p.getUuid(), p);
        } catch (Exception ex) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "Failed to load MMO profile: " + ex.getMessage());
            plugin.getLogger().severe("Failed to load profile for " + e.getName());
            ex.printStackTrace();
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        PlayerProfile p = cache.get(e.getPlayer().getUniqueId());
        if (p != null) {
            p.setLastSeen(System.currentTimeMillis());
            if (p.getPlayerClass() == null) {
                // TODO: prompt class selection
                e.getPlayer().sendMessage("Welcome! Please select a class with /mmo class");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        PlayerProfile p = cache.remove(e.getPlayer().getUniqueId());
        if (p != null) {
            p.setLastSeen(System.currentTimeMillis());
            sched.runAsync(() -> {
                try { dao.save(p); } catch (Exception ex) { ex.printStackTrace(); }
            });
        }
    }

    public void saveAll() {
        for (PlayerProfile p : cache.values()) {
            try { dao.save(p); } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
