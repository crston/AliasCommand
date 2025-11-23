package com.gmail.bobason01;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.Locale;

public final class AliasExecuteListener implements Listener {

    private final AliasCommandPlugin plugin;

    public AliasExecuteListener(AliasCommandPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        if (message == null || message.length() < 2) {
            return;
        }
        if (message.charAt(0) != '/') {
            return;
        }

        int space = message.indexOf(' ');
        String base;
        if (space == -1) {
            base = message.substring(1);
        } else {
            base = message.substring(1, space);
        }
        if (base.isEmpty()) {
            return;
        }

        String key = base.toLowerCase(Locale.ROOT);
        if (!plugin.getAliasManager().hasAlias(key)) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);
        plugin.getAliasManager().executeAlias(player, key);
    }
}
