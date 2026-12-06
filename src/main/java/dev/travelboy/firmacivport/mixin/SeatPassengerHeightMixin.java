package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.compartment.EmptyCompartmentEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Puts animals, cannons and armor stands on a seat at the right height.
 * <p>
 * In 1.20 the seat used {@code getPassengersRidingOffset()}, a height relative to the seat (0.45). The
 * aleki's Nifty Ships 2.0 port swapped in 1.21's {@code getPassengerRidingPosition(passenger)}, which is a
 * position in the world, and kept treating its y as a local offset. Players take a separate branch and were
 * fine, but every other passenger ended up about one world height above the boat (a cannon on a sloop at
 * sea level was placed near y=126). Making the value relative to the seat again restores the 1.20 offset.
 */
@Mixin(value = EmptyCompartmentEntity.class, remap = false)
public abstract class SeatPassengerHeightMixin {
    @Redirect(method = "positionRider", at = @At(value = "INVOKE",
            target = "Lcom/alekiponi/alekiships/common/entity/compartment/EmptyCompartmentEntity;getPassengerRidingPosition(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 firmacivport$localRidingPosition(EmptyCompartmentEntity seat, Entity passenger) {
        return seat.getPassengerRidingPosition(passenger).subtract(0, seat.getY(), 0);
    }
}
