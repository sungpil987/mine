package io.github.sungpil987.minerpg.equipment;

import io.github.sungpil987.minerpg.MineRpg;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Runtime-only registry dependencies. Pure NBT checks do not initialize this class. */
public final class GearTags {
    public static final TagKey<Item> MELEE = tag("gear/melee");
    public static final TagKey<Item> RANGED = tag("gear/ranged");
    public static final TagKey<Item> ARMOR = tag("gear/armor");
    private GearTags() {}
    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, new ResourceLocation(MineRpg.MOD_ID, path));
    }
}
