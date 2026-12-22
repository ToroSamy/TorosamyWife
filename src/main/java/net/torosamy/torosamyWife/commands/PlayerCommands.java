package net.torosamy.torosamyWife.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import net.torosamy.torosamyWife.data.WifeConfig;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class PlayerCommands {
    @Command(value = "wife summon <name>")
    @Permission("torosamywife.summon")
    @CommandDescription("召唤指定老婆")
    public void summon(Player player, @Argument("name") String wifeName) {
        if (WifeAPI.isSummoned(player)) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.hasSummoned));
            return;
        }

        World world = player.getLocation().getWorld();
        if (world == null || ConfigUtil.mainConfig.disableSummonWorld.contains(world.getName())) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.summonDisableWorld));
            return;
        }
        

        WifeConfig wifeConfig = WifeAPI.getWifeConfig(wifeName);
        
        if (wifeConfig == null) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.notFoundWifeConfig));
            return;
        }
        

        if (!wifeConfig.getOwnerName().equals(player.getName())) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.notOwner));
            return;
        }


        if (!wifeConfig.summon(player)) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.spawnRefuse));
            return;
        }
        
        player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.summonSuccess));
    }

    @Command(value = "wife dismiss")
    @Permission("torosamywife.dismiss")
    @CommandDescription("遣散指定老婆")
    public void dismiss(Player player) {
        if (!WifeAPI.dismiss(player)) {
            player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.dismissError));
            return;
        }
        
        player.sendMessage(MessageUtil.component(player, ConfigUtil.langConfig.dismissSuccess));
    }
}
