package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.adventure.BagMenu;
import io.github.sungpil987.minerpg.content.FrontierContent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid=MineRpg.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BagScreen extends AbstractContainerScreen<BagMenu> {
    public BagScreen(BagMenu m,Inventory i,Component t){super(m,i,t);imageWidth=176;imageHeight=150;inventoryLabelY=57;}
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->MenuScreens.register(FrontierContent.BAG_MENU.get(),BagScreen::new));}
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        RpgPalette.panel(g,leftPos,topPos,imageWidth,imageHeight);
        for(var s:menu.slots){int x=leftPos+s.x,y=topPos+s.y;g.fill(x-1,y-1,x+17,y+17,RpgPalette.GOLD);g.fill(x,y,x+16,y+16,0xff302820);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,8,6,RpgPalette.GOLD);g.drawString(font,playerInventoryTitle,8,57,RpgPalette.TEXT);}
    @Override public void render(GuiGraphics g,int mx,int my,float pt){renderBackground(g);super.render(g,mx,my,pt);renderTooltip(g,mx,my);}
}
