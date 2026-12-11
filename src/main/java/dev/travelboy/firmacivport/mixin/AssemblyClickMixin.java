package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.block.AbstractHullSideBlock;
import com.alekiponi.alekiships.common.block.FrameBlock;
import com.alekiponi.alekiships.events.ForgeEventHandler;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the "sneak and use with an empty hand to assemble a hull" check on ship blocks only.
 * <p>
 * aleki's Nifty Ships runs its hull assembly check for a sneak right-click with an empty main hand on any block,
 * sends "hull not finished" when nothing matches, and always cancels the click. That broke every other
 * sneak-click in TerraFirmaCraft, such as taking a pot off a fire pit. The check now only runs on blocks that can
 * be part of a hull: shipwright's scaffolding (any {@link FrameBlock}) and oarlocks and cleats
 * ({@link AbstractHullSideBlock}). Any other block gets the click as normal.
 */
@Mixin(value = ForgeEventHandler.class, remap = false)
public abstract class AssemblyClickMixin {
    @Inject(method = "onBlockClick", at = @At("HEAD"), cancellable = true)
    private static void firmacivport$onlyShipBlocks(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        final Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if (!(block instanceof FrameBlock) && !(block instanceof AbstractHullSideBlock)) {
            ci.cancel();
        }
    }
}
