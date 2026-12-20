package net.cebularz.morewolfs.entity.animal;

import net.cebularz.morewolfs.MoreWolfs;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.WolfVariant;
import net.minecraft.world.entity.animal.WolfVariants;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public class ModWolfVariants extends WolfVariants
{
    public static final ResourceKey<WolfVariant> WHITESPOTTED = createKey("white_spotted");
    public static final ResourceKey<WolfVariant> MOUNTAIN = createKey("mountain");

    public static final ResourceKey<WolfVariant> GOLDEN = createKey("golden");

    public static final ResourceKey<WolfVariant> PATCH = createKey("patch");

    public static final ResourceKey<WolfVariant> BROWN_FLUFFY = createKey("brown_fluffy");

    public static final ResourceKey<WolfVariant> WHITE_FLUFFY = createKey("white_fluffy");

    public static final ResourceKey<WolfVariant> BLACK_FLUFFY = createKey("black_fluffy");


    public static final ResourceKey<WolfVariant> GINGER = createKey("ginger");

    public static final ResourceKey<WolfVariant> TRICOLOR = createKey("tricolor");

    public static final ResourceKey<WolfVariant> HUNTER = createKey("hunter");

    public static final ResourceKey<WolfVariant> GOLDEN_FLUFFY = createKey("golden_fluffy");

    public static final ResourceKey<WolfVariant> BLACK_COAT = createKey("black_coat");

    public static final ResourceKey<WolfVariant> GRAY_COAT = createKey("gray_coat");

    public static final ResourceKey<WolfVariant> BROWN_COAT = createKey("brown_coat");

    public static final ResourceKey<WolfVariant> BLACK_BROWN_SPLASH = createKey("black_brown_splash");

    public static final ResourceKey<WolfVariant> BLACK_WHITE_SPLASH = createKey("black_white_splash");

    public static final ResourceKey<WolfVariant> WHITE_BROWN_SPLASH = createKey("white_brown_splash");

    public static final ResourceKey<WolfVariant> WHITE_GRAY_SPLASH = createKey("white_gray_splash");

    public static final ResourceKey<WolfVariant> WHITE_BLACK_SPLASH = createKey("white_black_splash");
    public static final ResourceKey<WolfVariant> RED_SILKY = createKey("red_silky");
    public static final ResourceKey<WolfVariant> GOLDEN_SILKY = createKey("golden_silky");
    public static final ResourceKey<WolfVariant> BLACK_SILKY = createKey("black_silky");


    private static ResourceKey<WolfVariant> createKey(String pName) {
        return ResourceKey.create(Registries.WOLF_VARIANT, ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID,pName));
    }

    // Empty biome set: the variant never spawns naturally, only via crossbreeding.
    private static final HolderSet<Biome> NO_SPAWN = HolderSet.direct();

    static void register(BootstrapContext<WolfVariant> pContext, ResourceKey<WolfVariant> pKey, String pName, ResourceKey<Biome> pSpawnBiome) {
        register(pContext, pKey, pName, (HolderSet)HolderSet.direct(new Holder[]{pContext.lookup(Registries.BIOME).getOrThrow(pSpawnBiome)}));
    }

    static void register(BootstrapContext<WolfVariant> pContext, ResourceKey<WolfVariant> pKey, String pName, TagKey<Biome> pSpawnBiomes) {
        register(pContext, pKey, pName, (HolderSet)pContext.lookup(Registries.BIOME).getOrThrow(pSpawnBiomes));
    }

    static void register(BootstrapContext<WolfVariant> pContext, ResourceKey<WolfVariant> pKey, String pName, HolderSet<Biome> pSpawnBiomes) {
        ResourceLocation $$4 = ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID,"entity/wolf/" + pName);
        ResourceLocation $$5 = ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID,"entity/wolf/" + pName + "_tame");
        ResourceLocation $$6 = ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID,"entity/wolf/" + pName + "_angry");
        pContext.register(pKey, new WolfVariant($$4, $$5, $$6, pSpawnBiomes));
    }

    public static void bootstrap(BootstrapContext<WolfVariant> pContext) {
        register(pContext, WHITESPOTTED, "wolf_white_spotted", NO_SPAWN);
        register(pContext, MOUNTAIN, "wolf_mountain", Biomes.MEADOW);
        register(pContext, GOLDEN, "wolf_golden", Biomes.FLOWER_FOREST);
        register(pContext, PATCH, "wolf_patch", Biomes.PLAINS);
        register(pContext, BROWN_FLUFFY, "wolf_brown_fluffy", Biomes.DARK_FOREST);
        register(pContext, WHITE_FLUFFY, "wolf_white_fluffy", Biomes.SNOWY_PLAINS);
        register(pContext, BLACK_FLUFFY, "wolf_black_fluffy", Biomes.BIRCH_FOREST);
        register(pContext, GINGER, "wolf_ginger", Biomes.CHERRY_GROVE);
        register(pContext, TRICOLOR, "wolf_tricolor", Biomes.SUNFLOWER_PLAINS);
        register(pContext, HUNTER, "wolf_hunter", NO_SPAWN);
        register(pContext, GOLDEN_FLUFFY, "wolf_golden_fluffy", NO_SPAWN);
        register(pContext, BLACK_COAT, "wolf_black_coat", NO_SPAWN);
        register(pContext, GRAY_COAT, "wolf_gray_coat", NO_SPAWN);
        register(pContext, BROWN_COAT, "wolf_brown_coat", NO_SPAWN);
        register(pContext, BLACK_BROWN_SPLASH, "wolf_black_brown_splash", NO_SPAWN);
        register(pContext, BLACK_WHITE_SPLASH, "wolf_black_white_splash", NO_SPAWN);
        register(pContext, WHITE_BROWN_SPLASH, "wolf_white_brown_splash", NO_SPAWN);
        register(pContext, WHITE_GRAY_SPLASH, "wolf_white_gray_splash", NO_SPAWN);
        register(pContext, WHITE_BLACK_SPLASH, "wolf_white_black_splash", NO_SPAWN);
        register(pContext, RED_SILKY, "wolf_red_silky", NO_SPAWN);
        register(pContext, GOLDEN_SILKY, "wolf_golden_silky", NO_SPAWN);
        register(pContext, BLACK_SILKY, "wolf_black_silky", NO_SPAWN);

    }
}
