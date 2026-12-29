package io.github.sungpil987.minerpg.adventure;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.network.NetworkHooks;

public final class BagMenu extends AbstractContainerMenu {
    public static final int SIZE=18;
    private final Container bag;
    private final int held;
    public BagMenu(int id,Inventory inv,net.minecraft.network.FriendlyByteBuf buffer){this(id,inv,new SimpleContainer(SIZE),buffer.readVarInt());}
    private BagMenu(int id,Inventory inv,Container bag,int held){
        super(FrontierContent.BAG_MENU.get(),id);this.bag=bag;this.held=held;
        for(int i=0;i<SIZE;i++)addSlot(new Slot(bag,i,8+i%9*18,18+i/9*18){
            @Override public boolean mayPlace(ItemStack s){
                // Only vanilla ordinary items, no containers, nested bag or capability-bearing items.
                return allowed(s);
            }
        });
        for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,x+y*9+9,8+x*18,68+y*18));
        for(int x=0;x<9;x++){
            final int hotbar=x;addSlot(new Slot(inv,x,8+x*18,126){
                @Override public boolean mayPickup(Player p){return hotbar!=held;}
                @Override public boolean mayPlace(ItemStack s){return hotbar!=held;}
            });
        }
    }
    public static boolean allowed(ItemStack s){
        if(s.isEmpty()||ItemLocks.locked(s)||s.getItem() instanceof BlockItem b&&b.getBlock() instanceof net.minecraft.world.level.block.ShulkerBoxBlock
            ||s.is(Items.BUNDLE)||s.getItem() instanceof BagItem)return false;
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("minecraft")
            &&!s.save(new CompoundTag()).contains("ForgeCaps")
            &&(s.getTag()==null||!s.getTag().contains("BlockEntityTag")&&!s.getTag().contains("Items"));
    }
    public static void open(ServerPlayer p){
        if(!ActivityEvents.eligible(p)||!p.isAlive()||p.containerMenu!=p.inventoryMenu||!p.containerMenu.getCarried().isEmpty())return;
        int held=p.getInventory().selected;
        if(!p.getMainHandItem().is(FrontierContent.BAG.get()))return;
        var root=UtilityOptions.persisted(p);
        if(root.contains("mine_rpg_bag")&&(!root.contains("mine_rpg_bag",10)||root.getCompound("mine_rpg_bag").getInt("version")!=1))return;
        var bag=new SimpleContainer(SIZE);
        var data=root.getCompound("mine_rpg_bag");
        var entries=data.getList("items",10);
        if(entries.size()>SIZE)return;
        var seen=new java.util.HashSet<Integer>();
        for(int i=0;i<entries.size();i++){
            var entry=entries.getCompound(i);int slot=entry.getInt("slot");
            if(!entry.contains("slot",3)||!entry.contains("stack",10)||slot<0||slot>=SIZE||!seen.add(slot))return;
            var stack=ItemStack.of(entry.getCompound("stack"));
            if(stack.isEmpty()||stack.getCount()>stack.getMaxStackSize())return;
            bag.setItem(slot,stack);
        }
        bag.addListener(c->{
            var save=new CompoundTag();save.putInt("version",1);var items=new net.minecraft.nbt.ListTag();
            for(int i=0;i<SIZE;i++)if(!c.getItem(i).isEmpty()){
                var e=new CompoundTag();e.putInt("slot",i);e.put("stack",c.getItem(i).save(new CompoundTag()));items.add(e);
            }
            save.put("items",items);UtilityOptions.persisted(p).put("mine_rpg_bag",save);
        });
        NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,player)->new BagMenu(id,inv,bag,held),
            Component.translatable("mine_rpg.bag.title")),buf->buf.writeVarInt(held));
    }
    @Override public boolean stillValid(Player p){return p.isAlive()&&held>=0&&held<9&&p.getInventory().getItem(held).is(FrontierContent.BAG.get());}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        var slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        var stack=slot.getItem();var copy=stack.copy();
        if(index<SIZE){if(!moveItemStackTo(stack,SIZE,slots.size(),true))return ItemStack.EMPTY;}
        else{if(!allowed(stack)||!moveItemStackTo(stack,0,SIZE,false))return ItemStack.EMPTY;}
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();slot.onTake(p,stack);bag.setChanged();return copy;
    }
    @Override public void clicked(int slot,int button,ClickType type,Player player){
        // Reject number-key swaps with the held bag and nested inputs, including drag.
        if(type==ClickType.SWAP&&button==held)return;
        if(slot==SIZE+27+held)return;
        super.clicked(slot,button,type,player);bag.setChanged();
    }
}
