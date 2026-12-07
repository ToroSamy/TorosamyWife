package net.torosamy.torosamyWife.listener;

import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public class DismissListener implements Listener {
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        WifeAPI.dismiss(event.getPlayer());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        WifeAPI.dismiss(event.getPlayer());
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        World fromWorld = event.getFrom().getWorld();

        if (fromWorld == null) {
            WifeAPI.dismiss(player);
            return;
        }
        
        Location toLocation = event.getTo();
        
        if (toLocation.getWorld() == null) {
            WifeAPI.dismiss(player);
            return;
        }
        
        if (!fromWorld.getName().equals(toLocation.getWorld().getName())) {
            WifeAPI.dismiss(player);
            return;
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        WifeAPI.dismiss(event.getEntity());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        WifeAPI.dismiss(event.getPlayer());
    }
}
