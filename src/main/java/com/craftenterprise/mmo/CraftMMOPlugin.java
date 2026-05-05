package com.craftenterprise.mmo;

import com.craftenterprise.mmo.classes.ClassManager;
import com.craftenterprise.mmo.classes.SpellCaster;
import com.craftenterprise.mmo.command.MmoCommand;
import com.craftenterprise.mmo.core.FoliaScheduler;
import com.craftenterprise.mmo.core.Messages;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.currency.EmeraldEconomy;
import com.craftenterprise.mmo.item.ItemRegistry;
import com.craftenterprise.mmo.mob.MobManager;
import com.craftenterprise.mmo.profile.ProfileManager;
import com.craftenterprise.mmo.region.RegionManager;
import com.craftenterprise.mmo.storage.Database;
import com.craftenterprise.mmo.storage.YamlImporter;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CraftMMOPlugin extends JavaPlugin {

    private static CraftMMOPlugin instance;
    private ServiceRegistry services;

    public static CraftMMOPlugin get() { return instance; }
    public ServiceRegistry services() { return services; }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        getLogger().info("Booting CraftMMO " + getDescription().getVersion() + "...");

        try {
            services = new ServiceRegistry();
            services.register(this);
            services.register(new FoliaScheduler(this));
            services.register(new Messages(this));

            // Storage
            Database db = new Database(this);
            db.init();
            services.register(db);

            // YAML → SQLite importer (must run before in-memory registries load)
            services.register(new YamlImporter(this));

            // Domain managers
            services.register(new ProfileManager(this));
            services.register(new EmeraldEconomy(this));
            services.register(new RegionManager(this));
            services.register(new ItemRegistry(this));
            services.register(new MobManager(this));
            services.register(new ClassManager(this));
            services.register(new SpellCaster(this));

            services.startAll();

            // Commands
            PluginCommand cmd = getCommand("mmo");
            if (cmd != null) {
                MmoCommand handler = new MmoCommand(this);
                cmd.setExecutor(handler);
                cmd.setTabCompleter(handler);
            }

            getLogger().info("CraftMMO ready.");
        } catch (Throwable t) {
            getLogger().severe("CraftMMO failed to enable: " + t.getMessage());
            t.printStackTrace();
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (services != null) {
            try { services.stopAll(); } catch (Throwable t) { t.printStackTrace(); }
        }
        instance = null;
        getLogger().info("CraftMMO stopped.");
    }
}
