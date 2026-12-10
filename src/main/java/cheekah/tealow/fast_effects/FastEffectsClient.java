package cheekah.tealow.fast_effects;

import cheekah.tealow.fast_effects.client.KeyActions;
import cheekah.tealow.fast_effects.client.ModKeyMappings;
import cheekah.tealow.fast_effects.mode.BrushMode;
import cheekah.tealow.fast_effects.ui.HotkeyHud;
import cheekah.tealow.fast_effects.client.PresetHotkeys;
import cheekah.tealow.fast_effects.effect.EffectPresetStorage;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FastEffectsClient implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("fast_effects");

    @Override
    public void onInitializeClient() {
        EffectPresetStorage.load();
        ModKeyMappings.init();
        HotkeyHud.register();

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if(client.player == null || client.gui.screen() != null) return;
            PresetHotkeys.tick(client);
        });
        ClientTickEvents.END_CLIENT_TICK.register(KeyActions::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> BrushMode.end());
    }
}