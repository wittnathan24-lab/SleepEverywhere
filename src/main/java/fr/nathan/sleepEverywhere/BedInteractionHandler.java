
package fr.nathan.sleepEverywhere;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;

public class BedInteractionHandler implements Listener {

    private final SleepEverywhere plugin;

    public BedInteractionHandler(SleepEverywhere plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();

        // Vérifier si c'est un clic droit sur un lit
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null) {
            return;
        }

        Material material = block.getType();
        if (!isBed(material)) {
            return;
        }

        World.Environment environment = player.getWorld().getEnvironment();

        // Si on est dans le Nether ou l'End
        if (environment == World.Environment.NETHER || environment == World.Environment.THE_END) {

            // Vérifier si le sommeil est activé pour cette dimension
            boolean netherEnabled = plugin.getConfig().getBoolean("enable-nether-sleep", true);
            boolean endEnabled = plugin.getConfig().getBoolean("enable-end-sleep", true);

            if (environment == World.Environment.NETHER && !netherEnabled) {
                event.setCancelled(true);
                String message = plugin.getConfig().getString("messages.nether-disabled", "&cLe sommeil dans le Nether est désactivé !");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }

            if (environment == World.Environment.THE_END && !endEnabled) {
                event.setCancelled(true);
                String message = plugin.getConfig().getString("messages.end-disabled", "&cLe sommeil dans l'End est désactivé !");
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
                return;
            }

            // Si le joueur est accroupi (shift) et que l'explosion est activée
            boolean shiftExplosionEnabled = plugin.getConfig().getBoolean("enable-shift-explosion", true);

            if (player.isSneaking() && shiftExplosionEnabled) {
                // Laisser l'explosion se produire
                return;
            }

            // Si shift+explosion est désactivé, toujours permettre le sommeil
            if (!shiftExplosionEnabled || !player.isSneaking()) {
                // Annuler l'événement pour empêcher l'explosion
                event.setCancelled(true);

                // Faire dormir le joueur
                player.sleep(block.getLocation(), true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerBedEnter(PlayerBedEnterEvent event) {
        Player player = event.getPlayer();
        World.Environment environment = player.getWorld().getEnvironment();

        // Permettre de dormir dans le Nether et l'End
        if (environment == World.Environment.NETHER || environment == World.Environment.THE_END) {

            // Vérifier si le sommeil est activé pour cette dimension
            boolean netherEnabled = plugin.getConfig().getBoolean("enable-nether-sleep", true);
            boolean endEnabled = plugin.getConfig().getBoolean("enable-end-sleep", true);
            boolean shiftExplosionEnabled = plugin.getConfig().getBoolean("enable-shift-explosion", true);

            if (environment == World.Environment.NETHER && !netherEnabled) {
                return;
            }

            if (environment == World.Environment.THE_END && !endEnabled) {
                return;
            }

            // Si le joueur n'est pas accroupi OU si l'explosion shift est désactivée, autoriser le sommeil
            if (!player.isSneaking() || !shiftExplosionEnabled) {
                // Vérifier la raison du refus et l'annuler si c'est à cause de la dimension
                if (event.getBedEnterResult() == PlayerBedEnterEvent.BedEnterResult.NOT_POSSIBLE_HERE) {
                    // Ne pas annuler l'événement permet au joueur de dormir
                    event.setCancelled(false);
                }
            }
        }
    }

    /**
     * Vérifie si le matériau est un lit
     */
    private boolean isBed(Material material) {
        return material == Material.RED_BED ||
                material == Material.WHITE_BED ||
                material == Material.ORANGE_BED ||
                material == Material.MAGENTA_BED ||
                material == Material.LIGHT_BLUE_BED ||
                material == Material.YELLOW_BED ||
                material == Material.LIME_BED ||
                material == Material.PINK_BED ||
                material == Material.GRAY_BED ||
                material == Material.LIGHT_GRAY_BED ||
                material == Material.CYAN_BED ||
                material == Material.PURPLE_BED ||
                material == Material.BLUE_BED ||
                material == Material.BROWN_BED ||
                material == Material.GREEN_BED ||
                material == Material.BLACK_BED;
    }
}