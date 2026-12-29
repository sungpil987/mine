package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.*;
public final class CrystalColossus extends Monster {
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.mine_rpg.crystal_colossus"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private int charge,cooldown=80;private Vec3 marked;
    public CrystalColossus(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=65;setPersistenceRequired();}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,220).add(Attributes.ATTACK_DAMAGE,11).add(Attributes.ARMOR,9).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public boolean doHurtTarget(Entity e){return charge==0&&super.doHurtTarget(e);}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();bar.setProgress(getHealth()/getMaxHealth());
        if(!(level() instanceof ServerLevel l))return;
        boolean phase=getHealth()<=getMaxHealth()*.5f;
        double radius=phase?3.5:2.5;
        if(charge>0&&marked!=null){
            getNavigation().stop();
            if(charge%5==0)for(int i=0;i<20;i++){double theta=i*Math.PI/10;l.sendParticles(ParticleTypes.END_ROD,marked.x+Math.cos(theta)*radius,marked.y+.15,marked.z+Math.sin(theta)*radius,1,0,0,0,0);}
            if(--charge==0){
                l.sendParticles(ParticleTypes.EXPLOSION,marked.x,marked.y+.4,marked.z,12,1,.4,1,0);
                playSound(SoundEvents.AMETHYST_BLOCK_BREAK,2,.6f);
                for(var p:l.getEntitiesOfClass(Player.class,new net.minecraft.world.phys.AABB(marked,marked).inflate(radius,2,radius),p->!p.isCreative()&&!p.isSpectator()&&p.position().distanceToSqr(marked)<=radius*radius)){
                    if(p.hurt(damageSources().mobAttack(this),phase?14:10))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),this);
                }
                marked=null;cooldown=phase?65:110;
            }
        }else if(cooldown>0)cooldown--;
        else if(getTarget()!=null&&distanceToSqr(getTarget())<=144&&hasLineOfSight(getTarget())){
            marked=getTarget().position();charge=phase?30:40;playSound(SoundEvents.AMETHYST_BLOCK_CHIME,2,.6f);
        }
    }
}
