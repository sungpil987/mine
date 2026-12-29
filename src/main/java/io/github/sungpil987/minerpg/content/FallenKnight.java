package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
public final class FallenKnight extends Monster{
    public FallenKnight(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=20;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,52).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.ARMOR,7).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.FOLLOW_RANGE,28);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public MobType getMobType(){return MobType.UNDEAD;}
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source,float amount){
        if(source.getSourcePosition()!=null&&!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)){
            var toward=source.getSourcePosition().subtract(position()).multiply(1,0,1).normalize();
            if(getLookAngle().multiply(1,0,1).normalize().dot(toward)>.55)amount*=.65f;
        }return super.hurt(source,amount);
    }
    @Override public boolean doHurtTarget(Entity t){boolean hit=super.doHurtTarget(t);if(hit&&!level().isClientSide&&t instanceof LivingEntity e){e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80,0),this);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0),this);}return hit;}
}
