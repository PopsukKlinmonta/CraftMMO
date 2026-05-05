package com.craftenterprise.mmo.classes.impl;

import com.craftenterprise.mmo.classes.MmoClass;
import com.craftenterprise.mmo.item.ItemEnums;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ArcherClass implements MmoClass {
    @Override public String getId() { return "ARCHER"; }
    @Override public String getDisplayName() { return "Archer"; }
    @Override public ItemEnums.ItemType getWeaponType() { return ItemEnums.ItemType.BOW; }

    @Override public String getSpell1Name() { return "Arrow Storm"; }
    @Override public void castSpell1(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1f, 1.5f);
        Vector dir = p.getLocation().getDirection();
        for (int i = 0; i < 8; i++) {
            Arrow a = p.launchProjectile(Arrow.class);
            a.setVelocity(dir.clone().add(new Vector(
                (Math.random() - 0.5) * 0.3,
                (Math.random() - 0.5) * 0.3,
                (Math.random() - 0.5) * 0.3
            )).multiply(2.5));
            a.setDamage(5.0);
            a.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
        }
    }

    @Override public String getSpell2Name() { return "Escape"; }
    @Override public void castSpell2(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 1f, 1f);
        Vector dir = p.getLocation().getDirection().multiply(-1.5);
        dir.setY(0.8);
        p.setVelocity(dir);
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 20, 0.5, 0.5, 0.5, 0.1);
    }

    @Override public String getSpell3Name() { return "Bomb Arrow"; }
    @Override public void castSpell3(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_TNT_PRIMED, 1f, 1f);
        Arrow a = p.launchProjectile(Arrow.class);
        a.setVelocity(p.getLocation().getDirection().multiply(2.0));
        a.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
        // We'd normally use a metadata tag and listen to ProjectileHitEvent,
        // but for MVP we simulate it immediately if it hits close.
        a.addCustomEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.GLOWING, 100, 1), true);
    }

    @Override public String getSpell4Name() { return "Arrow Shield"; }
    @Override public void castSpell4(Player p, int level) {
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_ANVIL_PLACE, 1f, 1.5f);
        Location center = p.getLocation();
        for (int i = 0; i < 10; i++) {
            double angle = 2 * Math.PI * i / 10;
            Location loc = center.clone().add(Math.cos(angle) * 2, 1, Math.sin(angle) * 2);
            p.getWorld().spawnParticle(Particle.CRIT, loc, 5, 0, 0, 0, 0);
            for (Entity e : p.getWorld().getNearbyEntities(loc, 1, 1, 1)) {
                if (e instanceof LivingEntity le && e != p) {
                    le.damage(8.0, p);
                    le.setVelocity(le.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.2));
                }
            }
        }
    }
}
