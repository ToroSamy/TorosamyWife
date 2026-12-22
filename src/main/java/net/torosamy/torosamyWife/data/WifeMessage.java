package net.torosamy.torosamyWife.data;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.scheduler.SendActionBarTask;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.entity.Player;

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
        playSound(player);

        Component component = MessageUtil.component(player, message);

        new SendActionBarTask(player, component, hoverSeconds).runTaskTimer(
                TorosamyWife.getInstance(), 10L, 20L
        );

        return true;
    }


    private void playSound(Player player) {
        if (this.soundName == null || this.soundName.isBlank()) {
            return;
        }

        try {
            Key key = Key.key(this.soundName);

            float volume = ConfigUtil.mainConfig.volume == null ? 1.0F : ConfigUtil.mainConfig.volume.floatValue();

            float pitch = ConfigUtil.mainConfig.pitch == null ? 1.0F : ConfigUtil.mainConfig.pitch.floatValue();

            player.playSound(
                    Sound.sound(key, Sound.Source.VOICE, volume, pitch),
                    player.getX(), player.getY(), player.getZ()
            );
        } catch (Exception ignored) {
            TorosamyWife.getInstance().getLogger().warning("无法播放音效: " + this.soundName);
        }
    }
}
