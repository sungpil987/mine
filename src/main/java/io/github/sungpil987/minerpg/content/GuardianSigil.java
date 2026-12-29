package io.github.sungpil987.minerpg.content;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Difficulty;
/** One sigil at an exposed chiseled stone altar; consumes only after successful server spawn. */
public final class GuardianSigil extends Item {
    public GuardianSigil(){super(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));}
    @Override public InteractionResult useOn(UseOnContext c){
        if(!c.getLevel().getBlockState(c.getClickedPos()).is(Blocks.CHISELED_STONE_BRICKS))return InteractionResult.PASS;
        if(c.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(!(c.getLevel() instanceof ServerLevel level)||!(c.getPlayer() instanceof ServerPlayer p)
            ||level.getDifficulty()==Difficulty.PEACEFUL||!level.mayInteract(p,c.getClickedPos())
            ||io.github.sungpil987.minerpg.inventory.ItemLocks.locked(c.getItemInHand()))return InteractionResult.FAIL;
        var pos=c.getClickedPos().above();var guardian=FrontierContent.GUARDIAN.get().create(level);
        if(guardian==null)return InteractionResult.FAIL;
        guardian.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot(),0);
        if(!level.noCollision(guardian)||!level.getEntitiesOfClass(RuinGuardian.class,guardian.getBoundingBox().inflate(48)).isEmpty()){
            p.displayClientMessage(Component.translatable("mine_rpg.content.summon_blocked"),true);return InteractionResult.FAIL;
        }
        if(!level.addFreshEntity(guardian))return InteractionResult.FAIL;
        if(!p.isCreative())c.getItemInHand().shrink(1);
        guardian.setTarget(p);p.displayClientMessage(Component.translatable("mine_rpg.content.guardian_awakened"),true);
        return InteractionResult.CONSUME;
    }
}
