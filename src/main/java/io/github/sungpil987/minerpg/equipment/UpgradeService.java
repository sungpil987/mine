package io.github.sungpil987.minerpg.equipment;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.inventory.ItemLocks;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvents;
import java.util.WeakHashMap;
public final class UpgradeService{
    private static final WeakHashMap<ServerPlayer,Long> LAST=new WeakHashMap<>();
    private UpgradeService(){}
    private static boolean material(ItemStack s){return s.is(FrontierContent.UPGRADE_STONE.get())&&!s.hasTag()&&!ItemLocks.locked(s);}
    public static int count(net.minecraft.world.entity.player.Inventory inv){
        int n=0;for(int i=0;i<36;i++)if(material(inv.getItem(i)))n+=inv.getItem(i).getCount();return n;
    }
    private static int tell(ServerPlayer p,String msg,Object...args){p.displayClientMessage(Component.translatable("mine_rpg.upgrade."+msg,args),false);return 0;}
    public static int attempt(ServerPlayer p,int slot){
        if(!ActivityEvents.eligible(p)||!p.isAlive()||p.containerMenu!=p.inventoryMenu||!p.containerMenu.getCarried().isEmpty()||slot!=p.getInventory().selected)return 0;
        long now=p.serverLevel().getGameTime();Long last=LAST.get(p);if(last!=null&&now>=last&&now-last<10)return 0;LAST.put(p,now);
        var inv=p.getInventory();var stack=inv.getItem(slot);
        if(!GearData.eligible(stack)||ItemLocks.locked(stack)||!(stack.is(GearTags.MELEE)||stack.is(GearTags.ARMOR)))return tell(p,"invalid");
        var state=UpgradeData.read(stack.getTag());
        if(state==null||state.rank()>=UpgradeData.MAX)return tell(p,"invalid");
        if(count(inv)<state.cost())return tell(p,"materials",state.cost());
        var next=state.attempt(p.getRandom().nextInt(100));
        // Main-thread transaction: all checks before mutation; no drop, no replacement of equipment.
        if(!UpgradeData.write(stack.getOrCreateTag(),next))return tell(p,"invalid");
        int remaining=state.cost();
        for(int i=0;i<36&&remaining>0;i++){var s=inv.getItem(i);if(!material(s))continue;int take=Math.min(s.getCount(),remaining);s.shrink(take);remaining-=take;}
        inv.setChanged();p.inventoryMenu.broadcastChanges();
        boolean success=next.rank()>state.rank();
        tell(p,success?"success":"failure",next.rank(),next.failures());
        p.playSound(success?SoundEvents.PLAYER_LEVELUP:SoundEvents.ANVIL_LAND,.65f,success?1.3f:.7f);
        return 1;
    }
}
