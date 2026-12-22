package net.torosamy.torosamyWife.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.data.WifeConfig;
import net.torosamy.torosamyWife.data.WifeEntity;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WifeAPI {
    // wifeName
    private static final Map<String, WifeConfig> wives = new HashMap<>();

    // owner uuid
    private static final Map<UUID, WifeEntity> entities = new HashMap<>();

    public static boolean isSummoned(Player player) {
        WifeEntity wifeEntity = entities.get(player.getUniqueId());

        if (wifeEntity == null) {
            return false;
        }

        return wifeEntity.exists();
    }

    public static void updateEntity(WifeEntity wifeEntity) {
        WifeEntity entity = entities.get(wifeEntity.getOwnerId());

        if (entity != null) {
            entity.remove();
        }

        entities.put(wifeEntity.getOwnerId(), wifeEntity);
    }

    public static void tickAll() {
        for (WifeEntity wifeEntity : new ArrayList<>(entities.values())) {
            wifeEntity.tick();
        }
    }

    public static void stop() {
        for (WifeEntity wifeEntity : new ArrayList<>(entities.values())) {
            wifeEntity.remove();
        }

        entities.clear();

        wives.clear();

        removeLeftoverEntities();
    }

    public static void load() {
        stop();

        for (ConfigurationSection it : TorosamyCoreAPI.getConfigs(TorosamyWife.getInstance(), List.of("wives")).values()) {
            WifeConfig wifeConfig = WifeConfig.generate(it);

            if (wifeConfig == null) {
                continue;
            }

            wives.put(wifeConfig.getName(), wifeConfig);
        }
    }

    public static WifeConfig getWifeConfig(String wifeName) {
        return wives.get(wifeName);
    }

    public static boolean dismiss(Player player) {
        return dismiss(player.getUniqueId());
    }

    public static boolean dismiss(UUID ownerId) {
        WifeEntity entity = entities.get(ownerId);

        if (entity == null) {
            removeWifeEntities(ownerId);

            return true;
        }

        entity.remove();

        if (entity.exists()) {
            return false;
        }

        entities.remove(ownerId);

        removeWifeEntities(ownerId);

        return true;
    }

    public static void dismissAll() {
        for (UUID ownerId : new ArrayList<>(entities.keySet())) {
            dismiss(ownerId);
        }

        removeLeftoverEntities();
    }

    // 移除全部实体
    public static void removeWifeEntities(UUID ownerId) {
        String owner = ownerId.toString();

        for (World world : Bukkit.getWorlds()) {
            for (Mannequin mannequin : world.getEntitiesByClass(Mannequin.class)) {
                String stored = mannequin.getPersistentDataContainer().get(WifeEntity.OWNER_KEY, PersistentDataType.STRING);

                if (owner.equals(stored)) {
                    mannequin.remove();
                }
            }
        }
    }

    // 插件关闭 启动时 清理所有残留的人偶实体
    public static void removeLeftoverEntities() {
        for (World world : Bukkit.getWorlds()) {
            for (Mannequin mannequin : world.getEntitiesByClass(Mannequin.class)) {
                if (mannequin.getPersistentDataContainer().has(WifeEntity.WIFE_KEY, PersistentDataType.STRING)) {
                    mannequin.remove();
                }
            }
        }
    }

    public static void speak(Player player) {
        WifeEntity entity = entities.get(player.getUniqueId());

        if (entity == null) {
            return;
        }

        if (!entity.exists()) {
            return;
        }

        WifeConfig wifeConfig = wives.get(entity.getConfigName());

        if (wifeConfig == null) {
            dismiss(player.getUniqueId());

            return;
        }

        wifeConfig.randomSpeak(player);
    }
}

