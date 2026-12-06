package dev.travelboy.firmacivport.util;

import com.alekiponi.alekiships.common.entity.vehicle.AbstractVehicle;
import dev.travelboy.firmacivport.util.BoatMaterial;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * Placeholder {@link BoatMaterial} for the kayak, which is not built from a wood type. Every getter returns
 * null, false or empty, so callers must not rely on it for railings, decks, entity types or serialization.
 */
public enum KayakMaterial implements BoatMaterial {
    KAYAK;

    @Override
    public Item getRailing() {
        return null;
    }

    @Override
    public Item getStrippedLog() {
        return null;
    }

    @Override
    public boolean withstandsLava() {
        return false;
    }

    @Override
    public BlockState getDeckBlock() {
        return null;
    }

    @Override
    public Optional<EntityType<? extends net.minecraft.world.entity.Entity>> getEntityType(BoatType boatType) {
        return Optional.empty();
    }

    @Override
    public String getSerializedName() {
        return null;
    }
}
