package net.cebularz.morewolfs.tome;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

/** Display names for wolf variants and biomes, with readable fallbacks when no translation exists. */
public final class TomeNames {
    private TomeNames() {
    }

    /** Translation key "wolf_variant.namespace.path", falling back to "White Gray Splash" style. */
    public static Component variantName(ResourceLocation id) {
        return Component.translatableWithFallback(
                "wolf_variant." + id.getNamespace() + "." + id.getPath(), prettify(id.getPath()));
    }

    /** Vanilla biome translation key "biome.namespace.path". */
    public static Component biomeName(ResourceLocation id) {
        return Component.translatableWithFallback(
                "biome." + id.getNamespace() + "." + id.getPath(), prettify(id.getPath()));
    }

    public static String prettify(String path) {
        StringBuilder out = new StringBuilder();
        for (String word : path.split("[_/]")) {
            if (word.isEmpty()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return out.toString();
    }
}
