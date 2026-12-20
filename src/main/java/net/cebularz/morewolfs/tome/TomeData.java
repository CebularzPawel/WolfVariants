package net.cebularz.morewolfs.tome;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tome data as the client knows it, filled by packets from the server.
 * Plain data only (no client classes), so it is safe to load on a dedicated server.
 */
public final class TomeData {
    /** A wolf variant and the biomes it spawns in naturally (empty = crossbreed only). */
    public record VariantInfo(ResourceLocation id, List<ResourceLocation> biomes) {
    }

    /** parentA + parentB -> result, with the chance (0..1) that the crossbreed happens. */
    public record RuleInfo(ResourceLocation parentA, ResourceLocation parentB, ResourceLocation result, float chance) {
        public boolean hasParent(ResourceLocation id) {
            return parentA.equals(id) || parentB.equals(id);
        }

        public ResourceLocation otherParent(ResourceLocation id) {
            return parentA.equals(id) ? parentB : parentA;
        }
    }

    private static List<VariantInfo> variants = List.of();
    private static List<RuleInfo> rules = List.of();
    private static Set<ResourceLocation> discovered = Set.of();

    private TomeData() {
    }

    public static void setTome(List<VariantInfo> newVariants, List<RuleInfo> newRules) {
        variants = List.copyOf(newVariants);
        rules = List.copyOf(newRules);
    }

    public static void setDiscovered(Set<ResourceLocation> newDiscovered) {
        discovered = Set.copyOf(newDiscovered);
    }

    public static List<VariantInfo> variants() {
        return variants;
    }

    public static List<RuleInfo> rules() {
        return rules;
    }

    /** Variants the player has tamed at least once. */
    public static Set<ResourceLocation> discovered() {
        return discovered;
    }

    public static VariantInfo variant(ResourceLocation id) {
        for (VariantInfo info : variants) {
            if (info.id().equals(id)) {
                return info;
            }
        }
        return null;
    }

    /** Recipes that produce the given variant. */
    public static List<RuleInfo> rulesProducing(ResourceLocation id) {
        List<RuleInfo> result = new ArrayList<>();
        for (RuleInfo rule : rules) {
            if (rule.result().equals(id)) {
                result.add(rule);
            }
        }
        return result;
    }

    /** Recipes where the given variant is one of the parents. */
    public static List<RuleInfo> rulesWithParent(ResourceLocation id) {
        List<RuleInfo> result = new ArrayList<>();
        for (RuleInfo rule : rules) {
            if (rule.hasParent(id)) {
                result.add(rule);
            }
        }
        return result;
    }
}
