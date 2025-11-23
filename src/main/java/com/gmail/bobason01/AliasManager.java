package com.gmail.bobason01;

import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class AliasManager {

    private final AliasCommandPlugin plugin;
    private final File file;
    private volatile YamlConfiguration cfg;
    private final Map<String, List<String>> cache = new ConcurrentHashMap<>();

    public AliasManager(AliasCommandPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "aliases.yml");
        reload();
    }

    public void reload() {
        this.cfg = YamlConfiguration.loadConfiguration(file);
        cache.clear();
        var section = cfg.getConfigurationSection("aliases");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            List<String> list = cfg.getStringList("aliases." + key);
            if (list == null || list.isEmpty()) {
                continue;
            }
            List<String> copy = new ArrayList<>(list.size());
            for (String s : list) {
                if (s != null) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty()) {
                        copy.add(trimmed);
                    }
                }
            }
            if (!copy.isEmpty()) {
                cache.put(key.toLowerCase(Locale.ROOT), Collections.unmodifiableList(copy));
            }
        }
    }

    public boolean hasAlias(String name) {
        if (name == null) {
            return false;
        }
        return cache.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public void addAlias(String name, List<String> commands) {
        if (name == null || commands == null || commands.isEmpty()) {
            return;
        }
        String key = name.toLowerCase(Locale.ROOT);
        List<String> copy = new ArrayList<>(commands.size());
        for (String s : commands) {
            if (s != null) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) {
                    copy.add(trimmed);
                }
            }
        }
        if (copy.isEmpty()) {
            return;
        }
        cache.put(key, Collections.unmodifiableList(copy));
        cfg.set("aliases." + name, new ArrayList<>(copy));
        save();
    }

    public void removeAlias(String name) {
        if (name == null) {
            return;
        }
        String key = name.toLowerCase(Locale.ROOT);
        cache.remove(key);
        cfg.set("aliases." + name, null);
        save();
    }

    public Set<String> getAliasNames() {
        return new LinkedHashSet<>(cache.keySet());
    }

    public List<String> getCommands(String name) {
        if (name == null) {
            return null;
        }
        return cache.get(name.toLowerCase(Locale.ROOT));
    }

    public void executeAlias(Player player, String name) {
        if (player == null || name == null) {
            return;
        }
        List<String> cmds = cache.get(name.toLowerCase(Locale.ROOT));
        if (cmds == null || cmds.isEmpty()) {
            return;
        }
        ConsoleCommandSender console = plugin.getServer().getConsoleSender();
        String playerName = player.getName();
        for (String raw : cmds) {
            if (raw == null) {
                continue;
            }
            String cmd = raw.trim();
            if (cmd.isEmpty()) {
                continue;
            }
            if (cmd.startsWith("/")) {
                cmd = cmd.substring(1);
            }
            if (cmd.isEmpty()) {
                continue;
            }
            String out = cmd.replace("%player_name%", playerName);
            plugin.getServer().dispatchCommand(console, out);
        }
    }

    private void save() {
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save aliases.yml");
        }
    }
}
