package derp.fadeless.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import derp.fadeless.Fadeless;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FadelessConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("fadeless.json");

    public static OverlayFade overlayFade = OverlayFade.DISABLED;
    public static TitleScreenFadeEnabled titlescreenFade = TitleScreenFadeEnabled.DISABLED;
    public static float titlescreenFadetime = 0.0F;
    public static SubtitleFade subtitleFade = SubtitleFade.ENABLED;
    public static ChatFade chatFade = ChatFade.ENABLED;
    public static int customChatFadeTime = 200;

    private FadelessConfig() {
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

            overlayFade = readEnum(json, "overlayFade", OverlayFade.class, overlayFade);
            titlescreenFade = readEnum(json, "titlescreenFade", TitleScreenFadeEnabled.class, titlescreenFade);
            subtitleFade = readEnum(json, "subtitleFade", SubtitleFade.class, subtitleFade);
            chatFade = readEnum(json, "chatFade", ChatFade.class, chatFade);

            if (json.has("titlescreenFadetime")) {
                titlescreenFadetime = json.get("titlescreenFadetime").getAsFloat();
            }
            if (json.has("customChatFadeTime")) {
                customChatFadeTime = json.get("customChatFadeTime").getAsInt();
            }

            save();
        } catch (Exception e) {
            Fadeless.LOGGER.error("Failed to load Fadeless config", e);
        }
    }

    public static boolean save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            JsonObject json = new JsonObject();
            json.addProperty("overlayFade", overlayFade.name());
            json.addProperty("titlescreenFade", titlescreenFade.name());
            json.addProperty("titlescreenFadetime", titlescreenFadetime);
            json.addProperty("subtitleFade", subtitleFade.name());
            json.addProperty("chatFade", chatFade.name());
            json.addProperty("customChatFadeTime", customChatFadeTime);

            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
            return true;
        } catch (Exception e) {
            Fadeless.LOGGER.error("Failed to save Fadeless config", e);
            return false;
        }
    }

    private static <E extends Enum<E>> E readEnum(JsonObject json, String key, Class<E> type, E fallback) {
        if (!json.has(key)) {
            return fallback;
        }

        try {
            return Enum.valueOf(type, json.get(key).getAsString());
        } catch (IllegalArgumentException ignored) {
            Fadeless.LOGGER.warn("Invalid value for config option '{}'; using {}", key, fallback);
            return fallback;
        }
    }

    public enum OverlayFade {
        ENABLED,
        DISABLED
    }

    public enum TitleScreenFadeEnabled {
        ENABLED,
        DISABLED
    }

    public enum SubtitleFade {
        ENABLED,
        DISABLED
    }

    public enum ChatFade {
        ENABLED,
        DISABLED,
        PERMANENT
    }
}
