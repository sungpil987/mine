package io.github.sungpil987.minerpg.content;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.economy.Wallet;
public final class RoyalChronicle extends Item{
    public RoyalChronicle(){super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));}
    @Override public void appendHoverText(ItemStack s,Level l,java.util.List<Component> t,TooltipFlag flag){t.add(Component.translatable("mine_rpg.kingdom.chronicle_help"));}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
        var s=p.getItemInHand(h);if(l.isClientSide)return InteractionResultHolder.success(s);
        if(!(p instanceof ServerPlayer sp)||!ActivityEvents.eligible(sp))return InteractionResultHolder.fail(s);
        for(int i=1;i<=3;i++)sp.sendSystemMessage(Component.translatable("mine_rpg.kingdom.chronicle."+i));
        var adv=sp.getServer().getAdvancements().getAdvancement(new ResourceLocation("mine_rpg","royal_chronicle"));
        if(adv!=null&&!sp.getAdvancements().getOrStartProgress(adv).isDone()&&sp.getAdvancements().award(adv,"read")){
            int xp=GrowthEvents.grant(sp,200),gold=Wallet.credit(sp,75);sp.sendSystemMessage(Component.translatable("mine_rpg.kingdom.chronicle_reward",xp,gold));
        }return InteractionResultHolder.consume(s);
    }
}
