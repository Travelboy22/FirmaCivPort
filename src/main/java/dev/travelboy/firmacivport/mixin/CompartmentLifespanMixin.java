package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.compartment.AbstractCompartmentEntity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives compartments loaded from older saves their default lifespan back.
 * <p>
 * {@code lifespan} is how long (in ticks) a compartment may go without being mounted on a boat before it removes
 * itself. Because of the save bug fixed in {@link EmptySeatSaveMixin}, every empty seat saved by Nifty Ships
 * 2.0 (dev/1.21) or an earlier build of this port has no {@code Lifespan} tag, which loads as 0.
 */
@Mixin(value = AbstractCompartmentEntity.class, remap = false)
public abstract class CompartmentLifespanMixin {
    @Shadow public int lifespan;

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void firmacivport$defaultLifespan(CompoundTag tag, CallbackInfo ci) {
        if (lifespan <= 0) lifespan = 6000;
    }
}
