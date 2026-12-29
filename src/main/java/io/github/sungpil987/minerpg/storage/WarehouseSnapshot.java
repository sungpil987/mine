package io.github.sungpil987.minerpg.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import java.util.Objects;
import java.util.Locale;

/** Read-only projection; never sends item NBT or accepts client-supplied coordinates. */
public record WarehouseSnapshot(int status, int containers, boolean truncated, List<Row> rows, long token, List<BlockPos> positions) {
    public static final int OK=0, DENIED=1, BUSY=2, MAX_CONTAINERS=32, MAX_ROWS=512, RADIUS=16;
    public record Row(ResourceLocation item,String customName,int count,int category,int rarity,boolean locked,BlockPos pos,int slot) {
        public Row {
            Objects.requireNonNull(item);Objects.requireNonNull(customName);Objects.requireNonNull(pos);
            if(item.toString().length()>256||customName.length()>128||count<1||count>Integer.MAX_VALUE
                ||category<0||category>5||rarity<0||rarity>6||slot<0||slot>=27)throw new IllegalArgumentException("Invalid warehouse row");
        }
        public boolean matches(String query,String displayName,int cat,int rare){
            String q=query.toLowerCase(Locale.ROOT).trim();
            return (cat<0||category==cat)&&(rare<0||rarity==rare)
                &&(item.toString().toLowerCase(Locale.ROOT).contains(q)||customName.toLowerCase(Locale.ROOT).contains(q)
                    ||displayName.toLowerCase(Locale.ROOT).contains(q));
        }
    }
    public WarehouseSnapshot {
        rows=List.copyOf(rows);positions=List.copyOf(positions);
        if(token<0||positions.size()>MAX_CONTAINERS||(token>0&&positions.size()!=containers))throw new IllegalArgumentException("Invalid session");
        if(status<0||status>2||containers<0||containers>MAX_CONTAINERS||rows.size()>MAX_ROWS
            ||(status!=OK&&(containers!=0||!rows.isEmpty()||truncated)))throw new IllegalArgumentException("Invalid warehouse snapshot");
    }
    public WarehouseSnapshot(int status,int containers,boolean truncated,List<Row> rows){this(status,containers,truncated,rows,0,List.of());}
    public static WarehouseSnapshot denied(int status){return new WarehouseSnapshot(status,0,false,List.of());}
    public static void encode(WarehouseSnapshot s,FriendlyByteBuf b){
        b.writeLong(s.token);b.writeVarInt(s.positions.size());for(var pos:s.positions)b.writeBlockPos(pos);
        b.writeByte(s.status);b.writeVarInt(s.containers);b.writeBoolean(s.truncated);b.writeVarInt(s.rows.size());
        for(Row r:s.rows){
            b.writeUtf(r.item.toString(),256);b.writeUtf(r.customName,128);b.writeVarInt(r.count);
            b.writeByte(r.category);b.writeByte(r.rarity);b.writeBoolean(r.locked);b.writeBlockPos(r.pos);b.writeByte(r.slot);
        }
    }
    public static WarehouseSnapshot decode(FriendlyByteBuf b){
        long token=b.readLong();int locations=b.readVarInt();if(locations<0||locations>MAX_CONTAINERS)throw new IllegalArgumentException("Invalid locations");
        var positions=new java.util.ArrayList<BlockPos>(locations);for(int i=0;i<locations;i++)positions.add(b.readBlockPos());
        int status=b.readUnsignedByte(),containers=b.readVarInt();boolean truncated=b.readBoolean();int count=b.readVarInt();
        if(count<0||count>MAX_ROWS)throw new IllegalArgumentException("Too many warehouse rows");
        var rows=new java.util.ArrayList<Row>(count);
        for(int i=0;i<count;i++)rows.add(new Row(new ResourceLocation(b.readUtf(256)),b.readUtf(128),b.readVarInt(),
            b.readUnsignedByte(),b.readUnsignedByte(),b.readBoolean(),b.readBlockPos(),b.readUnsignedByte()));
        if(b.isReadable())throw new IllegalArgumentException("Trailing warehouse data");
        return new WarehouseSnapshot(status,containers,truncated,rows,token,positions);
    }
}
