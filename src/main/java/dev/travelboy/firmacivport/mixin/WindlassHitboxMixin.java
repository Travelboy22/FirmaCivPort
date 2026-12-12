package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.vehiclehelper.WindlassSwitchEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The sloop's windlass switch is a 0.8 block cube placed at the hawse, where the anchor rope drops, which is forward
 * of and outboard of the windlass the model draws: the spool and the crank lever sat outside it, so clicking the
 * crank did nothing. The entity stays where it is (it positions the anchor); only its box is stretched aft and
 * inboard to take in the spool and the crank's full swing. The box follows the boat's heading.
 */
@Mixin(WindlassSwitchEntity.class)
public abstract class WindlassHitboxMixin extends Entity {

    // Box relative to the switch, in the boat's frame: forward (bow is +), sideways (toward the centreline is +), up.
    private static final double FWD_MIN = -1.0, FWD_MAX = 0.4;
    private static final double SIDE_MIN = -0.4, SIDE_MAX = 1.05;
    private static final double UP_MIN = -0.4, UP_MAX = 0.8;

    private WindlassHitboxMixin(final EntityType<?> type, final Level level) {
        super(type, level);
    }

    @Override
    protected AABB makeBoundingBox() {
        final Entity root = this.getRootVehicle();
        if (root == this) return super.makeBoundingBox();
        // Same turn the vehicle uses to place its parts (AbstractVehicle#positionLocally).
        final float turn = -root.getYRot() * Mth.DEG_TO_RAD - Mth.HALF_PI;
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (final double fwd : new double[] {FWD_MIN, FWD_MAX}) {
            for (final double side : new double[] {SIDE_MIN, SIDE_MAX}) {
                final Vec3 corner = new Vec3(fwd, 0, side).yRot(turn);
                minX = Math.min(minX, corner.x);
                maxX = Math.max(maxX, corner.x);
                minZ = Math.min(minZ, corner.z);
                maxZ = Math.max(maxZ, corner.z);
            }
        }
        return new AABB(this.getX() + minX, this.getY() + UP_MIN, this.getZ() + minZ, this.getX() + maxX,
                this.getY() + UP_MAX, this.getZ() + maxZ);
    }
}
