package io.github.sungpil987.minerpg;

import com.mojang.brigadier.Command;
import io.github.sungpil987.minerpg.network.GrowthNetwork;
import io.github.sungpil987.minerpg.equipment.GearEvents;
import io.github.sungpil987.minerpg.equipment.GearRegistries;
import io.github.sungpil987.minerpg.player.Job;
import io.github.sungpil987.minerpg.player.JobEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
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
import io.github.sungpil987.minerpg.player.GrowthRules;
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
        GrowthNetwork.register();
        MinecraftForge.EVENT_BUS.register(GrowthEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.content.EliteEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.adventure.TravelEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.adventure.QuestEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.content.FrontierEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.utility.HarvestEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.utility.SurvivalEvents.class);
        MinecraftForge.EVENT_BUS.register(ActivityEvents.class);
        MinecraftForge.EVENT_BUS.register(JobEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.economy.EconomyEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.player.SummonEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.equipment.CharmEvents.class);
        MinecraftForge.EVENT_BUS.register(GearEvents.class);
        MinecraftForge.EVENT_BUS.register(io.github.sungpil987.minerpg.inventory.LockEvents.class);
        GearRegistries.LOOT.register(FMLJavaModLoadingContext.get().getModEventBus());
        io.github.sungpil987.minerpg.content.FrontierContent.register(FMLJavaModLoadingContext.get().getModEventBus());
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
            .then(sortCommands())
            .then(utilityCommands())
            .then(storageCommands())
            .then(adventureCommands())
            .then(questCommands())
            .then(Commands.literal("abyss_return").executes(c->io.github.sungpil987.minerpg.adventure.SpiritTravel.travel(c.getSource().getPlayerOrException(),true,io.github.sungpil987.minerpg.adventure.SpiritTravel.ABYSS)))
            .then(Commands.literal("firelands_return").executes(c->io.github.sungpil987.minerpg.adventure.SpiritTravel.travel(c.getSource().getPlayerOrException(),true,io.github.sungpil987.minerpg.adventure.SpiritTravel.FIRELANDS)))
            .then(Commands.literal("kingdom_return").executes(c->io.github.sungpil987.minerpg.adventure.SpiritTravel.travel(c.getSource().getPlayerOrException(),true,io.github.sungpil987.minerpg.adventure.SpiritTravel.KINGDOM)))
            .then(Commands.literal("spirit_return").executes(c->io.github.sungpil987.minerpg.adventure.SpiritTravel.travel(c.getSource().getPlayerOrException(),true)))
            .then(Commands.literal("market").executes(c->{io.github.sungpil987.minerpg.economy.MarketMenu.open(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("secondary").executes(c->io.github.sungpil987.minerpg.player.SecondarySkills.cast(c.getSource().getPlayerOrException())))
            .then(Commands.literal("charms").executes(c->{io.github.sungpil987.minerpg.equipment.CharmMenu.open(c.getSource().getPlayerOrException());return 1;}))
            .then(Commands.literal("upgrade").executes(c->{var p=c.getSource().getPlayerOrException();return io.github.sungpil987.minerpg.equipment.UpgradeService.attempt(p,p.getInventory().selected);}))
            .then(Commands.literal("lock").executes(c -> setLock(c.getSource().getPlayerOrException(),true)))
            .then(Commands.literal("unlock").executes(c -> setLock(c.getSource().getPlayerOrException(),false)))
            .then(jobCommands())
            .then(Commands.literal("skill").executes(context -> castJobSkill(context.getSource())))
            .then(Commands.literal("grantxp").requires(source -> source.hasPermission(2))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, GrowthRules.MAX_TOTAL_XP))
                    .executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        int gained = GrowthEvents.grant(player, IntegerArgumentType.getInteger(context, "amount"));
                        context.getSource().sendSuccess(() -> Component.translatable("mine_rpg.growth.debug_grant", gained), false);
                        return gained > 0 ? Command.SINGLE_SUCCESS : 0;
                    }))));
    }

    private LiteralArgumentBuilder<CommandSourceStack> adventureCommands(){
        return Commands.literal("travel")
            .then(Commands.literal("home").executes(c->io.github.sungpil987.minerpg.adventure.TravelEvents.show(c.getSource().getPlayerOrException(),false)))
            .then(Commands.literal("death").executes(c->io.github.sungpil987.minerpg.adventure.TravelEvents.show(c.getSource().getPlayerOrException(),true)));
    }
    private LiteralArgumentBuilder<CommandSourceStack> questCommands(){
        var root=Commands.literal("quest").executes(c->io.github.sungpil987.minerpg.adventure.QuestEvents.show(c.getSource().getPlayerOrException()));
        var claim=Commands.literal("claim");
        for(var q:io.github.sungpil987.minerpg.adventure.QuestEvents.Quest.values())
            claim.then(Commands.literal(q.id()).executes(c->io.github.sungpil987.minerpg.adventure.QuestEvents.claim(c.getSource().getPlayerOrException(),q)));
        return root.then(claim);
    }
    private LiteralArgumentBuilder<CommandSourceStack> utilityCommands(){
        var root=Commands.literal("utility");
        for(var feature:io.github.sungpil987.minerpg.utility.UtilityOptions.Feature.values()){
            var node=Commands.literal(feature.name().toLowerCase(java.util.Locale.ROOT));
            node.then(Commands.literal("on").executes(c->io.github.sungpil987.minerpg.utility.UtilityOptions.set(c.getSource().getPlayerOrException(),feature,true)));
            node.then(Commands.literal("off").executes(c->io.github.sungpil987.minerpg.utility.UtilityOptions.set(c.getSource().getPlayerOrException(),feature,false)));
            root.then(node);
        }
        return root;
    }
    private LiteralArgumentBuilder<CommandSourceStack> storageCommands(){
        var root=Commands.literal("storage").then(Commands.literal("sort").executes(c->io.github.sungpil987.minerpg.storage.WarehouseRoutes.sort(c.getSource().getPlayerOrException())));
        var mark=Commands.literal("mark");var clear=Commands.literal("clear");String[] names={"weapons","armor","tools","food","blocks","other"};
        for(int i=0;i<names.length;i++){int category=i;
            mark.then(Commands.literal(names[i]).executes(c->io.github.sungpil987.minerpg.storage.WarehouseRoutes.mark(c.getSource().getPlayerOrException(),category)));
            clear.then(Commands.literal(names[i]).executes(c->io.github.sungpil987.minerpg.storage.WarehouseRoutes.clear(c.getSource().getPlayerOrException(),category)));
        }
        return root.then(mark).then(clear);
    }
    private int setLock(ServerPlayer player,boolean desired){
        return io.github.sungpil987.minerpg.inventory.ItemLocks.setSelected(player,player.getInventory().selected,desired)?1:0;
    }

    private LiteralArgumentBuilder<CommandSourceStack> sortCommands() {
        var root=Commands.literal("sort").executes(c ->
            io.github.sungpil987.minerpg.inventory.SmartInventory.sort(c.getSource().getPlayerOrException(),
                io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.CATEGORY)?1:0);
        for(var mode:io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.values())
            root.then(Commands.literal(mode.name().toLowerCase(java.util.Locale.ROOT)).executes(c ->
                io.github.sungpil987.minerpg.inventory.SmartInventory.sort(c.getSource().getPlayerOrException(),mode)?1:0));
        return root;
    }

    private LiteralArgumentBuilder<CommandSourceStack> jobCommands() {
        var root = Commands.literal("job").executes(context -> showJobs(context.getSource()));
        var choose = Commands.literal("choose");
        for (Job job : Job.values()) {
            if (job != Job.NONE) choose.then(Commands.literal(job.id())
                .executes(context -> chooseJob(context.getSource(), job)));
        }
        var promote=Commands.literal("promote");
        for(var path:io.github.sungpil987.minerpg.player.Promotion.values())if(path!=io.github.sungpil987.minerpg.player.Promotion.NONE)
            promote.then(Commands.literal(path.id()).executes(c->career(c.getSource().getPlayerOrException(),path,-1)));
        var train=Commands.literal("train")
            .then(Commands.literal("active").executes(c->career(c.getSource().getPlayerOrException(),null,0)))
            .then(Commands.literal("passive").executes(c->career(c.getSource().getPlayerOrException(),null,1)));
        return root.then(choose).then(promote).then(train);
    }

    private int career(ServerPlayer p,io.github.sungpil987.minerpg.player.Promotion path,int train){
        var data=p.getCapability(GrowthCapability.TYPE).orElse(null);
        if(!ActivityEvents.eligible(p)||!p.isAlive()||data==null)return 0;
        boolean ok=path!=null?data.promote(path):data.train(train==1);
        GrowthNetwork.sync(p);
        p.sendSystemMessage(Component.translatable(ok?"mine_rpg.career.updated":"mine_rpg.career.denied"));
        return ok?1:0;
    }
    private int showJobs(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        PlayerGrowth data = source.getPlayerOrException().getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null || !data.writable()) {
            source.sendFailure(Component.translatable("mine_rpg.growth.unavailable"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("mine_rpg.job.current", Component.translatable(data.job().key())), false);
        for (Job job : Job.values()) if (job != Job.NONE)
            source.sendSuccess(() -> Component.translatable(job.descriptionKey()), false);
        source.sendSuccess(() -> Component.translatable("mine_rpg.job.help", Job.MIN_LEVEL), false);
        return Command.SINGLE_SUCCESS;
    }

    private int chooseJob(CommandSourceStack source, Job job) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerGrowth data = player.getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null || !data.writable() || !ActivityEvents.eligible(player)
                || !data.chooseJob(job)) {
            source.sendFailure(Component.translatable("mine_rpg.job.denied", Job.MIN_LEVEL));
            return 0;
        }
        GrowthNetwork.sync(player);
        source.sendSuccess(() -> Component.translatable("mine_rpg.job.chosen", Component.translatable(job.key())), false);
        return Command.SINGLE_SUCCESS;
    }

    private int castJobSkill(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerGrowth data = player.getCapability(GrowthCapability.TYPE).orElse(null);
        if (data == null) {
            source.sendFailure(Component.translatable("mine_rpg.growth.unavailable"));
            return 0;
        }
        JobSkills.Result result = JobSkills.cast(player, data);
        if (result == JobSkills.Result.SUCCESS) {
            GrowthNetwork.sync(player);
            source.sendSuccess(() -> Component.translatable("mine_rpg.skill.success", Component.translatable(data.job().key())), false);
            return Command.SINGLE_SUCCESS;
        }
        if (result == JobSkills.Result.COOLDOWN)
            source.sendFailure(Component.translatable("mine_rpg.skill.cooldown", (data.skillRemaining(JobSkills.now(player)) + 19) / 20));
        else source.sendFailure(Component.translatable("mine_rpg.skill." + result.name().toLowerCase(java.util.Locale.ROOT)));
        return 0;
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
        GrowthNetwork.sync(player);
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
        data.prepareRules(GrowthConfig.rules());
        source.sendSuccess(() -> Component.translatable("mine_rpg.growth.profile",
            data.level(), data.levelXp(), data.requiredXp(),
            data.statPoints(), data.skillPoints()), false);
        return Command.SINGLE_SUCCESS;
    }
}
