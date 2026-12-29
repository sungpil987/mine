package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import java.util.HashSet;
import java.util.Set;

/** Persistent bounded set of ore/log placement locations within a chunk. Fail closed on overflow. */
public final class PlacedBlocks {
    public static final int LIMIT = 16384;
    private final Set<Long> positions = new HashSet<>();
    private boolean saturated;

    public boolean mark(long pos) {
        if (saturated || positions.contains(pos)) return false;
        if (positions.size() >= LIMIT) { saturated = true; positions.clear(); }
        else positions.add(pos);
        return true;
    }
    public boolean blocked(long pos) { return saturated || positions.contains(pos); }
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("saturated", saturated);
        tag.putLongArray("positions", positions.stream().mapToLong(Long::longValue).sorted().toArray());
        return tag;
    }
    public void load(CompoundTag tag) {
        positions.clear();
        saturated = tag.getBoolean("saturated");
        long[] values = tag.getLongArray("positions");
        if (values.length > LIMIT) saturated = true;
        if (!saturated) for (long value : values) positions.add(value);
    }
}
