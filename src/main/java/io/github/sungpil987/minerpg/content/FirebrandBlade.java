package io.github.sungpil987.minerpg.content;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public final class FirebrandBlade extends SwordItem {
    public FirebrandBlade() { super(Tiers.DIAMOND, 5, -2.35f, new Properties().fireResistant()); }
    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) target.setSecondsOnFire(4);
        return super.hurtEnemy(stack, target, attacker);
    }
    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) { return ingredient.is(FrontierContent.INFERNAL_SHARD.get()); }
    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("mine_rpg.firelands.firebrand_effect").withStyle(ChatFormatting.GOLD));
    }
}
