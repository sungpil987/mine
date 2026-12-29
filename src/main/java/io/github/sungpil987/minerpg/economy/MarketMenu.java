package io.github.sungpil987.minerpg.economy;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;
public final class MarketMenu extends AbstractContainerMenu{
    public static final int REFORGE=0,PREPARE=1,SALVAGE=2,CANCEL=3,BUY=10,SELL=20;
    private int gold=-1,pending,level,held;
    private CompoundTag expected;private long expires,last=-100;private int expectedSlot=-1;
    public int gold(){return gold;}public int pending(){return pending;}public int level(){return level;}
    public int held(){return held;}
    public MarketMenu(int id,Inventory inv,net.minecraft.network.FriendlyByteBuf b){this(id,inv,b.readVarInt());}
    private MarketMenu(int id,Inventory inv,int selected){
        super(FrontierContent.MARKET_MENU.get(),id);held=selected;
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,35+x*18,127+y*18));
        for(int x=0;x<9;x++)addSlot(new Slot(inv,x,35+x*18,185));
        addDataSlot(new DataSlot(){public int get(){return inv.player instanceof ServerPlayer p?Wallet.balance(p):gold;}public void set(int n){gold=n;}});
        addDataSlot(new DataSlot(){public int get(){return inv.player instanceof ServerPlayer p?(ready(p)?1:0):pending;}public void set(int n){pending=n;}});
        addDataSlot(new DataSlot(){public int get(){return inv.player instanceof ServerPlayer p?p.getCapability(GrowthCapability.TYPE).map(PlayerGrowth::level).orElse(0):level;}public void set(int n){level=n;}});
    }
    public static void open(ServerPlayer p){
        if(!ActivityEvents.eligible(p)||!p.isAlive()||p.containerMenu!=p.inventoryMenu||!p.inventoryMenu.getCarried().isEmpty()||Wallet.balance(p)<0)return;
        int selected=p.getInventory().selected;
        NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,player)->new MarketMenu(id,inv,selected),Component.translatable("mine_rpg.market.title")),b->b.writeVarInt(selected));
    }
    private boolean ready(ServerPlayer p){return expected!=null&&expectedSlot==p.getInventory().selected&&held==expectedSlot&&JobSkills.now(p)<=expires&&expected.equals(p.getMainHandItem().save(new CompoundTag()));}
    private void clear(){expected=null;expectedSlot=-1;expires=0;}
    @Override public boolean stillValid(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator();}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        clear();
        if(type==ClickType.PICKUP_ALL||type==ClickType.QUICK_MOVE||type==ClickType.THROW||type==ClickType.QUICK_CRAFT)return;
        if(slot>=0&&slot<slots.size()&&ItemLocks.locked(slots.get(slot).getItem())||ItemLocks.locked(getCarried()))return;
        if(type==ClickType.SWAP&&((button>=0&&button<9&&ItemLocks.locked(p.getInventory().getItem(button)))||(button==40&&ItemLocks.locked(p.getOffhandItem()))))return;
        super.clicked(slot,button,type,p);
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(!(player instanceof ServerPlayer p)||p.containerMenu!=this||!stillValid(p)||!ActivityEvents.eligible(p)||!getCarried().isEmpty()||p.getInventory().selected!=held)return false;
        if(id==CANCEL){clear();broadcastChanges();return true;}
        long now=JobSkills.now(p);if(now>=last&&now-last<8)return false;last=now;
        boolean success=false;
        if(id==PREPARE){clear();if(ForgeMarket.salvageable(p.getMainHandItem())){expected=p.getMainHandItem().save(new CompoundTag());expectedSlot=held;expires=now+200;success=true;}}
        else if(id==SALVAGE){if(ready(p))success=ForgeMarket.salvage(p,expected);clear();}
        else{clear();if(id==REFORGE)success=ForgeMarket.reforge(p);
            else if(id>=BUY&&id<BUY+ForgeMarket.Offer.values().length)success=ForgeMarket.buy(p,ForgeMarket.Offer.values()[id-BUY]);
            else if(id>=SELL&&id<SELL+ForgeMarket.Sale.values().length)success=ForgeMarket.sell(p,ForgeMarket.Sale.values()[id-SELL]);}
        broadcastChanges();return success;
    }
}
