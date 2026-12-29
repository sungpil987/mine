package io.github.sungpil987.minerpg.adventure;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import java.util.WeakHashMap;

public final class SpiritTravel{
    public static final ResourceKey<Level> FOREST=ResourceKey.create(Registries.DIMENSION,new ResourceLocation("mine_rpg","spirit_forest"));
    public static final ResourceKey<Level> KINGDOM=ResourceKey.create(Registries.DIMENSION,new ResourceLocation("mine_rpg","forgotten_kingdom"));
    public static final ResourceKey<Level> ABYSS=ResourceKey.create(Registries.DIMENSION,new ResourceLocation("mine_rpg","crystal_abyss"));
    public static final ResourceKey<Level> FIRELANDS=ResourceKey.create(Registries.DIMENSION,new ResourceLocation("mine_rpg","immortal_firelands"));
    private static final WeakHashMap<ServerPlayer,Long> LAST=new WeakHashMap<>();
    private SpiritTravel(){}
    private static int tell(ServerPlayer p,String key){p.displayClientMessage(Component.translatable("mine_rpg.spirit."+key),true);return 0;}
    private static boolean safe(ServerLevel l,BlockPos q){
        if(q.getY()<=l.getMinBuildHeight()||q.getY()+1>=l.getMaxBuildHeight()||!l.getWorldBorder().isWithinBounds(q)||l.getChunkSource().getChunkNow(q.getX()>>4,q.getZ()>>4)==null)return false;
        var below=l.getBlockState(q.below());
        return below.isFaceSturdy(l,q.below(),Direction.UP)&&!below.is(Blocks.MAGMA_BLOCK)&&!below.is(Blocks.CACTUS)&&!below.is(Blocks.CAMPFIRE)&&!below.is(Blocks.SOUL_CAMPFIRE)&&!below.is(Blocks.POWDER_SNOW)
            &&l.getBlockState(q).isAir()&&l.getBlockState(q.above()).isAir()&&l.getFluidState(q).isEmpty()&&l.getFluidState(q.above()).isEmpty();
    }
    private static BlockPos landing(ServerLevel l,BlockPos center,boolean surface){
        if(!l.getWorldBorder().isWithinBounds(center))return null;
        l.getChunkAt(center);
        if(!surface&&safe(l,center))return center;
        int x0=(center.getX()>>4)<<4,z0=(center.getZ()>>4)<<4;
        // At most one chunk per call, nearest candidate first; never change player blocks.
        BlockPos best=null;long dist=Long.MAX_VALUE;
        for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++){
            int y=l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
            for(int dy=0;dy<=8;dy++){var q=new BlockPos(x,y-dy,z);if(!safe(l,q))continue;
                long dx=x-center.getX(),dz=z-center.getZ(),dd=dx*dx+dz*dz;
                if(dd<dist){best=q;dist=dd;}break;
            }
        }return best;
    }
    // Search inside the ceiling, never on the bedrock roof. At most one chunk and 16*16*80 positions.
    private static BlockPos caveLanding(ServerLevel l,BlockPos center){
        if(!l.getWorldBorder().isWithinBounds(center))return null;
        l.getChunkAt(center);
        int x0=(center.getX()>>4)<<4,z0=(center.getZ()>>4)<<4;
        BlockPos best=null;long score=Long.MAX_VALUE;
        for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++)for(int y=36;y<=108;y++){
            var q=new BlockPos(x,y,z);if(!safe(l,q)||l.getBlockState(q.below()).is(Blocks.BEDROCK))continue;
            long dx=x-center.getX(),dz=z-center.getZ(),dy=y-64,s=dx*dx+dz*dz+dy*dy;
            if(s<score){best=q;score=s;}
        }
        return best;
    }
    // Search playable nether ground below the roof; never land on the bedrock ceiling or in lava.
    private static BlockPos fireLanding(ServerLevel l,BlockPos center){
        if(!l.getWorldBorder().isWithinBounds(center))return null;
        l.getChunkAt(center);
        int x0=(center.getX()>>4)<<4,z0=(center.getZ()>>4)<<4;
        BlockPos best=null;long score=Long.MAX_VALUE;
        for(int x=x0;x<x0+16;x++)for(int z=z0;z<z0+16;z++)for(int y=32;y<=96;y++){
            var q=new BlockPos(x,y,z);
            if(!safe(l,q)||l.getBlockState(q.below()).is(Blocks.BEDROCK)||!l.getFluidState(q.below()).isEmpty())continue;
            long dx=x-center.getX(),dz=z-center.getZ(),dy=y-64,s=dx*dx+dz*dz+dy*dy;
            if(s<score){best=q;score=s;}
        }
        return best;
    }
    public static int travel(ServerPlayer p,boolean returning){return travel(p,returning,FOREST);}
    public static int travel(ServerPlayer p,boolean returning,ResourceKey<Level> realm){
        if(!realm.equals(FOREST)&&!realm.equals(KINGDOM)&&!realm.equals(ABYSS)&&!realm.equals(FIRELANDS))return 0;
        boolean kingdom=realm.equals(KINGDOM);
        boolean abyss=realm.equals(ABYSS);
        boolean firelands=realm.equals(FIRELANDS);
        String returnKey=firelands?"mine_rpg_firelands_return":abyss?"mine_rpg_abyss_return":kingdom?"mine_rpg_kingdom_return":"mine_rpg_spirit_return";
        String anchorKey=firelands?"mine_rpg_firelands_anchor":abyss?"mine_rpg_abyss_anchor":kingdom?"mine_rpg_kingdom_anchor":"mine_rpg_spirit_anchor";
        if(!ActivityEvents.eligible(p)||!p.isAlive()||p.isPassenger()||p.containerMenu!=p.inventoryMenu||!p.containerMenu.getCarried().isEmpty())return 0;
        long now=JobSkills.now(p);var data=UtilityOptions.persisted(p);Long last=LAST.get(p);if(last!=null&&now>=last&&now-last<40)return 0;LAST.put(p,now);
        if(now<data.getLong("mine_rpg_combat_until"))return tell(p,"combat");
        boolean inForest=p.level().dimension().equals(realm);
        if(returning!=inForest)return tell(p,"wrong_dimension");
        ServerLevel target;BlockPos destination;
        if(inForest){
            var point=TravelData.get(data,returnKey);
            target=p.getServer().overworld();
            destination=point!=null&&point.dimension().equals(Level.OVERWORLD.location())?landing(target,point.pos(),false):null;
            if(destination==null)destination=landing(target,target.getSharedSpawnPos(),true);
        }else{
            if(!p.level().dimension().equals(Level.OVERWORLD))return tell(p,"wrong_dimension");
            var g=p.getCapability(GrowthCapability.TYPE).orElse(null);
            var advancement=p.getServer().getAdvancements().getAdvancement(new ResourceLocation("mine_rpg",firelands?"prism_titan":abyss?"fallen_king":kingdom?"forest_warden":"crystal_colossus"));
            if(g==null||!g.writable()||g.level()<(firelands?45:abyss?35:kingdom?25:15)||advancement==null||!p.getAdvancements().getOrStartProgress(advancement).isDone())return tell(p,firelands?"firelands_locked":abyss?"abyss_locked":kingdom?"kingdom_locked":"locked");
            if(!safe(p.serverLevel(),p.blockPosition()))return tell(p,"unsafe");
            target=p.getServer().getLevel(realm);if(target==null)return tell(p,"missing");
            // Use a deterministic bounded candidate sequence across retries if origin is ocean.
            BlockPos[] anchors={new BlockPos(0,64,0),new BlockPos(32,64,0),new BlockPos(-32,64,0),new BlockPos(0,64,32),new BlockPos(0,64,-32)};
            int index=Math.floorMod(data.getInt(anchorKey),anchors.length);
            destination=firelands?fireLanding(target,anchors[index]):abyss?caveLanding(target,anchors[index]):landing(target,anchors[index],true);
            if(destination==null){data.putInt(anchorKey,(index+1)%anchors.length);return tell(p,"unsafe");}
            var point=new TravelData.Point(Level.OVERWORLD.location(),p.blockPosition());
            TravelData.put(data,returnKey,point);
            if(!point.equals(TravelData.get(data,returnKey)))return tell(p,"unsafe");
        }
        if(destination==null)return tell(p,"unsafe");
        AABB box=new AABB(destination.getX()+.15,destination.getY(),destination.getZ()+.15,destination.getX()+.85,destination.getY()+1.9,destination.getZ()+.85);
        if(!target.noCollision(p,box))return tell(p,"unsafe");
        p.teleportTo(target,destination.getX()+.5,destination.getY(),destination.getZ()+.5,p.getYRot(),p.getXRot());
        if(p.serverLevel()!=target)return tell(p,"unsafe");
        p.fallDistance=0;p.setDeltaMovement(0,0,0);
        if(inForest)data.remove(returnKey);
        p.displayClientMessage(Component.translatable("mine_rpg.spirit."+(inForest?"returned":firelands?"firelands_entered":abyss?"abyss_entered":kingdom?"kingdom_entered":"entered")),false);return 1;
    }
}
