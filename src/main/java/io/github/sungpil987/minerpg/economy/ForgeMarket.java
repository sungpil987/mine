package io.github.sungpil987.minerpg.economy;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.equipment.*;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import java.util.function.Supplier;
public final class ForgeMarket {
    private ForgeMarket(){}
    public enum Offer {
        BREAD(5,1,()->Items.BREAD,4), TORCH(4,1,()->Items.TORCH,8), STONE(18,5,()->FrontierContent.UPGRADE_STONE.get(),1),
        FROSTSILVER(14,5,()->FrontierContent.FROSTSILVER_INGOT.get(),1), STORM(22,10,()->FrontierContent.STORM_CRYSTAL.get(),1);
        public final int price,level,count;private final Supplier<Item> item;
        Offer(int price,int level,Supplier<Item> item,int count){this.price=price;this.level=level;this.item=item;this.count=count;}
        public ItemStack stack(){return new ItemStack(item.get(),count);}
    }
    public enum Sale {
        IRON(3,()->Items.IRON_INGOT), GOLD(5,()->Items.GOLD_INGOT), WHEAT(1,()->Items.WHEAT), RIME(8,()->FrontierContent.RIME_CORE.get()), ELITE(10,()->FrontierContent.ELITE_SHARD.get());
        public final int price;private final Supplier<Item> item;
        Sale(int price,Supplier<Item> item){this.price=price;this.item=item;}
        public ItemStack stack(){return new ItemStack(item.get());}
    }
    public static int category(ItemStack s){return !GearData.eligible(s)?-1:s.is(GearTags.ARMOR)?1:s.is(GearTags.MELEE)?0:s.is(GearTags.RANGED)?2:-1;}
    private static int rarity(ItemStack s){var r=GearData.read(s);return r==null?0:r.ordinal();}
    public static boolean reforgeable(ItemStack s){return category(s)>=0&&ItemLocks.mayConsume(s)&&AffixData.valid(s.getTag())&&(!GearData.hasMarker(s.getTag())||GearData.read(s)!=null)&&UpgradeData.read(s.getTag())!=null;}
    public static int reforgeCost(ItemStack s){return AffixData.cost(rarity(s));}
    public static boolean salvageable(ItemStack s){
        if(!reforgeable(s)||GearData.read(s)==null||s.isEnchanted()||s.hasCustomHoverName()||s.save(new CompoundTag()).contains("ForgeCaps"))return false;
        var tag=s.getTag();if(tag==null)return false;
        for(String k:tag.getAllKeys())if(!java.util.Set.of("Damage",GearData.ROOT,UpgradeData.ROOT,AffixData.ROOT).contains(k))return false;
        return true;
    }
    public static int salvageYield(ItemStack s){var u=UpgradeData.read(s.getTag());return u==null?0:AffixData.salvage(rarity(s),u.rank());}
    private static void tell(ServerPlayer p,String key,Object...args){p.sendSystemMessage(Component.translatable("mine_rpg.market."+key,args));}
    private static boolean eligible(ServerPlayer p){return ActivityEvents.eligible(p)&&p.isAlive()&&Wallet.balance(p)>=0;}
    private static int free(ServerPlayer p){for(int i=0;i<36;i++)if(p.getInventory().getItem(i).isEmpty())return i;return -1;}
    private static void changed(ServerPlayer p){p.getInventory().setChanged();p.containerMenu.broadcastChanges();}
    public static boolean buy(ServerPlayer p,Offer offer){
        if(!eligible(p))return false;
        var g=p.getCapability(GrowthCapability.TYPE).orElse(null);int slot=free(p);
        if(g==null||!g.writable()||g.level()<offer.level||slot<0||Wallet.balance(p)<offer.price){tell(p,"denied");return false;}
        var result=offer.stack();if(!Wallet.debit(p,offer.price))return false;
        p.getInventory().setItem(slot,result);changed(p);tell(p,"bought",result.getHoverName(),offer.price);return true;
    }
    public static boolean sell(ServerPlayer p,Sale sale){
        if(!eligible(p)||Wallet.balance(p)>Wallet.MAX-sale.price)return false;
        for(int i=0;i<36;i++){var s=p.getInventory().getItem(i);if(!s.is(sale.item.get())||s.hasTag()||!ItemLocks.mayConsume(s)||s.save(new CompoundTag()).contains("ForgeCaps"))continue;
            if(Wallet.credit(p,sale.price)!=sale.price)return false;
            s.shrink(1);changed(p);tell(p,"sold",sale.stack().getHoverName(),sale.price);return true;}
        tell(p,"denied");return false;
    }
    public static boolean reforge(ServerPlayer p){
        if(!eligible(p))return false;
        var s=p.getMainHandItem();if(!reforgeable(s)||Wallet.balance(p)<reforgeCost(s)){tell(p,"denied");return false;}
        var before=AffixData.read(s.getTag());int cat=category(s);int roll=p.getRandom().nextInt(9);
        var next=AffixData.roll(cat,roll);if(next.equals(before))next=AffixData.roll(cat,(roll+1+p.getRandom().nextInt(8))%9);
        int cost=reforgeCost(s);if(!Wallet.debit(p,cost))return false;
        if(!AffixData.write(s.getOrCreateTag(),next)){Wallet.credit(p,cost);return false;}
        changed(p);tell(p,"reforged",Component.translatable("mine_rpg.affix."+next.kind().id()),next.rank());return true;
    }
    public static boolean salvage(ServerPlayer p,CompoundTag expected){
        if(!eligible(p))return false;var s=p.getMainHandItem();
        if(!salvageable(s)||expected==null||!expected.equals(s.save(new CompoundTag()))){tell(p,"denied");return false;}
        int n=salvageYield(s);p.getInventory().setItem(p.getInventory().selected,new ItemStack(FrontierContent.UPGRADE_STONE.get(),n));
        changed(p);tell(p,"salvaged",n);return true;
    }
}
