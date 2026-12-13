package cheekah.tealow.fast_effects.client;

import com.mojang.blaze3d.platform.InputConstants;

public class KeyLetters {

    private KeyLetters() {}

    public static boolean isLetter(int key) {
        return key >= InputConstants.KEY_A && key <= InputConstants.KEY_Z;
    }

    public static char toLetter(int key) {
        return (char) ('A' + (key - InputConstants.KEY_A));
    }

    public static int fromLetter(char letter) {
        return InputConstants.KEY_A + (Character.toUpperCase(letter) - 'A');
    }
}