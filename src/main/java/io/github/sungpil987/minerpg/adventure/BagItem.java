package io.github.sungpil987.minerpg.adventure;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Personal 18-slot portable stash, accessed with a crafted key bag.
 * Contents are stored in the player's persistent data, never duplicated with the bag item.
 */
public final class BagItem extends Item {
    public BagItem(){super(new Item.Properties().stacksTo(1));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        var stack=p.getItemInHand(hand);
        if(p instanceof ServerPlayer server)BagMenu.open(server);
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){
        t.add(Component.translatable("mine_rpg.bag.help"));
    }
}
