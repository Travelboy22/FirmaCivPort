package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.compartment.EmptyCompartmentEntity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps an empty seat's timers when the world saves.
 * <p>
 * In aleki's Nifty Ships 2.0 (dev/1.21) {@code EmptyCompartmentEntity.addAdditionalSaveData} ends with
 * {@code super.readAdditionalSaveData(tag)} instead of {@code super.addAdditionalSaveData(tag)}: it never writes
 * {@code Lifespan} and {@code notRidingTicks}, and reading them back from the half-written tag resets both to 0 on
 * every save. Writing them first makes that stray read a no-op and puts them in the save.
 */
@Mixin(value = EmptyCompartmentEntity.class, remap = false)
public abstract class EmptySeatSaveMixin {
    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    private void firmacivport$writeTimers(CompoundTag tag, CallbackInfo ci) {
        final CompartmentAccessor self = (CompartmentAccessor) this;
        tag.putInt("Lifespan", self.firmacivport$getLifespan());
        tag.putInt("notRidingTicks", self.firmacivport$getNotRidingTicks());
    }
}
