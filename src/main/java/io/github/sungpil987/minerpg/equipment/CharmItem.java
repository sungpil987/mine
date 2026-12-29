package io.github.sungpil987.minerpg.equipment;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.List;
public final class CharmItem extends Item{
    private final CharmKind kind;
    public CharmItem(CharmKind k){super(new Item.Properties().stacksTo(1).rarity(k.relic()?Rarity.EPIC:Rarity.UNCOMMON));kind=k;}
    public CharmKind kind(){return kind;}
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){
        t.add(Component.translatable("mine_rpg.charm."+kind.id()+".effect").withStyle(ChatFormatting.GOLD));
        t.add(Component.translatable("mine_rpg.charm.help"));
    }
}
