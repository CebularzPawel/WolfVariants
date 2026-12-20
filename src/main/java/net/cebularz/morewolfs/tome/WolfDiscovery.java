package net.cebularz.morewolfs.tome;

import net.cebularz.morewolfs.MoreWolfs;
import net.cebularz.morewolfs.network.ModNetwork;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.WolfVariant;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Server side: remembers which wolf variants each player has tamed at least once.
 * Stored in the player's persisted NBT, so it survives death and relogging.
 */
@Mod.EventBusSubscriber(modid = MoreWolfs.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WolfDiscovery {
    private static final String TAG = "morewolfs_discovered_variants";
    /** Left behind by the removed per-variant counter in test saves; deleted on the next save. */
    private static final String[] OLD_COUNTER_TAGS = {"morewolfs_tamed_counts", "morewolfs_counted_wolves"};

    private WolfDiscovery() {
    }

    public static Set<ResourceLocation> getDiscovered(ServerPlayer player) {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        ListTag list = persisted(player).getList(TAG, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                result.add(id);
            }
        }
        return result;
    }

    /** Marks the variant as discovered and syncs it to the player if it is new. */
    public static void discover(ServerPlayer player, Holder<WolfVariant> variant) {
        Optional<ResourceLocation> id = variant.unwrapKey().map(ResourceKey::location);
        if (id.isEmpty()) {
            return;
        }
        Set<ResourceLocation> discovered = getDiscovered(player);
        if (!discovered.add(id.get())) {
            return;
        }
        ListTag list = new ListTag();
        for (ResourceLocation entry : discovered) {
            list.add(StringTag.valueOf(entry.toString()));
        }
        CompoundTag persisted = persisted(player);
        persisted.put(TAG, list);
        for (String oldTag : OLD_COUNTER_TAGS) {
            persisted.remove(oldTag);
        }
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);

        ModNetwork.sendDiscovered(player, discovered);
    }

    private static CompoundTag persisted(ServerPlayer player) {
        return player.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG);
    }

    private static void discoverIfOwnedByOnlinePlayer(Wolf wolf) {
        if (wolf.isTame() && wolf.getOwner() instanceof ServerPlayer owner) {
            discover(owner, wolf.getVariant());
        }
    }

    // Taming with a bone. LOWEST so we only count tames other mods did not cancel.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTame(AnimalTameEvent event) {
        if (!event.isCanceled() && event.getAnimal() instanceof Wolf wolf
                && event.getTamer() instanceof ServerPlayer player) {
            discover(player, wolf.getVariant());
        }
    }

    // Pups of tamed parents are born tamed (crossbreed variant is already applied here).
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (!event.isCanceled() && event.getChild() instanceof Wolf pup) {
            discoverIfOwnedByOnlinePlayer(pup);
        }
    }

    // Catches tamed wolves that already exist (old saves, summoned, loaded chunks).
    @SubscribeEvent
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Wolf wolf) {
            discoverIfOwnedByOnlinePlayer(wolf);
        }
    }

    // Wolves that were loaded before their owner logged in.
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        for (ServerLevel level : player.server.getAllLevels()) {
            for (Wolf wolf : level.getEntities(EntityType.WOLF, w -> w.isTame() && player.getUUID().equals(w.getOwnerUUID()))) {
                discover(player, wolf.getVariant());
            }
        }
        ModNetwork.sendDiscovered(player, getDiscovered(player));
    }

    // Login and /reload: send rules, spawn biomes and discoveries.
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        for (ServerPlayer player : event.getPlayers()) {
            ModNetwork.sendTomeData(player);
            ModNetwork.sendDiscovered(player, getDiscovered(player));
        }
    }
}
