package io.github.sungpil987.minerpg.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Server-side passive class bonuses, one multiplier per damage event. */
public final class JobEvents {
    private JobEvents() {}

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
            if (data.writable())
                event.setAmount(event.getAmount() * data.job().damageMultiplier(melee, arrow, magic));
        });
    }
}
