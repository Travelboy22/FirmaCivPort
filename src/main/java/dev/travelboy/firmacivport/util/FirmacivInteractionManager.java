package dev.travelboy.firmacivport.util;

import dev.travelboy.firmacivport.events.config.FirmacivConfig;
import net.dries007.tfc.util.InteractionManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Hooks vanilla boat items into TFC's {@link InteractionManager}. When the server config option
 * {@code disableVanillaBoatFunctionality} is on, using any item in the {@code minecraft:boats} tag fails,
 * so players use the mod's own boats instead. Called once from common setup in {@code Firmaciv}.
 */
public final class FirmacivInteractionManager {

    public static void init() {
        InteractionManager.register(Ingredient.of(ItemTags.BOATS), InteractionManager.Target.BOTH, ((stack, context) -> {
            if (FirmacivConfig.SERVER.disableVanillaBoatFunctionality.get()) {
                return InteractionResult.FAIL;
            }
            return stack.useOn(context);
        }));
    }
}