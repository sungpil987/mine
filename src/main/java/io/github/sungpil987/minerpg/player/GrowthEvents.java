package io.github.sungpil987.minerpg.player;

import net.minecraft.network.chat.Component;
import io.github.sungpil987.minerpg.network.GrowthNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import io.github.sungpil987.minerpg.combat.CombatMath;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import io.github.sungpil987.minerpg.config.GrowthConfig;

public final class GrowthEvents {
    private GrowthEvents() {}

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof ServerPlayer) {
            GrowthCapability provider = new GrowthCapability();
            event.addCapability(GrowthCapability.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer) || !event.isWasDeath()) return;
        // Forge 1.20.1 restores capability data automatically for End returns.
        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(GrowthCapability.TYPE).ifPresent(oldData ->
                event.getEntity().getCapability(GrowthCapability.TYPE).ifPresent(newData ->
                    newData.copyFrom(oldData)));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void monsterDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Enemy)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        if (!ActivityEvents.eligible(player)) return;
        int amount = Math.max(5, Math.min(50, Math.round(event.getEntity().getMaxHealth() / 2.0F)));
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            int bonus=io.github.sungpil987.minerpg.content.EliteTrait.valid(event.getEntity().getPersistentData().getInt("mine_rpg_elite"))?25:0;
            int reward = (int) Math.round(Stat.monsterXp(amount+bonus, data.stat(Stat.INTELLIGENCE))
                * GrowthConfig.reward(Activity.COMBAT) / 100.0);
            ActivityEvents.award(player, Activity.COMBAT, reward);
        });
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StatAttributes.apply(player);
            GrowthNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StatAttributes.apply(player);
            GrowthNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StatAttributes.apply(player);
            GrowthNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void regen(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !ActivityEvents.eligible(player) || !player.isAlive() || player.tickCount % 20 != 0) return;
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            if (data.regenerateMana(CombatMath.manaRegen(data.stat(Stat.SPIRIT), GrowthConfig.MANA_REGEN.get())))
                GrowthNetwork.sync(player);
        });
    }

    public static int grant(ServerPlayer player, int amount) {
        PlayerGrowth data = player.getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null) return 0;
        int previous = data.level(), gained = data.grantXp(amount, GrowthConfig.rules());
        if (gained > 0) {
            GrowthNetwork.sync(player);
            player.displayClientMessage(Component.translatable("mine_rpg.growth.gained", gained, data.level()), true);
            if (data.level() > previous)
                player.sendSystemMessage(Component.translatable("mine_rpg.growth.level_up", data.level(),
                    data.statPoints(), data.skillPoints()));
        }
        return gained;
    }
}
