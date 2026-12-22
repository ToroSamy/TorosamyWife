package net.torosamy.torosamyWife;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import net.torosamy.torosamyWife.scheduler.FollowTask;
import net.torosamy.torosamyWife.scheduler.SpeakTask;
import net.torosamy.torosamyWife.utils.CommandUtil;
import net.torosamy.torosamyWife.utils.ConfigUtil;
import net.torosamy.torosamyWife.utils.ListenerUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class TorosamyWife extends JavaPlugin {
    private static TorosamyWife instance;

    @Override
    public void onEnable() {
        instance = this;
        ConfigUtil.initConfig();
        ConfigUtil.reloadConfig();
        CommandUtil.registerCommand();
        WifeAPI.load();
        ListenerUtil.registerListener();

        new SpeakTask().runTaskTimer(this, 0L, 20L);

        new FollowTask().runTaskTimer(this, 1L, 1L);

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyWife &a成功开启喵~"));
    }

    @Override
    public void onDisable() {
        instance = null;
        ConfigUtil.saveConfig();
        
        WifeAPI.stop();

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyWife &c成功关闭喵~"));
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"));
    }

    public static TorosamyWife getInstance() {
        return instance;
    }
}
