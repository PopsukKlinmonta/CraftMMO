package com.craftenterprise.mmo.currency;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.storage.Database;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class EmeraldEconomy implements ServiceRegistry.Service {

    private final CraftMMOPlugin plugin;
    private Database db;

    public EmeraldEconomy(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        this.db = plugin.services().get(Database.class);
    }

    public long getBalance(UUID uuid) {
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("SELECT emeralds FROM currency WHERE uuid = ?")) {
            s.setString(1, uuid.toString());
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public void setBalance(UUID uuid, long amount) {
        try (Connection c = db.conn();
             PreparedStatement s = c.prepareStatement("""
                 INSERT INTO currency (uuid, emeralds) VALUES (?, ?)
                 ON CONFLICT(uuid) DO UPDATE SET emeralds=excluded.emeralds
                 """)) {
            s.setString(1, uuid.toString());
            s.setLong(2, amount);
            s.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void addBalance(UUID uuid, long amount) {
        setBalance(uuid, getBalance(uuid) + amount);
    }

    public boolean takeBalance(UUID uuid, long amount) {
        long bal = getBalance(uuid);
        if (bal < amount) return false;
        setBalance(uuid, bal - amount);
        return true;
    }

    /** Counts physical emeralds in inventory */
    public long getPhysicalBalance(Player player) {
        long total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item == null) continue;
            if (item.getType() == Material.EMERALD) total += item.getAmount();
            else if (item.getType() == Material.EMERALD_BLOCK) total += (long) item.getAmount() * 64;
        }
        return total;
    }

    /** Takes physical emeralds from inventory */
    public boolean takePhysicalBalance(Player player, long amount) {
        if (getPhysicalBalance(player) < amount) return false;
        long needed = amount;
        
        // Take blocks first
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && needed > 0; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == Material.EMERALD_BLOCK) {
                long val = 64;
                while (item.getAmount() > 0 && needed >= val) {
                    item.setAmount(item.getAmount() - 1);
                    needed -= val;
                }
            }
        }
        // Take singles
        for (int i = 0; i < contents.length && needed > 0; i++) {
            ItemStack item = contents[i];
            if (item != null && item.getType() == Material.EMERALD) {
                while (item.getAmount() > 0 && needed > 0) {
                    item.setAmount(item.getAmount() - 1);
                    needed--;
                }
            }
        }
        // If we over-took (because we took a block for a small amount), give change
        if (needed < 0) {
            long change = -needed;
            givePhysicalBalance(player, change);
        }
        return true;
    }

    public void givePhysicalBalance(Player player, long amount) {
        long blocks = amount / 64;
        long singles = amount % 64;
        
        if (blocks > 0) {
            player.getInventory().addItem(new ItemStack(Material.EMERALD_BLOCK, (int) blocks))
                  .values().forEach(i -> player.getWorld().dropItem(player.getLocation(), i));
        }
        if (singles > 0) {
            player.getInventory().addItem(new ItemStack(Material.EMERALD, (int) singles))
                  .values().forEach(i -> player.getWorld().dropItem(player.getLocation(), i));
        }
    }
}
