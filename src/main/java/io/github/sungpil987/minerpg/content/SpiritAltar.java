package io.github.sungpil987.minerpg.content;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import io.github.sungpil987.minerpg.player.ActivityEvents;
/** Dungeon-only altar: consumed after a successful spawn, no item or crafting recipe. */
public final class SpiritAltar extends Block{
    public SpiritAltar(Properties p){super(p);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(level.isClientSide)return InteractionResult.SUCCESS;
        if(!(level instanceof ServerLevel l)||!(player instanceof ServerPlayer p)||!ActivityEvents.eligible(p)||!l.dimension().equals(io.github.sungpil987.minerpg.adventure.SpiritTravel.FOREST)||!l.mayInteract(p,pos)||l.getDifficulty()==Difficulty.PEACEFUL)return InteractionResult.FAIL;
        var b=FrontierContent.WARDEN.get().create(l);if(b==null)return InteractionResult.FAIL;
        b.moveTo(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,p.getYRot(),0);
        if(!l.noCollision(b)||!l.getEntitiesOfClass(ForestWarden.class,b.getBoundingBox().inflate(48)).isEmpty())return InteractionResult.FAIL;
        b.getPersistentData().putBoolean("mine_rpg_forest_boss",true);
        if(!l.addFreshEntity(b))return InteractionResult.FAIL;
        if(!l.setBlockAndUpdate(pos,Blocks.MOSSY_STONE_BRICKS.defaultBlockState())){b.discard();return InteractionResult.FAIL;}
        b.setTarget(p);p.displayClientMessage(Component.translatable("mine_rpg.spirit.awaken"),true);return InteractionResult.CONSUME;
    }
}
