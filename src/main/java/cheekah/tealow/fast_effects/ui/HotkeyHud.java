package cheekah.tealow.fast_effects.ui;

import cheekah.tealow.fast_effects.effect.EffectPreset;
import cheekah.tealow.fast_effects.effect.Effects;
import cheekah.tealow.fast_effects.client.Helper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import static cheekah.tealow.fast_effects.ui.EffectSelectorScreen.renderIconTexture;

public class HotkeyHud {

    private static final long SHOW_MS = 2000;
    private static final int ICON = 18;
    private static final int PAD = 4;
    private static final int BG_COLOR = 0x90000000;
    private static final int Y_FROM_BOTTOM = 105;

    private static @Nullable EffectPreset shown;
    private static long shownAt;

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Helper.id("hotkey_hud"),
                HotkeyHud::extract
        );
    }

    public static void show(EffectPreset preset) {
        shown = preset;
        shownAt = Util.getMillis();
    }

    private static void extract(GuiGraphicsExtractor g, DeltaTracker delta) {
        EffectPreset preset = shown;
        if(preset == null) return;

        if(Util.getMillis() - shownAt > SHOW_MS) {
            shown = null;
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;

        Component title = Component.empty().append(
                Effects.getName(preset.effectId())).append(
                Component.literal(" " + preset.amplifier()));
        Component sub = preset.infiniteDuration()
                ? EffectSelectorScreen.INFINITE_TEXT
                : Helper.formatTime(preset.duration());

        int textW = Math.max(font.width(title), font.width(sub));
        int contentH = font.lineHeight * 2 + 2;
        int boxW = PAD + ICON + PAD + textW + PAD;
        int boxH = contentH + PAD * 2;

        int x = minecraft.getWindow().getGuiScaledWidth() / 2 - boxW / 2;
        int y = minecraft.getWindow().getGuiScaledHeight() - Y_FROM_BOTTOM;

        g.fill(x, y, x + boxW, y + boxH, BG_COLOR);
        g.outline(x, y, boxW, boxH, 0xFFD8D8D8);

        renderIconTexture(g, Effects.getTexturePath(preset.effectId()), x + PAD, y + PAD + (contentH - ICON), ICON);

        int textX = x + PAD + ICON + PAD;
        int textY = y + PAD;
        g.text(font, title, textX, textY, 0xFFFFFFFF);
        g.text(font, sub, textX, textY + font.lineHeight + 2, 0xFF909090);
    }
}