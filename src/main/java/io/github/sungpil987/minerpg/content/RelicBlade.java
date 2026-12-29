package io.github.sungpil987.minerpg.content;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.Level;
import java.util.List;
public final class RelicBlade extends SwordItem{
    private final boolean shadow;
    public RelicBlade(boolean shadow){super(shadow?Tiers.IRON:Tiers.DIAMOND,shadow?2:4,shadow?-1.7f:-2.7f,new Item.Properties());this.shadow=shadow;}
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker){
        if(attacker instanceof ServerPlayer p&&p.level() instanceof ServerLevel level&&target instanceof Enemy){
            if(shadow){if(!p.getCooldowns().isOnCooldown(this)){p.heal(1);p.getCooldowns().addCooldown(this,40);}}
            else if(p.getRandom().nextFloat()<.25f){
                var victims=level.getEntitiesOfClass(LivingEntity.class,target.getBoundingBox().inflate(3),e->e!=target&&e!=attacker&&e instanceof Enemy&&e.isAlive()&&p.hasLineOfSight(e));
                victims.sort(java.util.Comparator.comparingDouble(target::distanceToSqr));
                for(int i=0;i<Math.min(2,victims.size());i++){var e=victims.get(i);e.hurt(p.damageSources().playerAttack(p),3);level.sendParticles(ParticleTypes.ELECTRIC_SPARK,e.getX(),e.getY()+.8,e.getZ(),12,.3,.5,.3,.08);}
            }
        }
        return super.hurtEnemy(stack,target,attacker);
    }
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack ingredient){return ingredient.is((shadow?FrontierContent.SHADOW_INGOT:FrontierContent.STORM_CRYSTAL).get());}
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){super.appendHoverText(s,l,t,flag);t.add(Component.translatable(shadow?"mine_rpg.content.shadow_dagger":"mine_rpg.content.storm_sword").withStyle(ChatFormatting.AQUA));}
}
