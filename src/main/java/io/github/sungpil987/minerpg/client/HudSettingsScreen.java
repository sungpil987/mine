package io.github.sungpil987.minerpg.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HudSettingsScreen extends Screen {
    private static final String[] KEYS={"x","y","scale","opacity"};
    private static final int[] MIN={0,0,60,25},MAX={100,100,150,100};
    private static final int[] FLAGS={HudOptions.IDENTITY,HudOptions.HEALTH,HudOptions.XP,HudOptions.MANA,HudOptions.SKILL};
    private static final String[] FIELDS={"identity","health_label","xp","mana","skill"};
    private final Screen parent;
    private HudOptions draft;
    private boolean failed;
    private int left,top,panelWidth;
    public HudSettingsScreen(Screen parent){super(tr("settings"));this.parent=parent;draft=HudPreferences.get();}
    private static Component tr(String key,Object... args){return Component.translatable("mine_rpg.hud."+key,args);}
    @Override protected void init(){
        clearWidgets();
        panelWidth=Math.min(310,width-12);left=(width-panelWidth)/2;top=8;
        if(panelWidth<230||height<208){
            addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds((width-70)/2,height-24,70,20).build());return;
        }
        int cw=(panelWidth-22)/2;
        for(int i=0;i<4;i++){
            int index=i;
            addRenderableWidget(new AbstractSliderButton(left+8+(i%2)*(cw+6),top+26+(i/2)*22,cw,20,Component.empty(),
                (draft.value(i)-MIN[i])/(double)(MAX[i]-MIN[i])){
                {updateMessage();}
                @Override protected void updateMessage(){setMessage(tr(KEYS[index],MIN[index]+(int)Math.round(value*(MAX[index]-MIN[index]))));}
                @Override protected void applyValue(){draft=draft.with(index,MIN[index]+(int)Math.round(value*(MAX[index]-MIN[index])));}
            });
        }
        for(int i=0;i<FLAGS.length;i++){
            int flag=FLAGS[i];String key=FIELDS[i];
            addRenderableWidget(Button.builder(toggleLabel(key,draft.has(flag)),b->{draft=draft.toggle(flag);b.setMessage(toggleLabel(key,draft.has(flag)));})
                .bounds(left+8+(i%2)*(cw+6),top+74+(i/2)*22,cw,20).build());
        }
        addRenderableWidget(Button.builder(toggleLabel("enabled",draft.enabled()),b->{draft=draft.withEnabled(!draft.enabled());b.setMessage(toggleLabel("enabled",draft.enabled()));})
            .bounds(left+14+cw,top+118,cw,20).build());
        addRenderableWidget(Button.builder(tr("reset"),b->{draft=HudOptions.DEFAULT;failed=false;init();}).bounds(left+8,top+145,cw,20).build());
        addRenderableWidget(Button.builder(tr("preview"),b->{if(minecraft!=null)minecraft.setScreen(new HudPreviewScreen(this,draft));}).bounds(left+14+cw,top+145,cw,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->{
            if(HudPreferences.save(draft))onClose();else failed=true;
        }).bounds(left+8,top+169,cw,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds(left+14+cw,top+169,cw,20).build());
    }
    private Component toggleLabel(String key,boolean on){return tr("toggle",tr(key),tr(on?"on":"off"));}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);
        if(panelWidth<230||height<208)g.drawCenteredString(font,Component.translatable("mine_rpg.ui.small_screen"),width/2,height/2,RpgPalette.TEXT);
        else {
            RpgPalette.panel(g,left,top,panelWidth,194);
            g.drawCenteredString(font,failed?tr("save_failed"):title,width/2,top+9,failed?0xFFFF7777:RpgPalette.GOLD);
        }
        super.render(g,mouseX,mouseY,partial);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
