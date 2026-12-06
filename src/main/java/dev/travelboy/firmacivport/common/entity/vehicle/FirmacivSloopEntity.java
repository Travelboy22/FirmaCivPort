package dev.travelboy.firmacivport.common.entity.vehicle;

import com.alekiponi.alekiships.common.entity.vehicle.SloopEntity;
import com.alekiponi.alekiships.common.entity.vehiclecapability.IAllowFallDamage;
import dev.travelboy.firmacivport.util.BoatMaterial;
import dev.travelboy.firmacivport.util.Helper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Per-wood TFC sloop. Extends alekiships' {@link SloopEntity}, switches it to the TFC wind model, picks the
 * {@code firmacivport:<wood>} sloop variant, and drains the pilot's food while moving under control.
 */
public class FirmacivSloopEntity extends SloopEntity implements IAllowFallDamage {

    protected final float HUNGER_FACTOR = 0.04F;
    public FirmacivSloopEntity(final EntityType<? extends FirmacivSloopEntity> entityType, final Level level,
            final BoatMaterial boatMaterial) {
        super(entityType, level);
        this.windModel = dev.travelboy.firmacivport.util.TFCWindModel.INSTANCE;
        this.setVariant(level.registryAccess().registryOrThrow(com.alekiponi.alekiships.common.AlekiShipsRegistries.SLOOP_VARIANT)
            .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(com.alekiponi.alekiships.common.AlekiShipsRegistries.SLOOP_VARIANT,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("firmacivport", boatMaterial.getSerializedName()))));
    }

    @Override
    public void tick(){
        super.tick();
        Helper.causeExhaustionWhilePaddlingRowing(this, HUNGER_FACTOR);
    }
}