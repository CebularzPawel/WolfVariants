package net.cebularz.morewolfs.network;

import net.cebularz.morewolfs.MoreWolfs;
import net.cebularz.morewolfs.tome.TomeData;
import net.cebularz.morewolfs.util.CrossBreedingManager;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.WolfVariant;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Server -> client sync for the wolf tome. */
public final class ModNetwork {
    private static final int PROTOCOL = 1;

    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(MoreWolfs.MOD_ID, "main"))
            .networkProtocolVersion(PROTOCOL)
            .simpleChannel();

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(TomePacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TomePacket::encode)
                .decoder(TomePacket::decode)
                .consumerMainThread(TomePacket::handle)
                .add();
        CHANNEL.messageBuilder(DiscoveredPacket.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DiscoveredPacket::encode)
                .decoder(DiscoveredPacket::decode)
                .consumerMainThread(DiscoveredPacket::handle)
                .add();
    }

    public static void sendDiscovered(ServerPlayer player, Set<ResourceLocation> discovered) {
        CHANNEL.send(new DiscoveredPacket(List.copyOf(discovered)), PacketDistributor.PLAYER.with(player));
    }

    public static void sendTomeData(ServerPlayer player) {
        Registry<WolfVariant> registry = player.server.registryAccess().registryOrThrow(Registries.WOLF_VARIANT);
        List<TomeData.VariantInfo> variants = new ArrayList<>();
        for (Map.Entry<ResourceKey<WolfVariant>, WolfVariant> entry : registry.entrySet()) {
            List<ResourceLocation> biomes = new ArrayList<>();
            for (Holder<Biome> biome : entry.getValue().biomes()) {
                biome.unwrapKey().ifPresent(key -> biomes.add(key.location()));
            }
            variants.add(new TomeData.VariantInfo(entry.getKey().location(), biomes));
        }

        // Rules may be listed in both parent orders; send each unordered pair once.
        List<TomeData.RuleInfo> rules = new ArrayList<>();
        Set<String> seenPairs = new HashSet<>();
        for (Map.Entry<String, Map<String, CrossBreedingManager.Rule>> first : CrossBreedingManager.getAllRules().entrySet()) {
            for (Map.Entry<String, CrossBreedingManager.Rule> second : first.getValue().entrySet()) {
                ResourceLocation a = ResourceLocation.tryParse(first.getKey());
                ResourceLocation b = ResourceLocation.tryParse(second.getKey());
                ResourceLocation result = ResourceLocation.tryParse(second.getValue().result());
                if (a == null || b == null || result == null) {
                    continue;
                }
                String pair = a.compareTo(b) <= 0 ? a + "|" + b : b + "|" + a;
                if (seenPairs.add(pair)) {
                    rules.add(new TomeData.RuleInfo(a, b, result, second.getValue().chance()));
                }
            }
        }
        CHANNEL.send(new TomePacket(variants, rules), PacketDistributor.PLAYER.with(player));
    }

    public record TomePacket(List<TomeData.VariantInfo> variants, List<TomeData.RuleInfo> rules) {
        static void encode(TomePacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.variants.size());
            for (TomeData.VariantInfo variant : packet.variants) {
                buf.writeResourceLocation(variant.id());
                buf.writeVarInt(variant.biomes().size());
                for (ResourceLocation biome : variant.biomes()) {
                    buf.writeResourceLocation(biome);
                }
            }
            buf.writeVarInt(packet.rules.size());
            for (TomeData.RuleInfo rule : packet.rules) {
                buf.writeResourceLocation(rule.parentA());
                buf.writeResourceLocation(rule.parentB());
                buf.writeResourceLocation(rule.result());
                buf.writeFloat(rule.chance());
            }
        }

        static TomePacket decode(FriendlyByteBuf buf) {
            int variantCount = buf.readVarInt();
            List<TomeData.VariantInfo> variants = new ArrayList<>(variantCount);
            for (int i = 0; i < variantCount; i++) {
                ResourceLocation id = buf.readResourceLocation();
                int biomeCount = buf.readVarInt();
                List<ResourceLocation> biomes = new ArrayList<>(biomeCount);
                for (int j = 0; j < biomeCount; j++) {
                    biomes.add(buf.readResourceLocation());
                }
                variants.add(new TomeData.VariantInfo(id, biomes));
            }
            int ruleCount = buf.readVarInt();
            List<TomeData.RuleInfo> rules = new ArrayList<>(ruleCount);
            for (int i = 0; i < ruleCount; i++) {
                rules.add(new TomeData.RuleInfo(buf.readResourceLocation(), buf.readResourceLocation(),
                        buf.readResourceLocation(), buf.readFloat()));
            }
            return new TomePacket(variants, rules);
        }

        static void handle(TomePacket packet, CustomPayloadEvent.Context context) {
            TomeData.setTome(packet.variants, packet.rules);
            context.setPacketHandled(true);
        }
    }

    /** The variants the player has tamed at least once. */
    public record DiscoveredPacket(List<ResourceLocation> discovered) {
        static void encode(DiscoveredPacket packet, FriendlyByteBuf buf) {
            buf.writeVarInt(packet.discovered.size());
            for (ResourceLocation id : packet.discovered) {
                buf.writeResourceLocation(id);
            }
        }

        static DiscoveredPacket decode(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            List<ResourceLocation> discovered = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                discovered.add(buf.readResourceLocation());
            }
            return new DiscoveredPacket(discovered);
        }

        static void handle(DiscoveredPacket packet, CustomPayloadEvent.Context context) {
            TomeData.setDiscovered(Set.copyOf(packet.discovered));
            context.setPacketHandled(true);
        }
    }
}
