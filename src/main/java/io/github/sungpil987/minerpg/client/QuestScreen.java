package io.github.sungpil987.minerpg.client;
import io.github.sungpil987.minerpg.adventure.*;
import io.github.sungpil987.minerpg.network.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class QuestScreen extends Screen{
    private final Screen parent;
    private int x,y,w,h,page;
    private final Button[] claim=new Button[3];
    private Button prev,next;
    public QuestScreen(Screen parent){super(tr("title"));this.parent=parent;}
    private static Component tr(String s,Object...a){return Component.translatable("mine_rpg.quest."+s,a);}
    private void request(){GrowthNetwork.request(GrowthRequest.QUEST_VIEW,0);}
    @Override protected void init(){
        java.util.Arrays.fill(claim,null);prev=null;next=null;
        w=Math.min(width-12,330);h=Math.min(height-12,210);x=(width-w)/2;y=(height-h)/2;
        if(w<245||h<180){addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(Math.max(0,(width-70)/2),Math.max(0,height-24),70,20).build());return;}
        for(int i=0;i<3;i++){final int index=i;claim[i]=addRenderableWidget(Button.builder(tr("claim"),b->GrowthNetwork.request(GrowthRequest.QUEST_CLAIM,page*3+index)).bounds(x+w-78,y+33+i*39,68,20).build());}
        prev=addRenderableWidget(Button.builder(Component.literal("<"),b->page=Math.max(0,page-1)).bounds(x+8,y+h-25,25,20).build());
        next=addRenderableWidget(Button.builder(Component.literal(">"),b->page=Math.min((QuestEvents.Quest.values().length-1)/3,page+1)).bounds(x+36,y+h-25,25,20).build());
        addRenderableWidget(Button.builder(tr("refresh"),b->request()).bounds(x+66,y+h-25,75,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(x+w-78,y+h-25,70,20).build());
        for(var b:claim)b.active=false;
        QuestSnapshot.clear();request();
    }
    @Override public void tick(){
        var s=QuestSnapshot.latest();
        for(int i=0;i<3;i++)if(claim[i]!=null){
            int j=page*3+i;var q=QuestEvents.Quest.values()[j];
            var row=s==null?null:s.rows().get(j);
            claim[i].active=s!=null&&s.writable()&&row.count()==q.goal&&!row.claimed();
            claim[i].setMessage(tr(row!=null&&row.claimed()?"claimed":"claim"));
        }
        if(prev!=null)prev.active=page>0;if(next!=null)next.active=page<(QuestEvents.Quest.values().length-1)/3;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        if(w<245||h<180){g.drawCenteredString(font,Component.translatable("mine_rpg.ui.small_screen"),width/2,height/2,RpgPalette.TEXT);super.render(g,mx,my,partial);return;}
        RpgPalette.panel(g,x,y,w,h);g.drawCenteredString(font,title,width/2,y+9,RpgPalette.GOLD);
        var s=QuestSnapshot.latest();
        for(int i=0;i<3;i++){int j=page*3+i;var q=QuestEvents.Quest.values()[j];int yy=y+30+i*39;
            int n=s==null?0:s.rows().get(j).count();
            g.fill(x+8,yy,x+w-8,yy+36,RpgPalette.PANEL);
            g.drawString(font,font.plainSubstrByWidth(tr(q.id()).getString(),w-94),x+13,yy+3,RpgPalette.GOLD);
            g.drawString(font,(s==null?"…":n+"/"+q.goal)+"  |  XP "+q.xp,x+13,yy+15,RpgPalette.TEXT);
            g.fill(x+13,yy+28,x+w-86,yy+32,0xff463b2b);
            g.fill(x+13,yy+28,x+13+(w-99)*n/q.goal,yy+32,0xff91b96c);
        }
        g.drawCenteredString(font,(page+1)+"/"+((QuestEvents.Quest.values().length+2)/3),x+w/2+20,y+h-18,RpgPalette.MUTED);
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){QuestSnapshot.clear();if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
