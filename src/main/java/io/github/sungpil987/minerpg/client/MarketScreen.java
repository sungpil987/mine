package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.economy.*;
import io.github.sungpil987.minerpg.equipment.AffixData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid=MineRpg.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MarketScreen extends AbstractContainerScreen<MarketMenu>{
    private int page=0,offer=0,sale=0;
    private Button action,confirm,nextOffer,nextSale;
    public MarketScreen(MarketMenu m,Inventory i,Component t){super(m,i,t);imageWidth=232;imageHeight=210;inventoryLabelX=35;inventoryLabelY=116;}
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->MenuScreens.register(FrontierContent.MARKET_MENU.get(),MarketScreen::new));}
    private static Component tr(String key,Object...a){return Component.translatable("mine_rpg.market."+key,a);}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();clearWidgets();
        addRenderableWidget(Button.builder(tr("shop"),b->{send(MarketMenu.CANCEL);page=0;init();}).bounds(leftPos+8,topPos+21,100,20).build());
        addRenderableWidget(Button.builder(tr("forge"),b->{send(MarketMenu.CANCEL);page=1;init();}).bounds(leftPos+112,topPos+21,112,20).build());
        action=addRenderableWidget(Button.builder(tr(page==0?"buy":"reforge"),b->send(page==0?MarketMenu.BUY+offer:MarketMenu.REFORGE)).bounds(leftPos+151,topPos+55,73,20).build());
        confirm=addRenderableWidget(Button.builder(tr(page==0?"sell":"prepare"),b->send(page==0?MarketMenu.SELL+sale:menu.pending()==1?MarketMenu.SALVAGE:MarketMenu.PREPARE)).bounds(leftPos+151,topPos+87,73,20).build());
        nextOffer=addRenderableWidget(Button.builder(Component.literal(">"),b->offer=(offer+1)%ForgeMarket.Offer.values().length).bounds(leftPos+123,topPos+55,23,20).build());
        nextSale=addRenderableWidget(Button.builder(Component.literal(">"),b->sale=(sale+1)%ForgeMarket.Sale.values().length).bounds(leftPos+123,topPos+87,23,20).build());
        nextOffer.visible=nextSale.visible=page==0;action.active=confirm.active=false;
    }
    @Override protected void containerTick(){
        super.containerTick();if(action==null||minecraft==null||minecraft.player==null)return;
        var s=minecraft.player.getMainHandItem();
        if(page==0){var o=ForgeMarket.Offer.values()[offer];action.active=menu.gold()>=o.price&&menu.level()>=o.level;confirm.active=menu.gold()>=0;}
        else{action.active=ForgeMarket.reforgeable(s)&&menu.gold()>=ForgeMarket.reforgeCost(s);confirm.active=ForgeMarket.salvageable(s);confirm.setMessage(tr(menu.pending()==1?"confirm":"prepare"));}
    }
    @Override protected void renderBg(GuiGraphics g,float pt,int mx,int my){
        RpgPalette.panel(g,leftPos,topPos,imageWidth,imageHeight);
        for(var s:menu.slots){int x=leftPos+s.x,y=topPos+s.y;g.fill(x-1,y-1,x+17,y+17,RpgPalette.GOLD);g.fill(x,y,x+16,y+16,RpgPalette.PANEL);}
        int hot=27+menu.held();if(hot>=27&&hot<menu.slots.size()){var s=menu.slots.get(hot);g.fill(leftPos+s.x,topPos+s.y-3,leftPos+s.x+16,topPos+s.y-1,0xff66c4a5);}
    }
    private void line(GuiGraphics g,Component c,int x,int y,int w,int color){g.drawString(font,font.plainSubstrByWidth(c.getString(),w),x,y,color);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        line(g,title,8,6,122,RpgPalette.GOLD);line(g,tr("balance",menu.gold()),132,6,92,RpgPalette.GOLD);
        if(page==0){var o=ForgeMarket.Offer.values()[offer];var s=ForgeMarket.Sale.values()[sale];g.renderItem(o.stack(),8,51);g.renderItem(s.stack(),8,83);
            line(g,o.stack().getHoverName().copy().append(" x"+o.count),29,51,91,RpgPalette.TEXT);line(g,tr("price_level",o.price,o.level),29,64,91,RpgPalette.MUTED);
            line(g,s.stack().getHoverName(),29,83,91,RpgPalette.TEXT);line(g,tr("price",s.price),29,96,91,RpgPalette.MUTED);
        }else if(minecraft!=null&&minecraft.player!=null){
            var s=minecraft.player.getMainHandItem();g.renderItem(s,8,48);line(g,s.getHoverName(),29,48,117,RpgPalette.TEXT);
            var a=AffixData.read(s.getTag());line(g,a==null?tr("no_affix"):Component.translatable("mine_rpg.affix.label",Component.translatable("mine_rpg.affix."+a.kind().id()),a.rank()),29,60,117,RpgPalette.GOLD);
            line(g,tr("price",ForgeMarket.reforgeCost(s)),29,72,117,RpgPalette.MUTED);
            line(g,ForgeMarket.salvageable(s)?tr("yield",ForgeMarket.salvageYield(s)):tr("protected"),8,88,138,RpgPalette.TEXT);
            line(g,tr(menu.pending()==1?"warning":"salvage_help"),8,101,138,RpgPalette.MUTED);
        }
        g.drawString(font,playerInventoryTitle,35,116,RpgPalette.TEXT);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float t){renderBackground(g);super.render(g,mx,my,t);renderTooltip(g,mx,my);}
}
