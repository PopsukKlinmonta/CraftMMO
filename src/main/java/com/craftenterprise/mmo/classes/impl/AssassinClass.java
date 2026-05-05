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

public class AssassinClass implements MmoClass {
    @Override public String getId() { return "ASSASSIN"; }
    @Override public String getDisplayName() { return "Assassin"; }
    @Override public ItemEnums.ItemType getWeaponType() { return ItemEnums.ItemType.DAGGER; }

    @Override public String getSpell1Name() { return "Spin Attack"; }
    @Override public void castSpell1(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1f);
        Location center = p.getLocation();
        p.getWorld().spawnParticle(Particle.SWEEP_ATTACK, center.clone().add(0, 1, 0), 10, 1.5, 0.5, 1.5, 0);
        for (Entity e : p.getNearbyEntities(3, 2, 3)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(12.0, p);
            }
        }
    }

    @Override public String getSpell2Name() { return "Vanish"; }
    @Override public void castSpell2(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ILLUSIONER_MIRROR_MOVE, 1f, 1f);
        p.getWorld().spawnParticle(Particle.SQUID_INK, p.getLocation(), 30, 0.5, 1, 0.5, 0.1);
        Vector dir = p.getLocation().getDirection().multiply(1.5);
        dir.setY(0.5);
        p.setVelocity(dir);
        p.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.INVISIBILITY, 100, 0));
    }

    @Override public String getSpell3Name() { return "Multihit"; }
    @Override public void castSpell3(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1f, 1.5f);
        Location loc = p.getLocation().add(p.getLocation().getDirection().multiply(1.5));
        p.getWorld().spawnParticle(Particle.ENCHANTED_HIT, loc, 20, 0.5, 0.5, 0.5, 0.1);
        for (Entity e : p.getWorld().getNearbyEntities(loc, 2, 2, 2)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(18.0, p);
                le.setVelocity(p.getLocation().getDirection().multiply(0.5).setY(0.2));
            }
        }
    }

    @Override public String getSpell4Name() { return "Smoke Bomb"; }
    @Override public void castSpell4(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXTINGUISH_FIRE, 1f, 0.5f);
        Location target = p.getTargetBlock(null, 10).getLocation();
        p.getWorld().spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, target, 50, 2, 2, 2, 0.05);
        for (Entity e : p.getWorld().getNearbyEntities(target, 3, 3, 3)) {
            if (e instanceof LivingEntity le && e != p) {
                le.damage(10.0, p);
                le.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS, 60, 0));
            }
        }
    }
}
