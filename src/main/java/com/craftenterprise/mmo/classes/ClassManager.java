package com.craftenterprise.mmo.classes;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.classes.impl.*;
import com.craftenterprise.mmo.core.ServiceRegistry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClassManager implements ServiceRegistry.Service {

    private final CraftMMOPlugin plugin;
    private final Map<String, MmoClass> classes = new ConcurrentHashMap<>();

    public ClassManager(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        register(new WarriorClass());
        register(new MageClass());
        register(new ArcherClass());
        register(new AssassinClass());
        register(new ShamanClass());
        plugin.getLogger().info("Registered " + classes.size() + " MMO classes.");
    }

    private void register(MmoClass c) {
        classes.put(c.getId(), c);
    }

    public MmoClass get(String id) {
        if (id == null) return null;
        return classes.get(id.toUpperCase());
    }
}
