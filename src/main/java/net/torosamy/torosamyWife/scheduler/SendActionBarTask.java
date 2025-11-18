package net.torosamy.torosamyWife.scheduler;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class SendActionBarTask extends BukkitRunnable {
    private final int stopTimes;
    
    private final Component message;
    
    private final Player receiver;
    
    private int tryTimes = 0;
    
    public SendActionBarTask(Player player, Component message, int stopTimes) {
        this.stopTimes = stopTimes;
        this.message = message;
        this.receiver = player;
    }
    
    @Override
    public void run() {
        if (tryTimes == stopTimes) {
            this.cancel();
            return;
        }
        
        if (receiver == null || !receiver.isOnline()) {
            this.cancel();
            return;
        }
        
        tryTimes ++;
        
        receiver.sendActionBar(message);
    }
}
