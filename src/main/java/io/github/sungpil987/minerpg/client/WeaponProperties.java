package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.content.FrontierContent;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid=MineRpg.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class WeaponProperties{
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{
        ItemProperties.register(FrontierContent.WIND_BOW.get(),new ResourceLocation("pulling"),(stack,level,entity,seed)->entity!=null&&entity.isUsingItem()&&entity.getUseItem()==stack?1f:0f);
        ItemProperties.register(FrontierContent.WIND_BOW.get(),new ResourceLocation("pull"),(stack,level,entity,seed)->entity==null||entity.getUseItem()!=stack?0f:(stack.getUseDuration()-entity.getUseItemRemainingTicks())/20f);
    });}
}
