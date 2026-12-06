package dev.travelboy.firmacivport.client.render.entity.compartment;

import com.alekiponi.alekiships.client.render.entity.vehicle.vehiclehelper.ChestCompartmentRenderer;
import dev.travelboy.firmacivport.common.entity.compartment.TFCChestCompartmentEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.model.Material;

/**
 * Renders a TFC wooden chest in a boat compartment. Reuses the alekiships
 * {@link ChestCompartmentRenderer} and only swaps the chest sheet material for the per wood
 * texture supplied by {@link TFCChestCompartmentEntity#getTextureLocation()}.
 */
public class TFCChestCompartmentRenderer extends ChestCompartmentRenderer<TFCChestCompartmentEntity> {

    public TFCChestCompartmentRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(final TFCChestCompartmentEntity compartmentEntity) {
        return new Material(Sheets.CHEST_SHEET, compartmentEntity.getTextureLocation());
    }
}