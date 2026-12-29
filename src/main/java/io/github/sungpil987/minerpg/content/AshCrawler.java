package io.github.sungpil987.minerpg.content;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
/** Nether wall-climbing ambusher, poison strike and vulnerability to freezing. */
public final class AshCrawler extends Spider {
    public AshCrawler(EntityType<? extends Spider> type,Level level){super(type,level);xpReward=12;}
    public static AttributeSupplier.Builder attributes(){return Spider.createAttributes().add(Attributes.MAX_HEALTH,24)
        .add(Attributes.ATTACK_DAMAGE,5).add(Attributes.MOVEMENT_SPEED,.35).add(Attributes.ARMOR,2);}
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&!level().isClientSide&&target instanceof LivingEntity living)living.addEffect(new MobEffectInstance(MobEffects.POISON,80,0),this);
        return hit;
    }
    @Override public boolean hurt(DamageSource source,float amount){return super.hurt(source,source.is(DamageTypeTags.IS_FREEZING)?amount*1.5f:amount);}
}
