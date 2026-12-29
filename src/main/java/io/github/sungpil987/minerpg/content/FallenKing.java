package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
public final class FallenKing extends Monster{
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.mine_rpg.fallen_king"),BossEvent.BossBarColor.RED,BossEvent.BossBarOverlay.PROGRESS);
    private int charge,cooldown=100;private net.minecraft.world.phys.Vec3 aim;
    @Override public MobType getMobType(){return MobType.UNDEAD;}
    public FallenKing(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=110;setPersistenceRequired();}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,420).add(Attributes.ATTACK_DAMAGE,16).add(Attributes.ARMOR,12).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean doHurtTarget(Entity t){return charge==0&&super.doHurtTarget(t);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();bar.setProgress(getHealth()/getMaxHealth());if(!(level() instanceof ServerLevel l))return;
        boolean rage=getHealth()<=getMaxHealth()*.4f;double range=rage?9:7,limit=rage?.2:.55;
        if(charge>0&&aim!=null){getNavigation().stop();
            if(charge%5==0){double angle=Math.atan2(aim.z,aim.x),arc=Math.acos(limit);for(int i=0;i<=18;i++){double t=angle-arc+2*arc*i/18;l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX()+Math.cos(t)*range,getY()+.15,getZ()+Math.sin(t)*range,1,0,0,0,0);}for(int i=1;i<=range;i++)l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,getX()+aim.x*i,getY()+.15,getZ()+aim.z*i,1,0,0,0,0);}
            if(--charge==0){for(var v:l.getEntitiesOfClass(Player.class,getBoundingBox().inflate(range,2,range),p->!p.isCreative()&&!p.isSpectator()&&Math.abs(p.getY()-getY())<2.5&&hasLineOfSight(p)&&inArc(p.position().subtract(position()).multiply(1,0,1),range,limit))){
                if(v.hurt(damageSources().mobAttack(this),rage?22:15)){v.addEffect(new MobEffectInstance(MobEffects.WITHER,100,0),this);v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0),this);}
            }playSound(SoundEvents.WITHER_SHOOT,1,.8f);aim=null;cooldown=rage?65:115;}
        }else if(cooldown>0)cooldown--;else if(getTarget()!=null&&distanceToSqr(getTarget())<=144&&hasLineOfSight(getTarget())){aim=getTarget().position().subtract(position()).multiply(1,0,1).normalize();if(aim.lengthSqr()>.1){charge=rage?30:45;playSound(SoundEvents.WITHER_AMBIENT,1,.8f);}}
    }
    private boolean inArc(net.minecraft.world.phys.Vec3 delta,double range,double width){return delta.lengthSqr()<=range*range&&delta.normalize().dot(aim)>=width;}
}
