package io.github.sungpil987.minerpg.content;

import io.github.sungpil987.minerpg.adventure.SpiritTravel;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class FireAltar extends Block {
    public FireAltar(Properties properties) { super(properties); }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer owner)
                || !ActivityEvents.eligible(owner) || !server.dimension().equals(SpiritTravel.FIRELANDS)
                || !server.mayInteract(owner, pos) || server.getDifficulty() == Difficulty.PEACEFUL) return InteractionResult.FAIL;
        FireLord boss = FrontierContent.FIRE_LORD.get().create(server);
        if (boss == null) return InteractionResult.FAIL;
        boss.moveTo(pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, owner.getYRot(), 0);
        if (!server.noCollision(boss) || !server.getEntitiesOfClass(FireLord.class, boss.getBoundingBox().inflate(48)).isEmpty()) return InteractionResult.FAIL;
        boss.getPersistentData().putBoolean("mine_rpg_firelands_boss", true);
        if (!server.addFreshEntity(boss)) return InteractionResult.FAIL;
        if (!server.setBlockAndUpdate(pos, Blocks.BLACKSTONE.defaultBlockState())) { boss.discard(); return InteractionResult.FAIL; }
        boss.setTarget(owner);
        owner.displayClientMessage(Component.translatable("mine_rpg.firelands.awaken"), true);
        return InteractionResult.CONSUME;
    }
}
