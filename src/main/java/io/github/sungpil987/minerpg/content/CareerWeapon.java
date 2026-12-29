package io.github.sungpil987.minerpg.content;
import io.github.sungpil987.minerpg.player.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import java.util.List;
import java.util.Comparator;

public final class CareerWeapon extends SwordItem {
    private final Job job;
    public CareerWeapon(Job job,int damage,float speed){super(Tiers.DIAMOND,damage,speed,new Item.Properties().rarity(Rarity.RARE));this.job=job;}
    private PlayerGrowth growth(ServerPlayer p){
        var data=p.getCapability(GrowthCapability.TYPE).orElse(null);
        return ActivityEvents.eligible(p)&&data!=null&&data.writable()&&data.job()==job&&data.level()>=10?data:null;
    }
    @Override public boolean hurtEnemy(ItemStack s,LivingEntity target,LivingEntity attacker){
        if(attacker instanceof ServerPlayer p&&growth(p)!=null&&target instanceof Enemy&&!p.getCooldowns().isOnCooldown(this)){
            switch(job){
                case WARRIOR -> {target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,0),p);p.getCooldowns().addCooldown(this,80);}
                case KNIGHT -> {p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,0));p.getCooldowns().addCooldown(this,120);}
                case ASSASSIN -> {target.addEffect(new MobEffectInstance(MobEffects.POISON,100,0),p);p.getCooldowns().addCooldown(this,80);}
                default -> {}
            }
        }
        return super.hurtEnemy(s,target,attacker);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player p,InteractionHand hand){
        var s=p.getItemInHand(hand);
        if(job!=Job.MAGE&&job!=Job.PRIEST)return InteractionResultHolder.pass(s);
        if(level.isClientSide)return InteractionResultHolder.success(s);
        if(!(p instanceof ServerPlayer sp)||growth(sp)==null||p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(s);
        var data=growth(sp);
        var enemies=level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),e->e instanceof Enemy&&e.isAlive()&&p.distanceToSqr(e)<=36&&p.hasLineOfSight(e));
        enemies.sort(Comparator.comparingDouble(p::distanceToSqr));
        if(job==Job.MAGE&&enemies.isEmpty())return InteractionResultHolder.fail(s);
        if(!data.spendMana(8))return InteractionResultHolder.fail(s);
        if(job==Job.PRIEST){p.heal(5);p.addEffect(new MobEffectInstance(MobEffects.REGENERATION,60,0));}
        else for(int i=0;i<Math.min(3,enemies.size());i++){
            var e=enemies.get(i);e.hurt(level.damageSources().indirectMagic(p,p),4+data.stat(Stat.INTELLIGENCE)*.05f);
            ((ServerLevel)level).sendParticles(ParticleTypes.END_ROD,e.getX(),e.getY()+.7,e.getZ(),12,.4,.4,.4,.04);
        }
        p.getCooldowns().addCooldown(this,160);s.hurtAndBreak(1,p,e->e.broadcastBreakEvent(hand));
        io.github.sungpil987.minerpg.network.GrowthNetwork.sync(sp);
        return InteractionResultHolder.consume(s);
    }
    @Override public boolean isValidRepairItem(ItemStack s,ItemStack ingredient){return ingredient.is(FrontierContent.GUARDIAN_HEART.get());}
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> t,TooltipFlag flag){
        super.appendHoverText(s,l,t,flag);t.add(Component.translatable("mine_rpg.weapon.requirement",Component.translatable(job.key())).withStyle(ChatFormatting.GOLD));
        t.add(Component.translatable("mine_rpg.weapon."+job.id()).withStyle(ChatFormatting.AQUA));
    }
}
