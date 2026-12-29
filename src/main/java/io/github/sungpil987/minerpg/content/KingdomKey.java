package io.github.sungpil987.minerpg.content;
import io.github.sungpil987.minerpg.adventure.SpiritTravel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class KingdomKey extends Item{
    public KingdomKey(){super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
        var s=p.getItemInHand(h);if(l.isClientSide)return InteractionResultHolder.success(s);
        if(p instanceof ServerPlayer sp&&SpiritTravel.travel(sp,p.level().dimension().equals(SpiritTravel.KINGDOM),SpiritTravel.KINGDOM)>0)return InteractionResultHolder.consume(s);
        return InteractionResultHolder.fail(s);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag f){t.add(Component.translatable("mine_rpg.spirit.kingdom_key_help"));}
}
