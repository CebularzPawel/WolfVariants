package net.cebularz.morewolfs.item;

import net.cebularz.morewolfs.client.ClientHooks;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Book that opens the wolf tome screen. */
public class WolfTomeItem extends Item {
    public WolfTomeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            // Only reached on the client, so the client-only class is never loaded on a server.
            ClientHooks.openWolfTome();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
