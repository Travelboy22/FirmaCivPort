package dev.travelboy.firmacivport.common.entity;

import com.alekiponi.alekiships.common.AlekiShipsRegistries;
import com.alekiponi.alekiships.common.compartment.*;
import dev.travelboy.firmacivport.common.entity.compartment.*;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Registers how the port's TFC storage compartments (chest, barrel, large vessel) are placed on alekiships boats,
 * via alekiships' compartment placeable serializer registry, and exposes their item and fluid handlers as NeoForge
 * entity capabilities so hoppers and pipes can reach them. Both are hooked up from the {@code Firmaciv} constructor.
 */
public final class FirmacivCompartments {
    public static final DeferredRegister<CompartmentPlaceableSerializer<?>> SERIALIZERS = DeferredRegister.create(AlekiShipsRegistries.COMPARTMENT_PLACEABLE_SERIALIZER, "firmacivport");
    static {
        var chest = new DirectCompartmentPlaceable<>(DirectCompartmentType.of(FirmacivEntities.TFC_CHEST_COMPARTMENT_ENTITY, TFCChestCompartmentEntity::new));
        var barrel = new DirectCompartmentPlaceable<>(DirectCompartmentType.of(FirmacivEntities.TFC_BARREL_COMPARTMENT_ENTITY, TFCBarrelCompartmentEntity::new));
        var vessel = new DirectCompartmentPlaceable<>(DirectCompartmentType.of(FirmacivEntities.LARGE_VESSEL_COMPARTMENT_ENTITY, LargeVesselCompartmentEntity::new));
        SERIALIZERS.register("chest", chest::getSerializer);
        SERIALIZERS.register("barrel", barrel::getSerializer);
        SERIALIZERS.register("large_vessel", vessel::getSerializer);
    }
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, FirmacivEntities.TFC_BARREL_COMPARTMENT_ENTITY.get(), TFCBarrelCompartmentEntity::getItemHandler);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, FirmacivEntities.TFC_BARREL_COMPARTMENT_ENTITY.get(), TFCBarrelCompartmentEntity::getFluidHandler);
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, FirmacivEntities.LARGE_VESSEL_COMPARTMENT_ENTITY.get(), LargeVesselCompartmentEntity::getItemHandler);
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, FirmacivEntities.TFC_CHEST_COMPARTMENT_ENTITY.get(), (entity, side) -> new net.neoforged.neoforge.items.wrapper.InvWrapper(entity));
    }
}
