package io.github.sungpil987.minerpg.storage;

import io.github.sungpil987.minerpg.equipment.GearData;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.inventory.SmartInventory;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import java.util.*;

/** Only the local integrated-server owner can enumerate nearby storage. Never loads chunks or unpacks loot. */
public final class WarehouseScan {
    private static final WeakHashMap<ServerPlayer,Long> LAST=new WeakHashMap<>();
    private WarehouseScan(){}
    static boolean allowed(ServerPlayer player){
        var server=player.getServer();return server!=null&&server.isSingleplayer()&&server.isSingleplayerOwner(player.getGameProfile())
            &&ActivityEvents.eligible(player)&&player.isAlive()&&player.containerMenu==player.inventoryMenu&&player.containerMenu.getCarried().isEmpty();
    }
    public static WarehouseSnapshot scan(ServerPlayer player){return scan(player,false);}
    static WarehouseSnapshot scan(ServerPlayer player,boolean afterTransfer){
        WarehouseTransfers.invalidate(player);
        if(!allowed(player))return WarehouseSnapshot.denied(WarehouseSnapshot.DENIED);
        long now=JobSkills.now(player);
        Long previous=LAST.get(player);
        if(!afterTransfer&&previous!=null&&now>=previous&&now-previous<20)return WarehouseSnapshot.denied(WarehouseSnapshot.BUSY);
        LAST.put(player,now);
        ServerLevel level=player.serverLevel();
        BlockPos origin=player.blockPosition();
        int r=WarehouseSnapshot.RADIUS;
        List<RandomizableContainerBlockEntity> candidates=new ArrayList<>();
        for(int cx=(origin.getX()-r)>>4;cx<=(origin.getX()+r)>>4;cx++){
            for(int cz=(origin.getZ()-r)>>4;cz<=(origin.getZ()+r)>>4;cz++){
                var chunk=level.getChunkSource().getChunkNow(cx,cz);
                if(chunk==null)continue;
                for(var be:chunk.getBlockEntities().values()){
                    if(be.getClass()!=ChestBlockEntity.class&&be.getClass()!=BarrelBlockEntity.class)continue;
                    if(be.isRemoved()||be.getBlockPos().distSqr(origin)>r*r)continue;
                    candidates.add((RandomizableContainerBlockEntity)be);
                }
            }
        }
        candidates.sort(Comparator.<RandomizableContainerBlockEntity>comparingDouble(be->be.getBlockPos().distSqr(origin))
            .thenComparingLong(be->be.getBlockPos().asLong()));
        List<WarehouseSnapshot.Row> rows=new ArrayList<>();
        int containers=0;boolean truncated=false;
        List<BlockPos> positions=new ArrayList<>();
        List<WarehouseTransfers.Source> sources=new ArrayList<>();
        for(var be:candidates){
            if(containers>=WarehouseSnapshot.MAX_CONTAINERS||rows.size()>=WarehouseSnapshot.MAX_ROWS){truncated=true;break;}
            BlockPos pos=be.getBlockPos();
            if(resolve(player,pos)!=be)continue;
            containers++;positions.add(pos);
            for(int slot=0;slot<Math.min(27,be.getContainerSize());slot++){
                var stack=be.getItem(slot);
                if(stack.isEmpty())continue;
                if(rows.size()>=WarehouseSnapshot.MAX_ROWS){truncated=true;break;}
                var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
                if(id.toString().length()>256){truncated=true;continue;}
                var rarity=GearData.read(stack);
                String name=stack.hasCustomHoverName()?stack.getHoverName().getString():"";
                if(name.length()>128)name=name.substring(0,128);
                sources.add(new WarehouseTransfers.Source(pos,slot,stack,stack.save(new net.minecraft.nbt.CompoundTag())));
                rows.add(new WarehouseSnapshot.Row(id,name,stack.getCount(),SmartInventory.category(stack),
                    rarity==null?0:rarity.ordinal(),ItemLocks.locked(stack),pos,slot));
            }
        }
        long token=WarehouseTransfers.remember(player,positions,sources);
        return new WarehouseSnapshot(WarehouseSnapshot.OK,containers,truncated,rows,token,positions);
    }
    static RandomizableContainerBlockEntity resolve(ServerPlayer player,BlockPos pos){
        var level=player.serverLevel();
        if(pos.distSqr(player.blockPosition())>WarehouseSnapshot.RADIUS*WarehouseSnapshot.RADIUS||!level.mayInteract(player,pos))return null;
        var be=loaded(level,pos);
        if(be==null||!safeToRead(level,be))return null;
        if(be instanceof ChestBlockEntity){
            var state=be.getBlockState();
            if(state.getValue(ChestBlock.TYPE)!=ChestType.SINGLE){
                var partnerPos=pos.relative(ChestBlock.getConnectedDirection(state));
                if(partnerPos.distSqr(player.blockPosition())>WarehouseSnapshot.RADIUS*WarehouseSnapshot.RADIUS||!level.mayInteract(player,partnerPos))return null;
                var partner=loaded(level,partnerPos);
                if(!(partner instanceof ChestBlockEntity)||!safeToRead(level,partner))return null;
                var other=partner.getBlockState();
                if(other.getBlock()!=state.getBlock()||other.getValue(ChestBlock.TYPE)==ChestType.SINGLE
                    ||other.getValue(ChestBlock.TYPE)==state.getValue(ChestBlock.TYPE)||other.getValue(ChestBlock.FACING)!=state.getValue(ChestBlock.FACING)
                    ||!partnerPos.relative(ChestBlock.getConnectedDirection(other)).equals(pos))return null;
            }
        }
        return be;
    }
    private static RandomizableContainerBlockEntity loaded(ServerLevel level,BlockPos pos){
        var chunk=level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4);
        if(chunk==null)return null;
        var be=chunk.getBlockEntities().get(pos);
        if(be==null||be.isRemoved()||(be.getClass()!=ChestBlockEntity.class&&be.getClass()!=BarrelBlockEntity.class))return null;
        return (RandomizableContainerBlockEntity)be;
    }
    private static boolean safeToRead(ServerLevel level,RandomizableContainerBlockEntity be){
        // Vanilla save preserves pending LootTable without generating it. Reject locked and ungenerated storage.
        var saved=be.saveWithoutMetadata();
        if(saved.contains("LootTable")||saved.contains("Lock")&&!saved.getString("Lock").isEmpty())return false;
        if(be instanceof ChestBlockEntity){
            var state=be.getBlockState();
            if(!(state.getBlock() instanceof ChestBlock))return false;
            if(!state.is(net.minecraft.world.level.block.Blocks.CHEST))return false;
            var pos=be.getBlockPos();
            if(level.getBlockState(pos.above()).isRedstoneConductor(level,pos.above()))return false;
            if(!level.getEntitiesOfClass(Cat.class,new AABB(pos.getX(),pos.getY()+1,pos.getZ(),
                pos.getX()+1,pos.getY()+2,pos.getZ()+1),Cat::isInSittingPose).isEmpty())return false;
        }
        else if(!be.getBlockState().is(net.minecraft.world.level.block.Blocks.BARREL))return false;
        return true;
    }
}
