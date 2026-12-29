package io.github.sungpil987.minerpg.equipment;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public final class CharmMenu extends AbstractContainerMenu{
    private final Container charms;
    private int discovered;
    public int discovered(){return discovered;}
    public CharmMenu(int id,Inventory inv,net.minecraft.network.FriendlyByteBuf buf){this(id,inv,new SimpleContainer(CharmKind.SLOTS));}
    private CharmMenu(int id,Inventory inv,Container c){
        super(FrontierContent.CHARM_MENU.get(),id);charms=c;
        for(int i=0;i<CharmKind.SLOTS;i++){final int slot=i;addSlot(new Slot(c,i,17+i*22,28){
            @Override public boolean mayPlace(ItemStack s){return CharmData.allowed(s,slot);}
            @Override public int getMaxStackSize(){return 1;}
        });}
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,8+x*18,92+y*18));
        for(int x=0;x<9;x++)addSlot(new Slot(inv,x,8+x*18,150));
        addDataSlot(new DataSlot(){
            @Override public int get(){return inv.player instanceof ServerPlayer p?CharmData.found(p):discovered;}
            @Override public void set(int value){discovered=value&CharmKind.MASK;}
        });
    }
    public static void open(ServerPlayer p){
        if(!ActivityEvents.eligible(p)||!p.isAlive()||p.containerMenu!=p.inventoryMenu||!p.containerMenu.getCarried().isEmpty())return;
        var c=CharmData.load(p);if(c==null)return;
        c.addListener(b->{CharmData.save(p,b);CharmEvents.apply(p);});
        NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,player)->new CharmMenu(id,inv,c),Component.translatable("mine_rpg.charm.title")),buf->{});
    }
    @Override public boolean stillValid(Player p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator();}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);var s=slot.getItem();if(s.isEmpty()||ItemLocks.locked(s))return ItemStack.EMPTY;
        var copy=s.copy();
        if(index<CharmKind.SLOTS){if(!moveItemStackTo(s,CharmKind.SLOTS,slots.size(),true))return ItemStack.EMPTY;}
        else{if(!(s.getItem() instanceof CharmItem c)||!CharmData.allowed(s,c.kind().slot())||!moveItemStackTo(s,c.kind().slot(),c.kind().slot()+1,false))return ItemStack.EMPTY;}
        if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,s);charms.setChanged();return copy;
    }
    @Override public void clicked(int slot,int button,ClickType type,Player p){
        if(type==ClickType.PICKUP_ALL)return;
        if(slot>=0&&slot<slots.size()&&ItemLocks.locked(slots.get(slot).getItem()))return;
        if(ItemLocks.locked(getCarried()))return;
        if(type==ClickType.SWAP&&((button>=0&&button<9&&ItemLocks.locked(p.getInventory().getItem(button)))||(button==40&&ItemLocks.locked(p.getOffhandItem()))))return;
        super.clicked(slot,button,type,p);charms.setChanged();
    }
}
