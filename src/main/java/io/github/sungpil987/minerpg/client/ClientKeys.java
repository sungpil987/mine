package io.github.sungpil987.minerpg.client;

import io.github.sungpil987.minerpg.MineRpg;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MineRpg.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientKeys {
    public static final KeyMapping PROFILE = new KeyMapping("key.mine_rpg.profile", GLFW.GLFW_KEY_P, "key.categories.mine_rpg");
    public static final KeyMapping SKILL = new KeyMapping("key.mine_rpg.skill", GLFW.GLFW_KEY_R, "key.categories.mine_rpg");
    public static final KeyMapping HUD = new KeyMapping("key.mine_rpg.hud", GLFW.GLFW_KEY_H, "key.categories.mine_rpg");
    public static final KeyMapping SORT = new KeyMapping("key.mine_rpg.sort", GLFW.GLFW_KEY_J, "key.categories.mine_rpg");
    public static final KeyMapping LOCK = new KeyMapping("key.mine_rpg.lock", GLFW.GLFW_KEY_K, "key.categories.mine_rpg");
    public static final KeyMapping WAREHOUSE = new KeyMapping("key.mine_rpg.warehouse", GLFW.GLFW_KEY_B, "key.categories.mine_rpg");
    public static final KeyMapping TOOL = new KeyMapping("key.mine_rpg.tool", GLFW.GLFW_KEY_V, "key.categories.mine_rpg");
    public static final KeyMapping TORCH = new KeyMapping("key.mine_rpg.torch", GLFW.GLFW_KEY_G, "key.categories.mine_rpg");
    public static final KeyMapping ROUTE_SORT = new KeyMapping("key.mine_rpg.route_sort", GLFW.GLFW_KEY_N, "key.categories.mine_rpg");
    public static final KeyMapping SECONDARY=new KeyMapping("key.mine_rpg.secondary",GLFW.GLFW_KEY_U,"key.categories.mine_rpg");
    private ClientKeys() {}
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) {
        event.register(PROFILE); event.register(SKILL); event.register(HUD); event.register(SORT); event.register(LOCK); event.register(WAREHOUSE); event.register(TOOL); event.register(TORCH); event.register(ROUTE_SORT);event.register(SECONDARY);
    }
}
