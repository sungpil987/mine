package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
public final class CaveWraith extends Monster{
    private int fadeCooldown=0;
    public CaveWraith(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=13;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,22)
        .add(Attributes.ATTACK_DAMAGE,6).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.FOLLOW_RANGE,26);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,true));
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.85));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&!level().isClientSide&&target instanceof LivingEntity living)living.addEffect(new MobEffectInstance(MobEffects.DARKNESS,80,0),this);
        return hit;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        boolean hit=super.hurt(source,amount);
        if(hit&&!level().isClientSide&&isAlive()&&fadeCooldown==0){fadeCooldown=160;addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,40,0));}
        return hit;
    }
    @Override protected void customServerAiStep(){super.customServerAiStep();if(fadeCooldown>0)fadeCooldown--;}
    @Override protected SoundEvent getAmbientSound(){return SoundEvents.PHANTOM_AMBIENT;}
    @Override protected SoundEvent getHurtSound(DamageSource s){return SoundEvents.PHANTOM_HURT;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.PHANTOM_DEATH;}
}
