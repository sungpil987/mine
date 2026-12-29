package io.github.sungpil987.minerpg.content;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public final class InfernalArmorItem extends ArmorItem {
    public InfernalArmorItem(Type type) { super(FrontierArmor.INFERNAL, type, new Properties().fireResistant()); }
    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("mine_rpg.firelands.armor_set"));
    }
}
