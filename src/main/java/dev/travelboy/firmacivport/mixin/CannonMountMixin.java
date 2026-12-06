package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.CannonEntity;
import com.alekiponi.alekiships.common.entity.compartment.AbstractCompartmentEntity;
import com.alekiponi.alekiships.common.entity.compartment.EmptyCompartmentEntity;
import com.alekiponi.alekiships.common.entity.vehiclecapability.ICannonable;
import com.alekiponi.alekiships.common.entity.vehiclehelper.VehiclePart;
import dev.travelboy.firmacivport.Firmaciv;
import dev.travelboy.firmacivport.common.entity.FirmacivEntities;
import dev.travelboy.firmacivport.common.item.FirmacivCannonItem;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets FirmaCiv's cannon be mounted on a ship's cannon slot.
 * <p>
 * In aleki's Nifty Ships 2.0 a cannon slot only reacts to the alekiships cannon item and always spawns the
 * alekiships cannon entity. FirmaCiv replaces that item's recipe with its own cannon (loaded with gunpowder,
 * paper wadding and a cannonball), so without this a player's cannon could only be placed loose in the world.
 * This mirrors the alekiships branch, but spawns {@link FirmacivEntities#FIRMACIV_CANNON_ENTITY}.
 */
@Mixin(value = EmptyCompartmentEntity.class, remap = false)
public abstract class CannonMountMixin extends AbstractCompartmentEntity {
    @Shadow protected boolean canAddCannons;

    protected CannonMountMixin(EntityType<? extends AbstractCompartmentEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void firmacivport$mountCannon(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        final ItemStack heldStack = player.getItemInHand(hand);
        if (!(heldStack.getItem() instanceof FirmacivCannonItem)) return;
        final EmptyCompartmentEntity self = (EmptyCompartmentEntity) (Object) this;
        if (!self.canAddNonPlayers() || self.canAddOnlyBLocks() || !(getRootVehicle() instanceof ICannonable)
                || !(getVehicle() instanceof VehiclePart) || !canAddCannons || !getPassengers().isEmpty()) return;

        if (!level().isClientSide()) {
            final CannonEntity cannon = FirmacivEntities.FIRMACIV_CANNON_ENTITY.get().create(level());
            if (cannon == null) return;
            cannon.moveTo(position());
            cannon.setYRot(getYRot() - 180);
            level().addFreshEntity(cannon);
            if (!cannon.startRiding(this)) {
                Firmaciv.LOGGER.error("New cannon {} unable to ride compartment {}", cannon, this);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(heldStack.getItem()));
        if (!player.hasInfiniteMaterials()) heldStack.shrink(1);
        cir.setReturnValue(InteractionResult.sidedSuccess(level().isClientSide()));
    }
}
