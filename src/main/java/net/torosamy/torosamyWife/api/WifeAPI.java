package net.torosamy.torosamyWife.api;

import com.github.retrooper.packetevents.protocol.player.TextureProperty;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyWife.TorosamyWife;
import net.torosamy.torosamyWife.data.WifeConfig;
import net.torosamy.torosamyWife.data.WifeEntity;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class WifeAPI {
    // wifeName
    private static final Map<String, WifeConfig> wives = new HashMap<>();
    
    // playerName
    private static final Map<String, WifeEntity> entities = new HashMap<>();
    
    public static UserProfile getProfile(String name, String value, String signature) {
        List<TextureProperty> textureProperties = List.of(new TextureProperty("textures", value, signature));

        return new UserProfile(UUID.randomUUID(), name, textureProperties);
    }
    
    public static boolean isSummoned(String playerName) {
        WifeEntity wifeEntity = entities.get(playerName);
        
        if (wifeEntity == null) {
            return false;
        }

        return wifeEntity.exists();
    }
    
    public static void updateEntity(WifeEntity wifeEntity) {
        WifeEntity entity = entities.get(wifeEntity.getFollower().getName());
        
        if (entity != null) {
            entity.remove();
        }
        
        entities.put(wifeEntity.getFollower().getName(), wifeEntity);
    }
    
    public static void stop() {
        entities.values().forEach(WifeEntity::remove);
        
        entities.values().clear();

        wives.clear();
    }

    public static void load() {
        stop();
        
        for (ConfigurationSection it : TorosamyCoreAPI.getConfigs(TorosamyWife.instance, List.of("wives")).values()) {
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
    
    public static boolean dismiss(String playerName) {
        WifeEntity entity = entities.get(playerName);
        
        if (entity == null) {
            return true;
        }
        
        entity.remove();

        if (entity.exists()) {
            return false;
        }
        
        entities.remove(playerName);
        
        return true;
    }

    public static List<WifeEntity> findWifeEntityByNamespace(String playerName) {
        NamespacedKey key = new NamespacedKey(TorosamyWife.instance, playerName);

        List<WifeEntity> result = new ArrayList<>();
        
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {

                if (!(entity instanceof WifeEntity wifeEntity)) {
                    continue;
                }

                PersistentDataContainer pdc = entity.getPersistentDataContainer();
                
                if (pdc.has(key, PersistentDataType.BOOLEAN) &&
                        Boolean.TRUE.equals(pdc.get(key, PersistentDataType.BOOLEAN))) {
                    result.add(wifeEntity);
            
                }
            }
        }
        
        return result;
    }
    
    public static void speak(Player player) {
        WifeEntity entity = entities.get(player.getName());
        
        if (entity == null) {
            return;
        }

        if (!entity.exists()) {
            return;
        }

        WifeConfig wifeConfig = wives.get(entity.getConfigName());
        
        if (wifeConfig == null) {
            dismiss(player.getName());
            return;
        }
        
        wifeConfig.randomSpeak(player);
    }
}
