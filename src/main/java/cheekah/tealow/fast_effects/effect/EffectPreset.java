package cheekah.tealow.fast_effects.effect;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public record EffectPreset(
        Identifier effectId,
        int duration,
        int amplifier,
        boolean infiniteDuration,
        Component currentHotkey
) {}