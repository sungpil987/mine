package io.github.sungpil987.minerpg.network;

import io.github.sungpil987.minerpg.player.Job;
import io.github.sungpil987.minerpg.player.Stat;
import net.minecraft.network.FriendlyByteBuf;

/** Fixed two-byte request, with no player identity, amounts, target, or damage from the client. */
public record GrowthRequest(int action, int argument) {
    public static final int REFRESH = 0, INVEST = 1, CHOOSE = 2, CAST = 3, SORT = 4, LOCK = 5, UNLOCK = 6, WAREHOUSE = 7, TOOL = 8, TORCH = 9, ROUTE_SORT = 10, QUEST_VIEW = 11, QUEST_CLAIM = 12, TRAIN = 13, PROMOTE = 14, UPGRADE = 15, CHARMS = 16, MARKET = 17, SECONDARY = 18;
    public boolean valid() {
        return switch (action) {
            case REFRESH, CAST, WAREHOUSE, TOOL, TORCH, ROUTE_SORT, QUEST_VIEW, CHARMS, MARKET, SECONDARY -> argument == 0;
            case TRAIN -> argument==0||argument==1;
            case PROMOTE -> argument>0&&argument<io.github.sungpil987.minerpg.player.Promotion.values().length;
            case QUEST_CLAIM -> argument>=0&&argument<io.github.sungpil987.minerpg.adventure.QuestEvents.Quest.values().length;
            case LOCK, UNLOCK, UPGRADE -> argument >= 0 && argument < 9;
            case SORT -> argument >= 0 && argument < io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.values().length;
            case INVEST -> argument >= 0 && argument < Stat.values().length;
            case CHOOSE -> argument > 0 && argument < Job.values().length;
            default -> false;
        };
    }
    public static void encode(GrowthRequest value, FriendlyByteBuf buf) {
        buf.writeByte(value.action); buf.writeByte(value.argument);
    }
    public static GrowthRequest decode(FriendlyByteBuf buf) {
        if (buf.readableBytes() != 2) throw new IllegalArgumentException("Invalid request size");
        return new GrowthRequest(buf.readUnsignedByte(), buf.readUnsignedByte());
    }
}
