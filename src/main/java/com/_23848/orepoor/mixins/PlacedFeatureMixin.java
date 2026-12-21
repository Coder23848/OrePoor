package com._23848.orepoor.mixins;

import com._23848.orepoor.Utils;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RepeatingPlacement;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Mixin(PlacedFeature.class)
abstract class PlacedFeatureMixin {
    @Shadow
    @Final
    private List<PlacementModifier> placement;

    @Shadow
    @Final
    private Holder<ConfiguredFeature<?, ?>> feature;

    @ModifyVariable(method = "placeWithContext", at = @At(value = "STORE"), ordinal = 0)
    private Stream<BlockPos> nonCountOreOverride(Stream<BlockPos> blockPosStream, @Local(argsOnly = true) PlacementContext context) {
        if (placement.stream().anyMatch((placementModifier -> placementModifier instanceof RepeatingPlacement))) {
            return blockPosStream;
        }

        OptionalInt seed = Utils.getSeedOfFeature(feature);
        if (seed.isPresent()) {
            blockPosStream = blockPosStream.flatMap((BlockPos pos) -> orePoor$modifiedCountPlacement(context, seed.getAsInt(), 1, pos));
        }

        return blockPosStream;
    }

    @ModifyArg(method = "placeWithContext", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;flatMap(Ljava/util/function/Function;)Ljava/util/stream/Stream;"))
    private Function<BlockPos, Stream<BlockPos>> placementOverride(Function<BlockPos, Stream<BlockPos>> mapper, @Local PlacementModifier placementModifier, @Local(argsOnly = true) PlacementContext context, @Local(argsOnly = true) RandomSource source) {
        if (placementModifier instanceof RepeatingPlacement repeatingPlacement) {
            OptionalInt seed = Utils.getSeedOfFeature(feature);
            if (seed.isPresent()) {
                return (BlockPos pos) -> orePoor$modifiedCountPlacement(context, seed.getAsInt(), repeatingPlacement.count(source, pos), pos);
            }
        }

        return mapper;
    }

    @Unique
    private @NotNull Stream<BlockPos> orePoor$modifiedCountPlacement(PlacementContext context, int featureSeed, int baseCount, BlockPos pos) {
        long noiseSeed = Utils.getWorldSpecificSeed(context.getLevel(), featureSeed);
        int countAfter = Utils.getModifiedCount(noiseSeed, baseCount, pos, context.getLevel().getLevel().dimension(), feature.getRegisteredName());

        if (countAfter <= 0) {
            return Stream.empty();
        }
        return IntStream.range(0, countAfter).mapToObj(integer -> pos);
    }
}
