package io.github.sungpil987.minerpg.content;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.*;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;
import java.util.List;
public final class GuardianAxe extends AxeItem {
    public GuardianAxe(){super(Tiers.DIAMOND,6,-3.2f,new Item.Properties());}
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
        if(!attacker.level().isClientSide)target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0),attacker);
        return super.hurtEnemy(stack,target,attacker);
    }
    @Override public boolean isValidRepairItem(ItemStack stack,ItemStack ingredient){return ingredient.is(FrontierContent.FROST_INGOT.get());}
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> tip,TooltipFlag flag){
        super.appendHoverText(s,l,tip,flag);tip.add(Component.translatable("mine_rpg.content.guardian_axe").withStyle(ChatFormatting.GOLD));
    }
}
