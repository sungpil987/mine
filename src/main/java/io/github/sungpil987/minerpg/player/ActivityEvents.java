package io.github.sungpil987.minerpg.player;

import io.github.sungpil987.minerpg.config.GrowthConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ActivityEvents {
    private ActivityEvents() {}

    public static boolean eligible(ServerPlayer player) {
        return !(player instanceof FakePlayer) && !player.isCreative() && !player.isSpectator();
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<LevelChunk> event) {
        PlacedCapability provider = new PlacedCapability();
        event.addCapability(PlacedCapability.ID, provider);
        event.addListener(provider::invalidate);
    }

    private static boolean tracked(BlockState state) {
        return state.is(Tags.Blocks.ORES) || state.is(BlockTags.LOGS);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void place(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event instanceof BlockEvent.EntityMultiPlaceEvent multi) {
            for (var snapshot : multi.getReplacedBlockSnapshots())
                mark(level, snapshot.getPos(), level.getBlockState(snapshot.getPos()));
        } else mark(level, event.getPos(), event.getPlacedBlock());
    }

    private static void mark(ServerLevel level, BlockPos pos, BlockState state) {
        if (!tracked(state)) return;
        LevelChunk chunk = level.getChunkAt(pos);
        chunk.getCapability(PlacedCapability.TYPE).ifPresent(data -> {
            if (data.mark(pos.asLong())) chunk.setUnsaved(true);
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getPlayer() instanceof ServerPlayer player) || !eligible(player)) return;
        BlockState state = event.getState();
        if (!player.hasCorrectToolForDrops(state)) return;
        Activity activity;
        if (state.is(Tags.Blocks.ORES)) activity = Activity.MINING;
        else if (state.is(BlockTags.LOGS)) activity = Activity.WOODCUTTING;
        else if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)
                || state.getBlock() instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) == 3)
            activity = Activity.FARMING;
        else return;
        if (tracked(state)) {
            PlacedBlocks data = level.getChunkAt(event.getPos()).getCapability(PlacedCapability.TYPE).orElse(null);
            if (data == null || data.blocked(event.getPos().asLong())) return;
        }
        award(player, activity, GrowthConfig.reward(activity));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fish(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !eligible(player)) return;
        if (event.getDrops().stream().noneMatch(stack -> !stack.isEmpty())) return;
        award(player, Activity.FISHING, GrowthConfig.reward(Activity.FISHING));
    }

    public static void award(ServerPlayer player, Activity activity, int requested) {
        if (!eligible(player) || requested <= 0) return;
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            if (!data.writable() || data.level() >= Progression.MAX_LEVEL) return;
            long now = player.serverLevel().getServer().overworld().getGameTime();
            int amount = data.consumeActivity(activity, now, requested, GrowthConfig.cap(activity));
            if (amount > 0) GrowthEvents.grant(player, amount);
        });
    }
}
