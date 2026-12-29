package io.github.sungpil987.minerpg.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Pure NBT policy; unknown or malformed lock markers remain protected and cannot be overwritten. */
public final class ItemLockData {
    public static final String ROOT="mine_rpg_lock";
    public static final int SCHEMA=1;
    private ItemLockData(){}
    public static boolean locked(CompoundTag root){return root!=null && root.contains(ROOT);}
    public static boolean set(CompoundTag root,boolean desired){
        if(root==null)return false;
        if(locked(root)){
            if(!root.contains(ROOT,Tag.TAG_COMPOUND))return false;
            CompoundTag mark=root.getCompound(ROOT);
            if(mark.getInt("schema_version")!=SCHEMA || !mark.getBoolean("locked"))return false;
            if(!desired)root.remove(ROOT);
            return true;
        }
        if(desired){
            CompoundTag mark=new CompoundTag();
            mark.putInt("schema_version",SCHEMA);mark.putBoolean("locked",true);root.put(ROOT,mark);
        }
        return true;
    }
}
