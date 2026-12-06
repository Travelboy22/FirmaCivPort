package dev.travelboy.firmacivport.util;

import dev.travelboy.firmacivport.common.item.AbstractNavItem;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.dries007.tfc.common.blocks.wood.Wood;


import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.neoforge.server.command.EnumArgument;

import java.util.Objects;

/**
 * Builds the {@code /firmacivport navigation <pos> <type>} subcommand (permission level 2). It prints the
 * reading a navigation item of the given {@link AbstractNavItem.NavType} would give at {@code pos} to the
 * executing player, so it must be run by a player.
 */
public class NavigationCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("navigation")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("type", EnumArgument.enumArgument(AbstractNavItem.NavType.class))
                                .executes(context -> AbstractNavItem.outputCoordinate(BlockPosArgument.getBlockPos(context, "pos").getCenter(), Objects.requireNonNull(context.getSource().getPlayer()), context.getArgument("type", AbstractNavItem.NavType.class)))
                        )
                );
    }

}
