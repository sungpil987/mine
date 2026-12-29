package io.github.sungpil987.minerpg.adventure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public final class TravelData {
    private TravelData(){}
    public record Point(ResourceLocation dimension,BlockPos pos){}
    public static void put(CompoundTag root,String key,Point point){
        if(root.contains(key)&&(!root.contains(key,10)||root.getCompound(key).getInt("version")!=1))return;
        var tag=new CompoundTag();tag.putInt("version",1);tag.putString("dimension",point.dimension.toString());
        tag.putLong("pos",point.pos.asLong());root.put(key,tag);
    }
    public static Point get(CompoundTag root,String key){
        if(!root.contains(key,10))return null;
        var tag=root.getCompound(key);
        if(tag.getInt("version")!=1||!tag.contains("pos",4)||!tag.contains("dimension",8))return null;
        var id=ResourceLocation.tryParse(tag.getString("dimension"));
        return id==null?null:new Point(id,BlockPos.of(tag.getLong("pos")));
    }
    public static boolean ready(long now,long end){return now>=0&&(end<=now||end>now&&end-now>1200);}
}
