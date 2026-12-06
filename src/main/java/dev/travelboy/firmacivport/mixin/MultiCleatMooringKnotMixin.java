package dev.travelboy.firmacivport.mixin;

import com.alekiponi.alekiships.common.entity.vehiclecapability.IHaveMultipleCleats;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets a boat moored to a fence actually be held by the lead.
 * <p>
 * The cleat code in aleki's Nifty Ships pulls the boat toward its lead holder only when that holder is a
 * {@code HangingEntity}, which the fence knot was in 1.20. In 1.21 {@code LeashFenceKnotEntity} extends
 * {@link BlockAttachedEntity} instead, so the check never matched: wind drift carried the boat away until the
 * lead passed vanilla's 10 block limit and snapped, usually within a minute and often across a save.
 * Any block-attached holder (the fence knot, and hanging entities as before) now counts.
 */
@Mixin(value = IHaveMultipleCleats.class, remap = false)
public interface MultiCleatMooringKnotMixin {
    @WrapOperation(method = "tickCleatInput", at = @At(value = "CONSTANT",
            args = "classValue=net/minecraft/world/entity/decoration/HangingEntity"))
    private boolean firmacivport$isMooringPost(Object holder, Operation<Boolean> original) {
        return holder instanceof BlockAttachedEntity || original.call(holder);
    }
}
