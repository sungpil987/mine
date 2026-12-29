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
public final class ForestWarden extends Monster{
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.mine_rpg.forest_warden"),BossEvent.BossBarColor.GREEN,BossEvent.BossBarOverlay.PROGRESS);
    private int charge,cooldown=100;
    public ForestWarden(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=85;setPersistenceRequired();}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,300).add(Attributes.ATTACK_DAMAGE,13).add(Attributes.ARMOR,10).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean doHurtTarget(Entity t){return charge==0&&super.doHurtTarget(t);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();bar.setProgress(getHealth()/getMaxHealth());if(!(level() instanceof ServerLevel l))return;
        boolean phase=getHealth()<=getMaxHealth()*.5f;double radius=phase?6:4;
        if(charge>0){getNavigation().stop();
            if(charge%5==0)for(int i=0;i<24;i++){double a=i*Math.PI/12;l.sendParticles(ParticleTypes.HAPPY_VILLAGER,getX()+Math.cos(a)*radius,getY()+.2,getZ()+Math.sin(a)*radius,1,0,0,0,0);}
            if(--charge==0){boolean hit=false;for(var p:l.getEntitiesOfClass(Player.class,getBoundingBox().inflate(radius),p->!p.isCreative()&&!p.isSpectator()&&distanceToSqr(p)<=radius*radius&&hasLineOfSight(p))){
                if(p.hurt(damageSources().mobAttack(this),phase?16:11)){hit=true;p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,2),this);p.addEffect(new MobEffectInstance(MobEffects.POISON,80,0),this);}
            }if(hit)heal(phase?8:4);playSound(SoundEvents.ROOTED_DIRT_BREAK,2,.6f);cooldown=phase?70:120;}
        }else if(cooldown>0)cooldown--;
        else if(getTarget()!=null&&distanceToSqr(getTarget())<=64&&hasLineOfSight(getTarget())){charge=phase?35:45;playSound(SoundEvents.AZALEA_LEAVES_BREAK,2,.6f);}
    }
}
