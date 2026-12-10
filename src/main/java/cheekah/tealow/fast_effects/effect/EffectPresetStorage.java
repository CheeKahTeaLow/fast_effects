package cheekah.tealow.fast_effects.effect;

import cheekah.tealow.fast_effects.FastEffectsClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EffectPresetStorage {

    private static int version = 0;

    private static final List<EffectPreset> PRESETS = new ArrayList<>();
    private static final List<EffectPreset> PRESETS_VIEW = Collections.unmodifiableList(PRESETS);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fast_effects.presets.json");

    public static List<EffectPreset> getPresets() {return PRESETS_VIEW;}

    public static void add(EffectPreset preset) {
        PRESETS.add(preset);
        save();
        version++;
    }

    public static void remove(EffectPreset preset) {
        PRESETS.removeIf(p -> p == preset);
        save();
        version++;
    }

    private static void save() {
        JsonArray array = createArray();

        try {
            Path tmp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            Files.createDirectories(FILE.getParent());
            Files.writeString(tmp, GSON.toJson(array));
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            FastEffectsClient.LOGGER.error("Failed to save presets to {}", FILE, e);
        }
    }

    private static @NonNull JsonArray createArray() {
        JsonArray array = new JsonArray();

        for(EffectPreset preset : PRESETS) {
            JsonObject json = new JsonObject();

            json.addProperty("effectId", preset.effectId().toString());
            json.addProperty("duration", preset.duration());
            json.addProperty("amplifier", preset.amplifier());
            json.addProperty("isInfinite", preset.infiniteDuration());
            json.addProperty("hotkey", preset.currentHotkey().getString());

            array.add(json);
        }
        return array;
    }

    public static void load() {
        if(!Files.exists(FILE)) return;

        try(var reader = Files.newBufferedReader(FILE)) {
            JsonArray array = JsonParser.parseReader(reader).getAsJsonArray();

            PRESETS.clear();

            for(var element : array) {
                JsonObject json = element.getAsJsonObject();

                Identifier effectId = Identifier.parse(json.get("effectId").getAsString());

                if(BuiltInRegistries.MOB_EFFECT.get(effectId).isEmpty()) continue;

                EffectPreset preset = new EffectPreset(
                        effectId,
                        json.get("duration").getAsInt(),
                        json.get("amplifier").getAsInt(),
                        json.get("isInfinite").getAsBoolean(),
                        Component.literal(json.get("hotkey").getAsString())
                );

                PRESETS.add(preset);
                version++;
            }
        } catch (Exception e) {
            FastEffectsClient.LOGGER.error("Failed to load presets", e);
        }
    }

    public static void replace(EffectPreset old, EffectPreset updated) {
        for(int i = 0; i < PRESETS.size(); i++) {
            if(PRESETS.get(i) == old) {
                PRESETS.set(i, updated);
                break;
            }
        }
        save();
        version++;
    }

    public static boolean sameAs(EffectPreset a, EffectPreset b) {
        return Objects.equals(a.effectId(), b.effectId())
                && a.amplifier() == b.amplifier()
                && a.infiniteDuration() == b.infiniteDuration()
                && (a.infiniteDuration() || a.duration() == b.duration())
                && a.currentHotkey().getString().equals(b.currentHotkey().getString());
    }

    public static boolean isPresetExists(EffectPreset preset) {
        return getPresets().stream().anyMatch(p -> sameAs(p, preset));
    }

    public static int version() {return version;}
}