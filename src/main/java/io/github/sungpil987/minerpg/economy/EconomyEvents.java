package io.github.sungpil987.minerpg.economy;
import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.content.*;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.*;
public final class EconomyEvents {
    private EconomyEvents(){}
    public static int reward(boolean boss,boolean elite){return boss?60:elite?12:3;}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void kill(LivingDeathEvent e){
        if(!(e.getEntity() instanceof Enemy)||!(e.getSource().getEntity() instanceof ServerPlayer p)||!ActivityEvents.eligible(p))return;
        var root=UtilityOptions.persisted(p);long now=JobSkills.now(p);long window=now/1200;
        int used=root.getLong("mine_rpg_gold_window")==window?Math.max(0,root.getInt("mine_rpg_gold_used")):0;
        int grant=Math.min(Math.max(0,120-used),reward(e.getEntity() instanceof RuinGuardian||e.getEntity() instanceof CrystalColossus||e.getEntity() instanceof ForestWarden||e.getEntity() instanceof FallenKing||e.getEntity() instanceof PrismTitan||e.getEntity() instanceof FireLord,EliteTrait.valid(e.getEntity().getPersistentData().getInt("mine_rpg_elite"))));
        if(e.getEntity() instanceof CrystalColossus&&e.getEntity().getPersistentData().getBoolean("mine_rpg_labyrinth_boss")){
            int extra=Wallet.credit(p,90);
            GrowthEvents.grant(p,350);p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.labyrinth.cleared",extra));
        }
        if(e.getEntity() instanceof ForestWarden&&e.getEntity().getPersistentData().getBoolean("mine_rpg_forest_boss")){
            int extra=Wallet.credit(p,120),xp=GrowthEvents.grant(p,500);
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.spirit.cleared",xp,extra));
        }
        if(e.getEntity() instanceof FallenKing&&e.getEntity().getPersistentData().getBoolean("mine_rpg_kingdom_boss")){
            int extra=Wallet.credit(p,150),xp=GrowthEvents.grant(p,700);p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.kingdom.cleared",xp,extra));
        }
        if(e.getEntity() instanceof PrismTitan&&e.getEntity().getPersistentData().getBoolean("mine_rpg_abyss_boss")){
            int extra=Wallet.credit(p,180),xp=GrowthEvents.grant(p,900);p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.abyss.cleared",xp,extra));
        }
        if(e.getEntity() instanceof FireLord&&e.getEntity().getPersistentData().getBoolean("mine_rpg_firelands_boss")){
            int extra=Wallet.credit(p,240),xp=GrowthEvents.grant(p,1100);p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mine_rpg.firelands.cleared",xp,extra));
        }
        int added=Wallet.credit(p,grant);if(added>0){root.putLong("mine_rpg_gold_window",window);root.putInt("mine_rpg_gold_used",used+added);}
    }
}
