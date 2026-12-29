package io.github.sungpil987.minerpg.content;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
public final class FrontierEvents {
    private FrontierEvents(){}
    @SubscribeEvent public static void firstArrival(PlayerEvent.PlayerChangedDimensionEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!e.getTo().equals(io.github.sungpil987.minerpg.adventure.SpiritTravel.FIRELANDS))return;
        var data=p.getPersistentData();
        if(data.getBoolean("mine_rpg_firelands_discovery_reward"))return;
        data.putBoolean("mine_rpg_firelands_discovery_reward",true);
        int xp=io.github.sungpil987.minerpg.player.GrowthEvents.grant(p,250);
        int gold=io.github.sungpil987.minerpg.economy.Wallet.credit(p,100);
        p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.firelands.discovery_reward",xp,gold));
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%20!=0||!p.isAlive())return;
        if(p.getItemBySlot(EquipmentSlot.HEAD).is(FrontierContent.MOON_HELMET.get())&&p.getItemBySlot(EquipmentSlot.CHEST).is(FrontierContent.MOON_CHESTPLATE.get())&&p.getItemBySlot(EquipmentSlot.LEGS).is(FrontierContent.MOON_LEGGINGS.get())&&p.getItemBySlot(EquipmentSlot.FEET).is(FrontierContent.MOON_BOOTS.get())){
            var effect=p.getEffect(MobEffects.DAMAGE_RESISTANCE);
            if(effect==null||effect.getAmplifier()==0&&effect.getDuration()<40)p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,45,0,true,false,true));
        }
        if(p.getItemBySlot(EquipmentSlot.HEAD).is(FrontierContent.FROST_HELMET.get())
            &&p.getItemBySlot(EquipmentSlot.CHEST).is(FrontierContent.FROST_CHEST.get())
            &&p.getItemBySlot(EquipmentSlot.LEGS).is(FrontierContent.FROST_LEGS.get())
            &&p.getItemBySlot(EquipmentSlot.FEET).is(FrontierContent.FROST_BOOTS.get())){
            var existing=p.getEffect(MobEffects.MOVEMENT_SPEED);
            if(existing==null||existing.getAmplifier()==0&&existing.getDuration()<40)
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,45,0,true,false,true));
            p.setTicksFrozen(0);
        }
        if(p.level().dimension().equals(io.github.sungpil987.minerpg.adventure.SpiritTravel.FIRELANDS)
            &&p.getItemBySlot(EquipmentSlot.HEAD).is(FrontierContent.INFERNAL_HELMET.get())
            &&p.getItemBySlot(EquipmentSlot.CHEST).is(FrontierContent.INFERNAL_CHEST.get())
            &&p.getItemBySlot(EquipmentSlot.LEGS).is(FrontierContent.INFERNAL_LEGS.get())
            &&p.getItemBySlot(EquipmentSlot.FEET).is(FrontierContent.INFERNAL_BOOTS.get())){
            var effect=p.getEffect(MobEffects.FIRE_RESISTANCE);
            if(effect==null||effect.getDuration()<40)p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,45,0,true,false,true));
        }else if(p.level().dimension().equals(io.github.sungpil987.minerpg.adventure.SpiritTravel.FIRELANDS)
            &&p.tickCount%600==0&&!p.isCreative()&&!p.isSpectator()&&!p.hasEffect(MobEffects.FIRE_RESISTANCE)){
            p.setSecondsOnFire(2);
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.firelands.heat_warning"),true);
        }
    }
}
