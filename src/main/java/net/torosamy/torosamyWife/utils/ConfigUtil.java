package net.torosamy.torosamyWife.utils;

import net.torosamy.torosamyCore.config.Config;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.config.LangConfig;
import net.torosamy.torosamyWife.config.MainConfig;


import java.util.ArrayList;
import java.util.List;

public class ConfigUtil {
    private static final List<Config> configs = new ArrayList<>();

    public static final MainConfig mainConfig = new MainConfig();
    public static final LangConfig langConfig = new LangConfig();

    public static void initConfig() {
        configs.clear();
        configs.add(new Config(mainConfig, new ConfigFile(TorosamyWife.getInstance(), "config.yml")));
        configs.add(new Config(langConfig, new ConfigFile(TorosamyWife.getInstance(), "lang.yml")));
    }

    public static void reloadConfig() {
        for (Config config : configs) {
            config.load();
        }
    }

    public static void saveConfig() {
        for (Config config : configs) {
            config.save();
        }
    }
}
