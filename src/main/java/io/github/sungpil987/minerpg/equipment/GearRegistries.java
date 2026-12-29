package io.github.sungpil987.minerpg.equipment;

import com.mojang.serialization.Codec;
import io.github.sungpil987.minerpg.MineRpg;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class GearRegistries {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
        DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MineRpg.MOD_ID);
    static { LOOT.register("gear_rarity", () -> GearLoot.CODEC); }
    private GearRegistries() {}
}
