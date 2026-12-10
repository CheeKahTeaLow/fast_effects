package cheekah.tealow.fast_effects.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class HotkeyButton extends AbstractButton {

    private static final Component LISTENING = Component.translatable("text.fast_effects.hotkey.listening");

    private static final int BORDER_COLOR = 0xFFD8D8D8;
    private static final int TEXT_COLOR_WHITE = 0xFFFFFFFF;
    private static final int TEXT_COLOR_GREY = 0xFF909090;
    private static final int HOVER_COLOR = 0x67A5A5A5;
    private static final int HOTKEY_BG_COLOR = 0x67000000;

    private final Supplier<Component> hotkey;
    private final BooleanSupplier listening;
    private final Runnable onStartListening;

    public HotkeyButton(int x, int centerY, int h, Supplier<Component> hotkey, BooleanSupplier listening, Runnable onStartListening) {
        super(x, centerY - h / 2, 0, h, Component.empty());
        this.hotkey = hotkey;
        this.listening = listening;
        this.onStartListening = onStartListening;
        setWidth(Minecraft.getInstance().font.width(hotkey.get()) + 5);
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        onStartListening.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        Font font = Minecraft.getInstance().font;
        boolean isListening = listening.getAsBoolean();

        Component text = isListening ? LISTENING : hotkey.get();
        setWidth(font.width(text) + 5);

        int x1 = getX(), y1 = getY(), x2 = x1 + getWidth(), y2 = y1 + getHeight();

        g.fill(x1, y1, x2, y2, HOTKEY_BG_COLOR);
        if(!isListening) {
            if(isHovered()) g.fill(x1, y1, x2, y2, HOVER_COLOR);

            if(isFocused()) {
                g.outline(getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, BORDER_COLOR);
            }
        }
        g.outline(x1, y1, getWidth(), getHeight(), BORDER_COLOR);
        g.centeredText(font, text, x1 + getWidth() / 2 + 1, y1 + getHeight() / 2 - 3, isListening ? TEXT_COLOR_GREY : TEXT_COLOR_WHITE);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}