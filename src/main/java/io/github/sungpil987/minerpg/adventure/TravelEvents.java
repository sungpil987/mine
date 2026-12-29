package io.github.sungpil987.minerpg.adventure;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;

public final class TravelEvents {
    private TravelEvents(){}
    private static final java.util.WeakHashMap<ServerPlayer,Long> LAST_ATTEMPT=new java.util.WeakHashMap<>();
    private static final String HOME="mine_rpg_home",DEATH="mine_rpg_last_death",COOLDOWN="mine_rpg_return_ready",COMBAT="mine_rpg_combat_until";
    private static boolean eligible(ServerPlayer p){return ActivityEvents.eligible(p)&&p.isAlive()&&p.containerMenu==p.inventoryMenu&&!p.isPassenger();}
    private static TravelData.Point point(ServerPlayer p){return new TravelData.Point(p.level().dimension().location(),p.blockPosition());}
    private static boolean safe(ServerLevel level,BlockPos pos){
        if(pos.getY()<=level.getMinBuildHeight()||pos.getY()+1>=level.getMaxBuildHeight()||!level.getWorldBorder().isWithinBounds(pos))return false;
        if(level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4)==null)return false;
        var below=level.getBlockState(pos.below());var feet=level.getBlockState(pos);var head=level.getBlockState(pos.above());
        return below.isFaceSturdy(level,pos.below(),Direction.UP)&&!below.is(Blocks.MAGMA_BLOCK)&&!below.is(Blocks.CACTUS)
            &&!below.is(Blocks.CAMPFIRE)&&!below.is(Blocks.SOUL_CAMPFIRE)&&!below.is(Blocks.POWDER_SNOW)
            &&feet.isAir()&&head.isAir()&&level.getFluidState(pos).isEmpty()&&level.getFluidState(pos.above()).isEmpty();
    }
    private static int tell(ServerPlayer p,String k,Object...args){p.sendSystemMessage(Component.translatable("mine_rpg.travel."+k,args));return 0;}
    public static int setHome(ServerPlayer p){
        if(!eligible(p)||!safe(p.serverLevel(),p.blockPosition()))return tell(p,"unsafe");
        TravelData.put(UtilityOptions.persisted(p),HOME,point(p));tell(p,"marked");return 1;
    }
    public static int show(ServerPlayer p,boolean death){
        var pt=TravelData.get(UtilityOptions.persisted(p),death?DEATH:HOME);
        if(pt==null)return tell(p,"missing");
        return tell(p,death?"death":"home",pt.dimension().toString(),pt.pos().getX(),pt.pos().getY(),pt.pos().getZ());
    }
    public static int recall(ServerPlayer p){
        if(!eligible(p))return 0;
        var data=UtilityOptions.persisted(p);long now=JobSkills.now(p);
        var pt=TravelData.get(data,HOME);
        if(pt==null)return tell(p,"missing");
        if(!p.level().dimension().location().equals(pt.dimension()))return tell(p,"dimension");
        if(!TravelData.ready(now,data.getLong(COOLDOWN)))return tell(p,"cooldown",(data.getLong(COOLDOWN)-now+19)/20);
        if(now<data.getLong(COMBAT)||!p.serverLevel().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(8),e->e instanceof Enemy&&e.isAlive()).isEmpty())
            return tell(p,"combat");
        var level=p.serverLevel();
        Long last=LAST_ATTEMPT.get(p);
        if(last!=null&&now>=last&&now-last<20)return 0;
        LAST_ATTEMPT.put(p,now);
        if(!level.getWorldBorder().isWithinBounds(pt.pos())||pt.pos().getY()<=level.getMinBuildHeight()||pt.pos().getY()+1>=level.getMaxBuildHeight())return tell(p,"unsafe");
        // Load only the previously recorded home chunk; neighboring unloaded chunks remain excluded.
        level.getChunkAt(pt.pos());
        BlockPos target=null;
        if(safe(level,pt.pos())&&level.noCollision(p,new AABB(pt.pos().getX()+.2,pt.pos().getY(),pt.pos().getZ()+.2,pt.pos().getX()+.8,pt.pos().getY()+1.8,pt.pos().getZ()+.8)))target=pt.pos();
        for(int dy=0;dy<=2&&target==null;dy++)for(int dx=-2;dx<=2&&target==null;dx++)for(int dz=-2;dz<=2&&target==null;dz++){
            var q=pt.pos().offset(dx,dy,dz);
            if(safe(level,q)&&level.noCollision(p,new AABB(q.getX()+.2,q.getY(),q.getZ()+.2,q.getX()+.8,q.getY()+1.8,q.getZ()+.8)))target=q;
        }
        if(target==null)return tell(p,"unsafe");
        p.teleportTo(level,target.getX()+.5,target.getY(),target.getZ()+.5,p.getYRot(),p.getXRot());
        p.fallDistance=0;data.putLong(COOLDOWN,now+1200);tell(p,"returned");return 1;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent e){
        if(e.getEntity() instanceof ServerPlayer p){
            TravelData.put(UtilityOptions.persisted(p),DEATH,point(p));
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingHurtEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0)UtilityOptions.persisted(p).putLong(COMBAT,JobSkills.now(p)+200);
        if(e.getSource().getEntity() instanceof ServerPlayer p&&e.getEntity() instanceof Enemy&&e.getAmount()>0)UtilityOptions.persisted(p).putLong(COMBAT,JobSkills.now(p)+200);
    }
}
