package io.github.sungpil987.minerpg.content;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
public final class SpiritBlade extends SwordItem{
    public SpiritBlade(){super(Tiers.DIAMOND,5,-2.3f,new Item.Properties().rarity(Rarity.EPIC));}
    @Override public boolean hurtEnemy(ItemStack s,LivingEntity t,LivingEntity a){
        if(a instanceof ServerPlayer p&&t instanceof Enemy&&!p.getCooldowns().isOnCooldown(this)){
            p.heal(2);t.addEffect(new MobEffectInstance(MobEffects.POISON,80,0),p);p.getCooldowns().addCooldown(this,100);
        }return super.hurtEnemy(s,t,a);
    }
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack i){return i.is(FrontierContent.SPIRIT_CRYSTAL.get());}
}
