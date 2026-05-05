package com.craftenterprise.mmo.core;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.util.Map;

public final class Messages {

    private final Plugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public Messages(Plugin plugin) { this.plugin = plugin; }

    private String prefix() { return plugin.getConfig().getString("ui.prefix", ""); }

    public Component parse(String mini) { return mm.deserialize(mini); }

    public Component parse(String mini, Map<String, String> placeholders) {
        String s = mini;
        if (placeholders != null) {
            for (Map.Entry<String,String> e : placeholders.entrySet()) {
                s = s.replace("{" + e.getKey() + "}", e.getValue());
            }
        }
        return mm.deserialize(s);
    }

    public void send(Audience to, String mini) {
        to.sendMessage(parse(prefix() + mini));
    }

    public void sendRaw(Audience to, String mini) {
        to.sendMessage(parse(mini));
    }

    public void sendErr(CommandSender to, String mini) {
        to.sendMessage(parse(prefix() + "<red>" + mini + "</red>"));
    }

    public void sendOk(CommandSender to, String mini) {
        to.sendMessage(parse(prefix() + "<green>" + mini + "</green>"));
    }
}
