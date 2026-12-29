package io.github.sungpil987.minerpg.inventory;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Forge toss occurs AFTER removal: cancel only after an exact return to a free slot. */
public final class LockEvents {
    private LockEvents(){}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void toss(ItemTossEvent event){
        if(!(event.getPlayer() instanceof ServerPlayer player)||player.isSpectator())return;
        ItemStack stack=event.getEntity().getItem();
        if(!ItemLocks.locked(stack))return;
        var inv=player.getInventory();
        int slot=-1;
        if(inv.selected>=0&&inv.selected<9&&inv.getItem(inv.selected).isEmpty())slot=inv.selected;
        else for(int i=0;i<36;i++)if(inv.getItem(i).isEmpty()){slot=i;break;}
        // If a cursor drop has no free slot, do not cancel: avoid deleting the item.
        if(slot<0){
            player.displayClientMessage(Component.translatable("mine_rpg.lock.no_space"),true);return;
        }
        inv.setItem(slot,stack);
        event.getEntity().setItem(ItemStack.EMPTY);
        event.setCanceled(true);
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        if(player.containerMenu!=player.inventoryMenu)player.containerMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable("mine_rpg.lock.toss_blocked"),true);
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent event){
        if(ItemLocks.locked(event.getItemStack()))
            event.getToolTip().add(Component.translatable("mine_rpg.lock.tooltip").withStyle(ChatFormatting.GOLD));
    }
}
