package com.sandymandy.pleasurehorizons.util;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sandymandy.pleasurehorizons.PleasureHorizons;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class PleasureHorizonsLangUtils {
    private static final Map<String, String> translations = new HashMap<>();
    private static final Gson GSON = new Gson();

    private PleasureHorizonsLangUtils() {
    }

    public static MutableText translate(String key, Object... args) {
        return Text.translatable(key, args);
    }


    public static MutableText translateOrLiteral(String keyOrText, Object... args) {
        if (keyOrText != null && keyOrText.indexOf('.') >= 0 && !keyOrText.contains(" ")) {
            return translate(keyOrText, args);
        }
        String base = keyOrText == null ? "" : keyOrText;
        return Text.literal(args.length > 0 ? String.format(base, args) : base);
    }

    public static MutableText msg(String path, Object... args) {
        return translate("msg." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText screen(String path, Object... args) {
        return translate("screen." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText command(String path, Object... args) {
        return translate("command." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText action(String path, Object... args) {
        return translate("action." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText tooltip(String path, Object... args) {
        return translate("tooltip." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText settlement(String path, Object... args) {
        return translate("settlement." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText dialogue(String path, Object... args) {
        return translate("dialogue." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    public static MutableText customize(String path, Object... args) {
        return translate("customize." + PleasureHorizons.MOD_ID + "." + path, args);
    }

    static {
        try {
            Identifier id = Identifier.of(PleasureHorizons.MOD_ID, "lang/en_us.json");
            try (InputStreamReader reader = new InputStreamReader(
                    Objects.requireNonNull(PleasureHorizonsLangUtils.class.getClassLoader().getResourceAsStream("assets/" + id.getNamespace() + "/" + id.getPath())),
                    StandardCharsets.UTF_8)) {
                Type type = new TypeToken<Map<String, String>>(){}.getType();
                Map<String, String> data = GSON.fromJson(reader, type);
                if (data != null) translations.putAll(data);
            }
        } catch (Exception e) {
            PleasureHorizons.LOGGER.warn("Failed to load fallback server translations", e);
        }
    }

    public static String getStringFromKey(String key, Object... args) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                return net.minecraft.client.resource.language.I18n.translate(key, args);
            } catch (Throwable ignored) {}
        }
        String base = translations.getOrDefault(key, key);
        return args.length > 0 ? String.format(base, args) : base;
    }
}
