package io.github.sungpil987.minerpg.equipment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Independent versioned gear enhancement data; invalid/future tags are read-only. */
public final class UpgradeData {
    public static final String ROOT="mine_rpg_upgrade";
    public static final int MAX=5;
    private UpgradeData(){}
    public record State(int rank,int failures){
        public State{if(rank<0||rank>MAX||failures<0||failures>10)throw new IllegalArgumentException("Upgrade bounds");}
        public int cost(){return rank>=MAX?0:rank+1;}
        public int chance(){return rank>=MAX?0:Math.min(100,100-rank*10+failures*10);}
        public State attempt(int roll){
            if(rank>=MAX||roll<0||roll>=100)throw new IllegalArgumentException("Invalid upgrade attempt");
            return roll<chance()?new State(rank+1,0):new State(rank,Math.min(10,failures+1));
        }
    }
    public static State read(CompoundTag root){
        if(root==null||!root.contains(ROOT))return new State(0,0);
        if(!root.contains(ROOT,Tag.TAG_COMPOUND))return null;
        var t=root.getCompound(ROOT);
        if(t.getInt("version")!=1||!t.contains("rank",Tag.TAG_INT)||!t.contains("failures",Tag.TAG_INT))return null;
        int r=t.getInt("rank"),f=t.getInt("failures");
        return r<0||r>MAX||f<0||f>10?null:new State(r,f);
    }
    public static boolean write(CompoundTag root,State state){
        if(root==null||state==null||read(root)==null)return false;
        var t=new CompoundTag();t.putInt("version",1);t.putInt("rank",state.rank());t.putInt("failures",state.failures());root.put(ROOT,t);return true;
    }
}
