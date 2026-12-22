package net.torosamy.torosamyWife.utils;


import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.listener.DismissListener;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyWife.getInstance().getServer().getPluginManager().registerEvents(new DismissListener(), TorosamyWife.getInstance());
    }
}
