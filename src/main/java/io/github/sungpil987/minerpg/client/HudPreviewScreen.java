package io.github.sungpil987.minerpg.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Escape returns to the unsaved editor; real world remains visible behind the preview. */
public final class HudPreviewScreen extends Screen {
    private final Screen parent;
    private final HudOptions options;
    public HudPreviewScreen(Screen parent,HudOptions options){super(Component.translatable("mine_rpg.hud.preview"));this.parent=parent;this.options=options;}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        if(minecraft!=null)HudRenderer.draw(g,minecraft,options,width,height,true);
        g.drawCenteredString(font,Component.translatable("mine_rpg.hud.preview_back"),width/2,height-13,RpgPalette.TEXT);
        super.render(g,mouseX,mouseY,partial);
    }
    @Override public void onClose(){if(minecraft!=null)minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
