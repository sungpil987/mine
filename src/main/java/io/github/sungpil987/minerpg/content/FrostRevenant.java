package io.github.sungpil987.minerpg.content;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Slow, armoured winter hunter with frost-inflicting melee and a fire weakness. */
public final class FrostRevenant extends Monster {
    public FrostRevenant(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=9;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH,28).add(Attributes.ATTACK_DAMAGE,5).add(Attributes.ARMOR,3)
        .add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.FOLLOW_RANGE,24).add(Attributes.KNOCKBACK_RESISTANCE,.2);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(2,new MeleeAttackGoal(this,1.15,true));
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.85));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));
        goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&!level().isClientSide&&target instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,0),this);
        return hit;
    }
    @Override public boolean hurt(DamageSource source,float amount){return super.hurt(source,source.is(DamageTypeTags.IS_FIRE)?amount*1.5f:amount);}
    @Override public MobType getMobType(){return MobType.UNDEAD;}
    @Override protected SoundEvent getAmbientSound(){return SoundEvents.STRAY_AMBIENT;}
    @Override protected SoundEvent getHurtSound(DamageSource source){return SoundEvents.STRAY_HURT;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.STRAY_DEATH;}
}
