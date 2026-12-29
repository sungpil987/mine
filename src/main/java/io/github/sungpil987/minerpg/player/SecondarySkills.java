package io.github.sungpil987.minerpg.player;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import io.github.sungpil987.minerpg.network.GrowthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.particles.ParticleTypes;
public final class SecondarySkills{
    public static final int LEVEL=8,COST=10,COOLDOWN=240;
    private SecondarySkills(){}
    public static long remaining(long now,long ready){return ready<=now?0:Math.min(COOLDOWN,ready-now);}
    private static int tell(ServerPlayer p,String s,Object...a){p.displayClientMessage(Component.translatable("mine_rpg.secondary."+s,a),true);return 0;}
    public static int cast(ServerPlayer p){
        var d=p.getCapability(GrowthCapability.TYPE).orElse(null);
        if(!ActivityEvents.eligible(p)||!p.isAlive()||d==null||!d.writable()||d.job()==Job.NONE||d.level()<LEVEL||d.activeRank()<1)return tell(p,"locked");
        var root=UtilityOptions.persisted(p);long now=JobSkills.now(p);long left=remaining(now,root.getLong("mine_rpg_secondary_ready"));
        if(left>0)return tell(p,"cooldown",(left+19)/20);
        int rank=d.activeRank();Job job=d.job();LivingEntity target=null;
        if(job==Job.RANGER||job==Job.MAGE||job==Job.ASSASSIN){target=JobSkills.target(p);if(target==null)return tell(p,"target");}
        if(!d.spendMana(COST))return tell(p,"mana");
        root.putLong("mine_rpg_secondary_ready",now+COOLDOWN);
        var level=p.serverLevel();
        switch(job){
            case WARRIOR -> {JobSkills.pulse(p,4,5+rank);p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,60,0));}
            case RANGER -> {target.hurt(level.damageSources().indirectMagic(p,p),5+rank);target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),p);}
            case MAGE -> {target.hurt(level.damageSources().indirectMagic(p,p),7+rank);target.setSecondsOnFire(4);}
            case KNIGHT -> {p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120,1));JobSkills.nearby(p,4).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1),p));}
            case ASSASSIN -> {target.hurt(level.damageSources().playerAttack(p),5+rank);target.addEffect(new MobEffectInstance(MobEffects.POISON,100,0),p);}
            case PRIEST -> {p.heal(3+rank);p.removeEffect(MobEffects.WITHER);p.removeEffect(MobEffects.POISON);}
            case SUMMONER -> {JobSkills.pulse(p,5,4+rank);p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100,0));}
            case SPIRITUALIST -> {JobSkills.nearby(p,6).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,0),p));p.heal(3+rank);}
            case ALCHEMIST -> {p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200,0));JobSkills.pulse(p,4,4+rank);}
            case SPELLBLADE -> {JobSkills.pulse(p,3,6+rank);p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,1));}
            default -> {}
        }
        level.sendParticles(ParticleTypes.ENCHANT,p.getX(),p.getY()+1,p.getZ(),25,.5,.6,.5,.06);
        GrowthNetwork.sync(p);tell(p,"success",Component.translatable("mine_rpg.secondary."+job.id()));return 1;
    }
}
