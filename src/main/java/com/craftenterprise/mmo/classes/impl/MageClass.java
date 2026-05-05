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

public class MageClass implements MmoClass {
    @Override public String getId() { return "MAGE"; }
    @Override public String getDisplayName() { return "Mage"; }
    @Override public ItemEnums.ItemType getWeaponType() { return ItemEnums.ItemType.WAND; }

    @Override public String getSpell1Name() { return "Heal"; }
    @Override public void castSpell1(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.5f);
        p.getWorld().spawnParticle(Particle.HEART, p.getLocation().add(0, 2, 0), 10, 0.5, 0.5, 0.5, 0.1);
        double max = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
        p.setHealth(Math.min(max, p.getHealth() + 15.0));
        for (Entity e : p.getNearbyEntities(5, 5, 5)) {
            if (e instanceof Player ally) {
                double aMax = ally.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
                ally.setHealth(Math.min(aMax, ally.getHealth() + 10.0));
            }
        }
    }

    @Override public String getSpell2Name() { return "Teleport"; }
    @Override public void castSpell2(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
        Location target = p.getLocation().add(p.getLocation().getDirection().multiply(8));
        // Ensure not teleporting into solid blocks (MVP check)
        if (target.getBlock().isSolid()) {
            target = p.getLocation().add(p.getLocation().getDirection().multiply(4));
        }
        p.teleport(target);
        p.getWorld().spawnParticle(Particle.PORTAL, p.getLocation(), 30, 0.5, 1, 0.5, 0.1);
    }

    @Override public String getSpell3Name() { return "Meteor"; }
    @Override public void castSpell3(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_GHAST_SHOOT, 1f, 0.5f);
        Location target = p.getTargetBlock(null, 15).getLocation();
        p.getWorld().spawnParticle(Particle.FLAME, target, 50, 2, 2, 2, 0.1);
        p.getWorld().spawnParticle(Particle.EXPLOSION, target, 2);
        for (Entity e : p.getWorld().getNearbyEntities(target, 4, 4, 4)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(20.0, p);
                le.setFireTicks(100);
            }
        }
    }

    @Override public String getSpell4Name() { return "Ice Snake"; }
    @Override public void castSpell4(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 1f);
        Vector dir = p.getLocation().getDirection().normalize();
        Location loc = p.getLocation().clone().add(0, 0.1, 0);
        for (int i = 0; i < 12; i++) {
            loc.add(dir);
            p.getWorld().spawnParticle(Particle.SNOWFLAKE, loc, 5, 0.2, 0.2, 0.2, 0.05);
            for (Entity e : p.getWorld().getNearbyEntities(loc, 1.5, 1.5, 1.5)) {
                if (e instanceof LivingEntity le && e != p) {
                    le.damage(12.0, p);
                    le.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.SLOWNESS, 60, 2));
                }
            }
        }
    }
}
