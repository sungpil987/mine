package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.network.ClientGrowth;
import io.github.sungpil987.minerpg.network.GrowthSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import java.util.Locale;

/** The same real-data renderer serves gameplay and the settings preview. */
public final class HudRenderer {
    private HudRenderer(){}
    private static int color(int color,HudOptions o){return ((color>>>24)*o.opacity()/100)<<24 | (color&0xFFFFFF);}
    private static void text(GuiGraphics g,Minecraft mc,Component c,int x,int y,int color,HudOptions o){
        g.drawString(mc.font,mc.font.plainSubstrByWidth(c.getString(),HudOptions.WIDTH-12),x,y,color(color,o));
    }
    private static void meter(GuiGraphics g,Minecraft mc,HudOptions o,Component label,int y,double value,double max,int tint){
        text(g,mc,label,6,y,RpgPalette.TEXT,o);
        int w=HudOptions.WIDTH-12;
        g.fill(6,y+10,6+w,y+15,color(RpgPalette.PANEL,o));
        int n=max<=0?w:(int)Math.round(w*Math.max(0,Math.min(1,value/max)));
        if(n>0)g.fill(6,y+10,6+n,y+15,color(tint,o));
    }
    public static void draw(GuiGraphics g,Minecraft mc,HudOptions o,int screenWidth,int screenHeight,boolean preview){
        GrowthSnapshot s=ClientGrowth.get();
        if(mc.player==null || s==null || !s.writable() || o.fields()==0 || (!o.enabled()&&!preview))return;
        var pos=o.fit(screenWidth,screenHeight);
        if(pos.scale()<.3f)return;
        g.pose().pushPose();
        try{
            g.pose().translate(pos.x(),pos.y(),0);g.pose().scale(pos.scale(),pos.scale(),1);
            int w=HudOptions.WIDTH,h=o.height();
            g.fill(0,0,w,h,color(RpgPalette.GOLD,o));
            g.fill(1,1,w-1,h-1,color(0xF2171411,o));
            int y=5;
            if(o.has(HudOptions.IDENTITY)){
                text(g,mc,Component.translatable("mine_rpg.ui.level_job",s.level(),Component.translatable(s.job().key())),6,y,RpgPalette.GOLD,o);y+=12;
            }
            if(o.has(HudOptions.HEALTH)){
                float hp=mc.player.getHealth(),max=mc.player.getMaxHealth();
                meter(g,mc,o,Component.translatable("mine_rpg.hud.health",String.format(Locale.ROOT,"%.1f",hp),String.format(Locale.ROOT,"%.1f",max)),y,hp,max,0xFFC35B56);y+=17;
            }
            if(o.has(HudOptions.XP)){
                meter(g,mc,o,Component.translatable("mine_rpg.ui.experience",s.levelXp(),s.requiredXp()),y,s.levelXp(),s.requiredXp(),RpgPalette.XP);y+=17;
            }
            if(o.has(HudOptions.MANA)){
                meter(g,mc,o,Component.translatable("mine_rpg.ui.mana",s.mana(),s.maxMana()),y,s.mana(),s.maxMana(),RpgPalette.MANA);y+=17;
            }
            if(o.has(HudOptions.SKILL)){
                text(g,mc,Component.translatable("mine_rpg.ui.hud_skill",ClientKeys.SKILL.getTranslatedKeyMessage(),(ClientGrowth.remaining()+19)/20),6,y,RpgPalette.MUTED,o);
            }
        }finally{g.pose().popPose();}
    }
}
