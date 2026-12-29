package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.equipment.*;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
public final class UpgradeScreen extends Screen{
    private final Screen parent;private Button upgrade;private int x,y,w,h;
    public UpgradeScreen(Screen parent){super(tr("title"));this.parent=parent;}
    private static Component tr(String s,Object...args){return Component.translatable("mine_rpg.upgrade."+s,args);}
    private ItemStack held(){return minecraft==null||minecraft.player==null?ItemStack.EMPTY:minecraft.player.getMainHandItem();}
    @Override protected void init(){
        w=Math.min(width-12,310);h=Math.min(height-12,200);x=(width-w)/2;y=(height-h)/2;upgrade=null;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(Math.max(0,x+w-78),Math.max(0,y+h-26),70,20).build());
        if(w<245||h<175)return;
        upgrade=addRenderableWidget(Button.builder(tr("execute"),b->{if(minecraft!=null&&minecraft.player!=null)GrowthNetwork.request(GrowthRequest.UPGRADE,minecraft.player.getInventory().selected);}).bounds(x+8,y+h-26,135,20).build());upgrade.active=false;tick();
    }
    @Override public void tick(){
        if(upgrade==null)return;
        var s=held();var state=UpgradeData.read(s.getTag());
        upgrade.active=minecraft!=null&&minecraft.player!=null&&minecraft.player.isAlive()&&!minecraft.player.isCreative()&&!minecraft.player.isSpectator()
            &&GearData.eligible(s)&&!ItemLocks.locked(s)&&(s.is(GearTags.MELEE)||s.is(GearTags.ARMOR))&&state!=null&&state.rank()<UpgradeData.MAX
            &&UpgradeService.count(minecraft.player.getInventory())>=state.cost();
    }
    private void line(GuiGraphics g,Component c,int yy,int color){g.drawString(font,font.plainSubstrByWidth(c.getString(),w-20),x+10,yy,color);}
    @Override public void render(GuiGraphics g,int mx,int my,float t){
        renderBackground(g);
        if(w<245||h<175){g.drawCenteredString(font,Component.translatable("mine_rpg.ui.small_screen"),width/2,height/2,RpgPalette.TEXT);super.render(g,mx,my,t);return;}
        RpgPalette.panel(g,x,y,w,h);g.drawCenteredString(font,title,width/2,y+8,RpgPalette.GOLD);
        var s=held();var state=UpgradeData.read(s.getTag());
        if(!GearData.eligible(s)||ItemLocks.locked(s)||!(s.is(GearTags.MELEE)||s.is(GearTags.ARMOR))||state==null){line(g,tr("invalid"),y+36,RpgPalette.TEXT);}
        else{
            g.renderItem(s,x+10,y+23);g.drawString(font,font.plainSubstrByWidth(s.getHoverName().getString(),w-47),x+33,y+27,RpgPalette.GOLD);
            line(g,tr("preview",state.rank(),Math.min(UpgradeData.MAX,state.rank()+1)),y+51,RpgPalette.TEXT);
            double per=s.is(GearTags.ARMOR)?.4:.75;
            line(g,tr("bonus",String.format(java.util.Locale.ROOT,"%.2f",per*state.rank()),String.format(java.util.Locale.ROOT,"%.2f",per*Math.min(UpgradeData.MAX,state.rank()+1))),y+65,RpgPalette.TEXT);
            line(g,tr("chance",state.chance(),state.failures()),y+80,RpgPalette.GOLD);
            line(g,tr("stock",state.cost(),minecraft==null||minecraft.player==null?0:UpgradeService.count(minecraft.player.getInventory())),y+95,RpgPalette.TEXT);
            line(g,tr("safe_failure"),y+111,RpgPalette.MUTED);
        }
        super.render(g,mx,my,t);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
