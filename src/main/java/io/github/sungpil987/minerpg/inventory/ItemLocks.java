package io.github.sungpil987.minerpg.inventory;

import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.WeakHashMap;

/** Explicit server-side selection; protection travels with the actual item. */
public final class ItemLocks {
    private static final WeakHashMap<ServerPlayer,Long> LAST=new WeakHashMap<>();
    private ItemLocks(){}
    public static boolean locked(ItemStack stack){return !stack.isEmpty()&&ItemLockData.locked(stack.getTag());}
    /** Shared guard for future RPG sale, dismantle, and automatic consumption transactions. */
    public static boolean mayConsume(ItemStack stack){return !stack.isEmpty()&&!locked(stack);}
    public static boolean setSelected(ServerPlayer player,int slot,boolean desired){
        var inv=player.getInventory();
        if(!ActivityEvents.eligible(player)||!player.isAlive()||player.containerMenu!=player.inventoryMenu
                ||!player.containerMenu.getCarried().isEmpty()||slot<0||slot>8||inv.selected!=slot){
            player.displayClientMessage(Component.translatable("mine_rpg.lock.denied"),true);return false;
        }
        long now=JobSkills.now(player);
        Long last=LAST.get(player);
        if(last!=null&&now>=last&&now-last<10)return false;
        LAST.put(player,now);
        ItemStack item=inv.getItem(slot);
        // Restrict to single nonstackable equipment/items so the lock never ambiguously splits.
        if(item.isEmpty()||item.getCount()!=1||item.getMaxStackSize()!=1){
            player.displayClientMessage(Component.translatable("mine_rpg.lock.unsupported"),true);return false;
        }
        if(!desired&&!locked(item))return true;
        if(!ItemLockData.set(item.getOrCreateTag(),desired)){
            player.displayClientMessage(Component.translatable("mine_rpg.lock.unknown"),true);return false;
        }
        if(!desired&&item.getTag()!=null&&item.getTag().isEmpty())item.setTag(null);
        inv.setChanged();player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable(desired?"mine_rpg.lock.on":"mine_rpg.lock.off",item.getHoverName()),true);
        return true;
    }
}
