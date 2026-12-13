package cheekah.tealow.fast_effects.client;

import static cheekah.tealow.fast_effects.client.Helper.id;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class ModKeyMappings {

    public static void init() {}

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("mod_name"));

    public static final KeyMapping OPEN_EFFECTS = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fast_effects.open_window",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_O,
                    CATEGORY
            )
    );

    public static final KeyMapping CHANGE_DEFAULT_APPLIER = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fast_effects.target.switch",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_C,
                    CATEGORY
            )
    );

    public static final KeyMapping TOGGLE_BRUSH_MODE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fast_effects.brush_mode.toggle",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_B,
                    CATEGORY
            )
    );

    public static final KeyMapping CLEAR_EFFECT = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.fast_effects.clear",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_H,
                    CATEGORY
            )
    );
}