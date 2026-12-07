package net.torosamy.torosamyWife.data;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyWife.api.WifeAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.*;

public class WifeConfig {
    private final Map<Integer, WifeMessage> messages = new TreeMap<>();

    private final String name;

    private final String ownerName;

    private final Component displayName;

    private final int speakGapSeconds;

    private int trySpeakTimes = 0;

    private boolean randomSpeak;

    private final ResolvableProfile profile;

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

        Component displayName = MessageUtil.component(config.getString("display-name", ownerName));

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

        ResolvableProfile profile = resolvableProfile(value, signature);

        if (profile == null) {
            return null;
        }

        return new WifeConfig(name, ownerName, displayName, profile, wifeMessages, speakGapSeconds, randomSpeak);
    }

    // 要 uuid + textures 属性得到固定皮肤的人偶
    private static ResolvableProfile resolvableProfile(String value, String signature) {
        try {
            PlayerProfile playerProfile = Bukkit.createProfile(UUID.randomUUID());

            playerProfile.setProperty(new ProfileProperty("textures", value, signature));

            return ResolvableProfile.resolvableProfile(playerProfile);
        } catch (Throwable throwable) {
            return null;
        }
    }

    private WifeConfig(String name, String ownerName, Component displayName, ResolvableProfile profile, Map<Integer, WifeMessage> wifeMessages, int speakGapSeconds, boolean randomSpeak) {
        this.name = name;
        this.speakGapSeconds = speakGapSeconds;
        this.ownerName = ownerName;
        this.displayName = displayName;
        this.profile = profile;
        this.messages.putAll(wifeMessages);
        this.randomSpeak = randomSpeak;
    }

    public boolean summon(Player player) {
        WifeEntity wifeEntity = new WifeEntity(this.name, player, this.profile, this.displayName);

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

        if (trySpeakTimes < this.speakGapSeconds) {
            trySpeakTimes++;
            return;
        }

        // index 允许不连续，因此按 index 排序后取第 speakIndex 条
        List<WifeMessage> ordered = new ArrayList<>(messages.values());

        if (randomSpeak) {
            speakIndex = RANDOM.nextInt(ordered.size());
        }

        if (speakIndex < 0 || speakIndex >= ordered.size()) {
            speakIndex = 0;
        }

        ordered.get(speakIndex).sendMessage(player);

        speakIndex = (speakIndex + 1) % ordered.size();

        trySpeakTimes = 0;
    }
}
