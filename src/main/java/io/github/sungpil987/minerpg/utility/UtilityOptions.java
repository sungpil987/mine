package io.github.sungpil987.minerpg.utility;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import io.github.sungpil987.minerpg.config.GrowthConfig;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.Locale;

public final class UtilityOptions {
    public enum Feature { VEIN,TREE,REFILL,TOOL,FOOD,DURABILITY,TORCH }
    private UtilityOptions(){}
    public static CompoundTag persisted(ServerPlayer p){
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    public static boolean enabled(ServerPlayer p,Feature feature){
        if(!GrowthConfig.UTILITY.get(feature).get())return false;
        var data=persisted(p).getCompound("mine_rpg_utilities");
        String k=feature.name();
        return data.contains(k)?data.getBoolean(k):feature!=Feature.FOOD;
    }
    public static int set(ServerPlayer p,Feature feature,boolean value){
        if(!ActivityEvents.eligible(p))return 0;
        var root=persisted(p);var data=root.getCompound("mine_rpg_utilities");
        data.putBoolean(feature.name(),value);root.put("mine_rpg_utilities",data);
        p.displayClientMessage(Component.translatable("mine_rpg.utility.setting",
            Component.translatable("mine_rpg.utility."+feature.name().toLowerCase(Locale.ROOT)),
            Component.translatable(value?"mine_rpg.hud.on":"mine_rpg.hud.off")),false);
        return 1;
    }
}
