package io.github.sungpil987.minerpg.content;

import io.github.sungpil987.minerpg.adventure.SpiritTravel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class FirelandsKey extends Item {
    public FirelandsKey() { super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player instanceof ServerPlayer serverPlayer
                && SpiritTravel.travel(serverPlayer, player.level().dimension().equals(SpiritTravel.FIRELANDS), SpiritTravel.FIRELANDS) > 0) {
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("mine_rpg.spirit.firelands_key_help"));
    }
}
