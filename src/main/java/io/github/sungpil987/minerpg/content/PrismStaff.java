package io.github.sungpil987.minerpg.content;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.*;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.*;
import java.util.List;
public final class PrismStaff extends Item{
    public PrismStaff(){super(new Item.Properties().durability(768).rarity(Rarity.EPIC));}
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
        var s=p.getItemInHand(h);if(l.isClientSide)return InteractionResultHolder.success(s);
        if(!(p instanceof ServerPlayer sp)||!ActivityEvents.eligible(sp)||sp.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(s);
        var g=sp.getCapability(GrowthCapability.TYPE).orElse(null);if(g==null||!g.writable())return InteractionResultHolder.fail(s);
        Vec3 a=sp.getEyePosition(),b=a.add(sp.getLookAngle().scale(14));LivingEntity target=null;double nearest=196;
        for(var e:sp.serverLevel().getEntitiesOfClass(LivingEntity.class,sp.getBoundingBox().expandTowards(sp.getLookAngle().scale(14)).inflate(1),e->e instanceof Enemy&&e.isAlive()&&sp.hasLineOfSight(e))){
            var hit=e.getBoundingBox().inflate(.3).clip(a,b);if(hit.isPresent()&&a.distanceToSqr(hit.get())<nearest){nearest=a.distanceToSqr(hit.get());target=e;}
        }
        if(target==null){sp.displayClientMessage(Component.translatable("mine_rpg.abyss.no_target"),true);return InteractionResultHolder.fail(s);}
        if(!g.spendMana(16)){sp.displayClientMessage(Component.translatable("mine_rpg.abyss.no_mana"),true);return InteractionResultHolder.fail(s);}
        io.github.sungpil987.minerpg.network.GrowthNetwork.sync(sp);
        target.hurt(sp.damageSources().indirectMagic(sp,sp),12);
        var end=target.getEyePosition();for(int i=1;i<=20;i++){var v=a.lerp(end,i/20.0);sp.serverLevel().sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,0,0,0,0);}
        sp.getCooldowns().addCooldown(this,80);s.hurtAndBreak(1,sp,e->e.broadcastBreakEvent(h));return InteractionResultHolder.consume(s);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){t.add(Component.translatable("mine_rpg.abyss.staff_help"));}
    @Override public boolean isValidRepairItem(ItemStack a,ItemStack b){return b.is(FrontierContent.MANA_CRYSTAL.get());}
}
