package fr.nathan.sleepEverywhere;

import org.bukkit.plugin.java.JavaPlugin;

public final class SleepEverywhere extends JavaPlugin {

    @Override
    public void onEnable() {
        // Sauvegarder la configuration par défaut si elle n'existe pas
        saveDefaultConfig();

        // Enregistrer le listener
        getServer().getPluginManager().registerEvents(new BedInteractionHandler(this), this);

        getLogger().info("SleepEverywhere activé !");
        getLogger().info("Nether Sleep: " + getConfig().getBoolean("enable-nether-sleep"));
        getLogger().info("End Sleep: " + getConfig().getBoolean("enable-end-sleep"));
        getLogger().info("Shift Explosion: " + getConfig().getBoolean("enable-shift-explosion"));
    }

    @Override
    public void onDisable() {
        getLogger().info("SleepEverywhere désactivé !");
    }
}