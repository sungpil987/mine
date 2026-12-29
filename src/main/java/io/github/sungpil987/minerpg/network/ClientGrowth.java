package io.github.sungpil987.minerpg.network;

/** Client-main-thread cache, no client-only classes in common network code. */
public final class ClientGrowth {
    private static GrowthSnapshot snapshot;
    private static int remaining;
    private ClientGrowth() {}
    public static GrowthSnapshot get() { return snapshot; }
    public static int remaining() { return remaining; }
    public static void accept(GrowthSnapshot value) { snapshot = value; remaining = value.cooldown(); }
    public static void tick() { if (remaining > 0) remaining--; }
    public static void clear() { snapshot = null; remaining = 0; }
}
