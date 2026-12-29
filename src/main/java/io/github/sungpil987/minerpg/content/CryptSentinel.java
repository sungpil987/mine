package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
/** Slow armored crypt guard, resistant to arrows and inflicts mining fatigue. */
public final class CryptSentinel extends Monster{
    public CryptSentinel(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=16;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH,36).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,6)
        .add(Attributes.MOVEMENT_SPEED,.22).add(Attributes.KNOCKBACK_RESISTANCE,.45).add(Attributes.FOLLOW_RANGE,24);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.75));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&!level().isClientSide&&target instanceof LivingEntity living)living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,80,0),this);
        return hit;
    }
    @Override public boolean hurt(DamageSource s,float damage){return super.hurt(s,s.is(DamageTypeTags.IS_PROJECTILE)?damage*.65f:damage);}
    @Override public SoundEvent getHurtSound(DamageSource s){return SoundEvents.IRON_GOLEM_HURT;}
    @Override public SoundEvent getDeathSound(){return SoundEvents.IRON_GOLEM_DEATH;}
}
