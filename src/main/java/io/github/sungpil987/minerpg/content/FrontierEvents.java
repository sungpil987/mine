package io.github.sungpil987.minerpg.content;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
public final class FrontierEvents {
    private FrontierEvents(){}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%20!=0||!p.isAlive())return;
        if(p.getItemBySlot(EquipmentSlot.HEAD).is(FrontierContent.FROST_HELMET.get())
            &&p.getItemBySlot(EquipmentSlot.CHEST).is(FrontierContent.FROST_CHEST.get())
            &&p.getItemBySlot(EquipmentSlot.LEGS).is(FrontierContent.FROST_LEGS.get())
            &&p.getItemBySlot(EquipmentSlot.FEET).is(FrontierContent.FROST_BOOTS.get())){
            var existing=p.getEffect(MobEffects.MOVEMENT_SPEED);
            if(existing==null||existing.getAmplifier()==0&&existing.getDuration()<40)
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,45,0,true,false,true));
            p.setTicksFrozen(0);
        }
    }
}
