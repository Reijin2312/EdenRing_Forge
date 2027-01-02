package paulevs.edenring.mixin.common;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Mob.class)
public abstract class MobMixin extends EntityMixin{

    protected <T extends Mob> void edenConvert(EntityType<T> type) {
        var mob = (Mob) (Object) this;
        mob.convertTo(type, net.minecraft.world.entity.ConversionParams.single(mob, true, true), converted -> {});
    }
}
