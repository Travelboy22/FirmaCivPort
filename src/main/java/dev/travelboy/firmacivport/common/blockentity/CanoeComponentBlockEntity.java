package dev.travelboy.firmacivport.common.blockentity;

import dev.travelboy.firmacivport.common.block.CanoeComponentBlock;
import net.dries007.tfc.common.blockentities.TFCBlockEntity;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import static dev.travelboy.firmacivport.common.block.CanoeComponentBlock.CANOE_CARVED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

/**
 * Burn timer for a {@link CanoeComponentBlock}. {@link #light()} (called from the TFC {@code StartFireEvent}
 * handler on a stage 11 piece) moves the block to stage 12, records the TFC calendar tick and spreads the fire to
 * adjacent stage 11 pieces on the same axis. After TFC's pit kiln duration ({@code pitKilnTicks}) the piece becomes
 * stage 13 and a canoe spawn is attempted. {@code isLit} and {@code litTick} are saved to NBT.
 */
public class CanoeComponentBlockEntity extends TFCBlockEntity {
    private long litTick;
    private boolean isLit;

    public CanoeComponentBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(FirmacivBlockEntities.CANOE_COMPONENT_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CanoeComponentBlockEntity canoeBlock) {

        if (canoeBlock.isLit) {
            long remainingTicks = (long) TFCConfig.SERVER.pitKilnTicks.get() - (Calendars.SERVER.getTicks() - canoeBlock.litTick);

            if (remainingTicks <= 0L) {

                BlockState newState = state.setValue(CANOE_CARVED, 13);
                level.setBlock(pos, newState, 3);
                CanoeComponentBlock.trySpawnCanoe(level, pos, (CanoeComponentBlock) state.getBlock());
                canoeBlock.isLit = false;
            }
        }

    }

    public void light() {

        if (this.isLit) {
            return;
        }

        this.isLit = true;
        this.litTick = Calendars.SERVER.getTicks();
        this.setChanged();
        BlockState newState = this.getBlockState().setValue(CANOE_CARVED, 12);
        level.setBlock(this.getBlockPos(), newState, 3);

        BlockPos pPos = this.getBlockPos();
        Level pLevel = this.getLevel();

        Direction.Axis axis = pLevel.getBlockState(pPos).getValue(AXIS);

        BlockPos blockPos1 = pPos.relative(axis, 1);
        BlockPos blockPos2 = pPos.relative(axis, -1);

        if (pLevel.getBlockEntity(blockPos1) instanceof CanoeComponentBlockEntity) {
            if (pLevel.getBlockState(blockPos1).getValue(CANOE_CARVED) == 11) {
                ((CanoeComponentBlockEntity) pLevel.getBlockEntity(blockPos1)).light();
            }
        }
        if (pLevel.getBlockEntity(blockPos2) instanceof CanoeComponentBlockEntity) {
            if (pLevel.getBlockState(blockPos2).getValue(CANOE_CARVED) == 11) {
                ((CanoeComponentBlockEntity) pLevel.getBlockEntity(blockPos2)).light();
            }
        }
    }

    public void loadAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        this.isLit = nbt.getBoolean("isLit");
        this.litTick = nbt.getLong("litTick");
        super.loadAdditional(nbt, registries);
    }

    public void saveAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        nbt.putBoolean("isLit", this.isLit);
        nbt.putLong("litTick", this.litTick);
        super.saveAdditional(nbt, registries);
    }

    public long getTicksLeft() {
        assert this.level != null;

        return this.litTick + (long) TFCConfig.SERVER.pitKilnTicks.get() - Calendars.get(this.level).getTicks();
    }
}
