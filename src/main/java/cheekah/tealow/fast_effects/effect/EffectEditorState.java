package cheekah.tealow.fast_effects.effect;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class EffectEditorState {

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 256;

    public static final int MIN_DURATION = 15;
    public static final int MAX_DURATION = 1_000_000;

    public static final Component NO_HOTKEY = Component.literal("NONE");

    private static @Nullable Identifier effect;
    private static int amplifier = MIN_LEVEL;
    private static int duration = MIN_DURATION;
    private static boolean infinite;
    private static Component hotkey = NO_HOTKEY;
    private static boolean hasHotkey;
    private static @Nullable EffectPreset selectedPreset;

    private static EffectPreset current = build();

    private static boolean dirty = true;
    private static int derivedVersion = -1;
    private static boolean exists, canOverwrite;

    private EffectEditorState() {}

    public static @Nullable Identifier effect() {return effect;}
    public static boolean hasEffect() {return effect != null;}
    public static int amplifier() {return amplifier;}
    public static int duration() {return duration;}
    public static boolean infinite() {return infinite;}
    public static Component hotkey() {return hotkey;}
    public static boolean hasHotkey() {return hasHotkey;}
    public static @Nullable EffectPreset selectedPreset() {return selectedPreset;}
    public static EffectPreset current() {return current;}

    public static boolean presetExists() {
        ensureDerived();
        return exists;
    }

    public static boolean canOverwriteSelected() {
        ensureDerived();
        return canOverwrite;
    }

    public static void pickEffect(Identifier id) {
        effect = id;
        selectedPreset = null;
        amplifier = MIN_LEVEL;
        changed();
    }

    public static void setAmplifier(int value) {
        amplifier = Math.clamp(value, MIN_LEVEL, MAX_LEVEL);
        changed();
    }
    public static void changeAmplifier(int delta) {
        setAmplifier(amplifier + delta);
    }

    public static void setDuration(long value) {
        duration = Math.clamp(value, MIN_DURATION, MAX_DURATION);
        infinite = false;
        changed();
    }
    public static void changeDuration(int delta) {
        setDuration((long) duration + delta);
    }

    public static void toggleInfinite() {
        infinite = !infinite;
        changed();
    }

    public static void setHotkey(Component value) {
        hotkey = value;
        hasHotkey = !NO_HOTKEY.getString().equals(value.getString());
        changed();
    }

    public static void clearHotkey() {
        setHotkey(NO_HOTKEY);
    }

    public static void load(EffectPreset preset) {
        selectedPreset = preset;
        effect = Effects.exists(preset.effectId()) ? preset.effectId() : null;
        amplifier = Math.clamp(preset.amplifier(), MIN_LEVEL, MAX_LEVEL);
        duration = Math.clamp(preset.duration(), MIN_DURATION, MAX_DURATION);
        infinite = preset.infiniteDuration();
        hotkey = preset.currentHotkey();
        hasHotkey = !NO_HOTKEY.getString().equals(hotkey.getString());
        changed();
    }

    public static void saveAsNew() {
        EffectPresetStorage.add(current);
    }

    public static void overwriteSelected() {
        if(selectedPreset == null) return;
        EffectPresetStorage.replace(selectedPreset, current);
        selectedPreset = current;
        dirty = true;
    }

    public static void onPresetRemoved(EffectPreset preset) {
        if(selectedPreset == preset) selectedPreset = null;
        dirty = true;
    }

    private static EffectPreset build() {
        return new EffectPreset(effect, duration, amplifier, infinite, hotkey);
    }

    private static void changed() {
        current = build();
        dirty = true;
    }

    private static void ensureDerived() {
        int version = EffectPresetStorage.version();
        if(!dirty && version == derivedVersion) return;

        dirty = false;
        derivedVersion = version;

        exists = EffectPresetStorage.isPresetExists(current);
        canOverwrite = selectedPreset != null
                && effect != null
                && !EffectPresetStorage.sameAs(current, selectedPreset)
                && EffectPresetStorage.getPresets().stream().noneMatch(
                        p -> p != selectedPreset && EffectPresetStorage.sameAs(p, current)
        );


    }
}