package com.craftenterprise.mmo.command;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.classes.ClassManager;
import com.craftenterprise.mmo.classes.MmoClass;
import com.craftenterprise.mmo.core.Messages;
import com.craftenterprise.mmo.currency.EmeraldEconomy;
import com.craftenterprise.mmo.item.ItemRegistry;
import com.craftenterprise.mmo.item.ItemTemplate;
import com.craftenterprise.mmo.mob.MobManager;
import com.craftenterprise.mmo.mob.MobTemplate;
import com.craftenterprise.mmo.profile.PlayerProfile;
import com.craftenterprise.mmo.profile.ProfileManager;
import com.craftenterprise.mmo.region.Region;
import com.craftenterprise.mmo.region.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class MmoCommand implements CommandExecutor, TabCompleter {

    private static final List<String> ROOT = Arrays.asList(
            "help", "profile", "class", "skill",
            "eco", "give", "mob", "region",
            "reload"
    );
    private static final List<String> CLASSES = Arrays.asList(
            "WARRIOR", "MAGE", "ARCHER", "ASSASSIN", "SHAMAN");
    private static final List<String> SKILL_STATS = Arrays.asList(
            "str", "dex", "int", "def", "agi", "reset");
    private static final List<String> ECO_SUB = Arrays.asList(
            "balance", "give", "take", "set");
    private static final List<String> MOB_SUB = Arrays.asList("spawn", "list");
    private static final List<String> REGION_SUB = Arrays.asList("list", "info", "create", "delete");

    private final CraftMMOPlugin plugin;

    public MmoCommand(CraftMMOPlugin plugin) {
        this.plugin = plugin;
    }

    private Messages msg() {
        return plugin.services().get(Messages.class);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        try {
            return switch (sub) {
                case "help" -> { sendHelp(sender); yield true; }
                case "profile" -> handleProfile(sender, args);
                case "class" -> handleClass(sender, args);
                case "skill" -> handleSkill(sender, args);
                case "eco" -> handleEco(sender, args);
                case "give" -> handleGive(sender, args);
                case "mob" -> handleMob(sender, args);
                case "region" -> handleRegion(sender, args);
                case "reload" -> handleReload(sender);
                default -> { msg().sendErr(sender, "Unknown subcommand: " + sub); yield true; }
            };
        } catch (Throwable t) {
            msg().sendErr(sender, "Error: " + t.getMessage());
            t.printStackTrace();
            return true;
        }
    }

    // ---------------- Help ----------------
    private void sendHelp(CommandSender s) {
        Messages m = msg();
        m.sendRaw(s, "<gold><bold>CraftMMO Commands</bold></gold>");
        m.sendRaw(s, "<yellow>/mmo profile [player]</yellow> <gray>- view profile</gray>");
        m.sendRaw(s, "<yellow>/mmo class <name></yellow> <gray>- pick class (WARRIOR/MAGE/ARCHER/ASSASSIN/SHAMAN)</gray>");
        m.sendRaw(s, "<yellow>/mmo skill <stat|reset> [amount]</yellow> <gray>- spend skill points</gray>");
        m.sendRaw(s, "<yellow>/mmo eco <balance|give|take|set> [args]</yellow>");
        if (s.hasPermission("craftmmo.admin")) {
            m.sendRaw(s, "<red>Admin:</red>");
            m.sendRaw(s, "<yellow>/mmo give <player> <itemId> [amount]</yellow>");
            m.sendRaw(s, "<yellow>/mmo mob spawn <id></yellow> <gray>- spawn at your location</gray>");
            m.sendRaw(s, "<yellow>/mmo mob list</yellow>");
            m.sendRaw(s, "<yellow>/mmo region list|info|create <name> <minLv> <maxLv>|delete <name></yellow>");
            m.sendRaw(s, "<yellow>/mmo reload</yellow>");
        }
    }

    // ---------------- Profile ----------------
    private boolean handleProfile(CommandSender s, String[] a) {
        Player target = null;
        if (a.length >= 2) {
            target = Bukkit.getPlayerExact(a[1]);
            if (target == null) { msg().sendErr(s, "Player not online: " + a[1]); return true; }
        } else if (s instanceof Player p) {
            target = p;
        } else {
            msg().sendErr(s, "Usage: /mmo profile <player>");
            return true;
        }

        ProfileManager pm = plugin.services().get(ProfileManager.class);
        PlayerProfile p = pm.get(target.getUniqueId());
        if (p == null) { msg().sendErr(s, "Profile not loaded."); return true; }

        Messages m = msg();
        m.sendRaw(s, "<gold>--- " + target.getName() + " ---</gold>");
        m.sendRaw(s, "<gray>Class:</gray> <yellow>" + (p.getPlayerClass() == null ? "None" : p.getPlayerClass()) + "</yellow>");
        m.sendRaw(s, "<gray>Level:</gray> <green>" + p.getLevel() + "</green>  <gray>XP:</gray> <aqua>" + p.getXp() + "</aqua>");
        m.sendRaw(s, "<gray>Soul Points:</gray> <light_purple>" + p.getSoulPoints() + "</light_purple>");
        m.sendRaw(s, "<gray>Stats:</gray> STR " + p.getStrPoints() + " | DEX " + p.getDexPoints()
                + " | INT " + p.getIntPoints() + " | DEF " + p.getDefPoints() + " | AGI " + p.getAgiPoints());
        m.sendRaw(s, "<gray>Unspent Skill Points:</gray> <yellow>" + p.getUnspentSkillPoints() + "</yellow>");

        EmeraldEconomy eco = plugin.services().get(EmeraldEconomy.class);
        long bank = eco.getBalance(target.getUniqueId());
        m.sendRaw(s, "<gray>Bank:</gray> <green>" + bank + "</green> emeralds");
        return true;
    }

    // ---------------- Class ----------------
    private boolean handleClass(CommandSender s, String[] a) {
        if (!(s instanceof Player p)) { msg().sendErr(s, "Players only."); return true; }
        if (a.length < 2) {
            msg().sendErr(s, "Usage: /mmo class <WARRIOR|MAGE|ARCHER|ASSASSIN|SHAMAN>");
            return true;
        }
        ClassManager cm = plugin.services().get(ClassManager.class);
        MmoClass cls = cm.get(a[1]);
        if (cls == null) { msg().sendErr(s, "Unknown class: " + a[1]); return true; }

        ProfileManager pm = plugin.services().get(ProfileManager.class);
        PlayerProfile prof = pm.get(p.getUniqueId());
        if (prof == null) { msg().sendErr(s, "Profile not loaded."); return true; }

        prof.setPlayerClass(cls.getId());
        msg().sendOk(s, "Class set to <gold>" + cls.getDisplayName() + "</gold>!");
        return true;
    }

    // ---------------- Skill ----------------
    private boolean handleSkill(CommandSender s, String[] a) {
        if (!(s instanceof Player p)) { msg().sendErr(s, "Players only."); return true; }
        if (a.length < 2) {
            msg().sendErr(s, "Usage: /mmo skill <str|dex|int|def|agi|reset> [amount]");
            return true;
        }
        ProfileManager pm = plugin.services().get(ProfileManager.class);
        PlayerProfile prof = pm.get(p.getUniqueId());
        if (prof == null) { msg().sendErr(s, "Profile not loaded."); return true; }

        String stat = a[1].toLowerCase(Locale.ROOT);
        if (stat.equals("reset")) {
            prof.setStrPoints(0); prof.setDexPoints(0); prof.setIntPoints(0);
            prof.setDefPoints(0); prof.setAgiPoints(0);
            msg().sendOk(s, "Skill points reset.");
            return true;
        }

        int amount = 1;
        if (a.length >= 3) {
            try { amount = Math.max(1, Integer.parseInt(a[2])); }
            catch (NumberFormatException ex) { msg().sendErr(s, "Invalid number"); return true; }
        }
        if (prof.getUnspentSkillPoints() < amount) {
            msg().sendErr(s, "Not enough skill points (have " + prof.getUnspentSkillPoints() + ").");
            return true;
        }

        switch (stat) {
            case "str" -> prof.setStrPoints(prof.getStrPoints() + amount);
            case "dex" -> prof.setDexPoints(prof.getDexPoints() + amount);
            case "int" -> prof.setIntPoints(prof.getIntPoints() + amount);
            case "def" -> prof.setDefPoints(prof.getDefPoints() + amount);
            case "agi" -> prof.setAgiPoints(prof.getAgiPoints() + amount);
            default -> { msg().sendErr(s, "Unknown stat: " + stat); return true; }
        }
        msg().sendOk(s, "Added " + amount + " to " + stat.toUpperCase() + ".");
        return true;
    }

    // ---------------- Eco ----------------
    private boolean handleEco(CommandSender s, String[] a) {
        EmeraldEconomy eco = plugin.services().get(EmeraldEconomy.class);
        if (a.length < 2) { msg().sendErr(s, "Usage: /mmo eco <balance|give|take|set>"); return true; }

        String op = a[1].toLowerCase(Locale.ROOT);
        if (op.equals("balance")) {
            Player target = (a.length >= 3) ? Bukkit.getPlayerExact(a[2])
                    : (s instanceof Player p ? p : null);
            if (target == null) { msg().sendErr(s, "Specify a player."); return true; }
            long bal = eco.getBalance(target.getUniqueId());
            msg().sendOk(s, target.getName() + "'s balance: " + bal + " emeralds.");
            return true;
        }

        if (!s.hasPermission("craftmmo.admin")) {
            msg().sendErr(s, "No permission.");
            return true;
        }

        if (a.length < 4) { msg().sendErr(s, "Usage: /mmo eco <give|take|set> <player> <amount>"); return true; }
        Player target = Bukkit.getPlayerExact(a[2]);
        if (target == null) { msg().sendErr(s, "Player not online: " + a[2]); return true; }
        long amount;
        try { amount = Long.parseLong(a[3]); }
        catch (NumberFormatException ex) { msg().sendErr(s, "Invalid amount"); return true; }

        switch (op) {
            case "give" -> { eco.addBalance(target.getUniqueId(), amount); msg().sendOk(s, "Gave " + amount + " to " + target.getName()); }
            case "take" -> {
                boolean ok = eco.takeBalance(target.getUniqueId(), amount);
                if (ok) msg().sendOk(s, "Took " + amount + " from " + target.getName());
                else msg().sendErr(s, "Not enough balance.");
            }
            case "set" -> { eco.setBalance(target.getUniqueId(), amount); msg().sendOk(s, "Set " + target.getName() + " balance to " + amount); }
            default -> msg().sendErr(s, "Unknown eco op: " + op);
        }
        return true;
    }

    // ---------------- Give item ----------------
    private boolean handleGive(CommandSender s, String[] a) {
        if (!s.hasPermission("craftmmo.admin")) { msg().sendErr(s, "No permission."); return true; }
        if (a.length < 3) { msg().sendErr(s, "Usage: /mmo give <player> <itemId> [amount]"); return true; }
        Player target = Bukkit.getPlayerExact(a[1]);
        if (target == null) { msg().sendErr(s, "Player not online: " + a[1]); return true; }

        ItemRegistry reg = plugin.services().get(ItemRegistry.class);
        ItemTemplate t = reg.get(a[2]);
        if (t == null) { msg().sendErr(s, "Unknown item: " + a[2]); return true; }
        int amount = 1;
        if (a.length >= 4) {
            try { amount = Math.max(1, Integer.parseInt(a[3])); }
            catch (NumberFormatException ex) { msg().sendErr(s, "Invalid amount"); return true; }
        }
        for (int i = 0; i < amount; i++) {
            ItemStack stack = reg.getFactory().create(t);
            target.getInventory().addItem(stack);
        }
        msg().sendOk(s, "Gave " + amount + "x " + t.getName() + " to " + target.getName());
        return true;
    }

    // ---------------- Mob ----------------
    private boolean handleMob(CommandSender s, String[] a) {
        if (!s.hasPermission("craftmmo.admin")) { msg().sendErr(s, "No permission."); return true; }
        if (a.length < 2) { msg().sendErr(s, "Usage: /mmo mob <spawn|list> [args]"); return true; }
        MobManager mm = plugin.services().get(MobManager.class);

        if (a[1].equalsIgnoreCase("list")) {
            // Reflection on MobManager templates field would be cleaner; for now require id arg in spawn
            msg().sendOk(s, "(use spawn <id>; templates are loaded from DB)");
            return true;
        }
        if (a[1].equalsIgnoreCase("spawn")) {
            if (a.length < 3) { msg().sendErr(s, "Usage: /mmo mob spawn <id>"); return true; }
            if (!(s instanceof Player p)) { msg().sendErr(s, "Players only."); return true; }
            MobTemplate t = getMobTemplate(mm, a[2]);
            if (t == null) { msg().sendErr(s, "Unknown mob: " + a[2]); return true; }
            mm.spawn(t, p.getLocation());
            msg().sendOk(s, "Spawned " + t.getName() + " (Lv " + t.getLevel() + ").");
            return true;
        }
        msg().sendErr(s, "Unknown mob op: " + a[1]);
        return true;
    }

    @SuppressWarnings("unchecked")
    private MobTemplate getMobTemplate(MobManager mm, String id) {
        try {
            Field f = MobManager.class.getDeclaredField("templates");
            f.setAccessible(true);
            java.util.Map<String, MobTemplate> map = (java.util.Map<String, MobTemplate>) f.get(mm);
            return map.get(id);
        } catch (Exception ex) { return null; }
    }

    // ---------------- Region ----------------
    private boolean handleRegion(CommandSender s, String[] a) {
        if (!s.hasPermission("craftmmo.admin")) { msg().sendErr(s, "No permission."); return true; }
        RegionManager rm = plugin.services().get(RegionManager.class);
        if (a.length < 2) { msg().sendErr(s, "Usage: /mmo region <list|info|create|delete>"); return true; }
        String op = a[1].toLowerCase(Locale.ROOT);
        switch (op) {
            case "info" -> {
                if (!(s instanceof Player p)) { msg().sendErr(s, "Players only."); return true; }
                Region r = rm.getRegionAt(p.getLocation());
                if (r == null) msg().send(s, "<gray>You are in no region.</gray>");
                else msg().send(s, "<yellow>Region:</yellow> <gold>" + r.getName() + "</gold> [Lv "
                        + r.getMinLevel() + "-" + r.getMaxLevel() + "]");
            }
            case "list" -> {
                msg().send(s, "<yellow>Regions: see DB table 'regions' for full list.</yellow>");
            }
            case "create" -> {
                if (!(s instanceof Player p)) { msg().sendErr(s, "Players only."); return true; }
                if (a.length < 5) {
                    msg().sendErr(s, "Usage: /mmo region create <name> <minLv> <maxLv>");
                    return true;
                }
                String name = a[2];
                int minLv, maxLv;
                try { minLv = Integer.parseInt(a[3]); maxLv = Integer.parseInt(a[4]); }
                catch (NumberFormatException ex) { msg().sendErr(s, "Invalid level numbers"); return true; }
                Location loc = p.getLocation();
                int radius = 32;
                Region r = new Region(name, loc.getWorld().getName(),
                        loc.getBlockX() - radius, loc.getWorld().getMinHeight(), loc.getBlockZ() - radius,
                        loc.getBlockX() + radius, loc.getWorld().getMaxHeight(), loc.getBlockZ() + radius,
                        minLv, maxLv, "<gold>" + name + "</gold>", "<gray>Lv " + minLv + "-" + maxLv + "</gray>", null);
                rm.addRegion(r);
                msg().sendOk(s, "Region '" + name + "' created (radius " + radius + ").");
            }
            default -> msg().sendErr(s, "Unknown region op: " + op);
        }
        return true;
    }

    // ---------------- Reload ----------------
    private boolean handleReload(CommandSender s) {
        if (!s.hasPermission("craftmmo.admin")) { msg().sendErr(s, "No permission."); return true; }
        plugin.reloadConfig();
        plugin.services().get(com.craftenterprise.mmo.storage.YamlImporter.class).importAll();
        plugin.services().get(RegionManager.class).loadAll();
        plugin.services().get(ItemRegistry.class).loadAll();
        plugin.services().get(MobManager.class).loadAll();
        msg().sendOk(s, "CraftMMO reloaded (YAML re-imported, registries refreshed).");
        return true;
    }

    // ---------------- Tab Complete ----------------
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) return filter(ROOT, args[0]);

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2) {
            return switch (sub) {
                case "class" -> filter(CLASSES, args[1]);
                case "skill" -> filter(SKILL_STATS, args[1]);
                case "eco" -> filter(ECO_SUB, args[1]);
                case "mob" -> filter(MOB_SUB, args[1]);
                case "region" -> filter(REGION_SUB, args[1]);
                case "give", "profile" -> filter(playerNames(), args[1]);
                default -> Collections.emptyList();
            };
        }
        if (args.length == 3) {
            return switch (sub) {
                case "eco" -> filter(playerNames(), args[2]);
                default -> Collections.emptyList();
            };
        }
        return Collections.emptyList();
    }

    private List<String> playerNames() {
        List<String> list = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) list.add(p.getName());
        return list;
    }

    private List<String> filter(List<String> options, String prefix) {
        if (prefix == null || prefix.isEmpty()) return options;
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String s : options) if (s.toLowerCase(Locale.ROOT).startsWith(p)) out.add(s);
        return out;
    }
}
