package dev.travelboy.firmacivport.common.entity.vehicle;

import com.alekiponi.alekiships.common.AlekiShipsRegistries;
import com.alekiponi.alekiships.common.entity.vehicle.AbstractAlekiBoatEntity;
import com.alekiponi.alekiships.common.entity.vehicle.RowboatVariant;
import com.alekiponi.alekiships.common.entity.vehicle.RowboatVariants;
import com.alekiponi.alekiships.network.AlekiShipsEntityDataSerializers;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.resources.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Common base for the port's paddled boats (dugout canoe and kayak). Extends alekiships'
 * {@link AbstractAlekiBoatEntity}, uses the TFC wind model, and stores a synced rowboat variant looked up as
 * {@code firmacivport:<material>} in alekiships' rowboat variant registry (data driven, under
 * {@code data/firmacivport/alekiships/boat_variant/rowboat}).
 */
public abstract class FirmacivPaddledBoatEntity extends AbstractAlekiBoatEntity<RowboatVariant> {
    private static final EntityDataAccessor<Holder<RowboatVariant>> VARIANT = SynchedEntityData.defineId(FirmacivPaddledBoatEntity.class, AlekiShipsEntityDataSerializers.ROWBOAT_VARIANT);

    protected FirmacivPaddledBoatEntity(EntityType<? extends FirmacivPaddledBoatEntity> type, Level level, String material) {
        super(type, level);
        this.windModel = dev.travelboy.firmacivport.util.TFCWindModel.INSTANCE;
        setVariant(level.registryAccess().registryOrThrow(AlekiShipsRegistries.ROWBOAT_VARIANT)
            .getHolderOrThrow(ResourceKey.create(AlekiShipsRegistries.ROWBOAT_VARIANT, ResourceLocation.fromNamespaceAndPath("firmacivport", material))));
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, registryAccess().registryOrThrow(AlekiShipsRegistries.ROWBOAT_VARIANT).getHolderOrThrow(RowboatVariants.DEFAULT));
    }
    @Override public Holder<RowboatVariant> getVariant() { return entityData.get(VARIANT); }
    @Override public void setVariant(Holder<RowboatVariant> variant) { entityData.set(VARIANT, variant); }
    @Override protected void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); RowboatVariant.save(tag, getVariant()); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); RowboatVariant.load(tag, registryAccess(), this::setVariant); }
}
