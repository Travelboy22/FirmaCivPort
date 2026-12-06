package dev.travelboy.firmacivport.common.entity.vehicle;

import com.alekiponi.alekiships.common.entity.vehicle.RowboatEntity;
import com.alekiponi.alekiships.common.entity.vehiclecapability.IAllowFallDamage;
import dev.travelboy.firmacivport.util.BoatMaterial;
import dev.travelboy.firmacivport.util.Helper;
import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;

/**
 * Per-wood TFC rowboat. Extends alekiships' {@link RowboatEntity}, switches it to the TFC wind model, picks the
 * {@code firmacivport:<wood>} rowboat variant, lets wind affect it, and drains the pilot's food while rowing.
 */
public class FirmacivRowboatEntity extends RowboatEntity implements IAllowFallDamage {

    protected final float HUNGER_FACTOR = 0.03F;

    public FirmacivRowboatEntity(final EntityType<? extends FirmacivRowboatEntity> entityType, final Level level,
            final BoatMaterial boatMaterial) {
        super(entityType, level);
        this.windModel = dev.travelboy.firmacivport.util.TFCWindModel.INSTANCE;
        this.setVariant(level.registryAccess().registryOrThrow(com.alekiponi.alekiships.common.AlekiShipsRegistries.ROWBOAT_VARIANT)
            .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(com.alekiponi.alekiships.common.AlekiShipsRegistries.ROWBOAT_VARIANT,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("firmacivport", boatMaterial.getSerializedName()))));
    }

    @Override
    public void tick(){
        super.tick();
        Helper.causeExhaustionWhilePaddlingRowing(this, HUNGER_FACTOR);
    }

    @Override
    public boolean windShouldAffect(){
        return true;
    }
}