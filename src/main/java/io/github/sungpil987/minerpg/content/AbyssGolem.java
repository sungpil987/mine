package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
public final class AbyssGolem extends Monster{
    public AbyssGolem(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=30;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,78).add(Attributes.ATTACK_DAMAGE,12).add(Attributes.ARMOR,13).add(Attributes.MOVEMENT_SPEED,.20).add(Attributes.FOLLOW_RANGE,28);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,8));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    private int recharge=60,windup;
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource s,float amount){if(s.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))amount*=.55f;return super.hurt(s,amount);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();if(!(level() instanceof net.minecraft.server.level.ServerLevel l))return;
        if(windup>0){getNavigation().stop();if(windup%5==0)l.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,getX(),getY()+.4,getZ(),15,1,.15,1,.01);
            if(--windup==0){for(var v:l.getEntitiesOfClass(Player.class,getBoundingBox().inflate(4),p->!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<=16&&hasLineOfSight(p)))if(v.hurt(damageSources().mobAttack(this),11))v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,100,0),this);recharge=100;}}
        else if(recharge>0)recharge--;else if(getTarget()!=null&&distanceToSqr(getTarget())<16)windup=35;
    }
    @Override public boolean doHurtTarget(Entity t){boolean hit=windup==0&&super.doHurtTarget(t);if(hit&&!level().isClientSide&&t instanceof LivingEntity e){e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,80,0),this);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0),this);}return hit;}
}
