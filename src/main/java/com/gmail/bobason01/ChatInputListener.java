package com.gmail.bobason01;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class ChatInputListener implements Listener {

    private static final Map<UUID, Recording> RECORDING = new ConcurrentHashMap<>();

    private final AliasCommandPlugin plugin;

    public ChatInputListener(AliasCommandPlugin plugin) {
        this.plugin = plugin;
    }

    public static void startRecording(Player p, String aliasName) {
        RECORDING.put(p.getUniqueId(), new Recording(aliasName));
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        Recording rec = RECORDING.get(p.getUniqueId());
        if (rec == null) return;

        e.setCancelled(true);

        String msg = e.getMessage().trim();

        if (msg.isEmpty()) {
            RECORDING.remove(p.getUniqueId());
            AliasCommandPlugin pl = (AliasCommandPlugin) p.getServer().getPluginManager().getPlugin("AliasCommand");
            pl.getAliasManager().addAlias(rec.aliasName, rec.commands);
            p.sendMessage(pl.getConfig().getString("prefix") + "Successfully registered");
            return;
        }

        rec.commands.add(msg);
        p.sendMessage("Added: " + msg);
    }

    private static final class Recording {
        final String aliasName;
        final List<String> commands = new ArrayList<>();

        Recording(String aliasName) {
            this.aliasName = aliasName;
        }
    }
}
