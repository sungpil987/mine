package io.github.sungpil987.minerpg.equipment;
import io.github.sungpil987.minerpg.player.ActivityEvents;
import io.github.sungpil987.minerpg.player.JobSkills;
import io.github.sungpil987.minerpg.utility.UtilityOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import java.util.UUID;
public final class CharmEvents{
    private CharmEvents(){}
    private static boolean has(net.minecraft.world.Container c,CharmKind k){return c!=null&&c.getItem(k.slot()).getItem() instanceof CharmItem i&&i.kind()==k;}
    private static void mod(ServerPlayer p,Attribute a,CharmKind k,double amount,AttributeModifier.Operation operation){
        var v=p.getAttribute(a);if(v==null)return;
        var id=UUID.nameUUIDFromBytes(("mine_rpg:charm:"+k.id()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var old=v.getModifier(id);if(old!=null&&old.getAmount()==amount)return;
        if(old!=null)v.removeModifier(id);
        if(amount!=0)v.addTransientModifier(new AttributeModifier(id,"Mine RPG charm "+k.id(),amount,operation));
    }
    public static void apply(ServerPlayer p){
        var c=ActivityEvents.eligible(p)?CharmData.load(p):null;
        mod(p,Attributes.ATTACK_DAMAGE,CharmKind.IRON_RING,has(c,CharmKind.IRON_RING)?1.25:0,AttributeModifier.Operation.ADDITION);
        mod(p,Attributes.MAX_HEALTH,CharmKind.RIME_NECKLACE,has(c,CharmKind.RIME_NECKLACE)?4:0,AttributeModifier.Operation.ADDITION);
        mod(p,Attributes.ATTACK_SPEED,CharmKind.STORM_BRACELET,has(c,CharmKind.STORM_BRACELET)?.15:0,AttributeModifier.Operation.ADDITION);
        mod(p,Attributes.MOVEMENT_SPEED,CharmKind.WIND_EARRING,has(c,CharmKind.WIND_EARRING)?.06:0,AttributeModifier.Operation.MULTIPLY_BASE);
        mod(p,Attributes.ARMOR,CharmKind.CRYPT_TALISMAN,has(c,CharmKind.CRYPT_TALISMAN)?2:0,AttributeModifier.Operation.ADDITION);
        mod(p,Attributes.KNOCKBACK_RESISTANCE,CharmKind.GUARDIAN_BELT,has(c,CharmKind.GUARDIAN_BELT)?.1:0,AttributeModifier.Operation.ADDITION);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p);}
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)apply(p);}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        apply(p);if(!ActivityEvents.eligible(p)||!p.isAlive())return;
        for(int i=0;i<36;i++)if(p.getInventory().getItem(i).getItem() instanceof CharmItem c)CharmData.discover(p,c.kind());
        if(p.isUnderWater()&&CharmData.equipped(p,CharmKind.ABYSS_PEARL))p.setAirSupply(p.getMaxAirSupply());
    }
    @SubscribeEvent public static void aegis(net.minecraftforge.event.entity.living.LivingHurtEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&ActivityEvents.eligible(p)&&e.getSource().is(DamageTypeTags.IS_PROJECTILE)&&CharmData.equipped(p,CharmKind.CRYSTAL_AEGIS))e.setAmount(e.getAmount()*.8f);
    }
    @SubscribeEvent(priority=EventPriority.HIGH) public static void phoenix(LivingDeathEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!ActivityEvents.eligible(p)||e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)||!CharmData.equipped(p,CharmKind.PHOENIX_HEART))return;
        var data=UtilityOptions.persisted(p);long now=JobSkills.now(p);
        if(now<data.getLong("mine_rpg_phoenix_ready"))return;
        data.putLong("mine_rpg_phoenix_ready",now+6000);
        e.setCanceled(true);p.setHealth(Math.min(4,p.getMaxHealth()));p.clearFire();
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,60,1));
        p.serverLevel().sendParticles(ParticleTypes.FLAME,p.getX(),p.getY()+1,p.getZ(),40,.5,.7,.5,.06);
        p.playSound(SoundEvents.TOTEM_USE,1,1);
    }
}
