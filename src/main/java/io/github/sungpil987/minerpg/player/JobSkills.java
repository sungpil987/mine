package io.github.sungpil987.minerpg.player;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;

/** Starter abilities: explicit server command, no client-provided target or damage. */
public final class JobSkills {
    private JobSkills() {}
    public enum Result { SUCCESS, NO_JOB, COOLDOWN, NO_MANA, NO_TARGET, UNAVAILABLE }

    public static long now(ServerPlayer player) {
        return player.serverLevel().getServer().overworld().getGameTime();
    }

    public static Result cast(ServerPlayer player, PlayerGrowth data) {
        if (!ActivityEvents.eligible(player) || !player.isAlive() || !data.writable())
            return Result.UNAVAILABLE;
        Job job = data.job();
        if (job == Job.NONE) return Result.NO_JOB;
        long now = now(player);
        if (data.skillRemaining(now) > 0) return Result.COOLDOWN;
        if (data.mana() < job.manaCost()) return Result.NO_MANA;
        ServerLevel level = player.serverLevel();
        LivingEntity target = null;
        if (job == Job.MAGE) {
            target = target(player);
            if (target == null) return Result.NO_TARGET;
        }
        var summon=job==Job.SUMMONER?SummonEvents.prepare(player,data):null;
        if(job==Job.SUMMONER&&summon==null)return Result.NO_TARGET;
        // Consume once, before effects, to avoid reentrant duplicate casts.
        if (!data.startJobSkill(now)) return Result.COOLDOWN;
        int rank=data.activeRank();Promotion promotion=data.promotion();
        switch (job) {
            case WARRIOR -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80+rank*20, 0));
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1, player.getZ(), 18, .5, .55, .5, .12);
                level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, .8F, .8F);
            }
            case RANGER -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100+rank*20, 1));
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + .2, player.getZ(), 16, .4, .15, .4, .05);
                level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, .65F, 1.3F);
            }
            case MAGE -> {
                Vec3 from = player.getEyePosition(), to = target.getBoundingBox().getCenter();
                Vec3 delta = to.subtract(from);
                for (int i = 1; i <= 16; i++) {
                    Vec3 point = from.add(delta.scale(i / 16.0));
                    level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0, 0, 0, 0);
                }
                target.hurt(level.damageSources().indirectMagic(player, player), job.arcaneDamage(data.stat(Stat.INTELLIGENCE))+rank*1.2f+(promotion==Promotion.ARCHMAGE?4:0));
                level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, .75F, 1.15F);
            }
            case KNIGHT -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120+rank*20,1));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,120+rank*20,0));
                level.playSound(null,player.blockPosition(),SoundEvents.SHIELD_BLOCK,SoundSource.PLAYERS,1,.7f);
            }
            case ASSASSIN -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,80+rank*20,1));
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,60+rank*10,0));
                level.sendParticles(ParticleTypes.SMOKE,player.getX(),player.getY()+.8,player.getZ(),22,.4,.5,.4,.04);
            }
            case PRIEST -> {
                player.heal(4+rank*1.5f);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,80+rank*20,0));
                pulse(player,4,3+rank);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER,player.getX(),player.getY()+1,player.getZ(),20,.5,.6,.5,.08);
            }
            case SUMMONER -> {level.addFreshEntity(summon);level.sendParticles(ParticleTypes.SOUL, summon.getX(),summon.getY()+1,summon.getZ(),30,.4,.5,.4,.04);}
            case SPIRITUALIST -> {
                nearby(player,6).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100+rank*20,1),player));
                pulse(player,6,4+rank);player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,100,0));
            }
            case ALCHEMIST -> {
                player.removeEffect(MobEffects.POISON);player.removeEffect(MobEffects.WITHER);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,100+rank*20,0));
                nearby(player,4).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.POISON,100+rank*20,0),player));
                level.sendParticles(ParticleTypes.WITCH,player.getX(),player.getY()+1,player.getZ(),24,.5,.5,.5,.06);
            }
            case SPELLBLADE -> {
                pulse(player,4,5+rank*1.5f);player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,100+rank*20,1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,80+rank*10,0));
            }
            default -> { return Result.NO_JOB; }
        }
        switch(promotion){
            case BERSERKER -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,100+rank*20,0));
            case SWORDMASTER -> pulse(player,3,4+rank);
            case MARKSMAN -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,80+rank*15,2));
            case BEAST_HUNTER -> nearby(player,5).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,1),player));
            case ELEMENTALIST -> {if(target!=null){target.setSecondsOnFire(4);target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,80,1),player);}}
            case PALADIN -> player.heal(6+rank);
            case DARK_KNIGHT -> pulse(player,4,5+rank);
            case SHADOW_LORD -> player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,160+rank*20,0));
            case POISONER -> nearby(player,4).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.POISON,100+rank*10,0),player));
            case INQUISITOR -> pulse(player,5,5+rank);
            case NECROMANCER -> nearby(player,5).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.WITHER,80,0),player));
            case BEAST_MASTER -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,140,0));
            case SPIRIT_KING -> pulse(player,6,4+rank);
            case NATURE_GUARDIAN -> player.heal(5+rank);
            case BLAST_ALCHEMIST -> pulse(player,4,6+rank);
            case SAGE -> {player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200+rank*20,0));player.heal(4);}
            case RUNE_KNIGHT -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,100+rank*20,1));
            case VOID_SWORDSMAN -> nearby(player,5).forEach(e->e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,1),player));
            case LIGHT_GUARDIAN -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120+rank*20,1));
            default -> {}
        }
        return Result.SUCCESS;
    }

    private static java.util.List<LivingEntity> nearby(ServerPlayer p,int range){
        var list=p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),e->e instanceof Enemy&&e.isAlive()&&p.distanceToSqr(e)<=range*range&&p.hasLineOfSight(e));
        list.sort(Comparator.comparingDouble(p::distanceToSqr));return list.subList(0,Math.min(6,list.size()));
    }
    private static void pulse(ServerPlayer p,int range,float damage){
        for(var e:nearby(p,range))e.hurt(p.serverLevel().damageSources().indirectMagic(p,p),damage);
        p.serverLevel().sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+.6,p.getZ(),28,range*.45,.4,range*.45,.06);
    }
    private static LivingEntity target(ServerPlayer player) {
        Vec3 start = player.getEyePosition(), end = start.add(player.getLookAngle().scale(12));
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                entity -> entity instanceof Enemy && entity.isAlive() && !entity.isSpectator()
                    && player.distanceToSqr(entity) <= 144 && player.hasLineOfSight(entity)
                    && (entity.getBoundingBox().inflate(.15).contains(start)
                        || entity.getBoundingBox().inflate(.15).clip(start, end).isPresent()))
            .stream().min(Comparator.comparingDouble(entity -> entity.getBoundingBox().inflate(.15).clip(start, end)
                .map(hit -> hit.distanceToSqr(start)).orElse(0.0))).orElse(null);
    }
}
