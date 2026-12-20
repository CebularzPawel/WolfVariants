package net.cebularz.morewolfs.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = "morewolfs", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CrossBreedingManager extends SimpleJsonResourceReloadListener {

    public static final float DEFAULT_CHANCE = 0.5f;

    /** A crossbreeding result and the chance (0..1) that it happens when the parents breed. */
    public record Rule(String result, float chance) {}

    private static final Map<String, Map<String, Rule>> CROSSBREED_RULES = new HashMap<>();

    public CrossBreedingManager() {
        super(new com.google.gson.Gson(), "crossbreeds");
    }


    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resourceLocationJsonElementMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        CROSSBREED_RULES.clear();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resourceLocationJsonElementMap.entrySet()) {
            JsonObject rootObject = GsonHelper.convertToJsonObject(entry.getValue(), "crossbreeding_rules");
            JsonObject crossbreedingRules = GsonHelper.getAsJsonObject(rootObject, "crossbreeding_rules");

            for (String parent1 : crossbreedingRules.keySet()) {
                JsonObject pairs = crossbreedingRules.getAsJsonObject(parent1);

                Map<String, Rule> pairMap = new HashMap<>();
                for (String parent2 : pairs.keySet()) {
                    JsonElement value = pairs.get(parent2);
                    if (value.isJsonObject()) {
                        // Object form: {"result": "...", "chance": 0.25}; chance is optional.
                        JsonObject ruleObject = value.getAsJsonObject();
                        String result = GsonHelper.getAsString(ruleObject, "result");
                        float chance = GsonHelper.getAsFloat(ruleObject, "chance", DEFAULT_CHANCE);
                        pairMap.put(parent2, new Rule(result, Math.max(0f, Math.min(1f, chance))));
                    } else {
                        // String form: just the result, default chance.
                        pairMap.put(parent2, new Rule(value.getAsString(), DEFAULT_CHANCE));
                    }
                }

                // Merge, so several files (other mods, datapacks) can add recipes for the same parent.
                // If two files define the exact same pair, the one loaded later wins.
                CROSSBREED_RULES.computeIfAbsent(parent1, key -> new HashMap<>()).putAll(pairMap);
            }
        }

        System.out.println("Loaded crossbreed rules: " + CROSSBREED_RULES);
    }


    @SubscribeEvent
    public static void onRegisterReloadListener(AddReloadListenerEvent event) {
        event.addListener(new CrossBreedingManager());
    }


    /** All loaded rules: first parent -> (second parent -> rule). Read-only view. */
    public static Map<String, Map<String, Rule>> getAllRules() {
        return java.util.Collections.unmodifiableMap(CROSSBREED_RULES);
    }

    public static Rule getCrossbreedRule(String parent1, String parent2) {
        if (CROSSBREED_RULES.containsKey(parent1) && CROSSBREED_RULES.get(parent1).containsKey(parent2)) {
            return CROSSBREED_RULES.get(parent1).get(parent2);
        }
        if (CROSSBREED_RULES.containsKey(parent2) && CROSSBREED_RULES.get(parent2).containsKey(parent1)) {
            return CROSSBREED_RULES.get(parent2).get(parent1);
        }
        return null;
    }

    public static String getCrossbreedResult(String parent1, String parent2) {
        Rule rule = getCrossbreedRule(parent1, parent2);
        return rule == null ? null : rule.result();
    }
}
