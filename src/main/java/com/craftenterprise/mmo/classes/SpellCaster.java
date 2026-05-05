package com.craftenterprise.mmo.classes;

import com.craftenterprise.mmo.CraftMMOPlugin;
import com.craftenterprise.mmo.core.Messages;
import com.craftenterprise.mmo.core.ServiceRegistry;
import com.craftenterprise.mmo.profile.PlayerProfile;
import com.craftenterprise.mmo.profile.ProfileManager;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SpellCaster implements ServiceRegistry.Service, Listener {

    private final CraftMMOPlugin plugin;
    private final Map<UUID, StringBuilder> combos = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastClick = new ConcurrentHashMap<>();

    private long decayMs;
    private String p1, p2, p3, p4;

    public SpellCaster(CraftMMOPlugin plugin) { this.plugin = plugin; }

    @Override
    public void start() {
        decayMs = plugin.getConfig().getLong("combo.decay-ms", 2500);
        p1 = plugin.getConfig().getString("combo.patterns.spell1", "L,R,L").replace(",", "");
        p2 = plugin.getConfig().getString("combo.patterns.spell2", "R,L,R").replace(",", "");
        p3 = plugin.getConfig().getString("combo.patterns.spell3", "R,R,R").replace(",", "");
        p4 = plugin.getConfig().getString("combo.patterns.spell4", "R,L,L").replace(",", "");
        
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent e) {
        if (e.getAction() == Action.PHYSICAL) return;
        
        Player p = e.getPlayer();
        // MVP: Only trigger if holding a weapon-like item (can refine with ItemRegistry later)
        if (!p.getInventory().getItemInMainHand().getType().name().contains("SWORD") &&
            !p.getInventory().getItemInMainHand().getType().name().contains("SHOVEL") &&
            !p.getInventory().getItemInMainHand().getType().name().contains("BOW") &&
            !p.getInventory().getItemInMainHand().getType().name().contains("HOE") &&
            !p.getInventory().getItemInMainHand().getType().name().contains("STICK")) {
            return;
        }

        long now = System.currentTimeMillis();
        UUID id = p.getUniqueId();
        
        if (now - lastClick.getOrDefault(id, 0L) > decayMs) {
            combos.remove(id);
        }
        lastClick.put(id, now);

        StringBuilder combo = combos.computeIfAbsent(id, k -> new StringBuilder());
        if (e.getAction() == Action.LEFT_CLICK_AIR || e.getAction() == Action.LEFT_CLICK_BLOCK) {
            combo.append("L");
        } else {
            combo.append("R");
        }

        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 2f);
        
        Messages msg = plugin.services().get(Messages.class);
        msg.sendRaw(p, "<yellow>Combo: " + String.join("-", combo.toString().split("")) + "</yellow>");

        if (combo.length() >= 3) {
            processCombo(p, combo.toString());
            combos.remove(id);
        }
    }

    private void processCombo(Player p, String combo) {
        ProfileManager pm = plugin.services().get(ProfileManager.class);
        PlayerProfile prof = pm.get(p.getUniqueId());
        if (prof == null || prof.getPlayerClass() == null) return;

        ClassManager cm = plugin.services().get(ClassManager.class);
        MmoClass cls = cm.get(prof.getPlayerClass());
        if (cls == null) return;

        Messages msg = plugin.services().get(Messages.class);

        if (combo.equals(p1)) {
            msg.send(p, "<green>Cast " + cls.getSpell1Name() + "!</green>");
            cls.castSpell1(p, prof.getLevel());
        } else if (combo.equals(p2)) {
            msg.send(p, "<green>Cast " + cls.getSpell2Name() + "!</green>");
            cls.castSpell2(p, prof.getLevel());
        } else if (combo.equals(p3)) {
            msg.send(p, "<green>Cast " + cls.getSpell3Name() + "!</green>");
            cls.castSpell3(p, prof.getLevel());
        } else if (combo.equals(p4)) {
            msg.send(p, "<green>Cast " + cls.getSpell4Name() + "!</green>");
            cls.castSpell4(p, prof.getLevel());
        } else {
            msg.send(p, "<red>Combo failed.</red>");
        }
    }
}
