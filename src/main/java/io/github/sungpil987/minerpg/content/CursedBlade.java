package io.github.sungpil987.minerpg.content;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
public final class CursedBlade extends SwordItem{
    public CursedBlade(){super(Tiers.DIAMOND,7,-2.6f,new Item.Properties().rarity(Rarity.EPIC));}
    @Override public boolean hurtEnemy(ItemStack s,LivingEntity t,LivingEntity a){
        if(a instanceof ServerPlayer p&&t instanceof Enemy&&!p.getCooldowns().isOnCooldown(this)){
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,40,0));t.addEffect(new MobEffectInstance(MobEffects.WITHER,100,0),p);p.getCooldowns().addCooldown(this,100);
        }return super.hurtEnemy(s,t,a);
    }
    @Override public void appendHoverText(ItemStack s,net.minecraft.world.level.Level l,java.util.List<net.minecraft.network.chat.Component> t,TooltipFlag flag){super.appendHoverText(s,l,t,flag);t.add(net.minecraft.network.chat.Component.translatable("mine_rpg.kingdom.blade_help"));}
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack i){return i.is(FrontierContent.ANCIENT_INGOT.get());}
}
