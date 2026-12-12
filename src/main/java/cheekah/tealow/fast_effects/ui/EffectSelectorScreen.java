package cheekah.tealow.fast_effects.ui;

import cheekah.tealow.fast_effects.client.TargetFinder;
import cheekah.tealow.fast_effects.effect.EffectEditorState;
import cheekah.tealow.fast_effects.mode.BrushMode;
import cheekah.tealow.fast_effects.effect.EffectPreset;
import cheekah.tealow.fast_effects.effect.EffectPresetStorage;
import cheekah.tealow.fast_effects.effect.Effects;
import cheekah.tealow.fast_effects.client.Helper;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import org.jspecify.annotations.NonNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.IntConsumer;

import static cheekah.tealow.fast_effects.client.ModKeyMappings.*;
import static cheekah.tealow.fast_effects.ui.UiConstants.*;

public class EffectSelectorScreen extends Screen {

    private record QuickValue(Component label, int value) {}

    private static final Options KEYS = Minecraft.getInstance().options;

    private static List<Identifier> effects = List.of();
    private static List<EffectPreset> presets;
    private final List<EffectButton> effectButtons = new ArrayList<>();

    private static EditBox durationInput;
    private static Button brushBtn, yourselfBtn, applyBtn, saveBtn, clearBtn, updateBtn;
    private static HotkeyButton hotkeyBtn;

    private static Helper.KeyModifier pendingModifier;
    private static int pendingKey;
    private static boolean listeningForAKey;

    private static Component hotkeyError;

    private static long tooltipStartHotkeyError;

    private static int scrollMainY, scrollPresetsY;
    private static int mouseX, mouseY;

    private static UUID targetUuid;
    private static GuiGraphicsExtractor g;
    private static Font font_;

    private static final Component
        YOURSELF = Component.translatable("text.fast_effects.button.effect.self"),
        APPLY = Component.translatable("text.fast_effects.button.effect.entity"),
        SAVE = Component.translatable("text.fast_effects.button.preset.save"),
        MINUS = Component.literal("-"),
        PLUS = Component.literal("+"),
        MAX_LEVEL_TEXT = Component.literal("MAX"),
        INFINITY_DURATION_TEXT = Component.literal("INF"),
        INFINITE_TEXT_SHORT = Component.translatable("text.fast_effects.infinite.short"),
        HOTKEY_TEXT = Component.translatable("text.fast_effects.hotkey"),
        DURATION_TEXT = Component.translatable("text.fast_effects.duration"),
        BRUSH_MODE = Component.translatable("text.fast_effects.button.brush_mode"),
        CLEAR_EFFECTS_TEXT = Component.translatable("text.fast_effects.button.effect.clear"),
        UPDATE_PRESET_TEXT = Component.translatable("text.fast_effects.button.preset.update");

    private static final List<QuickValue>
        FAST_LEVELS = List.of(
            new QuickValue(Component.literal("III"), 3),
            new QuickValue(Component.literal("V"), 5),
            new QuickValue(Component.literal("X"), 10)
        ),
        FAST_DURATIONS = List.of(
            new QuickValue(Component.translatable("text.fast_effects.fast_duration.first"), 60),
            new QuickValue(Component.translatable("text.fast_effects.fast_duration.second"), 1800),
            new QuickValue(Component.translatable("text.fast_effects.fast_duration.third"), 3600)
        );

    public static final Component INFINITE_TEXT = Component.translatable("text.fast_effects.infinite");

    private static final Component
        NO_SHIFT = Component.translatable("text.fast_effects.hotkey.no_shift"),
        NEED_MODIFIER = Component.translatable("text.fast_effects.hotkey.need_modifier"),
        HOTKEY_RESERVED = Component.translatable("text.fast_effects.hotkey.reserved"),
        DELETE_HINT = Component.translatable("text.fast_effects.preset.delete");

    private static final Tooltip
        PRESET_EXISTS = Tooltip.create(Component.translatable("text.fast_effects.preset.exist")),
        SELECT_AN_EFFECT = Tooltip.create(Component.translatable("text.fast_effects.select_an_effect")),
        REMOVE_THE_HOTKEY = Tooltip.create(Component.translatable("text.fast_effects.hotkey.remove")),
        MISSING_ENTITY = Tooltip.create(Component.translatable("text.fast_effects.missing_entity")),
        COMMAND_NOT_AVAILABLE = Tooltip.create(Component.translatable("text.fast_effects.command_not_available")),

        CLEAR_EFFECT = Tooltip.create(
            Component.translatable("text.fast_effects.clear.description").append(
            Component.translatable("text.fast_effects.use"))
        ),
        DEFAULT_TARGET = Tooltip.create(
            Component.translatable("text.fast_effects.target.pick_default").append(
            Component.translatable("text.fast_effects.toggle"))
        ),
        BRUSH_MODE_DESCRIPTION = Tooltip.create(
            Component.translatable("text.fast_effects.brush_mode.description").append(
            Component.translatable("text.fast_effects.toggle").append(
            Component.translatable("text.fast_effects.shift")))
        ),
        BRUSH_MODE_DESCRIPTION_EXTENDED = Tooltip.create(
            Component.translatable("text.fast_effects.brush_mode.description").append(
            Component.translatable("text.fast_effects.toggle").append(
            Component.translatable("text.fast_effects.brush_mode.description.extended")))
        );

    private static final int MAX_VIEW_W = 456;
    private static final int MAX_VIEW_H = 256;

    private static final long DELETE_HOLD_MS = 1000;
    private static final long DELETE_DELAY_MS = 300;
    private static final long DELETE_HINT_DELAY_MS = 1000;

    private static int heldPresetIndex = -1;
    private static long presetZoneHoverStart = -1;
    private static long holdStart;

    private static int widthCenter;

    private static int windowX, windowY, windowW, windowH;
    private static int rightPadding, leftPadding, topPadding;

    private static int windowRightBorder;

    private static int separatorY;

    private static int selectedEffectNameY;

    private static int presetsX, presetsY, presetsY1, presetsX1;
    private static int presetsXStart, presetsYStart;
    private static int presetsWidth, presetsHeight;

    private static boolean isEffectCommandAvailable;

    public EffectSelectorScreen() {
        super(Component.literal("FastEffects"));
        effects = Effects.getEffects();
    }

    private static String getDurationValue() {
        return Component.translatable("text.fast_effects.duration.value", EffectEditorState.duration()).getString();
    }

    @Override
    public void removed() {
        if (durationInput.isFocused()) applyDurationInput();
        if(BrushMode.isEnabled()) BrushMode.resetFromEditor();
        super.removed();
    }

    @Override
    protected void init() {
        super.init();

        font_ = this.font;

        // 456x256

        int viewW = Math.min(this.width, MAX_VIEW_W);
        int viewH = Math.min(this.height, MAX_VIEW_H);
        int offX = (this.width - viewW) / 2;
        int offY = (this.height - viewH) / 2;

        windowX = offX + MARGIN;
        windowY = offY + MARGIN;

        leftPadding = windowX + PADDING;
        topPadding = windowY + PADDING;
        presetsYStart = windowY + PADDING;

        widthCenter = offX + viewW / 2;

        rightPadding = offX + viewW - PADDING - MARGIN;

        windowW = viewW - MARGIN * 2;
        windowH = viewH - MARGIN * 2;
        windowRightBorder = offX + viewW - MARGIN - 1;

        separatorY = offY + (int) (viewH * 0.41796875); // 107 px

        selectedEffectNameY = offY + (int) (viewH * 0.58984375); // 151 px
        int levelY = offY + (int) (viewH * 0.63671875); // 163 px

        // Slider
        int levelSliderW = widthCenter - leftPadding;
        int levelSliderY = levelY + CONTROL_BUTTON_SIZE / 2;

        addRenderableWidget(new Slider(leftPadding, levelSliderY, levelSliderW, EffectEditorState.MIN_LEVEL, EffectEditorState.MAX_LEVEL, EffectEditorState::amplifier, EffectEditorState::setAmplifier, () -> {}));

        // Duration input
        int durationY = offY + (int) (viewH * 0.73046875); // 187 px

        durationInput = new EditBox(font_, leftPadding, durationY, widthCenter - leftPadding, CONTROL_BUTTON_SIZE, Component.empty()) {
            @Override
            public ComponentPath nextFocusPath(@NonNull FocusNavigationEvent event) {
                return null;
            }
        };
        durationInput.setMaxLength(50);
        updateDurationInput();

        addRenderableWidget(durationInput);

        presetsX = offX + (int) (viewW * 0.73684210526315); // 336 px
        presetsY = windowY;
        presetsY1 = separatorY;
        presetsX1 = windowRightBorder;
        presetsXStart = presetsX + PADDING;
        presetsWidth = windowRightBorder - presetsXStart - PADDING;
        presetsHeight = separatorY - presetsY;

        // Effect buttons
        effectButtons.clear();
        for(Identifier effect : effects) {
            effectButtons.add(addRenderableWidget(new EffectButton(
                    EFFECT_ICON_SIZE, effect, Effects.getTexturePath(effect),
                    () -> effect.equals(EffectEditorState.effect()),
                    () -> EffectEditorState.pickEffect(effect),
                    windowX, topPadding - 2, presetsX, separatorY - PADDING + 3
            )));
        }
        layoutEffects();

        // Control buttons
        int minusX = widthCenter + 20;
        int plusX = minusX + CONTROL_BUTTON_SIZE + 3;

        int firstFastX = plusX + CONTROL_BUTTON_SIZE + 6;

        int afterLevels = addQuickRow(firstFastX, levelY, FAST_LEVELS, EffectEditorState::setAmplifier);

        addRenderableWidget(new Button(minusX, levelY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, MINUS, () -> EffectEditorState.changeAmplifier(-1)));
        addRenderableWidget(new Button(plusX, levelY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, PLUS, () -> EffectEditorState.changeAmplifier(1)));
        addRenderableWidget(new Button(afterLevels + 3, levelY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, MAX_LEVEL_TEXT, () -> EffectEditorState.setAmplifier(EffectEditorState.MAX_LEVEL)));

        int afterDurations = addQuickRow(firstFastX, durationY, FAST_DURATIONS, v -> {
            EffectEditorState.setDuration(v);
            updateDurationInput();
        });

        addRenderableWidget(new Button(minusX, durationY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, MINUS, () -> {
            EffectEditorState.changeDuration(-1);
            updateDurationInput();
        }));
        addRenderableWidget(new Button(plusX, durationY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, PLUS, () -> {
            EffectEditorState.changeDuration(1);
            updateDurationInput();
        }));
        addRenderableWidget(new Button(afterDurations + 3, durationY, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, INFINITY_DURATION_TEXT, () -> {
            EffectEditorState.toggleInfinite();
            updateDurationInput();
        }));

        // Apply and save buttons
        int applyW = 104;

        int applyTextW = font_.width(APPLY);
        int yourselfTextW = font_.width(YOURSELF);
        int saveTextW = font_.width(SAVE);

        int maxTextWidth = Math.max(applyTextW, Math.max(yourselfTextW, saveTextW));
        if (maxTextWidth >= applyW) applyW = maxTextWidth + 6;

        if(applyW * 3 >= windowW - PADDING * 2) {
            applyW = windowW / 3 - (MARGIN * 2 - PADDING * 2);
        }
        int applyX = widthCenter - applyW / 2;
        int applyY = offY + viewH - MARGIN - 24;
        int applyH = 16;

        int yourselfX = applyX - applyW - 4;
        int saveX = applyX + applyW + 4;

        yourselfBtn = addRenderableWidget(new Button(yourselfX, applyY, applyW, applyH, YOURSELF, () -> {
            EffectPreset p = EffectEditorState.current();
            Effects.apply(p.effectId(), p.duration(), p.amplifier(), p.infiniteDuration());
            onClose();
            })
            .onRightClick(() -> {if(!BrushMode.isEnabled()) Helper.hotkeyTarget = Helper.HotkeyTarget.SELF;})
            .marked(() -> Helper.hotkeyTarget == Helper.HotkeyTarget.SELF)
        );
        applyBtn = addRenderableWidget(new Button(applyX, applyY, applyW, applyH, APPLY, () -> {
            if(targetUuid == null) return;
            EffectPreset p = EffectEditorState.current();
            Effects.apply(p.effectId(), p.duration(), p.amplifier(), p.infiniteDuration(), targetUuid);
            onClose();
            })
            .onRightClick(() -> Helper.hotkeyTarget = Helper.HotkeyTarget.ENTITY)
            .marked(() -> Helper.hotkeyTarget == Helper.HotkeyTarget.ENTITY)
        );
        saveBtn = addRenderableWidget(new Button(saveX, applyY, applyW, applyH, SAVE, EffectEditorState::saveAsNew));

        // BrushMode and clear buttons
        int brushW = 104;
        int brushTextW = font_.width(BRUSH_MODE);
        int clearTextW = font_.width(CLEAR_EFFECTS_TEXT);

        int maxTextW = Math.max(brushTextW, clearTextW);
        if(maxTextW >= brushW) brushW = maxTextW + 6;

        if(brushW * 2 >= widthCenter - MARGIN - PADDING * 2) {
            brushW = (widthCenter - MARGIN) / 2 - (MARGIN * 2 - PADDING * 2);
        }
        int brushH = 16;
        int brushX = leftPadding;
        int brushY = separatorY + 8;

        int clearX = brushX + brushW + 4;

        brushBtn = addRenderableWidget(new Button(brushX, brushY, brushW, brushH, BRUSH_MODE, () -> {
            if(BrushMode.isEnabled()) BrushMode.pause();
            else BrushMode.resetFromEditor();
        }).highlighted(BrushMode::isEnabled));

        clearBtn = addRenderableWidget(new Button(clearX, brushY, brushW, brushH, CLEAR_EFFECTS_TEXT, () -> {
            if(Helper.hotkeyTarget == Helper.HotkeyTarget.SELF) {
                Effects.clear();
            } else {
                Effects.clear(targetUuid.toString());
            }
        }));

        // Hotkey button
        int hotkeyX = widthCenter + 20;
        int hotkeyCenteredY = separatorY + 16;
        int hotkeyH = font_.lineHeight + 4;

        hotkeyBtn = addRenderableWidget(new HotkeyButton(hotkeyX, hotkeyCenteredY, hotkeyH,
                () -> EffectEditorState.hasHotkey() ? EffectEditorState.hotkey() : HOTKEY_TEXT,
                () -> listeningForAKey,
                () -> listeningForAKey = true)
        );

        // Update button
        int updateW = 104;

        int updateTextW = font_.width(UPDATE_PRESET_TEXT);
        if(updateTextW >= updateW) updateW = 130;

        int updateX = windowRightBorder - updateW - PADDING;
        int updateY = separatorY + 8;
        int updateH = 16;

        updateBtn = addRenderableWidget(new Button(updateX, updateY, updateW, updateH, UPDATE_PRESET_TEXT, EffectEditorState::overwriteSelected));

        heldPresetIndex = -1;

        isEffectCommandAvailable = Helper.isCommandAvailable();

        presets = EffectPresetStorage.getPresets();
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics , mouseX, mouseY, partialTick);
        EffectSelectorScreen.g = graphics;
        EffectSelectorScreen.mouseX = mouseX;
        EffectSelectorScreen.mouseY = mouseY;

        targetUuid = TargetFinder.findUuid();

        Identifier hoveredEffect = effectButtons.stream()
                .filter(button -> button.isMouseOver(mouseX, mouseY))
                .map(EffectButton::getEffect)
                .findFirst().orElse(null);

        renderBackground();
        updatePresetHold();
        renderPresets();
        updateButtonStates();
        updateDurationInputTooltip();
        renderHotkeyErrorTooltip();
        renderDeletePresetTooltip();

        if(EffectEditorState.hasEffect()) {
            g.centeredText(font_, Effects.getName(EffectEditorState.effect()), (widthCenter + (leftPadding + windowX) / 2) / 2, selectedEffectNameY, TEXT_COLOR);
        }

        if(hoveredEffect != null &&
           !(Util.getMillis() - tooltipStartHotkeyError <= 3000)) {
            renderEffectNameTooltip(hoveredEffect);
        }
    }

    private static void renderBackground() {
        g.outline(windowX, windowY, windowW, windowH, BORDER_COLOR);
        g.horizontalLine(windowX, windowRightBorder, separatorY, BORDER_COLOR);
        g.verticalLine(presetsX, windowY, separatorY, BORDER_COLOR);
    }

    private static void renderEffectNameTooltip(Identifier effect) {
        g.tooltip(font_, tip(Effects.getName(effect)), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null);
    }

    private static void renderHotkeyErrorTooltip() {
        if(Util.getMillis() - tooltipStartHotkeyError >= 3000) {
            hotkeyError = null;
            tooltipStartHotkeyError = -1;
            return;
        }

        g.tooltip(font_, tip(hotkeyError), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null);
    }

    private static void renderDeletePresetTooltip() {
        boolean inZone = !presets.isEmpty() && isInsideAbsolute(presetsX, presetsY, presetsX1, presetsY1);

        if(!inZone || heldPresetIndex >= 0) {
            presetZoneHoverStart = -1;
            return;
        }

        long now = Util.getMillis();
        if(presetZoneHoverStart < 0) presetZoneHoverStart = now;

        if(now - presetZoneHoverStart < DELETE_HINT_DELAY_MS) return;
        if(now - tooltipStartHotkeyError <= 3000) return;

        g.tooltip(font_, tip(DELETE_HINT), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null);
    }

    private static void renderPresets() {
        int x = presetsXStart;
        int y = presetsYStart - scrollPresetsY;
        int width = windowRightBorder - x - PADDING;

        g.enableScissor(presetsXStart, presetsYStart, windowRightBorder, separatorY - PADDING + 2);

        for(int i = 0; i < presets.size(); i++) {
            int rowY = y + i * PRESET_ROW_HEIGHT;

            boolean hovered = isInsideRelative(x, rowY, width, PRESET_ROW_VISIBLE_HEIGHT);

            if(hovered) {
                g.fill(x, rowY, x + width, rowY + PRESET_ROW_VISIBLE_HEIGHT, HOVER_COLOR);
            }

            if(presets.get(i) == EffectEditorState.selectedPreset()) {
                g.outline(x, rowY, width, PRESET_ROW_VISIBLE_HEIGHT, BORDER_COLOR);
            }

            if(i == heldPresetIndex) {
                long elapsed = Util.getMillis() - holdStart - DELETE_DELAY_MS;
                if(elapsed > 0) {
                    float progress = Math.min(1f, elapsed / (float) DELETE_HOLD_MS);
                    g.fill(x, rowY, x + Math.round(width * progress), rowY + PRESET_ROW_VISIBLE_HEIGHT, DELETE_PROGRESS_COLOR);
                }
            }

            EffectPreset preset = presets.get(i);

            renderIconTexture(g, Effects.getTexturePath(preset.effectId()), x + 2, rowY);

            int durationTextX = x + 1 + EFFECT_ICON_SIZE + 4 + 21;

            Component text = INFINITE_TEXT;

            if(durationTextX + font_.width(INFINITE_TEXT) >= rightPadding) {
                text = INFINITE_TEXT_SHORT;
            }

            g.text(font_, preset.currentHotkey(), x + EFFECT_ICON_SIZE + 4, rowY + 3, TEXT_COLOR_WHITE);
            g.text(font_, String.valueOf(preset.amplifier()), x + EFFECT_ICON_SIZE + 4, rowY + font_.lineHeight + 4, TEXT_COLOR_WHITE);
            g.text(font_,
                    preset.infiniteDuration() ? text : Helper.formatTime(preset.duration()),
                    durationTextX,
                    rowY + font_.lineHeight + 4,
                    TEXT_COLOR_WHITE
            );
        }

        g.disableScissor();
    }

    public static void renderIconTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y) {
        renderIconTexture(graphics, texture, x, y, EFFECT_ICON_SIZE);
    }

    public static void renderIconTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int iconSize) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED, texture,
                x, y, 0.0F, 0.0F,
                iconSize, iconSize, iconSize, iconSize
        );
    }

    private int addQuickRow(int firstX, int y, List<QuickValue> values, IntConsumer onPick) {
        int x = firstX;
        for(QuickValue value : values) {
            addRenderableWidget(new Button(x, y, CONTROL_BUTTON_SIZE, CONTROL_BUTTON_SIZE, value.label(), () -> onPick.accept(value.value())));
            x += CONTROL_BUTTON_SIZE + 3;
        }

        return x;
    }

    private static void setHotkeyError(Component error) {
        hotkeyError = error;
        tooltipStartHotkeyError = Util.getMillis();
    }

    private void layoutEffects() {
        int x = leftPadding, y = topPadding - scrollMainY;
        for(EffectButton button : effectButtons) {
            button.setPosition(x, y);
            button.visible = y + EFFECT_ICON_SIZE > topPadding - 2 && y < separatorY - PADDING + 3;

            x += EFFECT_SIZE;
            if(x + EFFECT_ICON_SIZE > presetsX) {
                x = leftPadding;
                y += EFFECT_SIZE;
            }
        }
    }

    private static int presetIndexAt(int mouseY) {
        if(presets.isEmpty() || !isInsideRelative(presetsXStart, presetsYStart, presetsWidth, presetsHeight)) {
            return -1;
        }

        int relativeY = mouseY - presetsYStart + scrollPresetsY;
        int index = relativeY / PRESET_ROW_HEIGHT;
        int offsetInRow = relativeY % PRESET_ROW_HEIGHT;

        return offsetInRow < PRESET_ROW_VISIBLE_HEIGHT && index >= 0 && index < presets.size() ? index : -1;
    }

    private static List<ClientTooltipComponent> tip(Component text) {
        return List.of(ClientTooltipComponent.create(text.getVisualOrderText()));
    }

    private static boolean isReservedHotkey(Helper.KeyModifier modifier, int key) {
        int dropItem = KeyMappingHelper.getBoundKeyOf(KEYS.keyDrop).getValue();
        int narrator = GLFW.GLFW_KEY_B;
        int moveForward = KeyMappingHelper.getBoundKeyOf(KEYS.keyUp).getValue();
        int moveBackward = KeyMappingHelper.getBoundKeyOf(KEYS.keyDown).getValue();
        int moveLeft = KeyMappingHelper.getBoundKeyOf(KEYS.keyLeft).getValue();
        int moveRight = KeyMappingHelper.getBoundKeyOf(KEYS.keyRight).getValue();
        Helper.KeyModifier ctrl = Helper.KeyModifier.CTRL;

        return key == dropItem && modifier == ctrl ||
               key == narrator && modifier == ctrl ||
               key == moveForward && modifier == ctrl ||
               key == moveBackward && modifier == ctrl ||
               key == moveLeft && modifier == ctrl ||
               key == moveRight && modifier == ctrl;
    }

    private static void buildHotkeyText() {
        if(pendingModifier.equals(Helper.KeyModifier.SHIFT)) {
            setHotkeyError(NO_SHIFT);
        } else
        if(isReservedHotkey(pendingModifier, pendingKey)) {
            setHotkeyError(HOTKEY_RESERVED);
        } else
        if(pendingModifier.equals(Helper.KeyModifier.NONE)) {
            setHotkeyError(NEED_MODIFIER);
        } else {
            EffectEditorState.setHotkey(Component.literal(String.format("%s + %s", pendingModifier.equals(Helper.KeyModifier.CTRL) ? "CTRL" : "ALT", (char) pendingKey)));
        }
    }

    private static void deletePreset(EffectPreset preset) {
        EffectPresetStorage.remove(preset);
        presets = EffectPresetStorage.getPresets();

        int visibleHeight = separatorY - topPadding * 2;
        int maxScroll = Math.max(0, presets.size() * EFFECT_SIZE - visibleHeight);
        scrollPresetsY = Math.min(scrollPresetsY, maxScroll / EFFECT_SIZE * EFFECT_SIZE);

        EffectEditorState.onPresetRemoved(preset);
    }

    private static void applyDurationInput() {
        String value = durationInput.getValue();

        if(value.isEmpty()) {
            updateDurationInput();
            return;
        }

        try {
            EffectEditorState.setDuration(Long.parseLong(value));
        } catch (NumberFormatException e) {
            updateDurationInput();
        }

        durationInput.setFocused(false);
        updateDurationInput();
    }


    public static void updateDurationInput() {
        if(durationInput == null || durationInput.isFocused()) return;

        if(EffectEditorState.infinite()) durationInput.setValue(DURATION_TEXT.getString() + INFINITE_TEXT.getString());
        else durationInput.setValue(DURATION_TEXT.getString() + getDurationValue());
    }

    private static boolean isInsideAbsolute(int x, int y, int x1, int y1) {
        return mouseX >= x &&
               mouseX <  x1 &&
               mouseY >= y &&
               mouseY <  y1;
    }

    private static boolean isInsideRelative(int x, int y, int w, int h) {
        return mouseX >= x &&
               mouseX <  x + w &&
               mouseY >= y &&
               mouseY <  y + h;
    }

    private static void updateDurationInputTooltip() {
        long now = Util.getMillis();
        boolean otherTooltipActive = now - tooltipStartHotkeyError <= 3000;

        if(!otherTooltipActive) {
            durationInput.setTooltip(Tooltip.create(Helper.formatTime(EffectEditorState.duration())));
        }
        if(EffectEditorState.infinite()) {
            durationInput.setTooltip(null);
        }
    }

    private static void updatePresetHold() {
        if(heldPresetIndex < 0) return;

        if(presetIndexAt(mouseY) != heldPresetIndex) {
            heldPresetIndex = -1;
            return;
        }

        if(Util.getMillis() - holdStart >= DELETE_DELAY_MS + DELETE_HOLD_MS) {
            deletePreset(presets.get(heldPresetIndex));
            heldPresetIndex = -1;
        }
    }

    private static boolean isShiftDown() {
        Window window = Minecraft.getInstance().getWindow();
        return InputConstants.isKeyDown(window, InputConstants.KEY_LSHIFT)
            || InputConstants.isKeyDown(window, InputConstants.KEY_RSHIFT);
    }

    private static void updateButtonStates() {
        long now = Util.getMillis();
        boolean otherTooltipActive = now - tooltipStartHotkeyError <= 3000;
        boolean hasEffect = EffectEditorState.hasEffect();

        brushBtn.active = hasEffect;
        yourselfBtn.active = hasEffect && isEffectCommandAvailable;
        applyBtn.active = hasEffect && isEffectCommandAvailable && targetUuid != null;
        applyBtn.setDimmed(targetUuid == null);
        saveBtn.active = hasEffect && !EffectEditorState.presetExists();
        clearBtn.active = isEffectCommandAvailable && (Helper.hotkeyTarget == Helper.HotkeyTarget.SELF || targetUuid != null);

        updateBtn.visible = EffectEditorState.selectedPreset() != null;
        updateBtn.active = updateBtn.visible && EffectEditorState.canOverwriteSelected();

        Tooltip brushTip = null, yourselfTip = null, applyTip = null, saveTip = null;
        if(Helper.hotkeyTarget == Helper.HotkeyTarget.ENTITY) yourselfTip = DEFAULT_TARGET;
        else applyTip = DEFAULT_TARGET;

        if(!otherTooltipActive) {
            hotkeyBtn.setTooltip(REMOVE_THE_HOTKEY);
            clearBtn.setTooltip(CLEAR_EFFECT);
            if(!isEffectCommandAvailable) {
                yourselfTip = COMMAND_NOT_AVAILABLE;
                applyTip = COMMAND_NOT_AVAILABLE;
            } else if(targetUuid == null && !hasEffect) {
                applyTip = MISSING_ENTITY;
            }

            if(!hasEffect) {
                saveTip = SELECT_AN_EFFECT;
                yourselfTip = SELECT_AN_EFFECT;
                applyTip = SELECT_AN_EFFECT;
            } else if(EffectEditorState.presetExists()) {
                saveTip = PRESET_EXISTS;
            }

            if(!hasEffect) {
                brushTip = SELECT_AN_EFFECT;
            } else {
                brushTip = isShiftDown() ? BRUSH_MODE_DESCRIPTION_EXTENDED : BRUSH_MODE_DESCRIPTION;
            }
        }

        brushBtn.setTooltip(brushTip);
        yourselfBtn.setTooltip(yourselfTip);
        applyBtn.setTooltip(applyTip);
        saveBtn.setTooltip(saveTip);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int rows = 0, currentRow = 0;

        if(isInsideAbsolute(windowX, windowY, presetsX, separatorY)) {
            int columns = (presetsX - leftPadding) / EFFECT_SIZE;
            if (columns <= 0) return false;
            rows = (effects.size() + columns - 1) / columns;
            currentRow = Math.round((float) scrollMainY / EFFECT_SIZE);
        }

        if(isInsideAbsolute(presetsX, presetsY, presetsX1, presetsY1)) {
            rows = presets.size();
            currentRow = Math.round((float) scrollPresetsY / EFFECT_SIZE);
        }

        int contentHeight = rows * EFFECT_SIZE;
        int visibleHeight = separatorY - topPadding - TOP_PADDING;
        int maxScroll = Math.max(0, contentHeight - visibleHeight);
        int direction = (int) Math.signum(scrollY);
        int maxRowsScrolled = maxScroll / EFFECT_SIZE;
        int newRow = Math.clamp(currentRow - direction, 0, maxRowsScrolled);

        if(isInsideAbsolute(windowX, windowY, presetsX, separatorY)) {
            scrollMainY = newRow * EFFECT_SIZE;
            layoutEffects();
        }

        if(isInsideAbsolute(presetsX, presetsY, presetsX1, presetsY1)) {
            scrollPresetsY = newRow * EFFECT_SIZE;
        }

        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if(event.button() == 0 && heldPresetIndex >= 0) {
            int index = heldPresetIndex;
            heldPresetIndex = -1;

            if(presetIndexAt((int) event.y()) == index) {
                EffectEditorState.load(presets.get(index));
                durationInput.setFocused(false);
                updateDurationInput();
            }
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if(event.button() == 0) {
            int mouseX = (int) event.x();
            int mouseY = (int) event.y();

            if(!presets.isEmpty()) {
                int presetIndex = presetIndexAt(mouseY);
                if (presetIndex >= 0) {
                    heldPresetIndex = presetIndex;
                    holdStart = Util.getMillis();
                    return true;
                }
            }

            if(durationInput.isMouseOver(mouseX, mouseY) && !durationInput.isFocused()) {
                durationInput.setValue(String.valueOf(EffectEditorState.duration()));
                durationInput.setFocused(true);
                durationInput.setCursorPosition(durationInput.getValue().length());

                return super.mouseClicked(event, doubleClick);
            }

            if(!durationInput.isMouseOver(mouseX, mouseY) && durationInput.isFocused()) {

                applyDurationInput();
                durationInput.setFocused(false);
                return true;
            }

            if(listeningForAKey && !hotkeyBtn.isMouseOver(mouseX, mouseY)) {
                listeningForAKey = false;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if(listeningForAKey) {
            int key = event.key();

            if(key == InputConstants.KEY_ESCAPE) {
                listeningForAKey = false;
                return true;
            }

            if(key == InputConstants.KEY_DELETE || key == InputConstants.KEY_BACKSPACE) {
                EffectEditorState.clearHotkey();
                listeningForAKey = false;
                return true;
            }

            boolean isLetter = key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z;

            if(isLetter) {
                if(event.hasControlDown()) pendingModifier = Helper.KeyModifier.CTRL;
                else if(event.hasAltDown()) pendingModifier = Helper.KeyModifier.ALT;
                else if(event.hasShiftDown()) pendingModifier = Helper.KeyModifier.SHIFT;
                else pendingModifier = Helper.KeyModifier.NONE;
                pendingKey = key;
                listeningForAKey = false;
                buildHotkeyText();
            }

            return true;
        }

        if(CHANGE_DEFAULT_APPLIER.matches(event) && !BrushMode.isEnabled()) {
            Helper.hotkeyTarget = Helper.HotkeyTarget.next();
            return true;
        }

        if(TOGGLE_BRUSH_MODE.matches(event)) {
            if(BrushMode.isEnabled()) BrushMode.pause();
            else if(EffectEditorState.hasEffect()) {
                BrushMode.resetFromEditor();
            }
        }

        if(durationInput.isFocused() &&
           (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {

            applyDurationInput();
            durationInput.setFocused(false);

            return true;
        }

        if((OPEN_EFFECTS.matches(event) || KEYS.keyInventory.matches(event)) && !durationInput.isFocused()) {
            this.onClose();
            return true;
        }

        return super.keyPressed(event);
    }
}