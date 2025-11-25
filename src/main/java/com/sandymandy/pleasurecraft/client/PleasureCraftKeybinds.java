package com.sandymandy.pleasurecraft.client;

import com.sandymandy.pleasurecraft.PleasureCraft;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PleasureCraftKeybinds {
    public static KeyBinding thrustKey;
    public static KeyBinding cumKey;

    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(PleasureCraft.MOD_ID, "pleasurecraft"));
    public static void register() {
        thrustKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pleasurecraft.thrust", // translation key
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Z, // default key
                CATEGORY // translation category
        ));

        cumKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pleasurecraft.cum",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY
        ));

  }


}
