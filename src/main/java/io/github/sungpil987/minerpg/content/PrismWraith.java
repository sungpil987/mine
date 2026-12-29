package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
public final class PrismWraith extends Monster{
    private int charge,cooldown=60;
    public PrismWraith(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=25;}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,46).add(Attributes.ATTACK_DAMAGE,7).add(Attributes.ARMOR,3).add(Attributes.MOVEMENT_SPEED,.29).add(Attributes.FOLLOW_RANGE,28);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.8));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();if(!(level() instanceof ServerLevel l))return;
        var t=getTarget();
        if(charge>0){getNavigation().stop();if(charge%5==0)l.sendParticles(ParticleTypes.ENCHANT,getX(),getEyeY(),getZ(),14,.4,.4,.4,.1);
            if(--charge==0){if(t!=null&&t.isAlive()&&distanceToSqr(t)<=100&&hasLineOfSight(t)){
                var a=getEyePosition();var b=t.getEyePosition();for(int i=1;i<=15;i++){var v=a.lerp(b,i/15.0);l.sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,0,0,0,0);}
                if(t.hurt(damageSources().indirectMagic(this,this),8))t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),this);
            }cooldown=100;}
        }else if(cooldown>0)cooldown--;else if(t!=null&&distanceToSqr(t)<=100&&hasLineOfSight(t))charge=30;
    }
    @Override public boolean doHurtTarget(Entity e){return charge==0&&super.doHurtTarget(e);}
}
