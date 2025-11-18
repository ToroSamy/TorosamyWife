package net.torosamy.torosamyWife.data;

import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.scheduler.SendActionBarTask;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class WifeMessage {
    private final String message;
    
    private final String soundName;
    
    private final int hoverSeconds;

    public WifeMessage(String message, String soundName, int hoverSeconds) {
        this.message = message;
        this.soundName = soundName;
        this.hoverSeconds = hoverSeconds;
    }

    public boolean sendMessage(Player player) {
        player.playSound(player.getLocation(), soundName, SoundCategory.VOICE, ConfigUtil.mainConfig.volume, ConfigUtil.mainConfig.pitch);
        
        Component component = MessageUtil.component(player, message);

        new SendActionBarTask(player, component, hoverSeconds).runTaskTimerAsynchronously(
                TorosamyWife.instance, 10L, 20L
        );
        
        return true;
    }
}
