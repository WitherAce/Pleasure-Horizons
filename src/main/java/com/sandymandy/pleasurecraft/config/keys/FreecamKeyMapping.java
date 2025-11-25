package com.sandymandy.pleasurecraft.config.keys;

import java.util.function.Consumer;

import com.sandymandy.pleasurecraft.PleasureCraft;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.texture.TextureTickListener;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public class FreecamKeyMapping extends KeyBinding implements TextureTickListener {

    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(PleasureCraft.MOD_ID, "freecam"));

    private final Consumer<FreecamKeyMapping> onTick;

    /**
     * @apiNote should only be used if overriding {@link #tick()}
     */
    protected FreecamKeyMapping(String translationKey, InputUtil.Type type, int code) {
        this(translationKey, type, code, null);
    }

    FreecamKeyMapping(String translationKey, InputUtil.Type type, int code, Consumer<FreecamKeyMapping> onTick) {
        super("key.freecam." + translationKey, type, code, CATEGORY);
        this.onTick = onTick;
    }

    @Override
    public void tick() {
        onTick.accept(this);
    }

    /**
     * Reset whether the key was pressed.
     *
     * @implNote Cannot use {@link KeyMapping#release()} because it doesn't work as expected.
     */
    @SuppressWarnings("StatementWithEmptyBody")
    public void reset() {
        while (wasPressed()) {}
    }
}