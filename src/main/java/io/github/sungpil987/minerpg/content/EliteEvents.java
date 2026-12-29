package io.github.sungpil987.minerpg.content;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.effect.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import java.util.UUID;

public final class EliteEvents {
    private static final String KEY="mine_rpg_elite";
    private EliteEvents(){}
    private static int mask(Mob mob){int n=mob.getPersistentData().getInt(KEY);return EliteTrait.valid(n)?n:0;}
    private static boolean has(int n,EliteTrait t){return (n&(1<<t.ordinal()))!=0;}
    private static void add(Mob m,Attribute a,String name,double amount,AttributeModifier.Operation op){
        var v=m.getAttribute(a);if(v==null)return;
        UUID id=UUID.nameUUIDFromBytes(("mine_rpg:elite:"+name).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        if(v.getModifier(id)==null)v.addPermanentModifier(new AttributeModifier(id,"Mine RPG elite "+name,amount,op));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void spawn(MobSpawnEvent.FinalizeSpawn e){
        if(!(e.getEntity() instanceof Monster mob)||mob instanceof RuinGuardian||mob instanceof CrystalColossus||mob instanceof ForestWarden||mob instanceof FallenKing||mob instanceof PrismTitan||mob.isPersistenceRequired()
            ||e.getSpawnType()!=MobSpawnType.NATURAL||mob.getPersistentData().contains(KEY)||mob.hasCustomName())return;
        if(mob.getRandom().nextFloat()>=.06f)return;
        int first=mob.getRandom().nextInt(EliteTrait.values().length);
        int second=mob.getRandom().nextFloat()<.15f?(first+1+mob.getRandom().nextInt(7))%8:-1;
        int n=EliteTrait.mask(first,second);mob.getPersistentData().putInt(KEY,n);
        add(mob,Attributes.MAX_HEALTH,"health",.5,AttributeModifier.Operation.MULTIPLY_BASE);
        add(mob,Attributes.ATTACK_DAMAGE,"attack",.25,AttributeModifier.Operation.MULTIPLY_BASE);
        if(has(n,EliteTrait.SWIFT))add(mob,Attributes.MOVEMENT_SPEED,"swift",.35,AttributeModifier.Operation.MULTIPLY_BASE);
        if(has(n,EliteTrait.ARMORED))add(mob,Attributes.ARMOR,"armor",5,AttributeModifier.Operation.ADDITION);
        mob.setHealth(mob.getMaxHealth());
        Component prefix=Component.translatable("mine_rpg.elite."+EliteTrait.values()[first].name().toLowerCase(java.util.Locale.ROOT));
        if(second>=0)prefix=prefix.copy().append(" / ").append(Component.translatable("mine_rpg.elite."+EliteTrait.values()[second].name().toLowerCase(java.util.Locale.ROOT)));
        mob.setCustomName(Component.translatable("mine_rpg.elite.name",prefix,mob.getType().getDescription()).withStyle(ChatFormatting.GOLD));
        mob.setCustomNameVisible(true);
        // Named vanilla mobs can become persistent; keep naturally spawned elites despawnable by not calling setPersistenceRequired.
    }
    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent e){
        if(!(e.getEntity() instanceof Monster mob)||!(mob.level() instanceof ServerLevel level)||mob.tickCount%40!=0)return;
        int n=mask(mob);if(n==0)return;
        if(has(n,EliteTrait.REGENERATION)&&mob.isAlive())mob.heal(1.5f);
        level.sendParticles(ParticleTypes.ENCHANT,mob.getX(),mob.getY()+mob.getBbHeight()*.65,mob.getZ(),5,.3,.4,.3,.05);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void hurt(LivingHurtEvent e){
        if(!(e.getSource().getEntity() instanceof Monster mob)||!(mob.level() instanceof ServerLevel)||!(e.getEntity() instanceof ServerPlayer p)||e.getAmount()<=0)return;
        int n=mask(mob);if(n==0)return;
        if(has(n,EliteTrait.BERSERK)&&mob.getHealth()<mob.getMaxHealth()*.4)e.setAmount(e.getAmount()*1.35f);
        if(has(n,EliteTrait.VAMPIRIC))mob.heal(Math.min(3,e.getAmount()*.25f));
        if(has(n,EliteTrait.FROST))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,0),mob);
        if(has(n,EliteTrait.VENOM))p.addEffect(new MobEffectInstance(MobEffects.POISON,60,0),mob);
        if(has(n,EliteTrait.FLAME))p.setSecondsOnFire(2);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void drops(LivingDropsEvent e){
        if(!(e.getEntity() instanceof Monster mob)||mask(mob)==0||!(e.getSource().getEntity() instanceof ServerPlayer p)||!ActivityEvents.eligible(p))return;
        if(!e.getEntity().level().isClientSide){
            e.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),new ItemStack(FrontierContent.ELITE_SHARD.get())));
            if(p.getRandom().nextFloat()<.12f){
                var stack=new ItemStack(FrontierContent.FROSTBLADE.get());
                io.github.sungpil987.minerpg.equipment.GearData.write(stack.getOrCreateTag(),io.github.sungpil987.minerpg.equipment.GearRarity.RARE);
                e.getDrops().add(new ItemEntity(mob.level(),mob.getX(),mob.getY(),mob.getZ(),stack));
            }
        }
    }
}
