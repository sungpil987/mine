package io.github.sungpil987.minerpg.equipment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** Annotate existing chest loot; never add or multiply the underlying drops. */
public final class GearLoot extends LootModifier {
    public static final Codec<GearLoot> CODEC = RecordCodecBuilder.create(instance ->
        codecStart(instance).apply(instance, GearLoot::new));

    public GearLoot(LootItemCondition[] conditions) { super(conditions); }

    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generated, LootContext context) {
        if (!context.getQueriedLootTableId().getPath().startsWith("chests/")) return generated;
        for (ItemStack stack : generated) GearData.assign(stack, context.getRandom());
        return generated;
    }

    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
