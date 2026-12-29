package io.github.sungpil987.minerpg.equipment;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import java.util.Locale;
public final class AffixData {
    private AffixData(){}
    public static final String ROOT="mine_rpg_affix";
    public enum Kind {
        FORCE(0,.4), HASTE(0,.06), FORTUNE(0,.2),
        GUARD(1,.4), VITALITY(1,1), RESOLVE(1,.025),
        WIND(2,.015), HUNTER(2,.3), ENDURANCE(2,1);
        public final int category;public final double perRank;
        Kind(int category,double perRank){this.category=category;this.perRank=perRank;}
        public String id(){return name().toLowerCase(Locale.ROOT);}
        public static Kind fromId(String id){for(var k:values())if(k.id().equals(id))return k;return null;}
    }
    public record State(Kind kind,int rank){
        public State{if(kind==null||rank<1||rank>3)throw new IllegalArgumentException("Affix bounds");}
        public double bonus(){return kind.perRank*rank;}
    }
    public static boolean valid(CompoundTag root){return root==null||!root.contains(ROOT)||read(root)!=null;}
    public static State read(CompoundTag root){
        if(root==null||!root.contains(ROOT,Tag.TAG_COMPOUND))return null;
        var t=root.getCompound(ROOT);
        var k=Kind.fromId(t.getString("kind"));int r=t.getInt("rank");
        return t.getInt("version")==1&&t.contains("rank",Tag.TAG_INT)&&k!=null&&r>=1&&r<=3?new State(k,r):null;
    }
    public static boolean write(CompoundTag root,State s){
        if(root==null||s==null||!valid(root))return false;
        var t=new CompoundTag();t.putInt("version",1);t.putString("kind",s.kind.id());t.putInt("rank",s.rank);root.put(ROOT,t);return true;
    }
    public static State roll(int category,int roll){
        if(category<0||category>2||roll<0||roll>=9)throw new IllegalArgumentException("Affix roll");
        return new State(Kind.values()[category*3+roll/3],roll%3+1);
    }
    public static int cost(int rarity){return 15+Math.max(0,Math.min(6,rarity))*5;}
    public static int salvage(int rarity,int rank){return 1+Math.max(0,Math.min(6,rarity))/2+Math.max(0,Math.min(5,rank))/2;}
}
