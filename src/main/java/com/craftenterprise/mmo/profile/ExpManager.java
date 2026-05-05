package com.craftenterprise.mmo.profile;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.Messages;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class ExpManager {

    private final CraftMMOPlugin plugin;
    private final int maxLevel;
    private final int base;
    private final double scale;
    private final double linear;
    private final int spPerLevel;

    public ExpManager(CraftMMOPlugin plugin) {
        this.plugin = plugin;
        this.maxLevel = plugin.getConfig().getInt("xp.max-level", 110);
        this.base = plugin.getConfig().getInt("xp.base", 50);
        this.scale = plugin.getConfig().getDouble("xp.scale", 10.0);
        this.linear = plugin.getConfig().getDouble("xp.linear", 100.0);
        this.spPerLevel = plugin.getConfig().getInt("levels.skill-points-per-level", 2);
    }

    public int getXpRequired(int level) {
        if (level >= maxLevel) return Integer.MAX_VALUE;
        return (int) (base + (level * level * scale) + (level * linear));
    }

    public void addXp(Player player, PlayerProfile profile, int amount) {
        if (profile.getLevel() >= maxLevel) return;

        profile.setXp(profile.getXp() + amount);
        Messages msg = plugin.services().get(Messages.class);
        msg.sendRaw(player, "<gray>+ " + amount + " XP</gray>");

        boolean leveledUp = false;
        while (profile.getLevel() < maxLevel && profile.getXp() >= getXpRequired(profile.getLevel())) {
            profile.setXp(profile.getXp() - getXpRequired(profile.getLevel()));
            profile.setLevel(profile.getLevel() + 1);
            profile.setSkillPointsTotal(profile.getSkillPointsTotal() + spPerLevel);
            leveledUp = true;
        }

        if (leveledUp) {
            msg.send(player, "<yellow>Level Up! You are now level <gold>" + profile.getLevel() + "</gold>!</yellow>");
            msg.send(player, "<gray>You have <white>" + profile.getUnspentSkillPoints() + "</white> unspent skill points.</gray>");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        }
        
        updateExpBar(player, profile);
    }

    public void updateExpBar(Player player, PlayerProfile profile) {
        player.setLevel(profile.getLevel());
        if (profile.getLevel() >= maxLevel) {
            player.setExp(1.0f);
        } else {
            float progress = (float) profile.getXp() / getXpRequired(profile.getLevel());
            player.setExp(Math.min(1.0f, Math.max(0.0f, progress)));
        }
    }
}
