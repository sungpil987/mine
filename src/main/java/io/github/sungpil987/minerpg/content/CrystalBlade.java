package io.github.sungpil987.minerpg.content;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
public final class CrystalBlade extends SwordItem{
    public CrystalBlade(){super(Tiers.DIAMOND,5,-2.5f,new Item.Properties().rarity(Rarity.EPIC));}
    @Override public boolean hurtEnemy(ItemStack s,LivingEntity t,LivingEntity a){
        if(a instanceof ServerPlayer p&&t instanceof Enemy&&!p.getCooldowns().isOnCooldown(this)){
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),p);p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,0));p.getCooldowns().addCooldown(this,100);
        }return super.hurtEnemy(s,t,a);
    }
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack i){return i.is(FrontierContent.CRYSTAL_INGOT.get());}
}
