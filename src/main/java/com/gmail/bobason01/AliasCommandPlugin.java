package com.gmail.bobason01;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;

public final class AliasCommandPlugin extends JavaPlugin {

    private AliasManager aliasManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        File dataFolder = getDataFolder();
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File aliasFile = new File(dataFolder, "aliases.yml");
        if (!aliasFile.exists()) {
            YamlConfiguration cfg = new YamlConfiguration();
            cfg.set("aliases", new LinkedHashMap<String, Object>());
            try {
                cfg.save(aliasFile);
            } catch (IOException e) {
                getLogger().warning("Could not create aliases.yml");
            }
        }

        this.aliasManager = new AliasManager(this);

        if (getCommand("alias") != null) {
            getCommand("alias").setExecutor(new AliasRootCommand(this));
            getCommand("alias").setTabCompleter(new AliasTab(this));
        }

        getServer().getPluginManager().registerEvents(new AliasExecuteListener(this), this);
    }

    @Override
    public void onDisable() {
    }

    public AliasManager getAliasManager() {
        return aliasManager;
    }

    public void reloadAll() {
        reloadConfig();
        aliasManager.reload();
    }

    public String getPrefix() {
        return getConfig().getString("prefix", "");
    }
}
