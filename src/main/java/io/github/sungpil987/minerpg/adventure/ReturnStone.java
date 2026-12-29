package io.github.sungpil987.minerpg.adventure;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class ReturnStone extends Item {
    public ReturnStone(){super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        var s=p.getItemInHand(hand);
        if(p instanceof ServerPlayer sp){if(p.isShiftKeyDown())TravelEvents.setHome(sp);else TravelEvents.recall(sp);}
        return InteractionResultHolder.sidedSuccess(s,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){
        t.add(Component.translatable("mine_rpg.travel.stone_help"));
    }
}
