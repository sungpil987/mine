package io.github.sungpil987.minerpg.utility;

import io.github.sungpil987.minerpg.config.GrowthConfig;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.*;

public final class SurvivalEvents {
    private record Held(int slot,ItemStack reference,Item item){}
    private static final WeakHashMap<ServerPlayer,Held> HELD=new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer,Long> WARN=new WeakHashMap<>();
    private static final Set<Item> FOODS=Set.of(Items.BREAD,Items.COOKED_BEEF,Items.COOKED_PORKCHOP,Items.COOKED_CHICKEN,
        Items.COOKED_MUTTON,Items.COOKED_RABBIT,Items.COOKED_COD,Items.COOKED_SALMON,Items.CARROT,Items.BAKED_POTATO,Items.APPLE);
    private SurvivalEvents(){}
    private static boolean ready(ServerPlayer p){return ActivityEvents.eligible(p)&&p.isAlive()&&p.containerMenu==p.inventoryMenu&&p.containerMenu.getCarried().isEmpty();}
    private static boolean plain(ItemStack s){return !s.isEmpty()&&!s.hasTag()&&BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("minecraft")
        &&!s.save(new CompoundTag()).contains("ForgeCaps")&&!ItemLocks.locked(s);}
    private static boolean worn(ItemStack s){return s.isDamageableItem()&&UtilityMath.protect(s.getMaxDamage(),s.getDamageValue());}
    private static void warn(ServerPlayer p){
        long now=p.serverLevel().getGameTime();Long last=WARN.get(p);
        if(last!=null&&now>=last&&now-last<40)return;WARN.put(p,now);
        p.displayClientMessage(Component.translatable("mine_rpg.utility.durability_warning"),true);
        p.playSound(SoundEvents.NOTE_BLOCK_BASS.value(),.7f,.7f);
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void protectBreak(BlockEvent.BreakEvent e){
        if(e.getPlayer() instanceof ServerPlayer p&&ready(p)&&UtilityOptions.enabled(p,UtilityOptions.Feature.DURABILITY)&&worn(p.getMainHandItem())){
            e.setCanceled(true);warn(p);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void protectAttack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&ready(p)&&UtilityOptions.enabled(p,UtilityOptions.Feature.DURABILITY)&&worn(p.getMainHandItem())){
            e.setCanceled(true);warn(p);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;
        if(!ready(p)){HELD.remove(p);return;}
        var inv=p.getInventory();int slot=inv.selected;var held=p.getMainHandItem();var prev=HELD.get(p);
        if(UtilityOptions.enabled(p,UtilityOptions.Feature.REFILL)&&held.isEmpty()&&prev!=null&&prev.slot==slot&&prev.reference.isEmpty()){
            for(int i=9;i<36;i++){
                var candidate=inv.getItem(i);
                if(candidate.is(prev.item)&&plain(candidate)&&!worn(candidate)){
                    inv.setItem(i,ItemStack.EMPTY);inv.setItem(slot,candidate);changed(p);break;
                }
            }
        }
        held=p.getMainHandItem();
        if(plain(held))HELD.put(p,new Held(slot,held,held.getItem()));else HELD.remove(p);
        if(p.tickCount%20==0&&UtilityOptions.enabled(p,UtilityOptions.Feature.DURABILITY)&&worn(held))warn(p);
        if(p.tickCount%40==0&&UtilityOptions.enabled(p,UtilityOptions.Feature.FOOD)&&!p.isUsingItem()
            &&UtilityMath.hungry(p.getFoodData().getFoodLevel(),GrowthConfig.FOOD_THRESHOLD.get())){
            int best=-1;int nutrition=-1;
            for(int i=0;i<36;i++){
                var stack=inv.getItem(i);
                if(!plain(stack)||!FOODS.contains(stack.getItem()))continue;
                var food=stack.getItem().getFoodProperties();
                if(food!=null&&food.getNutrition()>nutrition){nutrition=food.getNutrition();best=i;}
            }
            if(best>=0){
                var food=inv.getItem(best);var result=food.finishUsingItem(p.level(),p);
                inv.setItem(best,result);changed(p);
                p.displayClientMessage(Component.translatable("mine_rpg.utility.ate"),true);
            }
        }
    }
    private static void changed(ServerPlayer p){p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();}
    private static void select(ServerPlayer p,int slot){p.getInventory().selected=slot;p.connection.send(new ClientboundSetCarriedItemPacket(slot));}
    private static BlockHitResult hit(ServerPlayer p){
        var hit=p.pick(4.5,0,false);
        return hit instanceof BlockHitResult b&&b.getType()==HitResult.Type.BLOCK?b:null;
    }
    public static void tool(ServerPlayer p){
        if(!ready(p)||!UtilityOptions.enabled(p,UtilityOptions.Feature.TOOL)||p.isUsingItem())return;
        var hit=hit(p);if(hit==null)return;
        var state=p.level().getBlockState(hit.getBlockPos());int best=-1;float speed=1;
        for(int i=0;i<9;i++){
            var s=p.getInventory().getItem(i);
            if(s.isEmpty()||worn(s)||!s.isCorrectToolForDrops(state))continue;
            float v=s.getDestroySpeed(state);if(v>speed){best=i;speed=v;}
        }
        if(best>=0)select(p,best);
    }
    public static void torch(ServerPlayer p){
        if(!ready(p)||!UtilityOptions.enabled(p,UtilityOptions.Feature.TORCH)||p.isUsingItem())return;
        var hit=hit(p);if(hit==null)return;
        var level=p.serverLevel();var target=hit.getBlockPos().relative(hit.getDirection());
        if(level.getChunkSource().getChunkNow(target.getX()>>4,target.getZ()>>4)==null||!level.mayInteract(p,hit.getBlockPos())
            ||!level.mayInteract(p,target)||!level.getBlockState(target).canBeReplaced()||level.getBrightness(LightLayer.BLOCK,target)>7)return;
        InteractionHand hand=InteractionHand.MAIN_HAND;
        if(p.getOffhandItem().is(Items.TORCH)&&plain(p.getOffhandItem()))hand=InteractionHand.OFF_HAND;
        else{
            int slot=-1;for(int i=0;i<9;i++)if(p.getInventory().getItem(i).is(Items.TORCH)&&plain(p.getInventory().getItem(i))){slot=i;break;}
            if(slot<0)return;select(p,slot);
        }
        var stack=p.getItemInHand(hand);
        stack.useOn(new UseOnContext(p,hand,hit));changed(p);
    }
}
