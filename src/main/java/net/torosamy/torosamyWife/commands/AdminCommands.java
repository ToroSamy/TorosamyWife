package net.torosamy.torosamyWife.commands;

import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.SoundCategory;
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

        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.reloadMessage));
    }
    
    @Command(value = "wifeadmin play <sound>")
    @Permission("torosamywife.admin.play")
    @CommandDescription("播放音效")
    public void playerSound(Player player, @Argument("sound") String soundName) {
        player.playSound(player.getLocation(), soundName, SoundCategory.VOICE, 1, 1);
    }
    
    @Command(value = "wifeadmin dismiss")
    @Permission("torosamywife.admin.dismiss")
    @CommandDescription("强制遣散所有Wife")
    public void dismiss(CommandSender sender) {
        ConfigUtil.reloadConfig();
        WifeAPI.load();

        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.reloadMessage));
    }
    
}
