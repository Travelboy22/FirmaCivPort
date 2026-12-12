package dev.travelboy.firmacivport.client.render.entity.compartment;

import com.alekiponi.alekiships.client.render.entity.vehicle.vehiclehelper.BlockCompartmentRenderer;
import com.alekiponi.alekiships.common.entity.vehicle.RowboatEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.travelboy.firmacivport.common.entity.compartment.LargeVesselCompartmentEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

/**
 * Renders a TFC large vessel stored in a boat compartment. In a rowboat the compartments sit on the seats, and the
 * open vessel's one pixel floor ends up below the seat plank, so the plank showed through the open top. When the
 * vessel is open in a rowboat this draws the floor's top face again just above the seat, inside the walls.
 */
public class LargeVesselCompartmentRenderer extends BlockCompartmentRenderer<LargeVesselCompartmentEntity> {

    /**
     * The open model's floor top is at 1/16; in a rowboat it is drawn again this much higher (block units, before
     * the compartment scale of 0.6875). The seat top is 0.3375 above the compartment, which is 0.49 unscaled.
     */
    private static final float RAISED_FLOOR = 7F / 16F;
    private static final float FLOOR_TOP = 1F / 16F;

    private final RandomSource random = RandomSource.create();

    public LargeVesselCompartmentRenderer(final EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderCompartmentContents(final LargeVesselCompartmentEntity compartmentEntity,
            final float partialTicks, final PoseStack poseStack, final MultiBufferSource bufferSource,
            final int packedLight) {
        super.renderCompartmentContents(compartmentEntity, partialTicks, poseStack, bufferSource, packedLight);

        if (compartmentEntity.isSealed() || !(compartmentEntity.getTrueVehicle() instanceof RowboatEntity)) return;

        final var state = compartmentEntity.getDisplayBlockState();
        final var model = this.blockRenderer.getBlockModel(state);
        final VertexConsumer consumer = bufferSource.getBuffer(Sheets.cutoutBlockSheet());
        poseStack.pushPose();
        poseStack.translate(0, RAISED_FLOOR, 0);
        for (final Direction side : new Direction[] {Direction.UP, null}) {
            this.random.setSeed(42L);
            for (final BakedQuad quad : model.getQuads(state, side, this.random)) {
                if (quad.getDirection() != Direction.UP || !isFloorTop(quad)) continue;
                consumer.putBulkData(poseStack.last(), quad, 1F, 1F, 1F, 1F, packedLight, OverlayTexture.NO_OVERLAY);
            }
        }
        poseStack.popPose();
    }

    /** True for the up face of the floor: all four corners at the floor's top height. */
    private static boolean isFloorTop(final BakedQuad quad) {
        final int[] vertices = quad.getVertices();
        final int stride = vertices.length / 4;
        for (int i = 0; i < 4; i++) {
            final float y = Float.intBitsToFloat(vertices[i * stride + 1]);
            if (Math.abs(y - FLOOR_TOP) > 1.0E-4F) return false;
        }
        return true;
    }
}
