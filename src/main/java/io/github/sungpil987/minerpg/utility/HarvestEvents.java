package io.github.sungpil987.minerpg.utility;

import io.github.sungpil987.minerpg.config.GrowthConfig;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.*;

public final class HarvestEvents {
    private record Job(ServerLevel level,BlockPos root,BlockState state,ItemStack tool,int slot,List<BlockPos> targets){}
    private static final WeakHashMap<ServerPlayer,Job> PENDING=new WeakHashMap<>();
    private static final Set<ServerPlayer> RUNNING=Collections.newSetFromMap(new WeakHashMap<>());
    private HarvestEvents(){}
    private static boolean loaded(ServerLevel level,BlockPos pos){return level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)!=null;}
    private static boolean natural(ServerLevel level,BlockPos pos){
        var chunk=level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4);
        if(chunk==null)return false;
        var data=chunk.getCapability(PlacedCapability.TYPE).orElse(null);
        return data!=null&&!data.blocked(pos.asLong());
    }
    private static boolean nearLeaves(ServerLevel level,BlockPos p){
        for(int dx=-2;dx<=2;dx++)for(int dy=0;dy<=3;dy++)for(int dz=-2;dz<=2;dz++){
            var q=p.offset(dx,dy,dz);if(loaded(level,q)&&level.getBlockState(q).is(BlockTags.LEAVES))return true;
        }
        return false;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent e){
        if(!(e.getPlayer() instanceof ServerPlayer player)||!(e.getLevel() instanceof ServerLevel level)
            ||!ActivityEvents.eligible(player)||!player.isShiftKeyDown()||RUNNING.contains(player)||PENDING.containsKey(player))return;
        var tool=player.getMainHandItem();var root=e.getPos();var state=e.getState();
        if(tool.isEmpty()||ItemLocks.locked(tool)||!player.hasCorrectToolForDrops(state)||!natural(level,root))return;
        var growth=player.getCapability(GrowthCapability.TYPE).orElse(null);
        if(growth==null||!growth.writable()||growth.level()<3)return;
        boolean ore=state.is(Tags.Blocks.ORES)&&tool.getItem() instanceof PickaxeItem&&UtilityOptions.enabled(player,UtilityOptions.Feature.VEIN);
        boolean tree=state.is(BlockTags.LOGS)&&tool.getItem() instanceof AxeItem&&UtilityOptions.enabled(player,UtilityOptions.Feature.TREE);
        if(!ore&&!tree)return;
        int limit=UtilityMath.limit(GrowthConfig.HARVEST_LIMIT.get());
        List<BlockPos> nodes=new ArrayList<>();
        Set<BlockPos> seen=new HashSet<>();ArrayDeque<BlockPos> queue=new ArrayDeque<>();
        queue.add(root);seen.add(root);boolean leaves=false;
        while(!queue.isEmpty()&&nodes.size()<limit){
            var pos=queue.remove();
            if(pos.distSqr(root)>64||!loaded(level,pos)||!natural(level,pos)||!level.getBlockState(pos).is(state.getBlock()))continue;
            nodes.add(pos);if(tree&&!leaves)leaves=nearLeaves(level,pos);
            for(var d:Direction.values()){var next=pos.relative(d);if(seen.add(next))queue.add(next);}
        }
        if(tree&&!leaves)return;
        nodes.remove(root);
        if(!nodes.isEmpty())PENDING.put(player,new Job(level,root,state,tool,player.getInventory().selected,List.copyOf(nodes)));
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        Job j=PENDING.remove(p);
        if(j==null||!ActivityEvents.eligible(p)||!p.isAlive()||p.serverLevel()!=j.level||!loaded(j.level,j.root)
            ||j.level.getBlockState(j.root).is(j.state.getBlock())||p.getInventory().selected!=j.slot||p.getMainHandItem()!=j.tool
            ||p.containerMenu!=p.inventoryMenu||p.distanceToSqr(j.root.getX()+.5,j.root.getY()+.5,j.root.getZ()+.5)>36)return;
        RUNNING.add(p);
        try{
            for(var pos:j.targets){
                var tool=p.getMainHandItem();
                if(tool!=j.tool||tool.isEmpty()||ItemLocks.locked(tool)||UtilityMath.protect(tool.getMaxDamage(),tool.getDamageValue()))break;
                if(!loaded(j.level,pos)||!natural(j.level,pos)||!j.level.mayInteract(p,pos)||!j.level.getBlockState(pos).is(j.state.getBlock())
                    ||!p.hasCorrectToolForDrops(j.level.getBlockState(pos)))continue;
                if(!p.gameMode.destroyBlock(pos))break;
            }
        }finally{RUNNING.remove(p);}
    }
}
