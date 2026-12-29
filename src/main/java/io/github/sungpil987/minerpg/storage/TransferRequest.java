package io.github.sungpil987.minerpg.storage;
import net.minecraft.network.FriendlyByteBuf;

public record TransferRequest(long token, boolean deposit, int index, int count) {
    public boolean valid(){return token>0 && index>=0 && index<(deposit?WarehouseSnapshot.MAX_CONTAINERS:WarehouseSnapshot.MAX_ROWS) && count>0 && count<=64;}
    public static void encode(TransferRequest r,FriendlyByteBuf b){b.writeLong(r.token);b.writeBoolean(r.deposit);b.writeVarInt(r.index);b.writeVarInt(r.count);}
    public static TransferRequest decode(FriendlyByteBuf b){
        var r=new TransferRequest(b.readLong(),b.readBoolean(),b.readVarInt(),b.readVarInt());
        if(b.isReadable()||!r.valid())throw new IllegalArgumentException("Invalid warehouse transfer");
        return r;
    }
}
