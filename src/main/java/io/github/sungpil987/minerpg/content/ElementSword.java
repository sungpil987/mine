package io.github.sungpil987.minerpg.content;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;
public final class ElementSword extends SwordItem {
    private final boolean fire;
    public ElementSword(Tier tier,int damage,float speed,boolean fire){
        super(tier,damage,speed,fire?new Item.Properties().fireResistant():new Item.Properties());this.fire=fire;
    }
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
        if(!attacker.level().isClientSide){
            if(fire)target.setSecondsOnFire(3);
            else target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),attacker);
        }
        return super.hurtEnemy(stack,target,attacker);
    }
    @Override public boolean isValidRepairItem(ItemStack stack,ItemStack ingredient){
        return ingredient.is((fire?FrontierContent.EMBER_INGOT:FrontierContent.FROST_INGOT).get());
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        super.appendHoverText(stack,level,tooltip,flag);
        tooltip.add(Component.translatable(fire?"mine_rpg.content.emberblade":"mine_rpg.content.frostblade").withStyle(fire?ChatFormatting.GOLD:ChatFormatting.AQUA));
    }
}
