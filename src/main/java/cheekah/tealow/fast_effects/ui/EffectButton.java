package cheekah.tealow.fast_effects.ui;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;

import static cheekah.tealow.fast_effects.ui.EffectSelectorScreen.renderIconTexture;

public class EffectButton extends AbstractButton {

    private static final int EFFECT_SELECTED_BG_COLOR = 0x88444444;
    private static final int EFFECT_SELECTED_BORDER_COLOR = 0xFFFFFFFF;
    private static final int EFFECT_HOVERED_COLOR = 0xFFF7F7F7;

    private final Identifier effect, texture;
    private final BooleanSupplier selected;
    private final Runnable action;
    private final int clipX1, clipY1, clipX2, clipY2;

    public EffectButton(int size, Identifier effect, Identifier texture, BooleanSupplier selected, Runnable action, int clipX1, int clipY1, int clipX2, int clipY2) {
        super(0, 0, size, size, Component.empty());
        this.effect = effect;
        this.texture = texture;
        this.selected = selected;
        this.action = action;
        this.clipX1 = clipX1;
        this.clipY1 = clipY1;
        this.clipX2 = clipX2;
        this.clipY2 = clipY2;
    }

    public Identifier getEffect() {return effect;}

    @Override
    public boolean isMouseOver(double x, double y) {
        return super.isMouseOver(x, y) && x >= clipX1 && x < clipX2 && y >= clipY1 && y < clipY2;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        int x = getX(), y = getY(), s = getWidth();

        g.enableScissor(clipX1, clipY1, clipX2, clipY2);

        if(selected.getAsBoolean()) {
            g.fill(x - 2, y - 2, x + s + 2, y + s + 2, EFFECT_SELECTED_BG_COLOR);
            g.outline(x - 2, y - 2,  s + 4, s + 4, EFFECT_SELECTED_BORDER_COLOR);
        } else if(isMouseOver(mouseX, mouseY)) {
            g.outline(x - 1, y - 1, s + 2, s + 2, EFFECT_HOVERED_COLOR);
        }

        renderIconTexture(g, texture, x, y);

        g.disableScissor();
    }

    @Override
    public ComponentPath nextFocusPath(@NonNull FocusNavigationEvent navigationEvent) {
        return null;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}