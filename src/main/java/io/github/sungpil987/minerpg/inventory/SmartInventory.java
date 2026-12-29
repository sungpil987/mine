package io.github.sungpil987.minerpg.inventory;

import io.github.sungpil987.minerpg.equipment.GearData;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import java.util.*;

/** Server-thread transaction over player inventory slots 9..35 only. */
public final class SmartInventory {
    private static final WeakHashMap<ServerPlayer,Long> LAST_SORT=new WeakHashMap<>();
    private SmartInventory(){}
    private static int category(ItemStack stack){
        Item item=stack.getItem();
        if(item instanceof SwordItem || item instanceof BowItem || item instanceof CrossbowItem || item instanceof TridentItem)return 0;
        if(item instanceof ArmorItem || item instanceof ShieldItem)return 1;
        if(item instanceof DiggerItem || item instanceof ShearsItem || item instanceof FishingRodItem)return 2;
        if(stack.isEdible())return 3;
        if(item instanceof BlockItem)return 4;
        return 5;
    }
    public static boolean sort(ServerPlayer player,InventoryPlan.Mode mode){
        if(!ActivityEvents.eligible(player)||!player.isAlive()||player.containerMenu!=player.inventoryMenu
            ||!player.containerMenu.getCarried().isEmpty()){
            player.displayClientMessage(Component.translatable("mine_rpg.inventory.denied"),true);return false;
        }
        long now=JobSkills.now(player);
        Long last=LAST_SORT.get(player);
        if(last!=null && now>=last && now-last<10)return false;
        LAST_SORT.put(player,now);
        var inv=player.getInventory();
        List<InventoryPlan.Entry<ItemStack>> input=new ArrayList<>(Collections.nCopies(27,null));
        Set<Integer> pinned=new HashSet<>();
        List<ItemStack> output=new ArrayList<>();
        // Construct the complete plan before touching any live slots.
        try{
            for(int i=9;i<36;i++){
                ItemStack stack=inv.getItem(i);
                if(stack.isEmpty())continue;
                var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
                var rarity=GearData.read(stack);
                CompoundTag serialized=stack.save(new CompoundTag());
                // Only untagged vanilla items without serialized Forge capabilities can merge.
                boolean mergeable=id.getNamespace().equals("minecraft")&&!stack.hasTag()
                    && !serialized.contains("ForgeCaps") && stack.isStackable();
                if(ItemLocks.locked(stack))pinned.add(i-9);
                input.set(i-9,new InventoryPlan.Entry<>(stack,id.toString(),category(stack),
                    rarity==null?0:rarity.ordinal(),stack.getCount(),stack.getMaxStackSize(),mergeable));
            }
            for(var entry:InventoryPlan.planSlots(input,pinned,mode)){
                if(entry==null){output.add(ItemStack.EMPTY);continue;}
                ItemStack stack=entry.value();
                if(entry.count()==stack.getCount())output.add(stack);
                else {
                    if(!entry.mergeable())throw new IllegalStateException("Nonmergeable stack modified");
                    ItemStack copy=stack.copy();copy.setCount(entry.count());output.add(copy);
                }
            }
            if(output.size()!=27)throw new IllegalStateException("Inventory overflow");
        }catch(RuntimeException ex){
            player.displayClientMessage(Component.translatable("mine_rpg.inventory.failed"),true);return false;
        }
        for(int i=0;i<27;i++)if(!pinned.contains(i))inv.setItem(i+9,output.get(i));
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable("mine_rpg.inventory.sorted",
            Component.translatable("mine_rpg.inventory.mode."+mode.name().toLowerCase(Locale.ROOT))),true);
        return true;
    }
}
