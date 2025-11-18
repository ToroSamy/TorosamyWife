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
        WifeAPI.dismiss(event.getPlayer().getName());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        WifeAPI.dismiss(event.getPlayer().getName());
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();
        World fromWorld = event.getFrom().getWorld();

        if (fromWorld == null) {
            WifeAPI.dismiss(player.getName());
            return;
        }
        
        Location toLocation = event.getTo();
        
        if (toLocation == null || toLocation.getWorld() == null) {
            WifeAPI.dismiss(event.getPlayer().getName());
            return;
        }
        
        if (!fromWorld.getName().equals(toLocation.getWorld().getName())) {
            WifeAPI.dismiss(event.getPlayer().getName());
            return;
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        WifeAPI.dismiss(event.getEntity().getName());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        WifeAPI.dismiss(event.getPlayer().getName());
    }
}
