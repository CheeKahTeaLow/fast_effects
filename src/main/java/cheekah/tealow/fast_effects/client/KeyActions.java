package cheekah.tealow.fast_effects.client;

import cheekah.tealow.fast_effects.effect.EffectEditorState;
import cheekah.tealow.fast_effects.effect.Effects;
import cheekah.tealow.fast_effects.mode.BrushMode;
import cheekah.tealow.fast_effects.ui.EffectSelectorScreen;
import net.minecraft.client.Minecraft;

import java.util.UUID;

public final class KeyActions {

    private KeyActions() {}

    public static void tick(Minecraft client) {
        while(ModKeyMappings.OPEN_EFFECTS.consumeClick()) openWindow(client);
        while(ModKeyMappings.CHANGE_DEFAULT_APPLIER.consumeClick()) changeTarget(client);
        while(ModKeyMappings.TOGGLE_BRUSH_MODE.consumeClick()) toggleBrush(client);
        while(ModKeyMappings.CLEAR_EFFECT.consumeClick()) clearEffects(client);

        tickBrush(client);
    }

    private static void openWindow(Minecraft client) {
        if(client.player == null) return;
        client.gui.setScreen(new EffectSelectorScreen());
    }

    private static void clearEffects(Minecraft client) {
        if(client.player == null || client.gui.screen() != null) return;

        if(Helper.hotkeyTarget == Helper.HotkeyTarget.SELF) {
            Effects.clear();
        } else {
            UUID uuid = TargetFinder.findUuid();
            if(uuid != null) Effects.clear(uuid.toString());
        }
    }

    private static void changeTarget(Minecraft client) {
        if(BrushMode.isEnabled() || client.player == null) return;

        Helper.hotkeyTarget = Helper.HotkeyTarget.next();
        Helper.HotkeyTarget.showMessageOnChange(client);
    }

    private static void toggleBrush(Minecraft client) {
        if(client.player == null) return;
        if(BrushMode.isEnabled()) {
            BrushMode.pause();
            BrushMode.showMessageOnChange(client);
        }
        else if(EffectEditorState.hasEffect()) {
            BrushMode.resetFromEditor();
            BrushMode.showMessageOnChange(client);
        }
        else {
            BrushMode.showMessageSelectAnEffect(client);
        }
    }

    private static void tickBrush(Minecraft client) {
        if(!BrushMode.isEnabled() || client.player == null || client.gui.screen() != null) return;
        BrushMode.tick();
    }
}