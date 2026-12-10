package cheekah.tealow.fast_effects.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class Effects {

    public static List<Identifier> getEffects() {
        return BuiltInRegistries.MOB_EFFECT.stream().map(BuiltInRegistries.MOB_EFFECT::getKey).toList();
    }

    public static Identifier getTexturePath(Identifier effect) {
        return Identifier.fromNamespaceAndPath(effect.getNamespace(), "textures/mob_effect/" + effect.getPath() + ".png");
    }

    public static Component getName(Identifier effect) {
        return Objects.requireNonNull(BuiltInRegistries.MOB_EFFECT.getValue(effect)).getDisplayName();
    }

    public static void apply(Identifier selectedEffect, int duration, int amplifier, boolean isInfinite) {
        apply(selectedEffect, duration, amplifier, isInfinite, "@s");
    }

    public static void apply(Identifier selectedEffect, int duration, int amplifier, boolean isInfinite, UUID targetUuid) {
        apply(selectedEffect, duration, amplifier, isInfinite, targetUuid.toString());
    }

    private static void apply(Identifier selectedEffect, int duration, int amplifier, boolean isInfinite, String target) {

        String command = String.format(Locale.ROOT,
                "effect give %s %s %s %d",
                target,
                selectedEffect,
                isInfinite ? "infinite" : duration,
                amplifier - 1
        );

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player != null && minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand(command);
        }
    }

    public static void clear() {
        clear("@s");
    }

    public static void clear(String target) {
        String command = "effect clear " + target;

        Minecraft minecraft = Minecraft.getInstance();

        if(minecraft.player != null && minecraft.getConnection() != null) {
            minecraft.getConnection().sendCommand(command);
        }
    }

    public static boolean exists(Identifier id) {
        return BuiltInRegistries.MOB_EFFECT.containsKey(id);
    }
}