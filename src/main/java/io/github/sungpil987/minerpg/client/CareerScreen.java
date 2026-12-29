package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.*;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;
import java.util.*;

public final class CareerScreen extends Screen {
    private final Screen parent;
    private final Map<Job,Button> choices=new EnumMap<>(Job.class);
    private final Map<Promotion,Button> promotions=new EnumMap<>(Promotion.class);
    private Button active,passive;
    private Job shown=null;
    private int x,y,w,h;
    public CareerScreen(Screen parent){super(tr("title"));this.parent=parent;}
    private static Component tr(String key,Object...args){return Component.translatable("mine_rpg.career."+key,args);}
    private void confirm(Component title,int action,int value){
        if(minecraft==null)return;
        minecraft.setScreen(new ConfirmScreen(ok->{
            if(minecraft==null)return;
            minecraft.setScreen(this);
            if(ok)GrowthNetwork.request(action,value);
        },title,tr("permanent")));
    }
    @Override protected void init(){rebuild();}
    private void rebuild(){
        clearWidgets();choices.clear();promotions.clear();active=null;passive=null;
        w=Math.min(350,width-12);h=Math.min(228,height-12);x=(width-w)/2;y=(height-h)/2;
        var s=ClientGrowth.get();shown=s==null?null:s.job();
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(Math.max(0,x+w-78),Math.max(0,y+h-25),70,20).build());
        if(w<248||h<190)return;
        addRenderableWidget(Button.builder(tr("refresh"),b->GrowthNetwork.request(GrowthRequest.REFRESH,0)).bounds(x+8,y+h-25,82,20).build());
        if(shown==null)return;
        int col=(w-24)/2;
        if(shown==Job.NONE){
            for(Job job:Job.values())if(job!=Job.NONE){
                int i=job.ordinal()-1;
                var b=addRenderableWidget(Button.builder(Component.translatable(job.key()),button->confirm(Component.translatable(job.key()),GrowthRequest.CHOOSE,job.ordinal()))
                    .bounds(x+8+(i%2)*(col+8),y+40+(i/2)*24,col,20).build());
                b.setTooltip(Tooltip.create(Component.translatable(job.descriptionKey())));choices.put(job,b);
            }
        }else{
            active=addRenderableWidget(Button.builder(tr("train"),b->GrowthNetwork.request(GrowthRequest.TRAIN,0)).bounds(x+w-82,y+43,72,20).build());
            passive=addRenderableWidget(Button.builder(tr("train"),b->GrowthNetwork.request(GrowthRequest.TRAIN,1)).bounds(x+w-82,y+77,72,20).build());
            int i=0;
            for(var p:Promotion.values())if(p!=Promotion.NONE&&p.job()==shown){
                var b=addRenderableWidget(Button.builder(Component.translatable(p.key()),button->confirm(Component.translatable(p.key()),GrowthRequest.PROMOTE,p.ordinal()))
                    .bounds(x+8+i*(col+8),y+125,col,22).build());
                b.setTooltip(Tooltip.create(Component.translatable(p.key()+".description")));promotions.put(p,b);i++;
            }
        }
        update();
    }
    private void update(){
        var s=ClientGrowth.get();boolean valid=s!=null&&s.writable()&&minecraft!=null&&minecraft.player!=null
            &&!minecraft.player.isCreative()&&!minecraft.player.isSpectator()&&minecraft.player.isAlive();
        for(var e:choices.entrySet())e.getValue().active=valid&&s.job()==Job.NONE&&s.level()>=Job.MIN_LEVEL;
        if(active!=null)active.active=valid&&s.skillPoints()>0&&s.activeRank()<PlayerGrowth.MAX_SKILL_RANK;
        if(passive!=null)passive.active=valid&&s.skillPoints()>0&&s.activeRank()>=1&&s.passiveRank()<PlayerGrowth.MAX_SKILL_RANK;
        for(var e:promotions.entrySet())e.getValue().active=valid&&s.promotion()==Promotion.NONE&&e.getKey().available(s.job(),s.level(),s.activeRank());
    }
    @Override public void tick(){var s=ClientGrowth.get();if((s==null?null:s.job())!=shown)rebuild();update();}
    private void line(GuiGraphics g,Component c,int xx,int yy,int max,int color){g.drawString(font,font.plainSubstrByWidth(c.getString(),Math.max(0,max)),xx,yy,color);}
    @Override public void render(GuiGraphics g,int mx,int my,float t){
        renderBackground(g);
        if(w<248||h<190){g.drawCenteredString(font,Component.translatable("mine_rpg.ui.small_screen"),width/2,height/2,RpgPalette.TEXT);super.render(g,mx,my,t);return;}
        RpgPalette.panel(g,x,y,w,h);g.drawCenteredString(font,title,width/2,y+8,RpgPalette.GOLD);
        var s=ClientGrowth.get();
        if(s==null||!s.writable())line(g,tr("waiting"),x+8,y+29,w-16,RpgPalette.TEXT);
        else if(s.job()==Job.NONE){
            line(g,tr("choose",Job.MIN_LEVEL),x+8,y+27,w-16,RpgPalette.GOLD);
        }else{
            line(g,tr("current",Component.translatable(s.job().key()),s.skillPoints()),x+8,y+26,w-16,RpgPalette.TEXT);
            line(g,tr("active",s.activeRank(),PlayerGrowth.MAX_SKILL_RANK),x+8,y+44,w-92,RpgPalette.GOLD);
            RpgPalette.bar(g,x+8,y+58,w-100,5,s.activeRank(),PlayerGrowth.MAX_SKILL_RANK);
            line(g,tr("passive",s.passiveRank(),PlayerGrowth.MAX_SKILL_RANK),x+8,y+78,w-92,RpgPalette.GOLD);
            RpgPalette.bar(g,x+8,y+92,w-100,5,s.passiveRank(),PlayerGrowth.MAX_SKILL_RANK);
            line(g,tr("unlock",Promotion.MIN_LEVEL,Promotion.REQUIRED_ACTIVE),x+8,y+109,w-16,RpgPalette.MUTED);
            line(g,tr("path",Component.translatable(s.promotion().key())),x+8,y+150,w-16,RpgPalette.GOLD);
        }
        super.render(g,mx,my,t);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
