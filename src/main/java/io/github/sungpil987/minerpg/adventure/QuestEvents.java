package io.github.sungpil987.minerpg.adventure;
import io.github.sungpil987.minerpg.content.FrontierContent;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import java.util.Locale;

public final class QuestEvents {
    public enum Quest {
        REVENANT(5,150),CRAWLER(5,200),GUARDIAN(1,350), ELITE(3,300), DUNE(5,180), WRAITH(5,240);
        public final int goal,xp;
        Quest(int goal,int xp){this.goal=goal;this.xp=xp;}
        public String id(){return name().toLowerCase(Locale.ROOT);}
    }
    private QuestEvents(){}
    private static CompoundTag data(ServerPlayer p){
        var root=UtilityOptions.persisted(p);
        if(!root.contains("mine_rpg_quests")){var t=new CompoundTag();t.putInt("version",1);root.put("mine_rpg_quests",t);}
        var t=root.getCompound("mine_rpg_quests");return t.getInt("version")==1?t:null;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!ActivityEvents.eligible(p))return;
        Quest q=e.getEntity().getType()==FrontierContent.REVENANT.get()?Quest.REVENANT:e.getEntity().getType()==FrontierContent.CRAWLER.get()?Quest.CRAWLER:e.getEntity().getType()==FrontierContent.GUARDIAN.get()?Quest.GUARDIAN:e.getEntity().getType()==FrontierContent.DUNE_HUNTER.get()?Quest.DUNE:e.getEntity().getType()==FrontierContent.CAVE_WRAITH.get()?Quest.WRAITH:null;
        if(EliteTraitCheck.elite(e.getEntity()))progress(p,Quest.ELITE);
        if(q!=null)progress(p,q);
    }
    private static void progress(ServerPlayer p,Quest q){var data=data(p);if(data==null||data.getBoolean(q.id()+"_claimed"))return;
        int old=data.getInt(q.id());int next=QuestMath.increment(old,q.goal);
        data.putInt(q.id(),next);
        if(old<q.goal&&next==q.goal)p.sendSystemMessage(Component.translatable("mine_rpg.quest.complete",Component.translatable("mine_rpg.quest."+q.id())));
    }
    public static QuestSnapshot snapshot(ServerPlayer p){
        var d=data(p);var rows=new java.util.ArrayList<QuestSnapshot.Row>();
        for(var q:Quest.values()){int n=d==null?0:Math.min(q.goal,Math.max(0,d.getInt(q.id())));rows.add(new QuestSnapshot.Row(n,d!=null&&n==q.goal&&d.getBoolean(q.id()+"_claimed")));}
        return new QuestSnapshot(d!=null&&ActivityEvents.eligible(p)&&p.isAlive(),rows);
    }
    private static final class EliteTraitCheck {
        static boolean elite(net.minecraft.world.entity.Entity e){return io.github.sungpil987.minerpg.content.EliteTrait.valid(e.getPersistentData().getInt("mine_rpg_elite"));}
    }
    public static int show(ServerPlayer p){
        var d=data(p);if(d==null)return 0;
        for(var q:Quest.values())p.sendSystemMessage(Component.translatable("mine_rpg.quest.progress",Component.translatable("mine_rpg.quest."+q.id()),Math.min(q.goal,Math.max(0,d.getInt(q.id()))),q.goal,q.xp,
            Component.translatable(d.getBoolean(q.id()+"_claimed")?"mine_rpg.quest.claimed":"mine_rpg.quest.unclaimed")));
        return 1;
    }
    public static int claim(ServerPlayer p,Quest q){
        if(!ActivityEvents.eligible(p)||!p.isAlive())return 0;
        var d=data(p);if(d==null||!QuestMath.claimable(d.getInt(q.id()),q.goal,d.getBoolean(q.id()+"_claimed")))return 0;
        var growth=p.getCapability(GrowthCapability.TYPE).orElse(null);
        if(growth==null||!growth.writable()||growth.level()>=100)return 0;
        d.putBoolean(q.id()+"_claimed",true);
        int gained=GrowthEvents.grant(p,q.xp);
        if(gained<=0){d.putBoolean(q.id()+"_claimed",false);return 0;}
        int gold=io.github.sungpil987.minerpg.economy.Wallet.credit(p,q.xp/5);
        p.sendSystemMessage(Component.translatable("mine_rpg.quest.reward",gained));
        if(gold>0)p.sendSystemMessage(Component.translatable("mine_rpg.market.quest_gold",gold));
        return 1;
    }
}
