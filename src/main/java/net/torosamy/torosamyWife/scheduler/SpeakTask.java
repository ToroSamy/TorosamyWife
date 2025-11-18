package net.torosamy.torosamyWife.scheduler;

import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class SpeakTask extends BukkitRunnable {
    @Override
    public void run() {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            WifeAPI.speak(onlinePlayer);
        }
    }
}
