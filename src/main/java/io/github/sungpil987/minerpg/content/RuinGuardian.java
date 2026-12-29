package io.github.sungpil987.minerpg.content;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Summoned regional boss: telegraphed radial shockwave, faster second phase, tracked boss bar. */
public final class RuinGuardian extends Monster {
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.mine_rpg.ruin_guardian"),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS);
    private int charge=0,cooldown=100;
    public RuinGuardian(EntityType<? extends Monster> type,Level level){super(type,level);xpReward=45;setPersistenceRequired();}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes()
        .add(Attributes.MAX_HEALTH,140).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.ARMOR,7)
        .add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.KNOCKBACK_RESISTANCE,.8).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));
        goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.7));
        goalSelector.addGoal(6,new LookAtPlayerGoal(this,Player.class,12));goalSelector.addGoal(7,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();bar.setProgress(getHealth()/getMaxHealth());
        if(!(level() instanceof ServerLevel server))return;
        boolean phase2=getHealth()<=getMaxHealth()/2;
        if(charge>0){
            getNavigation().stop();
            if(charge%5==0)server.sendParticles(ParticleTypes.FLAME,getX(),getY()+.2,getZ(),24,2,.1,2,.02);
            if(--charge==0){
                server.sendParticles(ParticleTypes.EXPLOSION,getX(),getY()+.4,getZ(),8,1.5,.2,1.5,0);
                playSound(SoundEvents.IRON_GOLEM_ATTACK,1.5f,.6f);
                for(var p:server.getEntitiesOfClass(Player.class,getBoundingBox().inflate(4),p->!p.isSpectator()&&!p.isCreative()&&distanceToSqr(p)<=16&&hasLineOfSight(p))){
                    if(p.hurt(damageSources().mobAttack(this),phase2?10:7))p.knockback(1,getX()-p.getX(),getZ()-p.getZ());
                }
                cooldown=phase2?65:110;
            }
        }else if(cooldown>0)cooldown--;
        else if(getTarget()!=null&&distanceToSqr(getTarget())<=36&&hasLineOfSight(getTarget())){
            charge=30;playSound(SoundEvents.IRON_GOLEM_REPAIR,1.5f,.5f);
            server.sendParticles(ParticleTypes.FLAME,getX(),getY()+.2,getZ(),30,2,.1,2,.01);
        }
    }
    @Override public boolean doHurtTarget(Entity target){return charge==0&&super.doHurtTarget(target);}
    @Override protected SoundEvent getHurtSound(DamageSource s){return SoundEvents.IRON_GOLEM_HURT;}
    @Override protected SoundEvent getDeathSound(){return SoundEvents.IRON_GOLEM_DEATH;}
    @Override public boolean removeWhenFarAway(double d){return false;}
}
