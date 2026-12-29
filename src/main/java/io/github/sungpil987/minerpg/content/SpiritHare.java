package io.github.sungpil987.minerpg.content;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
public final class SpiritHare extends Rabbit{
    public SpiritHare(EntityType<? extends Rabbit> t,Level l){super(t,l);}
    @Override public Rabbit getBreedOffspring(ServerLevel level,AgeableMob mate){return FrontierContent.SPIRIT_HARE.get().create(level);}
}
