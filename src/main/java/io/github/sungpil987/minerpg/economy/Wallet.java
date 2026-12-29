package io.github.sungpil987.minerpg.economy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
/** Gold is a server-owned ledger, not an item. Bounded for vanilla menu data synchronization. */
public final class Wallet {
    public static final int MAX=30000;
    private static final String KEY="mine_rpg_wallet";
    private Wallet(){}
    public static int read(CompoundTag root){
        if(!root.contains(KEY))return 0;
        if(!root.contains(KEY,10))return -1;
        var t=root.getCompound(KEY);
        if(t.getInt("version")!=1||!t.contains("gold",3))return -1;
        int n=t.getInt("gold");return n>=0&&n<=MAX?n:-1;
    }
    public static boolean write(CompoundTag root,int balance){
        if(read(root)<0||balance<0||balance>MAX)return false;
        var t=root.getCompound(KEY);t.putInt("version",1);t.putInt("gold",balance);root.put(KEY,t);return true;
    }
    public static int credit(CompoundTag root,int amount){
        int n=read(root);if(n<0||amount<=0)return 0;
        int added=Math.min(MAX-n,amount);return write(root,n+added)?added:0;
    }
    public static boolean debit(CompoundTag root,int amount){
        int n=read(root);return amount>0&&n>=amount&&write(root,n-amount);
    }
    public static int balance(ServerPlayer p){return read(UtilityOptions.persisted(p));}
    public static int credit(ServerPlayer p,int amount){return credit(UtilityOptions.persisted(p),amount);}
    public static boolean debit(ServerPlayer p,int amount){return debit(UtilityOptions.persisted(p),amount);}
}
