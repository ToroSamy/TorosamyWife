package net.torosamy.torosamyWife.data;

import com.github.retrooper.packetevents.protocol.player.UserProfile;
import me.libraryaddict.disguise.disguisetypes.PlayerDisguise;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class WifeConfig {
    private final Map<Integer, WifeMessage> messages = new HashMap<>();
    
    private final String name;
    
    private final String ownerName;
    
    private final String displayName;
    
    private final int speakGapSeconds;
    
    private int trySpeakTimes = 0;
    
    private boolean randomSpeak;
    
    private final PlayerDisguise playerDisguise;

    private static final Random RANDOM = new Random();
    
    private int speakIndex = 0;
    
    public static WifeConfig generate(ConfigurationSection config) {
        if (config == null) {
            return null;
        }

        String name = config.getString("name");
        
        if (name == null) {
            return null;
        }

        String ownerName = config.getString("owner-name");
        
        if (ownerName == null) {
            return null;
        }
        
        String value = config.getString("value");

        if (value == null || value.isEmpty()) {
            return null;
        }
        
        String signature = config.getString("signature");

        if (signature == null || signature.isEmpty()) {
            return null;
        }

        String displayName = MessageUtil.serialize(config.getString("display-name", ownerName));
        
        ConfigurationSection section = config.getConfigurationSection("messages");
        
        Map<Integer, WifeMessage> wifeMessages = new HashMap<>();
        
        if (section != null) {
            for (String it : section.getKeys(false)) {
                String message = section.getString(it + ".message", null);
                if (message == null) {
                    continue;
                }

                String soundName = section.getString(it + ".sound", null);
                
                int index = section.getInt(it + ".index", -1);
                
                if (index == -1) {
                    continue;
                }

                if (soundName == null) {
                    continue;
                }

                wifeMessages.put(index, new WifeMessage(message, soundName, section.getInt(it + ".hover-seconds", 5)));
            }
        }
        boolean randomSpeak = config.getBoolean("random-speak", true);
        
        int speakGapSeconds = config.getInt("speak-gap-seconds", 30);
        PlayerDisguise playerDisguise = new PlayerDisguise(WifeAPI.getProfile(displayName, value, signature));
        return new WifeConfig(name, ownerName, displayName, playerDisguise, wifeMessages, speakGapSeconds, randomSpeak);
    }

    private WifeConfig(String name, String ownerName, String displayName, PlayerDisguise playerDisguise, Map<Integer, WifeMessage> wifeMessages, int speakGapSeconds, boolean randomSpeak) {
        this.name = name;
        this.speakGapSeconds = speakGapSeconds;
        this.ownerName = ownerName;
        this.displayName = displayName;
        this.playerDisguise = playerDisguise;
        this.messages.putAll(wifeMessages);
        this.randomSpeak = randomSpeak;
    }
    
    public boolean summon(Player player) {
        WifeEntity wifeEntity = new WifeEntity(this.name, player, this.playerDisguise);

        if (!wifeEntity.spawn()) {
            return false;
        }

        WifeAPI.updateEntity(wifeEntity);
        
        return true;
    }
    
    public String getOwnerName() {
        return this.ownerName;
    }
    
    public String getName() {
        return this.name;
    }

    public void randomSpeak(Player player) {
        if (messages.isEmpty()) {
            return;
        }
        
        if (player == null || !player.isOnline()) {
            return;
        }
        
        if (trySpeakTimes != this.speakGapSeconds) {
            trySpeakTimes ++;
            return;
        }
        
        if (randomSpeak) {
            speakIndex = RANDOM.nextInt(messages.size());
        }
        
        if (speakIndex > messages.size() - 1) {
            speakIndex = 0;
        }

        messages.get(speakIndex).sendMessage(player);

        speakIndex++;
        
        trySpeakTimes = 0;
    }

}
