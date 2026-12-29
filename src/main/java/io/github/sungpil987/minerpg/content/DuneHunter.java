package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.*;
public final class DuneHunter extends Husk {
    public DuneHunter(EntityType<? extends Husk> type,Level level){super(type,level);xpReward=10;}
    public static AttributeSupplier.Builder attributes(){return Husk.createAttributes().add(Attributes.MAX_HEALTH,26).add(Attributes.ATTACK_DAMAGE,4.5).add(Attributes.MOVEMENT_SPEED,.32);}
    @Override public boolean doHurtTarget(Entity target){
        boolean hit=super.doHurtTarget(target);
        if(hit&&!level().isClientSide&&target instanceof LivingEntity living)living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,80,0),this);
        return hit;
    }
    @Override protected boolean convertsInWater(){return false;}
}
