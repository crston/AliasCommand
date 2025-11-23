package com.gmail.bobason01;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class AliasTab implements TabCompleter {

    private final AliasCommandPlugin plugin;

    public AliasTab(AliasCommandPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> result = new ArrayList<>();
        if (!(sender instanceof Player)) {
            return result;
        }

        if (args.length == 1) {
            result.add("add");
            result.add("remove");
            result.add("list");
            result.add("reload");
            return result;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("remove")) {
            result.addAll(plugin.getAliasManager().getAliasNames());
            return result;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            return result;
        }

        if (args.length >= 3 && args[0].equalsIgnoreCase("add")) {
            return result;
        }

        return result;
    }
}
