package io.github.sungpil987.minerpg.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Transient, deterministic modifiers: apply repeatedly without stacking or overwriting other mods. */
public final class StatAttributes {
    private StatAttributes() {}

    public static void apply(ServerPlayer player) {
        PlayerGrowth data = player.getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null) return;
        modifier(player, Attributes.ATTACK_DAMAGE, "strength.damage", Stat.STRENGTH.attackDamage(data.stat(Stat.STRENGTH)), AttributeModifier.Operation.ADDITION);
        modifier(player, Attributes.ATTACK_SPEED, "dexterity.attack_speed", Stat.DEXTERITY.attackSpeed(data.stat(Stat.DEXTERITY)), AttributeModifier.Operation.ADDITION);
        modifier(player, Attributes.MOVEMENT_SPEED, "dexterity.movement", Stat.DEXTERITY.movementMultiplier(data.stat(Stat.DEXTERITY)), AttributeModifier.Operation.MULTIPLY_BASE);
        modifier(player, Attributes.MAX_HEALTH, "vitality.health", Stat.VITALITY.health(data.stat(Stat.VITALITY)), AttributeModifier.Operation.ADDITION);
        modifier(player, Attributes.ARMOR, "spirit.armor", Stat.SPIRIT.armor(data.stat(Stat.SPIRIT)), AttributeModifier.Operation.ADDITION);
        modifier(player, Attributes.LUCK, "luck.loot", Stat.LUCK.luck(data.stat(Stat.LUCK)), AttributeModifier.Operation.ADDITION);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static void modifier(ServerPlayer player, Attribute attribute, String key, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        UUID id = UUID.nameUUIDFromBytes(("mine_rpg:" + key).getBytes(StandardCharsets.UTF_8));
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null && existing.getAmount() == amount && existing.getOperation() == operation) return;
        if (existing != null) instance.removeModifier(id);
        if (amount != 0) instance.addTransientModifier(new AttributeModifier(id, "mine_rpg." + key, amount, operation));
    }
}
