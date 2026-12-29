package io.github.sungpil987.minerpg.content;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FireLord extends Monster {
    private final ServerBossEvent bar = new ServerBossEvent(net.minecraft.network.chat.Component.translatable("entity.mine_rpg.fire_lord"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
    private int charge;
    private int cooldown = 95;
    private int pattern;
    private Vec3 mark;

    public FireLord(EntityType<? extends Monster> type, Level level) { super(type, level); xpReward = 150; setPersistenceRequired(); }
    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 620).add(Attributes.ATTACK_DAMAGE, 18)
                .add(Attributes.ARMOR, 13).add(Attributes.MOVEMENT_SPEED, .24).add(Attributes.KNOCKBACK_RESISTANCE, .9)
                .add(Attributes.FOLLOW_RANGE, 36);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .6));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
    @Override public void startSeenByPlayer(ServerPlayer player) { super.startSeenByPlayer(player); bar.addPlayer(player); }
    @Override public void stopSeenByPlayer(ServerPlayer player) { super.stopSeenByPlayer(player); bar.removePlayer(player); }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean doHurtTarget(Entity target) { return charge == 0 && super.doHurtTarget(target); }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        if (!(level() instanceof ServerLevel server)) return;
        boolean enraged = getHealth() <= getMaxHealth() * .45f;
        if (charge > 0 && mark != null) {
            getNavigation().stop();
            double radius = pattern == 0 ? (enraged ? 5.5 : 4.0) : (enraged ? 9.0 : 7.0);
            if (charge % 5 == 0) {
                for (int i = 0; i < 32; i++) {
                    double angle = i * Math.PI / 16;
                    double x = mark.x + Math.cos(angle) * radius;
                    double z = mark.z + Math.sin(angle) * radius;
                    server.sendParticles(ParticleTypes.FLAME, x, mark.y + .12, z, 2, .05, .06, .05, .01);
                    server.sendParticles(ParticleTypes.LAVA, x, mark.y + .2, z, 1, 0, .05, 0, 0);
                }
            }
            if (--charge == 0) {
                for (Player victim : server.getEntitiesOfClass(Player.class, new AABB(mark, mark).inflate(radius, 3, radius),
                        player -> !player.isCreative() && !player.isSpectator() && Math.abs(player.getY() - mark.y) < 3
                                && player.position().distanceToSqr(mark) <= radius * radius && hasLineOfSight(player))) {
                    double distance = victim.position().distanceToSqr(mark);
                    if (pattern == 1 && distance < 9) continue; // The inner circle is the readable safe zone.
                    if (victim.hurt(damageSources().mobAttack(this), enraged ? 26 : 18)) {
                        victim.setSecondsOnFire(enraged ? 6 : 4);
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0), this);
                    }
                }
                playSound(SoundEvents.GENERIC_BURN, 2, .65f);
                mark = null;
                cooldown = enraged ? 58 : 92;
                pattern = 1 - pattern;
            }
        } else if (cooldown > 0) cooldown--;
        else if (getTarget() != null && distanceToSqr(getTarget()) <= 196 && hasLineOfSight(getTarget())) {
            mark = pattern == 0 ? getTarget().position() : position();
            charge = enraged ? 30 : 42;
            playSound(SoundEvents.BLAZE_SHOOT, 1.5f, .7f);
        }
    }
}
