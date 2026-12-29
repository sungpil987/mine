package io.github.sungpil987.minerpg.equipment;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** Only writes the mod-owned nested tag; never overwrites enchantments or foreign NBT. */
public final class GearData {
    public static final String ROOT = "mine_rpg_gear";
    public static final int SCHEMA = 1;
    private GearData() {}

    public static boolean eligible(ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() == 1 && stack.getMaxStackSize() == 1
            && (stack.is(GearTags.MELEE) || stack.is(GearTags.RANGED) || (stack.is(GearTags.ARMOR) && stack.getItem() instanceof ArmorItem));
    }

    public static boolean hasMarker(CompoundTag root) { return root != null && root.contains(ROOT); }

    /** Existing, unknown, malformed and future tags are never rerolled or erased. */
    public static boolean write(CompoundTag root, GearRarity rarity) {
        if (root == null || rarity == null || hasMarker(root)) return false;
        CompoundTag data = new CompoundTag();
        data.putInt("schema_version", SCHEMA);
        data.putString("rarity", rarity.id());
        root.put(ROOT, data);
        return true;
    }

    public static GearRarity read(CompoundTag root) {
        if (root == null || !root.contains(ROOT, Tag.TAG_COMPOUND)) return null;
        CompoundTag data = root.getCompound(ROOT);
        if (data.getInt("schema_version") != SCHEMA || !data.contains("rarity", Tag.TAG_STRING)) return null;
        return GearRarity.fromId(data.getString("rarity"));
    }

    public static GearRarity read(ItemStack stack) {
        return eligible(stack) ? read(stack.getTag()) : null;
    }

    /** Called only by server-side loot generation. No count change or new stack. */
    public static boolean assign(ItemStack stack, RandomSource random) {
        if (!eligible(stack) || hasMarker(stack.getTag())) return false;
        return write(stack.getOrCreateTag(), GearRarity.roll(random.nextInt(GearRarity.TOTAL_WEIGHT)));
    }
}
