package com.gmail.bobason01;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class AliasRootCommand implements CommandExecutor {

    private final AliasCommandPlugin plugin;

    public AliasRootCommand(AliasCommandPlugin plugin) {
        this.plugin = plugin;
    }

    private String prefix() {
        return plugin.getPrefix();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("Player only");
            return true;
        }

        Player p = (Player) sender;

        if (args.length == 0) {
            sendHelp(p);
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("add")) {
            if (args.length < 3) {
                p.sendMessage(prefix() + "How to used: /alias add New-Command-Name Command1 | Command2 | Command3");
                return true;
            }

            String name = args[1];

            String raw = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            String[] parts = raw.split("\\|");

            List<String> commands = new ArrayList<>();
            for (String part : parts) {
                if (part == null) {
                    continue;
                }
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    commands.add(trimmed);
                }
            }

            if (commands.isEmpty()) {
                p.sendMessage(prefix() + "There are no commands to register");
                return true;
            }

            boolean existed = plugin.getAliasManager().hasAlias(name);
            plugin.getAliasManager().addAlias(name, commands);

            if (existed) {
                p.sendMessage(prefix() + "existing alias " + name + " Overwrite completed");
            } else {
                p.sendMessage(prefix() + "alias " + name + " Registration complete");
            }
            p.sendMessage(prefix() + "All " + commands.size() + "command has been registered");

            return true;
        }

        if (sub.equals("remove")) {
            if (args.length < 2) {
                p.sendMessage(prefix() + "Usage: /alias remove Command-Name");
                return true;
            }
            String name = args[1];
            if (!plugin.getAliasManager().hasAlias(name)) {
                p.sendMessage(prefix() + "There is no alias with that name");
                return true;
            }
            plugin.getAliasManager().removeAlias(name);
            p.sendMessage(prefix() + "alias " + name + " Removal completed");
            return true;
        }

        if (sub.equals("list")) {
            Set<String> names = plugin.getAliasManager().getAliasNames();
            if (names.isEmpty()) {
                p.sendMessage(prefix() + "There are no registered aliases");
                return true;
            }

            p.sendMessage(prefix() + "List of registered aliases");

            for (String name : names) {
                TextComponent comp = new TextComponent("- " + name + " Run on click");
                comp.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + name));
                p.spigot().sendMessage(comp);
            }
            return true;
        }

        if (sub.equals("reload")) {
            plugin.reloadAll();
            p.sendMessage(prefix() + "Success Reload");
            return true;
        }

        sendHelp(p);
        return true;
    }

    private void sendHelp(Player p) {
        p.sendMessage(prefix() + "/alias add Hi Command1 | Command2 | Command3");
        p.sendMessage(prefix() + "/alias remove Command");
        p.sendMessage(prefix() + "/alias list");
        p.sendMessage(prefix() + "/alias reload");
        p.sendMessage(prefix() + "Example: /alias add test /say %player_name% Hello | /say Second");
    }
}
