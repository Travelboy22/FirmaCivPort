package dev.travelboy.firmacivport.test;

import dev.travelboy.firmacivport.common.block.FirmacivBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Checks {@code AssemblyClickMixin}: a sneaking, empty-handed right-click is left alone on ordinary blocks (so TFC can
 * use it, for example to take a pot off a fire pit) and still handled by the hull assembly check on shipwright's scaffolding.
 */
@GameTestHolder("firmacivport")
@PrefixGameTestTemplate(false)
public final class AssemblyClickTests {

    private static boolean sneakClickCancelled(GameTestHelper helper, BlockState state) {
        final BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.getLevel().setBlockAndUpdate(pos, state);
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, pos, hit).isCanceled();
    }

    // Stone: no mod handles this click, so a cancel could only come from the hull assembly check.
    @GameTest(template = "empty")
    public static void sneakClickOnOtherBlocksIsNotTaken(GameTestHelper helper) {
        helper.assertFalse(sneakClickCancelled(helper, Blocks.STONE.defaultBlockState()),
                "Sneak-clicking an ordinary block with an empty hand was cancelled by the hull assembly check");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sneakClickOnScaffoldingStillAssembles(GameTestHelper helper) {
        helper.assertTrue(sneakClickCancelled(helper, FirmacivBlocks.BOAT_FRAME_ANGLED.get().defaultBlockState()),
                "Sneak-clicking shipwright's scaffolding no longer runs the hull assembly check");
        helper.succeed();
    }
}
