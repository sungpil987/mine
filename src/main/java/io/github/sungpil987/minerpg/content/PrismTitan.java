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
public final class PrismTitan extends Monster{
    private final ServerBossEvent bar=new ServerBossEvent(Component.translatable("entity.mine_rpg.prism_titan"),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private int charge,cooldown=100;private int pattern;private net.minecraft.world.phys.Vec3 mark;
    public PrismTitan(EntityType<? extends Monster> t,Level l){super(t,l);xpReward=135;setPersistenceRequired();}
    public static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,540).add(Attributes.ATTACK_DAMAGE,18).add(Attributes.ARMOR,14).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.KNOCKBACK_RESISTANCE,.9).add(Attributes.FOLLOW_RANGE,32);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));goalSelector.addGoal(5,new WaterAvoidingRandomStrollGoal(this,.65));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));}
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);bar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){super.stopSeenByPlayer(p);bar.removePlayer(p);}
    @Override public boolean removeWhenFarAway(double d){return false;}
    @Override public boolean doHurtTarget(Entity t){return charge==0&&super.doHurtTarget(t);}
    @Override protected void customServerAiStep(){
        super.customServerAiStep();bar.setProgress(getHealth()/getMaxHealth());if(!(level() instanceof ServerLevel l))return;
        boolean phase=getHealth()<=getMaxHealth()*.5f;
        if(charge>0&&mark!=null){
            getNavigation().stop();double radius=pattern==0?(phase?5:3.5): (phase?9:7);
            if(charge%5==0)for(int i=0;i<28;i++){double t=i*Math.PI/14;l.sendParticles(ParticleTypes.END_ROD,mark.x+Math.cos(t)*radius,mark.y+.15,mark.z+Math.sin(t)*radius,1,0,0,0,0);if(pattern==1)l.sendParticles(ParticleTypes.HAPPY_VILLAGER,mark.x+Math.cos(t)*3,mark.y+.15,mark.z+Math.sin(t)*3,1,0,0,0,0);}
            if(--charge==0){
                for(var v:l.getEntitiesOfClass(Player.class,new net.minecraft.world.phys.AABB(mark,mark).inflate(radius,3,radius),p->!p.isCreative()&&!p.isSpectator()&&Math.abs(p.getY()-mark.y)<3&&p.position().distanceToSqr(mark)<=radius*radius&&hasLineOfSight(p))){
                    if(pattern==1&&v.position().distanceToSqr(mark)<9)continue;
                    if(v.hurt(damageSources().indirectMagic(this,this),phase?24:16)){v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),this);v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0),this);}
                }
                playSound(SoundEvents.AMETHYST_BLOCK_BREAK,2,.6f);mark=null;cooldown=phase?65:100;pattern=1-pattern;
            }
        }else if(cooldown>0)cooldown--;
        else if(getTarget()!=null&&distanceToSqr(getTarget())<=144&&hasLineOfSight(getTarget())){mark=pattern==0?getTarget().position():position();charge=phase?35:45;playSound(SoundEvents.AMETHYST_BLOCK_CHIME,2,.5f);}
    }
}
