package io.github.sungpil987.minerpg.content;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public enum FrontierArmor implements ArmorMaterial {
    FROSTSILVER, MOONCRYSTAL;
    @Override public int getDurabilityForType(ArmorItem.Type t){return (this==MOONCRYSTAL?120:0)+switch(t){case HELMET->275;case CHESTPLATE->400;case LEGGINGS->375;case BOOTS->325;};}
    @Override public int getDefenseForType(ArmorItem.Type t){return switch(t){case HELMET->3;case CHESTPLATE->this==MOONCRYSTAL?8:6;case LEGGINGS->this==MOONCRYSTAL?6:5;case BOOTS->this==MOONCRYSTAL?3:2;};}
    @Override public int getEnchantmentValue(){return 14;}
    @Override public SoundEvent getEquipSound(){return SoundEvents.ARMOR_EQUIP_IRON;}
    @Override public Ingredient getRepairIngredient(){return Ingredient.of((this==MOONCRYSTAL?FrontierContent.CRYSTAL_INGOT:FrontierContent.FROST_INGOT).get());}
    @Override public String getName(){return this==MOONCRYSTAL?"mine_rpg:mooncrystal":"mine_rpg:frostsilver";}
    @Override public float getToughness(){return this==MOONCRYSTAL?2:1;}
    @Override public float getKnockbackResistance(){return .025f;}
}
