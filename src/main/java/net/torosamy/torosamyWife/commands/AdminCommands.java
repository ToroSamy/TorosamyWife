package net.torosamy.torosamyWife.commands;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class AdminCommands {
    @Command(value = "wifeadmin reload")
    @Permission("torosamywife.reload")
    @CommandDescription("重载TorosamyWife配置文件")
    public void reloadConfig(CommandSender sender) {
        ConfigUtil.reloadConfig();
        WifeAPI.load();

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage));
    }
    
    @Command(value = "wifeadmin play <sound>")
    @Permission("torosamywife.admin.play")
    @CommandDescription("播放音效")
    public void playerSound(Player player, @Argument("sound") String soundName) {
        try {
            player.playSound(
                    Sound.sound(Key.key(soundName), Sound.Source.VOICE, 1.0F, 1.0F),
                    player.getX(), player.getY(), player.getZ()
            );
        } catch (Exception exception) {
            player.sendMessage(MessageUtil.component("&b[服务器娘]&c无效的音效: " + soundName));
        }
    }
    
    @Command(value = "wifeadmin dismiss")
    @Permission("torosamywife.admin.dismiss")
    @CommandDescription("强制遣散所有Wife")
    public void dismiss(CommandSender sender) {
        WifeAPI.dismissAll();

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.dismissSuccess));
    }
    
}
