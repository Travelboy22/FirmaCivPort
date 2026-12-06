package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.compartment.AbstractCompartmentEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read access to the compartment timers that {@link EmptySeatSaveMixin} writes. */
@Mixin(value = AbstractCompartmentEntity.class, remap = false)
public interface CompartmentAccessor {
    @Accessor("lifespan")
    int firmacivport$getLifespan();

    @Accessor("notRidingTicks")
    int firmacivport$getNotRidingTicks();
}
