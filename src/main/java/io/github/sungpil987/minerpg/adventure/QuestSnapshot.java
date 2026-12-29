package io.github.sungpil987.minerpg.adventure;
import net.minecraft.network.FriendlyByteBuf;
import java.util.List;
public record QuestSnapshot(boolean writable,List<Row> rows) {
    public record Row(int count,boolean claimed){}
    public QuestSnapshot{
        rows=List.copyOf(rows);
        if(rows.size()!=QuestEvents.Quest.values().length)throw new IllegalArgumentException("Quest count");
        for(int i=0;i<rows.size();i++)if(rows.get(i).count()<0||rows.get(i).count()>QuestEvents.Quest.values()[i].goal
            ||rows.get(i).claimed()&&rows.get(i).count()!=QuestEvents.Quest.values()[i].goal)throw new IllegalArgumentException("Quest progress");
    }
    public static void encode(QuestSnapshot v,FriendlyByteBuf b){b.writeBoolean(v.writable);for(var row:v.rows){b.writeVarInt(row.count);b.writeBoolean(row.claimed);}}
    public static QuestSnapshot decode(FriendlyByteBuf b){
        boolean w=b.readBoolean();var rows=new java.util.ArrayList<Row>();
        for(var q:QuestEvents.Quest.values())rows.add(new Row(b.readVarInt(),b.readBoolean()));
        if(b.isReadable())throw new IllegalArgumentException("Trailing quest data");
        return new QuestSnapshot(w,rows);
    }
    private static QuestSnapshot latest;
    public static void accept(QuestSnapshot s){latest=s;}
    public static QuestSnapshot latest(){return latest;}
    public static void clear(){latest=null;}
}
