package dev.travelboy.firmacivport.common.block;

import com.alekiponi.alekiships.common.block.AngledBoatFrameBlock;
import dev.travelboy.firmacivport.events.config.FirmacivConfig;
import dev.travelboy.firmacivport.util.FirmacivTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import java.util.*;

/**
 * Empty angled watercraft frame. Extends alekiships {@link AngledBoatFrameBlock} but replaces its data map lookup
 * with a plain item to block map filled by {@code TFCWood.registerFrames()}: using TFC planks on it swaps in the
 * matching {@link FirmacivAngledWoodenBoatFrameBlock}. When the server config wood restriction is on, only items
 * tagged as hard wood are accepted.
 */
public class FirmacivAngledBoatFrameBlock extends AngledBoatFrameBlock {
    // Planks item to wooden frame block; filled once during common setup, keyed by item identity.
    private final Map<Item, Block> frames = new IdentityHashMap<>();
    public FirmacivAngledBoatFrameBlock(Properties properties) { super(properties); }
    public void registerFrame(Item item, Block frame) { frames.put(item, frame); }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (FirmacivConfig.SERVER.shipWoodRestriction.get() && !stack.is(FirmacivTags.Items.HARD_WOOD)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        Block frame = frames.get(stack.getItem());
        if (frame == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, frame.withPropertiesOf(state));
            if (!player.hasInfiniteMaterials()) stack.shrink(1);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
