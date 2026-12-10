package cheekah.tealow.fast_effects.mode;

import cheekah.tealow.fast_effects.client.TargetFinder;
import cheekah.tealow.fast_effects.effect.EffectEditorState;
import cheekah.tealow.fast_effects.effect.Effects;
import cheekah.tealow.fast_effects.client.Helper;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BrushMode {

    private static final Component SELECT_AN_EFFECT =  Component.translatable("text.fast_effects.select_an_effect");

    private record Settings(Identifier effect, int duration, int amplifier, boolean infinite) {}

    private static @Nullable Settings settings;
    private static final Map<UUID, Long> APPLIED = new HashMap<>();
    private static boolean enabled = false;

    public static boolean isEnabled() {return enabled;}

    public static void reset(Identifier effect, int duration, int amplifier, boolean infinite) {
        enabled = true;
        var tmp = new Settings(effect, duration, amplifier, infinite);
        if(tmp.equals(settings)) return;
        settings = tmp;
        APPLIED.clear();
    }

    public static void pause() {
        enabled = false;
    }

    public static void end() {
        enabled = false;
        settings = null;
        APPLIED.clear();
    }

    public static void tick() {
        UUID target = TargetFinder.findUuid();
        if(target == null) return;

        long now = Util.getMillis();
        Long last = APPLIED.get(target);

        if(last != null) {
            if(settings.infinite()) return;
            if(now - last < settings.duration() * 1000L) return;
        }

        Effects.apply(settings.effect(), settings.duration(), settings.amplifier(), settings.infinite(), target);
        APPLIED.put(target, now);
    }

    public static void showMessageOnChange(Minecraft client) {
        Component name =  BrushMode.isEnabled()
                ? Component.translatable("text.fast_effects.brush_mode.enabled")
                : Component.translatable("text.fast_effects.brush_mode.disabled");

        client.player.sendOverlayMessage(name);
    }

    public static void showMessageSelectAnEffect(Minecraft client) {
        client.player.sendOverlayMessage(SELECT_AN_EFFECT);
    }

    public static void resetFromEditor() {
        Helper.hotkeyTarget = Helper.HotkeyTarget.ENTITY;
        reset(EffectEditorState.effect(),
              EffectEditorState.duration(),
              EffectEditorState.amplifier(),
              EffectEditorState.infinite()
        );
    }
}