package io.github.sungpil987.minerpg.equipment;

import io.github.sungpil987.minerpg.player.ActivityEvents;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class GearEvents {
    private GearEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void monsterDrops(LivingDropsEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Enemy)
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !ActivityEvents.eligible(player)) return;
        for (var drop : event.getDrops())
            GearData.assign(drop.getItem(), player.getRandom());
    }

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        GearRarity rarity = GearData.read(stack);
        var upgrade=UpgradeData.read(stack.getTag());
        int rank=GearData.eligible(stack)&&upgrade!=null?upgrade.rank():0;
        var affix=GearData.eligible(stack)?AffixData.read(stack.getTag()):null;
        if (rarity == null && rank==0 && affix==null) return;
        EquipmentSlot slot = event.getSlotType();
        if (stack.is(GearTags.ARMOR) && stack.getItem() instanceof ArmorItem armor
                && armor.getEquipmentSlot() == slot) {
            add(event, Attributes.ARMOR, (rarity==null?0:rarity.armorBonus())+rank*.4, AttributeModifier.Operation.ADDITION, "armor");
        } else if (slot == EquipmentSlot.MAINHAND && stack.is(GearTags.MELEE)) {
            add(event, Attributes.ATTACK_DAMAGE, (rarity==null?0:rarity.meleeBonus())+rank*.75, AttributeModifier.Operation.ADDITION, "melee");
        } else if (slot == EquipmentSlot.MAINHAND && stack.is(GearTags.RANGED)) {
            add(event, Attributes.MOVEMENT_SPEED, rarity==null?0:rarity.rangedMovementBonus(), AttributeModifier.Operation.MULTIPLY_BASE, "ranged");
        }
        if(affix!=null){
            int category=io.github.sungpil987.minerpg.economy.ForgeMarket.category(stack);
            boolean equipped=category==1&&stack.getItem() instanceof ArmorItem a&&a.getEquipmentSlot()==slot||category!=1&&slot==EquipmentSlot.MAINHAND;
            if(equipped&&category==affix.kind().category){
                Attribute attribute=switch(affix.kind()){
                    case FORCE -> Attributes.ATTACK_DAMAGE;case HASTE -> Attributes.ATTACK_SPEED;case FORTUNE,HUNTER -> Attributes.LUCK;
                    case GUARD -> Attributes.ARMOR;case VITALITY,ENDURANCE -> Attributes.MAX_HEALTH;case RESOLVE -> Attributes.KNOCKBACK_RESISTANCE;case WIND -> Attributes.MOVEMENT_SPEED;
                };
                add(event,attribute,affix.bonus(),affix.kind()==AffixData.Kind.WIND?AttributeModifier.Operation.MULTIPLY_BASE:AttributeModifier.Operation.ADDITION,"affix");
            }
        }
    }

    private static void add(ItemAttributeModifierEvent event, Attribute attribute, double amount,
                            AttributeModifier.Operation operation, String name) {
        if (amount <= 0) return;
        // Stable across client/server, equip/unequip; armor slots have distinct IDs.
        UUID id = UUID.nameUUIDFromBytes(("mine_rpg:gear:" + name + ":" + event.getSlotType().getName())
            .getBytes(StandardCharsets.UTF_8));
        if (event.getModifiers().get(attribute).stream().anyMatch(m -> m.getId().equals(id))) return;
        event.addModifier(attribute, new AttributeModifier(id, "mine_rpg.gear." + name, amount, operation));
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        GearRarity rarity = GearData.read(event.getItemStack());
        if(event.getToolTip().isEmpty())return;
        var upgrade=UpgradeData.read(event.getItemStack().getTag());
        if(GearData.eligible(event.getItemStack())&&upgrade!=null&&upgrade.rank()>0)
            event.getToolTip().add(Component.translatable("mine_rpg.upgrade.rank",upgrade.rank()).withStyle(net.minecraft.ChatFormatting.GOLD));
        var affix=AffixData.read(event.getItemStack().getTag());
        if(GearData.eligible(event.getItemStack())&&affix!=null&&affix.kind().category==io.github.sungpil987.minerpg.economy.ForgeMarket.category(event.getItemStack()))
            event.getToolTip().add(Component.translatable("mine_rpg.affix.label",Component.translatable("mine_rpg.affix."+affix.kind().id()),affix.rank()).withStyle(net.minecraft.ChatFormatting.AQUA));
        if(rarity==null)return;
        event.getToolTip().add(1, Component.translatable("mine_rpg.rarity.label",
            Component.translatable(rarity.key())).withStyle(rarity.color()));
    }
}
