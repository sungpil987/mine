package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.equipment.*;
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
public final class CharmScreen extends AbstractContainerScreen<CharmMenu>{
    public CharmScreen(CharmMenu m,Inventory i,Component t){super(m,i,t);imageWidth=176;imageHeight=174;inventoryLabelY=81;}
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->MenuScreens.register(FrontierContent.CHARM_MENU.get(),CharmScreen::new));}
    @Override protected void renderBg(GuiGraphics g,float pt,int mx,int my){
        RpgPalette.panel(g,leftPos,topPos,imageWidth,imageHeight);
        for(var s:menu.slots){int x=leftPos+s.x,y=topPos+s.y;g.fill(x-1,y-1,x+17,y+17,RpgPalette.GOLD);g.fill(x,y,x+16,y+16,RpgPalette.PANEL);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawString(font,title,8,6,RpgPalette.GOLD);
        for(int i=0;i<7;i++)g.drawCenteredString(font,Component.translatable("mine_rpg.charm.slot."+i),25+i*22,17,RpgPalette.MUTED);
        int mask=menu.discovered();
        g.drawString(font,Component.translatable("mine_rpg.charm.collection",Integer.bitCount(mask),CharmKind.values().length),8,51,RpgPalette.TEXT);
        for(int i=0;i<CharmKind.values().length;i++){int x=8+i*16;g.fill(x,64,x+14,68,(mask&(1<<i))!=0?RpgPalette.GOLD:RpgPalette.PANEL);}
        g.drawString(font,playerInventoryTitle,8,81,RpgPalette.TEXT);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        renderBackground(g);super.render(g,mx,my,pt);renderTooltip(g,mx,my);
        if(my>=topPos+62&&my<=topPos+70&&mx>=leftPos+8&&mx<leftPos+170){
            int i=(mx-leftPos-8)/16;
            if(i<CharmKind.values().length)g.renderTooltip(font,(menu.discovered()&(1<<i))!=0?Component.translatable("item.mine_rpg."+CharmKind.values()[i].id()):Component.translatable("mine_rpg.charm.unknown"),mx,my);
        }
    }
}
