package io.github.sungpil987.minerpg.network;

import io.github.sungpil987.minerpg.MineRpg;
import io.github.sungpil987.minerpg.config.GrowthConfig;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.storage.*;
import io.github.sungpil987.minerpg.adventure.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.WeakHashMap;
import java.util.Locale;
import java.util.function.Supplier;

public final class GrowthNetwork {
    private static final String PROTOCOL = "13";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(MineRpg.MOD_ID, "growth"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    // Access only on the server main thread. Weak keys do not retain disconnected players.
    private static final WeakHashMap<ServerPlayer, Long> LAST_REQUEST = new WeakHashMap<>();
    private GrowthNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(GrowthSnapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(GrowthSnapshot::encode).decoder(GrowthSnapshot::decode)
            .consumerMainThread((value, context) -> { ClientGrowth.accept(value); context.get().setPacketHandled(true); })
            .add();
        CHANNEL.messageBuilder(GrowthRequest.class, 1, NetworkDirection.PLAY_TO_SERVER)
            .encoder(GrowthRequest::encode).decoder(GrowthRequest::decode)
            .consumerMainThread(GrowthNetwork::handle).add();
        CHANNEL.messageBuilder(WarehouseSnapshot.class,2,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(WarehouseSnapshot::encode).decoder(WarehouseSnapshot::decode)
            .consumerMainThread((value,context)->{ClientWarehouse.accept(value);context.get().setPacketHandled(true);}).add();
        CHANNEL.messageBuilder(TransferRequest.class,3,NetworkDirection.PLAY_TO_SERVER)
            .encoder(TransferRequest::encode).decoder(TransferRequest::decode)
            .consumerMainThread((request,context)->{
                var ctx=context.get();ctx.setPacketHandled(true);var player=ctx.getSender();
                if(player!=null)CHANNEL.send(PacketDistributor.PLAYER.with(()->player),WarehouseTransfers.transfer(player,request));
            }).add();
        CHANNEL.messageBuilder(QuestSnapshot.class,4,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(QuestSnapshot::encode).decoder(QuestSnapshot::decode)
            .consumerMainThread((value,context)->{QuestSnapshot.accept(value);context.get().setPacketHandled(true);}).add();
    }

    public static void sync(ServerPlayer player) {
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            data.prepareRules(GrowthConfig.rules());
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), GrowthSnapshot.capture(data, JobSkills.now(player)));
        });
    }

    public static void request(int action, int argument) {
        CHANNEL.sendToServer(new GrowthRequest(action, argument));
    }

    private static void handle(GrowthRequest request, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.setPacketHandled(true);
        ServerPlayer player = ctx.getSender();
        if (player == null || !request.valid()) return;
        long now = JobSkills.now(player);
        Long last = LAST_REQUEST.get(player);
        if (last != null && now >= last && now - last < 4) return;
        LAST_REQUEST.put(player, now);
        if (request.action() == GrowthRequest.REFRESH) { sync(player); return; }
        if(request.action()==GrowthRequest.WAREHOUSE){
            CHANNEL.send(PacketDistributor.PLAYER.with(()->player),WarehouseScan.scan(player));return;
        }
        if(request.action()==GrowthRequest.QUEST_VIEW||request.action()==GrowthRequest.QUEST_CLAIM){
            if(request.action()==GrowthRequest.QUEST_CLAIM)QuestEvents.claim(player,QuestEvents.Quest.values()[request.argument()]);
            CHANNEL.send(PacketDistributor.PLAYER.with(()->player),QuestEvents.snapshot(player));return;
        }
        if (!ActivityEvents.eligible(player) || !player.isAlive()) return;
        if(request.action()==GrowthRequest.MARKET){io.github.sungpil987.minerpg.economy.MarketMenu.open(player);return;}
        if(request.action()==GrowthRequest.SECONDARY){SecondarySkills.cast(player);return;}
        if(request.action()==GrowthRequest.CHARMS){io.github.sungpil987.minerpg.equipment.CharmMenu.open(player);return;}
        if(request.action()==GrowthRequest.UPGRADE){io.github.sungpil987.minerpg.equipment.UpgradeService.attempt(player,request.argument());return;}
        if(request.action()==GrowthRequest.TOOL){io.github.sungpil987.minerpg.utility.SurvivalEvents.tool(player);return;}
        if(request.action()==GrowthRequest.TORCH){io.github.sungpil987.minerpg.utility.SurvivalEvents.torch(player);return;}
        if(request.action()==GrowthRequest.ROUTE_SORT){WarehouseRoutes.sort(player);return;}
        if(request.action()==GrowthRequest.LOCK||request.action()==GrowthRequest.UNLOCK){
            io.github.sungpil987.minerpg.inventory.ItemLocks.setSelected(player,request.argument(),request.action()==GrowthRequest.LOCK);
            return;
        }
        if(request.action()==GrowthRequest.SORT){
            io.github.sungpil987.minerpg.inventory.SmartInventory.sort(player,io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.values()[request.argument()]);
            return;
        }
        player.getCapability(GrowthCapability.TYPE).ifPresent(data -> {
            if (!data.writable()) { sync(player); return; }
            switch (request.action()) {
                case GrowthRequest.INVEST -> {
                    Stat stat = Stat.values()[request.argument()];
                    if (data.invest(stat, 1)) StatAttributes.apply(player);
                    else player.displayClientMessage(Component.translatable("mine_rpg.stat.denied", data.statPoints(), Stat.MAX_RANK), true);
                }
                case GrowthRequest.CHOOSE -> {
                    if (!data.chooseJob(Job.values()[request.argument()]))
                        player.displayClientMessage(Component.translatable("mine_rpg.job.denied", Job.MIN_LEVEL), true);
                }
                case GrowthRequest.TRAIN -> {
                    if(!data.train(request.argument()==1))player.displayClientMessage(Component.translatable("mine_rpg.career.denied"),true);
                }
                case GrowthRequest.PROMOTE -> {
                    if(!data.promote(Promotion.values()[request.argument()]))player.displayClientMessage(Component.translatable("mine_rpg.career.denied"),true);
                }
                case GrowthRequest.CAST -> {
                    JobSkills.Result result = JobSkills.cast(player, data);
                    if (result == JobSkills.Result.COOLDOWN)
                        player.displayClientMessage(Component.translatable("mine_rpg.skill.cooldown", (data.skillRemaining(now) + 19) / 20), true);
                    else if (result != JobSkills.Result.SUCCESS)
                        player.displayClientMessage(Component.translatable("mine_rpg.skill." + result.name().toLowerCase(Locale.ROOT)), true);
                }
                default -> {}
            }
            sync(player);
        });
    }
}
