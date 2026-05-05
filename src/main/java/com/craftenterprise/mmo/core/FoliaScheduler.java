package com.craftenterprise.mmo.core;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Folia-aware scheduler facade. Falls back to Bukkit scheduler on Paper.
 * On Folia we must use the region scheduler when touching world data, the
 * entity scheduler for entity-specific work, and the global scheduler for
 * global state (only).
 */
public final class FoliaScheduler implements ServiceRegistry.Service {

    private final Plugin plugin;
    private final boolean folia;

    public FoliaScheduler(Plugin plugin) {
        this.plugin = plugin;
        boolean f;
        try { Class.forName("io.papermc.paper.threadedregions.RegionizedServer"); f = true; }
        catch (ClassNotFoundException e) { f = false; }
        this.folia = f;
    }

    public boolean isFolia() { return folia; }

    /* --- region (location-based) --- */

    public void runRegion(Location loc, Runnable r) {
        if (folia) {
            plugin.getServer().getRegionScheduler().run(plugin, loc, t -> r.run());
        } else {
            plugin.getServer().getScheduler().runTask(plugin, r);
        }
    }

    public void runRegionLater(Location loc, Runnable r, long ticks) {
        if (folia) {
            plugin.getServer().getRegionScheduler().runDelayed(plugin, loc, t -> r.run(), Math.max(1, ticks));
        } else {
            plugin.getServer().getScheduler().runTaskLater(plugin, r, ticks);
        }
    }

    public void runRegionTimer(Location loc, Consumer<Object> tick, long delay, long period) {
        if (folia) {
            plugin.getServer().getRegionScheduler().runAtFixedRate(plugin, loc,
                    t -> tick.accept(t), Math.max(1, delay), Math.max(1, period));
        } else {
            plugin.getServer().getScheduler().runTaskTimer(plugin, () -> tick.accept(null), delay, period);
        }
    }

    /* --- entity --- */

    public void runEntity(Entity entity, Runnable r) {
        if (folia) {
            entity.getScheduler().run(plugin, t -> r.run(), null);
        } else {
            plugin.getServer().getScheduler().runTask(plugin, r);
        }
    }

    public void runEntityLater(Entity entity, Runnable r, long ticks) {
        if (folia) {
            entity.getScheduler().runDelayed(plugin, t -> r.run(), null, Math.max(1, ticks));
        } else {
            plugin.getServer().getScheduler().runTaskLater(plugin, r, ticks);
        }
    }

    public void runEntityTimer(Entity entity, Runnable r, long delay, long period) {
        if (folia) {
            entity.getScheduler().runAtFixedRate(plugin, t -> r.run(), null, Math.max(1, delay), Math.max(1, period));
        } else {
            plugin.getServer().getScheduler().runTaskTimer(plugin, r, delay, period);
        }
    }

    /* --- async --- */

    public void runAsync(Runnable r) {
        if (folia) {
            plugin.getServer().getAsyncScheduler().runNow(plugin, t -> r.run());
        } else {
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, r);
        }
    }

    public void runAsyncLater(Runnable r, long delayMs) {
        if (folia) {
            plugin.getServer().getAsyncScheduler().runDelayed(plugin, t -> r.run(), Math.max(1, delayMs), TimeUnit.MILLISECONDS);
        } else {
            long ticks = Math.max(1, delayMs / 50);
            plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, r, ticks);
        }
    }

    /* --- global --- */

    public void runGlobal(Runnable r) {
        if (folia) {
            plugin.getServer().getGlobalRegionScheduler().run(plugin, t -> r.run());
        } else {
            plugin.getServer().getScheduler().runTask(plugin, r);
        }
    }

    public void runGlobalTimer(Runnable r, long delay, long period) {
        if (folia) {
            plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(plugin,
                    t -> r.run(), Math.max(1, delay), Math.max(1, period));
        } else {
            plugin.getServer().getScheduler().runTaskTimer(plugin, r, delay, period);
        }
    }
}
