package io.github.sungpil987.minerpg.content;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.List;
public final class RangerBow extends BowItem{
    public RangerBow(){super(new Item.Properties().durability(520).rarity(Rarity.RARE));}
    @Override public AbstractArrow customArrow(AbstractArrow arrow){
        if(arrow.getOwner() instanceof ServerPlayer p&&ActivityEvents.eligible(p)){
            var data=p.getCapability(GrowthCapability.TYPE).orElse(null);
            if(data!=null&&data.writable()&&data.job()==Job.RANGER&&data.level()>=10)
                arrow.getPersistentData().putBoolean("mine_rpg_windshot",true);
        }
        return arrow;
    }
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack ingredient){return ingredient.is(FrontierContent.STORM_CRYSTAL.get());}
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){
        super.appendHoverText(s,l,t,flag);t.add(Component.translatable("mine_rpg.weapon.requirement",Component.translatable(Job.RANGER.key())).withStyle(ChatFormatting.GOLD));
        t.add(Component.translatable("mine_rpg.weapon.ranger").withStyle(ChatFormatting.AQUA));
    }
}
