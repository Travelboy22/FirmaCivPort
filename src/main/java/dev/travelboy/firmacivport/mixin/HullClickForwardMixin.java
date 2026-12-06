package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.compartment.AbstractCompartmentEntity;
import com.alekiponi.alekiships.common.entity.vehicle.AbstractAlekiBoatEntity;
import com.alekiponi.alekiships.common.entity.vehiclehelper.VehiclePart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Clicking a boat's hull reaches the seat or container the player is pointing at.
 * <p>
 * Seats and containers are small entities riding the hull's parts, and they sit mostly inside the hull's
 * bounding box. Unless the player aims at the thin strip of a seat that sticks out above the hull, the
 * crosshair picks the hull itself, whose own {@code interact} only handles repairs (paint, oars and the
 * like in subclasses), so the click did nothing. When the hull doesn't use the click, it is passed on to
 * the compartment closest to where the player's view ray enters the hull. Runs on both sides with the
 * same ray, so client prediction and server agree.
 */
@Mixin(value = AbstractAlekiBoatEntity.class, remap = false)
public abstract class HullClickForwardMixin {
    /** How far (horizontally, in blocks) from the aimed point a compartment may be and still take the click. */
    private static final double FIRMACIVPORT$MAX_DISTANCE = 1.25;

    @Inject(method = "interact", at = @At("RETURN"), cancellable = true)
    private void firmacivport$forwardToCompartment(Player player, InteractionHand hand,
                                                   CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction()) return;
        final Entity hull = (Entity) (Object) this;

        final Vec3 eye = player.getEyePosition();
        final Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + 2.0));
        final Vec3 aimed = hull.getBoundingBox().clip(eye, end).orElse(hull.position());

        AbstractCompartmentEntity best = null;
        double bestDistance = FIRMACIVPORT$MAX_DISTANCE * FIRMACIVPORT$MAX_DISTANCE;
        for (final Entity part : hull.getPassengers()) {
            if (!(part instanceof VehiclePart)) continue;
            for (final Entity passenger : part.getPassengers()) {
                if (!(passenger instanceof AbstractCompartmentEntity compartment) || compartment.isRemoved()) continue;
                final double dx = compartment.getX() - aimed.x;
                final double dz = compartment.getZ() - aimed.z;
                final double distance = dx * dx + dz * dz;
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = compartment;
                }
            }
        }
        if (best != null) {
            cir.setReturnValue(best.interact(player, hand));
        }
    }
}
