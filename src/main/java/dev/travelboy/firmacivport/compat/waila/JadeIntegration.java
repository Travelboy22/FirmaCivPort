package dev.travelboy.firmacivport.compat.waila;

import com.alekiponi.alekiships.compat.waila.compartment.BlockCompartmentProvider;
import dev.travelboy.firmacivport.common.entity.compartment.LargeVesselCompartmentEntity;
import dev.travelboy.firmacivport.common.entity.compartment.TFCBarrelCompartmentEntity;
import dev.travelboy.firmacivport.common.entity.compartment.TFCChestCompartmentEntity;
import dev.travelboy.firmacivport.compat.waila.compartment.BarrelCompartmentProvider;
import dev.travelboy.firmacivport.compat.waila.compartment.TFCChestCompartmentProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class JadeIntegration implements IWailaPlugin {

    @Override
    public void registerClient(final IWailaClientRegistration registry) {
        registry.registerEntityComponent(BarrelCompartmentProvider.INSTANCE, TFCBarrelCompartmentEntity.class);

        registry.registerEntityComponent(TFCChestCompartmentProvider.INSTANCE, TFCChestCompartmentEntity.class);

        // Block compartments
        registry.registerEntityComponent(BlockCompartmentProvider.INSTANCE, TFCBarrelCompartmentEntity.class);
        registry.registerEntityComponent(BlockCompartmentProvider.INSTANCE, LargeVesselCompartmentEntity.class);
    }
}