package dev.travelboy.firmacivport.util;

import com.alekiponi.alekiships.common.entity.vehicle.AbstractVehicle;
import dev.travelboy.firmacivport.util.BoatMaterial;
import dev.travelboy.firmacivport.common.block.CanoeComponentBlock;
import dev.travelboy.firmacivport.common.block.FirmacivBlocks;
import dev.travelboy.firmacivport.common.entity.FirmacivEntities;
import dev.travelboy.firmacivport.common.entity.vehicle.CanoeEntity;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.items.TFCItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * The 20 TFC wood types as boat and canoe materials. Each constant wraps a TFC {@link Wood} and supplies its
 * lumber (railing), stripped log and planks (deck), plus the per-wood canoe, rowboat and sloop entity types.
 * {@link #registerFrames()} runs in common setup and links each wood's planks to its wooden boat frame blocks
 * and its stripped log to its canoe component block.
 */
public enum TFCWood implements CanoeMaterial, BoatMaterial {
    ACACIA(Wood.ACACIA),
    ASH(Wood.ASH),
    ASPEN(Wood.ASPEN),
    BIRCH(Wood.BIRCH),
    BLACKWOOD(Wood.BLACKWOOD),
    CHESTNUT(Wood.CHESTNUT),
    DOUGLAS_FIR(Wood.DOUGLAS_FIR),
    HICKORY(Wood.HICKORY),
    KAPOK(Wood.KAPOK),
    MANGROVE(Wood.MANGROVE),
    MAPLE(Wood.MAPLE),
    OAK(Wood.OAK),
    PALM(Wood.PALM),
    PINE(Wood.PINE),
    ROSEWOOD(Wood.ROSEWOOD),
    SEQUOIA(Wood.SEQUOIA),
    SPRUCE(Wood.SPRUCE),
    SYCAMORE(Wood.SYCAMORE),
    WHITE_CEDAR(Wood.WHITE_CEDAR),
    WILLOW(Wood.WILLOW);

    public final Wood wood;

    TFCWood(final Wood wood) {
        this.wood = wood;
    }

    public static void registerFrames() {
        for (final TFCWood tfcWood : values()) {
            FirmacivBlocks.BOAT_FRAME_ANGLED.get()
                    .registerFrame(tfcWood.wood.getBlock(Wood.BlockType.PLANKS).get().asItem(),
                            FirmacivBlocks.WOODEN_BOAT_FRAME_ANGLED.get(tfcWood).get());
            FirmacivBlocks.BOAT_FRAME_FLAT.get()
                    .registerFrame(tfcWood.wood.getBlock(Wood.BlockType.PLANKS).get().asItem(),
                            FirmacivBlocks.WOODEN_BOAT_FRAME_FLAT.get(tfcWood).get());
            CanoeComponentBlock.registerCanoeComponent(
                    (RotatedPillarBlock) tfcWood.wood.getBlock(Wood.BlockType.STRIPPED_LOG).get(),
                    FirmacivBlocks.CANOE_COMPONENT_BLOCKS.get(tfcWood).get());
        }
    }

    @Override
    public String getSerializedName() {
        return this.wood.getSerializedName();
    }

    @Override
    public Item getRailing() {
        return TFCItems.LUMBER.get(this.wood).get();
    }

    @Override
    public Item getStrippedLog() {
        return this.wood.getBlock(Wood.BlockType.STRIPPED_LOG).get().asItem();
    }

    @Override
    public boolean withstandsLava() {
        return false;
    }

    @Override
    public BlockState getDeckBlock() {
        return this.wood.getBlock(Wood.BlockType.PLANKS).get().defaultBlockState();
    }

    @Override
    public Optional<EntityType<? extends CanoeEntity>> getCanoeType() {
        return Optional.of(FirmacivEntities.TFC_CANOES.get(this).get());
    }

    @Override
    public Optional<EntityType<? extends net.minecraft.world.entity.Entity>> getEntityType(final BoatType boatType) {
        return switch (boatType) {
            case ROWBOAT -> Optional.of(FirmacivEntities.TFC_ROWBOATS.get(this).get());
            case SLOOP -> Optional.of(FirmacivEntities.TFC_SLOOPS.get(this).get());
            case CONSTRUCTION_SLOOP -> Optional.of(FirmacivEntities.TFC_SLOOPS_UNDER_CONSTRUCTION.get(this).get());
        };
    }
}
