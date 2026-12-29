package io.github.sungpil987.minerpg.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import io.github.sungpil987.minerpg.combat.CombatMath;
import io.github.sungpil987.minerpg.config.GrowthConfig;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Server-side passive class bonuses, one multiplier per damage event. */
public final class JobEvents {
    private JobEvents() {}

    @SubscribeEvent(priority=EventPriority.LOW)
    public static void defense(LivingHurtEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!ActivityEvents.eligible(p)||e.getAmount()<=0||!Float.isFinite(e.getAmount()))return;
        p.getCapability(GrowthCapability.TYPE).ifPresent(data->{
            if(!data.writable()||data.job()!=Job.KNIGHT)return;
            float reduction=.08f+.015f*data.passiveRank()+(data.promotion()==Promotion.PALADIN?.07f:0);
            e.setAmount(e.getAmount()*(1-reduction));
        });
    }
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void outgoingDamage(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !ActivityEvents.eligible(player) || event.getAmount() <= 0
                || !Float.isFinite(event.getAmount())) return;
        var source = event.getSource();
        boolean melee = source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() == player;
        boolean arrow = source.getDirectEntity() instanceof AbstractArrow && source.is(DamageTypeTags.IS_PROJECTILE);
        boolean magic = source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC);
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            if (!data.writable() || !(melee || arrow || magic)) return;
            boolean critical = GrowthConfig.CRIT_ENABLED.get() && CombatMath.critical(player.getRandom().nextInt(10000),
                CombatMath.critChance(data.stat(Stat.DEXTERITY), data.stat(Stat.LUCK), GrowthConfig.CRIT_BASE.get()));
            float multiplier=data.job().damageMultiplier(melee,arrow,magic);
            if(multiplier>1)multiplier+=data.passiveRank()*.025f;
            if(magic&&io.github.sungpil987.minerpg.equipment.CharmData.equipped(player,io.github.sungpil987.minerpg.equipment.CharmKind.STAR_FRAGMENT))multiplier+=.15f;
            if(arrow&&data.job()==Job.RANGER&&data.level()>=10&&source.getDirectEntity().getPersistentData().getBoolean("mine_rpg_windshot")&&event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy){
                multiplier+=.12f;
                event.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,60,0),player);
            }
            if(data.promotion()==Promotion.MARKSMAN&&arrow)multiplier+=.15f;
            if(data.promotion()==Promotion.ARCHMAGE&&magic)multiplier+=.10f;
            if(data.promotion()==Promotion.BERSERKER&&melee&&player.getHealth()<player.getMaxHealth()*.5f)multiplier+=.2f;
            if(data.job()==Job.ASSASSIN&&melee&&event.getEntity().getHealth()<event.getEntity().getMaxHealth()*.35f)multiplier+=.15f;
            event.setAmount(CombatMath.damage(event.getAmount(), multiplier,
                critical, GrowthConfig.CRIT_DAMAGE.get()));
            if (critical && event.getEntity().level() instanceof ServerLevel level) {
                var target = event.getEntity();
                level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY()+target.getBbHeight()*.6,
                    target.getZ(), 12, .25, .35, .25, .12);
            }
        });
    }
}
