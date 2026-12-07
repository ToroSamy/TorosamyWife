package net.torosamy.torosamyWife.scheduler;

import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.scheduler.BukkitRunnable;

// 每 tick 驱动一次实体跟随
public class FollowTask extends BukkitRunnable {
    @Override
    public void run() {
        WifeAPI.tickAll();
    }
}
