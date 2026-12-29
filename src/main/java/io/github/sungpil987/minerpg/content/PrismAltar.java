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
public final class PrismAltar extends Block{
    public PrismAltar(Properties p){super(p);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(level.isClientSide)return InteractionResult.SUCCESS;
        if(!(level instanceof ServerLevel l)||!(player instanceof ServerPlayer p)||!ActivityEvents.eligible(p)||!l.dimension().equals(io.github.sungpil987.minerpg.adventure.SpiritTravel.ABYSS)||!l.mayInteract(p,pos)||l.getDifficulty()==Difficulty.PEACEFUL)return InteractionResult.FAIL;
        var b=FrontierContent.PRISM_TITAN.get().create(l);if(b==null)return InteractionResult.FAIL;
        b.moveTo(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,p.getYRot(),0);
        if(!l.noCollision(b)||!l.getEntitiesOfClass(PrismTitan.class,b.getBoundingBox().inflate(48)).isEmpty())return InteractionResult.FAIL;
        b.getPersistentData().putBoolean("mine_rpg_abyss_boss",true);
        if(!l.addFreshEntity(b))return InteractionResult.FAIL;
        if(!l.setBlockAndUpdate(pos,Blocks.AMETHYST_BLOCK.defaultBlockState())){b.discard();return InteractionResult.FAIL;}
        b.setTarget(p);p.displayClientMessage(Component.translatable("mine_rpg.abyss.awaken"),true);return InteractionResult.CONSUME;
    }
}
