package com.craftenterprise.mmo.classes.impl;

import com.craftenterprise.mmo.classes.MmoClass;
import com.craftenterprise.mmo.item.ItemEnums;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ShamanClass implements MmoClass {
    @Override public String getId() { return "SHAMAN"; }
    @Override public String getDisplayName() { return "Shaman"; }
    @Override public ItemEnums.ItemType getWeaponType() { return ItemEnums.ItemType.RELIK; }

    @Override public String getSpell1Name() { return "Totem"; }
    @Override public void castSpell1(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_WOOD_PLACE, 1f, 0.5f);
        Location target = p.getTargetBlock(null, 10).getLocation().add(0, 1, 0);
        p.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target, 30, 0.5, 1, 0.5, 0.1);
        for (Entity e : p.getWorld().getNearbyEntities(target, 4, 4, 4)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(8.0, p);
            } else if (e instanceof Player ally) {
                double max = ally.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
                ally.setHealth(Math.min(max, ally.getHealth() + 5.0));
            }
        }
    }

    @Override public String getSpell2Name() { return "Haul"; }
    @Override public void castSpell2(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1f);
        Vector dir = p.getLocation().getDirection().multiply(1.8);
        dir.setY(0.6);
        p.setVelocity(dir);
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
    }

    @Override public String getSpell3Name() { return "Aura"; }
    @Override public void castSpell3(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 1f, 1f);
        Location center = p.getLocation();
        for (int i = 0; i < 20; i++) {
            double angle = 2 * Math.PI * i / 20;
            Location loc = center.clone().add(Math.cos(angle) * 3, 0.5, Math.sin(angle) * 3);
            p.getWorld().spawnParticle(Particle.WITCH, loc, 2, 0, 0, 0, 0);
        }
        for (Entity e : p.getNearbyEntities(4, 2, 4)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(14.0, p);
            }
        }
    }

    @Override public String getSpell4Name() { return "Uproot"; }
    @Override public void castSpell4(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1f, 0.5f);
        Location target = p.getTargetBlock(null, 8).getLocation();
        p.getWorld().spawnParticle(Particle.BLOCK, target, 50, 2, 1, 2, 0.1, org.bukkit.Material.DIRT.createBlockData());
        for (Entity e : p.getWorld().getNearbyEntities(target, 3, 3, 3)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(16.0, p);
                le.setVelocity(new Vector(0, 1.0, 0));
            }
        }
    }
}
