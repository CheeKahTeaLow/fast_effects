package cheekah.tealow.fast_effects.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class Helper {

    public static final String MOD_ID = "fast_effects";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean isCommandAvailable() {
        String commandName = "effect";
        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.getConnection() != null) {
            CommandDispatcher<ClientSuggestionProvider> dispatcher = minecraft.getConnection().getCommands();

            CommandNode<?> node = dispatcher.getRoot().getChild(commandName);
            return node != null;
        }

        return false;
    }

    public static Component formatTime(int sec) {
        return Component.literal(String.format("%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60));
    }

    public enum KeyModifier {NONE, CTRL, ALT, SHIFT}

    public enum HotkeyTarget {
        SELF, ENTITY;

        public static HotkeyTarget next() {
            return hotkeyTarget == SELF ? ENTITY : SELF;
        }

        public static void showMessageOnChange(Minecraft client) {
            Component name = Component.translatable(hotkeyTarget == SELF
                    ? "text.fast_effects.target.self"
                    : "text.fast_effects.target.entity");

            client.player.sendOverlayMessage(name);
        }
    }
    public static HotkeyTarget hotkeyTarget = HotkeyTarget.SELF;
}