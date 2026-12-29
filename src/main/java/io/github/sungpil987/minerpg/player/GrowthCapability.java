package io.github.sungpil987.minerpg.player;

import io.github.sungpil987.minerpg.MineRpg;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GrowthCapability implements ICapabilitySerializable<CompoundTag> {
    public static final Capability<PlayerGrowth> TYPE = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation ID = new ResourceLocation(MineRpg.MOD_ID, "growth");
    private final PlayerGrowth data = new PlayerGrowth();
    private final LazyOptional<PlayerGrowth> optional = LazyOptional.of(() -> data);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == TYPE ? optional.cast() : LazyOptional.empty();
    }

    public void invalidate() { optional.invalidate(); }

    @Override public CompoundTag serializeNBT() { return data.save(); }
    @Override public void deserializeNBT(CompoundTag nbt) { data.load(nbt); }
}
