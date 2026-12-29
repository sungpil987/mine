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
    private ClientEvents() {}

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getConnection() == null) {
            ClientGrowth.clear(); io.github.sungpil987.minerpg.storage.ClientWarehouse.clear(); io.github.sungpil987.minerpg.adventure.QuestSnapshot.clear(); return;
        }
        if (!mc.isPaused()) ClientGrowth.tick();
        while (ClientKeys.PROFILE.consumeClick()) if (mc.screen == null) {
            mc.setScreen(new ProfileScreen());
            GrowthNetwork.request(GrowthRequest.REFRESH, 0);
        }
        while (ClientKeys.SKILL.consumeClick()) if (mc.screen == null)
            GrowthNetwork.request(GrowthRequest.CAST, 0);
        while(ClientKeys.SECONDARY.consumeClick())if(mc.screen==null)GrowthNetwork.request(GrowthRequest.SECONDARY,0);
        while(ClientKeys.TOOL.consumeClick())if(mc.screen==null)GrowthNetwork.request(GrowthRequest.TOOL,0);
        while(ClientKeys.TORCH.consumeClick())if(mc.screen==null)GrowthNetwork.request(GrowthRequest.TORCH,0);
        while(ClientKeys.ROUTE_SORT.consumeClick())if(mc.screen==null)GrowthNetwork.request(GrowthRequest.ROUTE_SORT,0);
        while(ClientKeys.WAREHOUSE.consumeClick())if(mc.screen==null)mc.setScreen(new WarehouseScreen(null));
        while(ClientKeys.LOCK.consumeClick())if(mc.screen==null)toggleHeldLock();
        while (ClientKeys.SORT.consumeClick()) if (mc.screen == null)
            GrowthNetwork.request(GrowthRequest.SORT,0);
        while (ClientKeys.HUD.consumeClick()) if (mc.screen == null) {
            HudOptions options=HudPreferences.get();
            if(!HudPreferences.save(options.withEnabled(!options.enabled())))
                mc.player.displayClientMessage(Component.translatable("mine_rpg.hud.save_failed"),true);
        }
    }

    public static void toggleHeldLock(){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.getConnection()==null)return;
        boolean locked=io.github.sungpil987.minerpg.inventory.ItemLocks.locked(mc.player.getMainHandItem());
        GrowthNetwork.request(locked?GrowthRequest.UNLOCK:GrowthRequest.LOCK,mc.player.getInventory().selected);
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientGrowth.clear();
        io.github.sungpil987.minerpg.storage.ClientWarehouse.clear();
        io.github.sungpil987.minerpg.adventure.QuestSnapshot.clear();
    }

    @SubscribeEvent public static void hud(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.options.hideGui || mc.options.renderDebug || mc.screen!=null)return;
        HudRenderer.draw(event.getGuiGraphics(),mc,HudPreferences.get(),
            event.getWindow().getGuiScaledWidth(),event.getWindow().getGuiScaledHeight(),false);
    }
}
