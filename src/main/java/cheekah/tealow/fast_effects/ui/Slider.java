package cheekah.tealow.fast_effects.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class Slider extends AbstractWidget {

    private static final int BORDER_COLOR = 0xFFD8D8D8;
    private static final int TEXT_COLOR_WHITE = 0xFFFFFFFF;
    private static final int KNOB_BORDER_COLOR = 0xFFFFFFFF;
    private static final int KNOB_BG_COLOR = 0xFF000000;

    private static final int KNOB_W = 21;
    private static final int KNOB_H = 11;

    private final int min, max;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final Runnable onChange;

    public Slider(int x, int y, int w, int min, int max, IntSupplier getter, IntConsumer setter, Runnable onChange) {
        super(x, y - KNOB_H / 2, w, KNOB_H, Component.empty());
        this.min = min;
        this.max = max;
        this.getter = getter;
        this.setter = setter;
        this.onChange = onChange;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        Font font = Minecraft.getInstance().font;
        int centerY = getY() + KNOB_H / 2;

        g.outline(getX(), centerY - 2, getWidth(), 5, BORDER_COLOR);

        int value = getter.getAsInt();
        float progress = (float) (value - min) / (max - min);
        int knobX = getX() + Math.round(progress * (getWidth() - KNOB_W));

        g.fill(knobX, getY(), knobX + KNOB_W, getY() + KNOB_H + 1, KNOB_BG_COLOR);
        g.centeredText(font, String.valueOf(value), knobX + 1 + KNOB_W / 2, centerY - 3, TEXT_COLOR_WHITE);
        g.outline(knobX, getY(), KNOB_W, KNOB_H, KNOB_BORDER_COLOR);
    }

    private void setFromMouse(double mouseX) {
        int usable = getWidth() - KNOB_W;
        double rel = Math.clamp(mouseX - getX() - KNOB_W / 2.0, 0, usable);
        int newValue = min + Math.round((float) (rel / usable) * (max - min));

        if(newValue != getter.getAsInt()) {
            setter.accept(newValue);
            onChange.run();
        }
    }

    @Override
    public ComponentPath nextFocusPath(@NonNull FocusNavigationEvent event) {
        return null;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        setFromMouse(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        setFromMouse(event.x());
    }

    @Override
    public void playDownSound(@NonNull SoundManager soundManager) {}

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}