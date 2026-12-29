package io.github.sungpil987.minerpg.storage;

import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.player.JobSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import java.util.*;

/** All live reads/writes occur on server main thread. Single-use, expiring server-owned snapshots. */
public final class WarehouseTransfers {
    record Source(BlockPos pos,int slot,ItemStack reference,CompoundTag data){}
    private record Session(long token,long tick,ResourceKey<Level> dimension,List<BlockPos> positions,List<Source> sources,
                           int heldSlot,ItemStack held,CompoundTag heldData){}
    private static final WeakHashMap<ServerPlayer,Session> SESSIONS=new WeakHashMap<>();
    private static long sequence=0;
    private static final WeakHashMap<ServerPlayer,Long> LAST_MOVE=new WeakHashMap<>();
    private WarehouseTransfers(){}
    static void invalidate(ServerPlayer player){SESSIONS.remove(player);}
    static long remember(ServerPlayer player,List<BlockPos> positions,List<Source> sources){
        long token=++sequence;if(token<=0){sequence=1;token=1;}
        var held=player.getMainHandItem();
        SESSIONS.put(player,new Session(token,JobSkills.now(player),player.level().dimension(),List.copyOf(positions),List.copyOf(sources),
            player.getInventory().selected,held,held.save(new CompoundTag())));
        return token;
    }
    private static boolean same(ItemStack current,ItemStack expected,CompoundTag data){
        return !current.isEmpty()&&current==expected&&current.save(new CompoundTag()).equals(data);
    }
    private static boolean plain(ItemStack stack){
        return !stack.isEmpty()&&BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("minecraft")
            &&!stack.hasTag()&&!stack.save(new CompoundTag()).contains("ForgeCaps")&&stack.isStackable();
    }
    public static WarehouseSnapshot transfer(ServerPlayer player,TransferRequest request){
        Session session=SESSIONS.get(player);
        if(session==null||session.token!=request.token())return WarehouseSnapshot.denied(WarehouseSnapshot.DENIED);
        long now=JobSkills.now(player);
        Long last=LAST_MOVE.get(player);if(last!=null&&now>=last&&now-last<10)return WarehouseSnapshot.denied(WarehouseSnapshot.BUSY);
        LAST_MOVE.put(player,now);SESSIONS.remove(player);
        String message="stale";
        if(WarehouseScan.allowed(player)&&request.valid()&&session!=null&&session.token==request.token()
            &&session.dimension.equals(player.level().dimension())&&now>=session.tick&&now-session.tick<=600){
            try{
                message=request.deposit()?deposit(player,session,request):withdraw(player,session,request);
            }catch(RuntimeException ex){message="failed";}
        }
        player.displayClientMessage(Component.translatable("mine_rpg.warehouse."+message),true);
        return WarehouseScan.scan(player,true);
    }
    private static String deposit(ServerPlayer player,Session s,TransferRequest r){
        if(r.index()>=s.positions.size())return "stale";
        var inv=player.getInventory();if(inv.selected!=s.heldSlot)return "stale";
        ItemStack source=inv.getItem(s.heldSlot);
        if(!same(source,s.held,s.heldData))return "stale";
        var dest=WarehouseScan.resolve(player,s.positions.get(r.index()));
        if(dest==null)return "stale";
        return move(inv,s.heldSlot,dest,0,dest.getContainerSize(),r.count(),player);
    }
    private static String withdraw(ServerPlayer player,Session s,TransferRequest r){
        if(r.index()>=s.sources.size())return "stale";
        var entry=s.sources.get(r.index());
        var source=WarehouseScan.resolve(player,entry.pos);
        if(source==null||entry.slot>=source.getContainerSize()||!same(source.getItem(entry.slot),entry.reference,entry.data))return "stale";
        return move(source,entry.slot,player.getInventory(),9,36,r.count(),player);
    }
    private static String move(Container from,int fromSlot,Container to,int start,int end,int amount,ServerPlayer player){
        ItemStack source=from.getItem(fromSlot);
        if(!ItemLocks.mayConsume(source))return "protected";
        boolean plain=plain(source);
        if(amount>source.getCount()||(!plain&&amount!=source.getCount()))return "amount_invalid";
        int target=-1;
        // Prefer an existing compatible plain stack, otherwise a single empty slot.
        for(int pass=0;pass<2&&target<0;pass++)for(int slot=start;slot<end;slot++){
            ItemStack dest=to.getItem(slot);
            if((pass==0&&dest.isEmpty())||(pass==1&&!dest.isEmpty()))continue;
            boolean merge=plain&&plain(dest)&&ItemStack.isSameItemSameTags(source,dest);
            int cap=Math.min(to.getMaxStackSize(),source.getMaxStackSize());
            if(to.canPlaceItem(slot,source)&&TransferMath.fits(source.getCount(),dest.getCount(),amount,cap,plain,merge)){target=slot;break;}
        }
        if(target<0)return "no_capacity";
        ItemStack before=to.getItem(target);
        ItemStack newSource=ItemStack.EMPTY,newDest;
        if(amount==source.getCount()&&before.isEmpty())newDest=source;
        else{
            if(!plain)return "amount_invalid";
            if(source.getCount()>amount){newSource=source.copy();newSource.setCount(source.getCount()-amount);}
            newDest=before.isEmpty()?source.copy():before.copy();
            newDest.setCount(before.getCount()+amount);
        }
        // Only vanilla containers/player inventory. Restore exact original references if a setter fails.
        try{from.setItem(fromSlot,newSource);to.setItem(target,newDest);}
        catch(RuntimeException ex){from.setItem(fromSlot,source);to.setItem(target,before);return "failed";}
        from.setChanged();to.setChanged();player.inventoryMenu.broadcastChanges();
        return "moved";
    }
}
