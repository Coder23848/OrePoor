package com._23848.orepoor;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.OptionalInt;

public class OrePoorCommands {
    // debug commands
    public static final DynamicCommandExceptionType ERROR_NOT_AN_ORE = new DynamicCommandExceptionType(feature -> Component.translatable("orepoor.commands.failure.not_ore", feature));
    @SubscribeEvent // on the game event bus
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("orepoor")
                        .then(Commands.literal("query")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("feature", ResourceKeyArgument.key(Registries.CONFIGURED_FEATURE))
                                                .requires(context -> context.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                                .executes(context -> queryCommand(context, BlockPosArgument.getBlockPos(context, "pos")))
                                        )
                                )
                                .then(Commands.argument("feature", ResourceKeyArgument.key(Registries.CONFIGURED_FEATURE))
                                        .requires(context -> context.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                        .executes(context -> queryCommand(context, BlockPos.containing(context.getSource().getPosition())))
                                )
                        )
                        .then(Commands.literal("map")
                                .then(Commands.argument("radius", IntegerArgumentType.integer())
                                        .then(Commands.argument("height", IntegerArgumentType.integer())
                                                .then(Commands.argument("stepSize", IntegerArgumentType.integer())
                                                        .then(Commands.argument("baseCount", IntegerArgumentType.integer())
                                                                .then(Commands.argument("feature", ResourceKeyArgument.key(Registries.CONFIGURED_FEATURE))
                                                                        .requires(context -> context.hasPermission(Commands.LEVEL_GAMEMASTERS))
                                                                        .executes(OrePoorCommands::mapCommand)
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
        );
    }
    private static int queryCommand(CommandContext<CommandSourceStack> context, BlockPos pos) throws CommandSyntaxException {
        Holder<ConfiguredFeature<?, ?>> feature = ResourceKeyArgument.getConfiguredFeature(context, "feature");
        OptionalInt featureSeed = Utils.getSeedOfFeature(feature);
        if (featureSeed.isPresent()) {
            long noiseSeed = Utils.getWorldSpecificSeed(context.getSource().getLevel(), featureSeed.getAsInt());
            double multiplier = Utils.getMultiplier(noiseSeed, pos, context.getSource().getLevel().dimension());
            context.getSource().sendSuccess(() -> Component.translatable("orepoor.commands.query.success", feature.getRegisteredName(), multiplier), false);
            return Command.SINGLE_SUCCESS;
        } else {
            throw ERROR_NOT_AN_ORE.create(feature.getRegisteredName());
        }
    }
    private static int mapCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Holder<ConfiguredFeature<?, ?>> feature = ResourceKeyArgument.getConfiguredFeature(context, "feature");
        OptionalInt featureSeed = Utils.getSeedOfFeature(feature);
        if (featureSeed.isPresent()) {
            BlockPos pos = BlockPos.containing(context.getSource().getPosition());
            ServerLevel level = context.getSource().getLevel();
            int initY = IntegerArgumentType.getInteger(context, "height");
            int step_size = IntegerArgumentType.getInteger(context, "stepSize");
            int baseCount = IntegerArgumentType.getInteger(context, "baseCount");
            int radius = IntegerArgumentType.getInteger(context, "radius");
            long seed = Utils.getWorldSpecificSeed(level, featureSeed.getAsInt());

            // align to grid
            int centerX = (pos.getX() / step_size) * step_size;
            int centerZ = (pos.getZ() / step_size) * step_size;

            for (int x = -radius; x < radius; x++) {
                for (int z = -radius; z < radius; z++) {
                    BlockPos blockPos = new BlockPos(centerX + x * step_size, initY, centerZ + z * step_size);

                    int modifiedCount = Utils.getModifiedCount(seed, baseCount, blockPos, level.dimension(), feature.getRegisteredName());
                    Block DebugBlock;
                    if (modifiedCount > baseCount * 5 / 2) {
                        DebugBlock = Blocks.WHITE_STAINED_GLASS;
                    }
                    else if (modifiedCount > baseCount * 2) {
                        DebugBlock = Blocks.PURPLE_STAINED_GLASS;
                    }
                    else if (modifiedCount > baseCount * 3 / 2) {
                        DebugBlock = Blocks.BLUE_STAINED_GLASS;
                    }
                    else if (modifiedCount > baseCount) {
                        DebugBlock = Blocks.GREEN_STAINED_GLASS;
                    }
                    else if (modifiedCount > baseCount / 2) {
                        DebugBlock = Blocks.YELLOW_STAINED_GLASS;
                    }
                    else if (modifiedCount > 0) {
                        DebugBlock = Blocks.RED_STAINED_GLASS;
                    }
                    else {
                        DebugBlock = Blocks.BLACK_STAINED_GLASS;
                    }
                    for (int xMod = 0; xMod < step_size; xMod++) {
                        for (int zMod = 0; zMod < step_size; zMod++) {
                            BlockPos newPos = blockPos.offset(xMod, modifiedCount, zMod);
                            level.setBlock(newPos, DebugBlock.defaultBlockState(), 2);
                            //OrePoor.LOGGER.info("placed block at {}", newPos);
                        }
                    }
                }
            }

            context.getSource().sendSuccess(() -> Component.translatable("orepoor.commands.map.success", feature.getRegisteredName()), false);
            return Command.SINGLE_SUCCESS;
        } else {
            throw ERROR_NOT_AN_ORE.create(feature.getRegisteredName());
        }
    }
}
