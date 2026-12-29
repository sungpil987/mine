package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import java.util.EnumMap;

/** Per-player, per-source fixed-duration windows, persisted with the growth capability. */
public final class ActivityBudget {
    public static final long WINDOW = 1200L;
    private record Usage(long start, int used) {}
    private final EnumMap<Activity, Usage> usage = new EnumMap<>(Activity.class);

    public int consume(Activity activity, long now, int requested, int cap) {
        if (activity == null || now < 0 || requested <= 0 || cap <= 0) return 0;
        Usage current = usage.get(activity);
        if (current == null || now < current.start() || now - current.start() >= WINDOW)
            current = new Usage(now, 0);
        int grant = Math.min(requested, Math.max(0, cap - current.used()));
        if (grant > 0) usage.put(activity, new Usage(current.start(), current.used() + grant));
        return grant;
    }

    public CompoundTag save() {
        CompoundTag root = new CompoundTag();
        for (var entry : usage.entrySet()) {
            CompoundTag value = new CompoundTag();
            value.putLong("start", entry.getValue().start());
            value.putInt("used", entry.getValue().used());
            root.put(entry.getKey().id(), value);
        }
        return root;
    }

    public void load(CompoundTag root) {
        usage.clear();
        for (Activity activity : Activity.values()) {
            if (!root.contains(activity.id(), 10)) continue;
            CompoundTag value = root.getCompound(activity.id());
            long start = value.getLong("start");
            int used = (int) Math.max(0L, Math.min(10000L, value.getLong("used")));
            if (start >= 0 && used > 0) usage.put(activity, new Usage(start, used));
        }
    }
}
