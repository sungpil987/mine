package io.github.sungpil987.minerpg.equipment;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.*;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
public final class CharmData{
    private static final String KEY="mine_rpg_charms",FOUND="mine_rpg_charms_found";
    private CharmData(){}
    public static boolean valid(CompoundTag root){
        if(!root.contains(KEY))return true;
        return root.contains(KEY,10)&&root.getCompound(KEY).getInt("version")==1
            &&(!root.getCompound(KEY).contains("items")||root.getCompound(KEY).contains("items",9));
    }
    public static SimpleContainer load(ServerPlayer p){
        var root=UtilityOptions.persisted(p);if(!valid(root))return null;
        var bag=new SimpleContainer(CharmKind.SLOTS);
        var raw=root.getCompound(KEY).get("items");
        if(raw instanceof ListTag l&&!l.isEmpty()&&l.getElementType()!=10)return null;
        var entries=root.getCompound(KEY).getList("items",10);
        if(entries.size()>CharmKind.SLOTS)return null;
        int seen=0;
        for(int i=0;i<entries.size();i++){
            var e=entries.getCompound(i);int slot=e.getInt("slot");
            if(!e.contains("slot",3)||!e.contains("stack",10)||slot<0||slot>=CharmKind.SLOTS||(seen&(1<<slot))!=0)return null;
            var s=ItemStack.of(e.getCompound("stack"));
            if(s.getCount()!=1||!(s.getItem() instanceof CharmItem c)||c.kind().slot()!=slot)return null;
            seen|=1<<slot;bag.setItem(slot,s);
        }
        return bag;
    }
    public static boolean allowed(ItemStack s,int slot){
        return s.getCount()==1&&s.getItem() instanceof CharmItem c&&c.kind().slot()==slot&&!io.github.sungpil987.minerpg.inventory.ItemLocks.locked(s)
            &&!s.save(new CompoundTag()).contains("ForgeCaps");
    }
    public static void save(ServerPlayer p,Container c){
        var root=UtilityOptions.persisted(p);if(!valid(root))return;
        var save=new CompoundTag();save.putInt("version",1);var list=new ListTag();
        for(int i=0;i<CharmKind.SLOTS;i++)if(!c.getItem(i).isEmpty()){
            var s=c.getItem(i);if(s.getCount()!=1||!(s.getItem() instanceof CharmItem item)||item.kind().slot()!=i)return;
            var e=new CompoundTag();e.putInt("slot",i);e.put("stack",s.save(new CompoundTag()));list.add(e);discover(p,item.kind());
        }
        save.put("items",list);root.put(KEY,save);
    }
    public static boolean equipped(ServerPlayer p,CharmKind kind){
        var c=load(p);return c!=null&&c.getItem(kind.slot()).getItem() instanceof CharmItem item&&item.kind()==kind;
    }
    public static int found(ServerPlayer p){return UtilityOptions.persisted(p).getInt(FOUND)&CharmKind.MASK;}
    public static void discover(ServerPlayer p,CharmKind kind){
        var r=UtilityOptions.persisted(p);int before=found(p),after=CharmKind.discovered(before,kind);
        if(before!=after)r.putInt(FOUND,after);
    }
}
