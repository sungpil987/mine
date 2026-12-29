package io.github.sungpil987.minerpg.storage;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import io.github.sungpil987.minerpg.inventory.SmartInventory;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class WarehouseRoutes {
    private WarehouseRoutes(){}
    public static int mark(ServerPlayer p,int category){
        if(!WarehouseScan.allowed(p)||category<0||category>5)return 0;
        var h=p.pick(4.5,0,false);
        if(!(h instanceof BlockHitResult hit)||h.getType()!=HitResult.Type.BLOCK||WarehouseScan.resolve(p,hit.getBlockPos())==null)return 0;
        var root=UtilityOptions.persisted(p);var routes=root.getCompound("mine_rpg_routes");
        var entry=new CompoundTag();entry.putLong("pos",hit.getBlockPos().asLong());entry.putString("dimension",p.level().dimension().location().toString());
        routes.put(Integer.toString(category),entry);root.put("mine_rpg_routes",routes);
        p.displayClientMessage(Component.translatable("mine_rpg.utility.route_marked",Component.translatable("mine_rpg.warehouse.cat."+category)),true);return 1;
    }
    public static int clear(ServerPlayer p,int category){
        if(!WarehouseScan.allowed(p)||category<0||category>5)return 0;
        UtilityOptions.persisted(p).getCompound("mine_rpg_routes").remove(Integer.toString(category));return 1;
    }
    public static int sort(ServerPlayer p){
        if(!WarehouseScan.allowed(p))return 0;
        var routes=UtilityOptions.persisted(p).getCompound("mine_rpg_routes");
        int moved=0;var inv=p.getInventory();
        for(int i=9;i<36;i++){
            var s=inv.getItem(i);if(!ItemLocks.mayConsume(s)||s.getCount()>64)continue;
            var entry=routes.getCompound(Integer.toString(SmartInventory.category(s)));
            if(!entry.contains("pos",4)||!entry.getString("dimension").equals(p.level().dimension().location().toString()))continue;
            var dest=WarehouseScan.resolve(p,BlockPos.of(entry.getLong("pos")));
            if(dest==null)continue;
            if(WarehouseTransfers.move(inv,i,dest,0,dest.getContainerSize(),s.getCount(),p).equals("moved"))moved++;
        }
        p.displayClientMessage(Component.translatable("mine_rpg.utility.route_sorted",moved),true);return moved;
    }
}
