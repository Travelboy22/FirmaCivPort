package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.vehicle.AbstractAlekiBoatEntity;
import com.alekiponi.alekiships.common.entity.vehicle.AbstractVehicle;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remote clients interpolate server updates while the server and local pilot retain their simulation. */
@Mixin(value = AbstractAlekiBoatEntity.class, remap = false)
public abstract class BoatMovementMixin extends AbstractVehicle {
    @Unique private static final EntityDataAccessor<Float> firmacivport$PRECISE_YAW = SynchedEntityData.defineId(AbstractAlekiBoatEntity.class, EntityDataSerializers.FLOAT);
    @Unique private boolean firmacivport$receivedPreciseYaw;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void firmacivport$definePreciseYaw(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(firmacivport$PRECISE_YAW, 0F);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void firmacivport$publishPreciseYaw(CallbackInfo ci) {
        if (!level().isClientSide) entityData.set(firmacivport$PRECISE_YAW, getYRot());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key != firmacivport$PRECISE_YAW || !level().isClientSide) return;
        firmacivport$receivedPreciseYaw = true;
        if (isControlledByLocalInstance()) return;
        if (lerpSteps <= 0) {
            lerpX = getX(); lerpY = getY(); lerpZ = getZ(); lerpXRot = getXRot();
        }
        lerpYRot = entityData.get(firmacivport$PRECISE_YAW);
        lerpSteps = 3;
    }

    protected BoatMovementMixin(EntityType<? extends AbstractVehicle> type, Level level) {
        super(type, level);
    }

    // Ships has tickLerp and these fields, but inherits Entity.lerpTo, which teleports immediately.
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        // Vanilla movement packets quantize yaw to 1/256 turn. Do not overwrite
        // the precise target with a coarse angle arriving in the same update.
        this.lerpYRot = firmacivport$receivedPreciseYaw ? entityData.get(firmacivport$PRECISE_YAW) : yaw;
        this.lerpXRot = pitch;
        this.lerpSteps = steps;
        if (steps <= 0) {
            setPos(x, y, z);
            setRot(yaw, pitch);
        }
    }

    @Override public double lerpTargetX() { return lerpSteps > 0 ? lerpX : getX(); }
    @Override public double lerpTargetY() { return lerpSteps > 0 ? lerpY : getY(); }
    @Override public double lerpTargetZ() { return lerpSteps > 0 ? lerpZ : getZ(); }
    @Override public float lerpTargetYRot() { return lerpSteps > 0 ? (float) lerpYRot : getYRot(); }
    @Override public float lerpTargetXRot() { return lerpSteps > 0 ? (float) lerpXRot : getXRot(); }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/alekiponi/alekiships/common/entity/vehicle/AbstractAlekiBoatEntity;tickWindInput()V"))
    private boolean firmacivport$windOwnedBoat(AbstractAlekiBoatEntity<?> boat) {
        return !boat.level().isClientSide || boat.isControlledByLocalInstance();
    }

    /**
     * The pilot's own client always runs the control tick. The sloop hands control to the server after
     * {@code SloopEntity.NO_INPUT_THRESHOLD} idle ticks, and only the control tick resets that idle counter.
     * Gating it on {@link #isControlledByLocalInstance()} (which includes the idle check) meant a pilot who sat
     * still for 10 seconds could never take the helm back: the sheet stayed at 0 and rudder input was lost.
     */
    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/alekiponi/alekiships/common/entity/vehicle/AbstractAlekiBoatEntity;tickControlBoat()V"))
    private boolean firmacivport$controlOwnedBoat(AbstractAlekiBoatEntity<?> boat) {
        return !boat.level().isClientSide || boat.isControlledByLocalInstance()
                || boat.getControllingPassenger() instanceof Player pilot && pilot.isLocalPlayer();
    }

    @Inject(method = "tickFloatBoat", at = @At("HEAD"), cancellable = true)
    private void firmacivport$simulateOwnedBoat(CallbackInfo ci) {
        if (level().isClientSide && !isControlledByLocalInstance()) {
            setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/alekiponi/alekiships/common/entity/vehicle/AbstractAlekiBoatEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private boolean firmacivport$moveOwnedBoat(AbstractAlekiBoatEntity<?> boat, MoverType type, Vec3 movement) {
        return !boat.level().isClientSide || boat.isControlledByLocalInstance();
    }

    @WrapWithCondition(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/alekiponi/alekiships/common/entity/vehicle/AbstractAlekiBoatEntity;setYRot(F)V"))
    private boolean firmacivport$rotateOwnedBoat(AbstractAlekiBoatEntity<?> boat, float yaw) {
        return !boat.level().isClientSide || boat.isControlledByLocalInstance();
    }
}
