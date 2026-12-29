package io.github.sungpil987.minerpg;

import com.mojang.brigadier.Command;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(MineRpg.MOD_ID)
public final class MineRpg {
    public static final String MOD_ID = "mine_rpg";
    private static final Logger LOGGER = LogUtils.getLogger();

    public MineRpg() {
        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
        LOGGER.info("Mine RPG initialized (PHASE 00)");
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mine").executes(context -> {
            context.getSource().sendSuccess(
                () -> Component.translatable("command.mine_rpg.status"), false);
            return Command.SINGLE_SUCCESS;
        }));
    }
}
