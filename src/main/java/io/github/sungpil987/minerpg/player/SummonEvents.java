package io.github.sungpil987.minerpg.player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.Comparator;

public final class SummonEvents {
    private static final String OWNER="mine_rpg_summon_owner",END="mine_rpg_summon_end";
    private SummonEvents(){}
    public static IronGolem prepare(ServerPlayer p,PlayerGrowth data){
        var level=p.serverLevel();var g=EntityType.IRON_GOLEM.create(level);if(g==null)return null;
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
            if(Math.abs(dx)+Math.abs(dz)<2)continue;
            var pos=p.blockPosition().offset(dx,0,dz);
            if(!level.hasChunkAt(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP))continue;
            g.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,p.getYRot(),0);
            if(!level.noCollision(g)||!level.getFluidState(pos).isEmpty())continue;
            g.setPlayerCreated(true);g.setCustomName(Component.translatable("mine_rpg.summon.guardian"));
            g.getPersistentData().putUUID(OWNER,p.getUUID());
            g.getPersistentData().putLong(END,JobSkills.now(p)+400+data.activeRank()*20+(data.promotion()==Promotion.BEAST_MASTER?100:0));
            g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(24+data.activeRank()*4);
            g.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(data.promotion()==Promotion.NECROMANCER?8:5);
            g.setHealth(g.getMaxHealth());return g;
        }
        return null;
    }
    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent e){
        if(!(e.getEntity() instanceof IronGolem g)||!(g.level() instanceof ServerLevel level)||!g.getPersistentData().hasUUID(OWNER))return;
        var owner=level.getServer().getPlayerList().getPlayer(g.getPersistentData().getUUID(OWNER));
        long now=level.getServer().overworld().getGameTime();
        if(owner==null||!owner.isAlive()||owner.level()!=level||owner.distanceToSqr(g)>48*48||now>=g.getPersistentData().getLong(END)){g.discard();return;}
        if(g.getTarget()!=null&&!(g.getTarget() instanceof Enemy))g.setTarget(null);
        if(g.tickCount%10==0){
            var enemies=level.getEntitiesOfClass(LivingEntity.class,g.getBoundingBox().inflate(12),x->x instanceof Enemy&&x.isAlive()&&g.hasLineOfSight(x));
            g.setTarget(enemies.stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null));
        }
    }
    @SubscribeEvent public static void protect(net.minecraftforge.event.entity.living.LivingAttackEvent e){
        if(e.getSource().getEntity() instanceof IronGolem g&&g.getPersistentData().hasUUID(OWNER)&&!(e.getEntity() instanceof Enemy))e.setCanceled(true);
    }
    @SubscribeEvent public static void drops(LivingDropsEvent e){if(e.getEntity().getPersistentData().hasUUID(OWNER))e.getDrops().clear();}
    @SubscribeEvent public static void xp(LivingExperienceDropEvent e){if(e.getEntity().getPersistentData().hasUUID(OWNER))e.setDroppedExperience(0);}
}
