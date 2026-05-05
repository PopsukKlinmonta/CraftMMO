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

public class WarriorClass implements MmoClass {

    @Override public String getId() { return "WARRIOR"; }
    @Override public String getDisplayName() { return "Warrior"; }
    @Override public ItemEnums.ItemType getWeaponType() { return ItemEnums.ItemType.SPEAR; }

    @Override public String getSpell1Name() { return "Bash"; }
    @Override public void castSpell1(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);
        p.getWorld().spawnParticle(Particle.EXPLOSION, p.getLocation().add(0, 1, 0), 5);
        for (Entity e : p.getNearbyEntities(4, 4, 4)) {
            if (e instanceof LivingEntity target && e != p) {
                target.damage(10.0, p);
                target.setVelocity(target.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(1.5));
            }
        }
    }

    @Override public String getSpell2Name() { return "Charge"; }
    @Override public void castSpell2(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.5f);
        Vector dir = p.getLocation().getDirection().multiply(2.0);
        dir.setY(0.2);
        p.setVelocity(dir);
        p.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, p.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
    }

    @Override public String getSpell3Name() { return "Uppercut"; }
    @Override public void castSpell3(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_IRON_GOLEM_ATTACK, 1f, 1f);
        Location loc = p.getLocation().add(p.getLocation().getDirection().multiply(2));
        p.getWorld().spawnParticle(Particle.LAVA, loc, 30, 1, 2, 1, 0.1);
        for (Entity e : p.getWorld().getNearbyEntities(loc, 3, 3, 3)) {
            if (e instanceof LivingEntity target && e != p) {
                target.damage(15.0, p);
                target.setVelocity(new Vector(0, 1.2, 0));
            }
        }
    }

    @Override public String getSpell4Name() { return "War Scream"; }
    @Override public void castSpell4(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
        p.getWorld().spawnParticle(Particle.SONIC_BOOM, p.getLocation().add(0, 2, 0), 1);
        // Buff nearby players (MVP: just heal)
        for (Entity e : p.getNearbyEntities(8, 8, 8)) {
            if (e instanceof Player ally) {
                double max = ally.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
                ally.setHealth(Math.min(max, ally.getHealth() + 10.0));
            }
        }
        double max = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
        p.setHealth(Math.min(max, p.getHealth() + 10.0));
    }
}
