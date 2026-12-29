package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.network.*;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MineRpg.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean showHud = true;
    private ClientEvents() {}

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            ClientGrowth.clear(); return;
        }
        if (!mc.isPaused()) ClientGrowth.tick();
        while (ClientKeys.PROFILE.consumeClick()) if (mc.screen == null) {
            mc.setScreen(new ProfileScreen());
            GrowthNetwork.request(GrowthRequest.REFRESH, 0);
        }
        while (ClientKeys.SKILL.consumeClick()) if (mc.screen == null)
            GrowthNetwork.request(GrowthRequest.CAST, 0);
        while (ClientKeys.HUD.consumeClick()) if (mc.screen == null) showHud = !showHud;
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientGrowth.clear();
    }

    @SubscribeEvent public static void hud(RenderGuiOverlayEvent.Post event) {
        if (!showHud || !event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        Minecraft mc = Minecraft.getInstance();
        GrowthSnapshot s = ClientGrowth.get();
        if (mc.player == null || mc.options.hideGui || mc.options.renderDebug || s == null || !s.writable()) return;
        int x = 6, y = 6, w = Math.min(150, event.getWindow().getGuiScaledWidth()/2-12);
        if (w < 100) return;
        var g = event.getGuiGraphics();
        RpgPalette.panel(g, x, y, w, 50);
        String line = Component.translatable("mine_rpg.ui.level_job", s.level(), Component.translatable(s.job().key())).getString();
        g.drawString(mc.font, mc.font.plainSubstrByWidth(line,w-10), x+5,y+5,RpgPalette.TEXT);
        RpgPalette.bar(g,x+5,y+17,w-10,5,Progression.xpInLevel(s.xp()),Progression.xpRequired(s.level()));
        RpgPalette.bar(g,x+5,y+24,w-10,5,s.mana(),s.maxMana(),RpgPalette.MANA);
        g.drawString(mc.font,Component.translatable("mine_rpg.ui.mana",s.mana(),s.maxMana()),x+5,y+31,RpgPalette.MUTED);
        String cd = Component.translatable("mine_rpg.ui.hud_skill", ClientKeys.SKILL.getTranslatedKeyMessage(), (ClientGrowth.remaining()+19)/20).getString();
        g.drawString(mc.font,mc.font.plainSubstrByWidth(cd,w-10),x+5,y+40,RpgPalette.MUTED);
    }
}
