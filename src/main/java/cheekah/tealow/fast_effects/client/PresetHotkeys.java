package cheekah.tealow.fast_effects.client;

import cheekah.tealow.fast_effects.effect.EffectEditorState;
import cheekah.tealow.fast_effects.mode.BrushMode;
import cheekah.tealow.fast_effects.effect.EffectPreset;
import cheekah.tealow.fast_effects.effect.EffectPresetStorage;
import cheekah.tealow.fast_effects.effect.Effects;
import cheekah.tealow.fast_effects.ui.HotkeyHud;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.*;

public class PresetHotkeys {

    private record Parsed(EffectPreset preset, boolean ctrl, int key) {}

    private static final List<Parsed> PARSED = new ArrayList<>();
    private static int parsedVersion = -1;

    private static Set<EffectPreset> wasDown = Collections.newSetFromMap(new IdentityHashMap<>());
    private static Set<EffectPreset> nowDown = Collections.newSetFromMap(new IdentityHashMap<>());

    private static boolean isDown(Minecraft client, int key) {
        return InputConstants.isKeyDown(client.getWindow(), key);
    }

    private static void rebuildIfNeeded() {
        if(parsedVersion == EffectPresetStorage.version()) return;
        parsedVersion = EffectPresetStorage.version();

        PARSED.clear();
        for(EffectPreset preset : EffectPresetStorage.getPresets()) {
            String[] hotkey = preset.currentHotkey().getString().split(" \\+ ");
            if(hotkey.length != 2 || hotkey[1].isEmpty()) continue;

            PARSED.add(new Parsed(preset, hotkey[0].equals("CTRL"), hotkey[1].charAt(0)));
        }
    }

    public static void tick(Minecraft client) {
        boolean ctrl = isDown(client, InputConstants.KEY_LCONTROL) || isDown(client, InputConstants.KEY_RCONTROL);
        boolean alt = isDown(client, InputConstants.KEY_LALT) || isDown(client, InputConstants.KEY_RALT);

        if(!ctrl && !alt) {
            wasDown.clear();
            return;
        }

        boolean shift = isDown(client, InputConstants.KEY_LSHIFT) || isDown(client, InputConstants.KEY_RSHIFT);
        rebuildIfNeeded();
        nowDown.clear();

        for(Parsed parsed : PARSED) {
            boolean modifierOk = !shift && (parsed.ctrl() ? (ctrl && !alt) : (alt && !ctrl));

            if(modifierOk && isDown(client, parsed.key())) {
                swallowVanilla(client, parsed.key());
                nowDown.add(parsed.preset());
                if(!wasDown.contains(parsed.preset())) {
                    EffectPreset p = parsed.preset();
                    switch (Helper.hotkeyTarget) {
                        case SELF -> {
                            Effects.apply(p.effectId(), p.duration(), p.amplifier(), p.infiniteDuration());
                            HotkeyHud.show(p);
                        }
                        case ENTITY -> {
                            UUID uuid = TargetFinder.findUuid();
                            if(uuid != null) {
                                Effects.apply(p.effectId(), p.duration(), p.amplifier(), p.infiniteDuration(), uuid);
                            }
                            HotkeyHud.show(p);
                        }
                    }
                    if(BrushMode.isEnabled()) {
                        EffectEditorState.load(parsed.preset());
                        BrushMode.resetFromEditor();
                    }
                }
            }
        }

        Set<EffectPreset> tmp = wasDown;
        wasDown = nowDown;
        nowDown = tmp;
    }

    private static void swallowVanilla(Minecraft client, int keyCode) {
        String keyName = InputConstants.Type.KEYSYM.getOrCreate(keyCode).getName();

        for(KeyMapping mapping : client.options.keyMappings) {
            if(mapping.saveString().equals(keyName)) {
                while(mapping.consumeClick()) {} // Intentionally left blank
                mapping.setDown(false);
            }
        }
    }
}