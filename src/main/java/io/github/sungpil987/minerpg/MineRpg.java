package io.github.sungpil987.minerpg;

import com.mojang.brigadier.Command;
import io.github.sungpil987.minerpg.config.GrowthConfig;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.PlacedBlocks;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.sungpil987.minerpg.player.Stat;
import io.github.sungpil987.minerpg.player.StatAttributes;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.logging.LogUtils;
import io.github.sungpil987.minerpg.player.GrowthCapability;
import io.github.sungpil987.minerpg.player.GrowthEvents;
import io.github.sungpil987.minerpg.player.PlayerGrowth;
import io.github.sungpil987.minerpg.player.Progression;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(MineRpg.MOD_ID)
public final class MineRpg {
    public static final String MOD_ID = "mine_rpg";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MineRpg() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::registerCapabilities);
        MinecraftForge.EVENT_BUS.register(GrowthEvents.class);
        MinecraftForge.EVENT_BUS.register(ActivityEvents.class);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, GrowthConfig.SPEC);
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
        LOGGER.info("Mine RPG initialized (PHASE 01)");
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerGrowth.class);
        event.register(PlacedBlocks.class);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mine")
            .executes(context -> {
                context.getSource().sendSuccess(() -> Component.translatable("command.mine_rpg.status"), false);
                return Command.SINGLE_SUCCESS;
            })
            .then(Commands.literal("profile").executes(context -> showProfile(context.getSource())))
            .then(statCommands())
            .then(Commands.literal("grantxp").requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, Progression.maxXp()))
                    .executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        int gained = GrowthEvents.grant(player, IntegerArgumentType.getInteger(context, "amount"));
                        context.getSource().sendSuccess(() -> Component.translatable("mine_rpg.growth.debug_grant", gained), false);
                        return gained > 0 ? Command.SINGLE_SUCCESS : 0;
                    }))));
    }

    private LiteralArgumentBuilder<CommandSourceStack> statCommands() {
        var root = Commands.literal("stat").executes(context -> showStats(context.getSource()));
        var invest = Commands.literal("invest");
        for (Stat stat : Stat.values()) {
            invest.then(Commands.literal(stat.id())
                .executes(context -> invest(context.getSource(), stat, 1))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, Stat.MAX_RANK))
                    .executes(context -> invest(context.getSource(), stat, IntegerArgumentType.getInteger(context, "amount")))));
        }
        return root.then(invest);
    }

    private int showStats(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        PlayerGrowth data = source.getPlayerOrException().getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null || !data.writable()) {
            source.sendFailure(Component.translatable("mine_rpg.growth.unavailable"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("mine_rpg.stat.header", data.statPoints()), false);
        for (Stat stat : Stat.values())
            source.sendSuccess(() -> Component.translatable("mine_rpg.stat.rank",
                Component.translatable(stat.translationKey()), data.stat(stat), Stat.MAX_RANK), false);
        return Command.SINGLE_SUCCESS;
    }

    private int invest(CommandSourceStack source, Stat stat, int amount) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerGrowth data = player.getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null || !data.writable()) {
            source.sendFailure(Component.translatable("mine_rpg.growth.unavailable"));
            return 0;
        }
        if (player.isSpectator() || !data.invest(stat, amount)) {
            source.sendFailure(Component.translatable("mine_rpg.stat.denied", data.statPoints(), Stat.MAX_RANK));
            return 0;
        }
        StatAttributes.apply(player);
        source.sendSuccess(() -> Component.translatable("mine_rpg.stat.invested",
            Component.translatable(stat.translationKey()), amount, data.stat(stat), data.statPoints()), false);
        return Command.SINGLE_SUCCESS;
    }

    private int showProfile(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        PlayerGrowth data = source.getPlayerOrException().getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null || !data.writable()) {
            source.sendFailure(Component.translatable("mine_rpg.growth.unavailable"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("mine_rpg.growth.profile",
            data.level(), Progression.xpInLevel(data.xp()), Progression.xpRequired(data.level()),
            data.statPoints(), data.skillPoints()), false);
        return Command.SINGLE_SUCCESS;
    }
}
