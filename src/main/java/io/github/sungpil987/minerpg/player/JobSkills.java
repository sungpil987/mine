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
        // Consume once, before effects, to avoid reentrant duplicate casts.
        if (!data.startJobSkill(now)) return Result.COOLDOWN;
        switch (job) {
            case WARRIOR -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
                level.sendParticles(ParticleTypes.CRIT, player.getX(), player.getY() + 1, player.getZ(), 18, .5, .55, .5, .12);
                level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, .8F, .8F);
            }
            case RANGER -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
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
                target.hurt(level.damageSources().indirectMagic(player, player), job.arcaneDamage(data.stat(Stat.INTELLIGENCE)));
                level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, .75F, 1.15F);
            }
            default -> { return Result.NO_JOB; }
        }
        return Result.SUCCESS;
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
