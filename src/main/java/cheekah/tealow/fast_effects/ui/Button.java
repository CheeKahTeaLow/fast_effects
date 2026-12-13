package cheekah.tealow.fast_effects.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;

public class Button extends AbstractButton {

    private static final int BORDER_COLOR_WHITE = 0xFFD8D8D8;
    private static final int BORDER_COLOR_GRAY = 0xFF909090;
    private static final int BORDER_COLOR_GREEN = 0xFF55FF55;
    private static final int TEXT_COLOR_WHITE = 0xFFFFFFFF;
    private static final int TEXT_COLOR_GREY = 0xFF909090;
    private static final int HOVER_COLOR = 0x67A5A5A5;
    private static final int MARK_COLOR = 0xFFD8D8D8;

    private @Nullable Runnable rightClick;
    private @Nullable BooleanSupplier marked;
    private @Nullable BooleanSupplier highlighted;
    private boolean dimmed;
    private boolean ignoreNextFocus;

    private final Runnable action;

    public Button(int x, int y, int w, int h, Component text, Runnable action) {
        super(x, y, w, h, text);
        this.action = action;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if(!active && event.button() == InputConstants.MOUSE_BUTTON_RIGHT && rightClick != null && isMouseOver(event.x(), event.y())) {
            playButtonClickSound(Minecraft.getInstance().getSoundManager());
            handleRightClick();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        Font font = Minecraft.getInstance().font;
        boolean enabled = active && !dimmed;

        if(enabled) {
            if(isHovered()) {
                g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), HOVER_COLOR);
            }
            if (isFocused()) {
                g.outline(getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, BORDER_COLOR_WHITE);
            }
        }

        boolean lit = highlighted != null && highlighted.getAsBoolean();

        int borderColor = !active ? BORDER_COLOR_GRAY : lit ? BORDER_COLOR_GREEN : BORDER_COLOR_WHITE;

        if (lit) {
            g.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x3355FF55);
        }

        g.outline(getX(), getY(), getWidth(), getHeight(), borderColor);
        g.centeredText(font, getMessage(), getX() + getWidth() / 2 + 1, getY() + (getHeight() - font.lineHeight) / 2 + 1, active ? TEXT_COLOR_WHITE : TEXT_COLOR_GREY);

        if(marked != null && marked.getAsBoolean()) {
            g.horizontalLine(getX() - 1, getX() + getWidth() + 1, getY() - 3, MARK_COLOR);
        }
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    public Button onRightClick(Runnable r) {
        rightClick = r;
        return this;
    }

    public Button marked(BooleanSupplier m) {
        marked = m;
        return this;
    }

    public Button highlighted(BooleanSupplier highlighted) {
        this.highlighted = highlighted;
        return this;
    }

    public void setDimmed(boolean d) {
        dimmed = d;
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info) {
        return info.button() == InputConstants.MOUSE_BUTTON_LEFT || (rightClick != null && info.button() == InputConstants.MOUSE_BUTTON_RIGHT);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if(event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            handleRightClick();
        } else {
            super.onClick(event, doubleClick);
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        if(rightClick != null) {
            return visible
                    && mouseX >= getX() && mouseX <= getX() + getWidth()
                    && mouseY >= getY() && mouseY <= getY() + getHeight();
        }
        return super.isMouseOver(mouseX, mouseY);
    }

    @Override
    public void setFocused(boolean focused) {
        if(focused && ignoreNextFocus) {
            ignoreNextFocus = false;
            return;
        }
        ignoreNextFocus = false;
        super.setFocused(focused);
    }

    private void handleRightClick() {
        ignoreNextFocus = true;
        if(rightClick != null) rightClick.run();
    }
}