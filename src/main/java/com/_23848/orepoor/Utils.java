package com._23848.orepoor;

import dev.worldgen.lithostitched.worldgen.feature.config.OreConfig;
import mekanism.common.world.ResizableOreFeatureConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.OptionalInt;
import java.util.Set;

public class Utils {
    // TODO: Some of this might be cacheable in the feature for performance?
    /// Returns null if the feature is not an ore feature.
    private static Iterable<BlockState> getBlocksInOreFeature(Holder<ConfiguredFeature<?, ?>> feature) {
        FeatureConfiguration config = feature.value().config();
        // minecraft:ore
        if (config instanceof OreConfiguration oreConfiguration) {
            return oreConfiguration.targetStates.stream().map((targetBlockState -> targetBlockState.state)).toList();
        }
        // lithostitched:ore
        if (ModList.get().isLoaded("lithostitched")) {
            if (config instanceof OreConfig oreConfig) {
                // Not perfect; assumes fixed seed and origin for random / position-dependent BlockStateProviders, so it could miss some blocks.
                return oreConfig.targets().stream().map((target -> target.stateProvider().getState(RandomSource.create(1), new BlockPos(0, 0, 0)))).toList();
            }
        }
        // mekanism:ore
        if (ModList.get().isLoaded("mekanism")) {
            if (config instanceof ResizableOreFeatureConfig resizableOreFeatureConfig) {
                return resizableOreFeatureConfig.targetStates().stream().map((targetBlockState -> targetBlockState.state)).toList();
            }
        }
        return null;
    }
    public static long getWorldSpecificSeed(WorldGenLevel level, int featureSeed) {
        return level.getSeed() + featureSeed;
    }
    public static @NotNull OptionalInt getSeedOfFeature(Holder<ConfiguredFeature<?, ?>> feature) {
        // generate seed from list of blocks
        Iterable<BlockState> blockList = getBlocksInOreFeature(feature);
        if (blockList != null) {
            int total = 0;
            Set<Block> seen = new HashSet<>();
            boolean valid = false;
            for (BlockState state : blockList) {
                Block block = state.getBlock();
                // filter duplicates
                boolean isNew = seen.add(block);
                if (!isNew) continue;

                // check to make sure the ore placer actually places ores
                if (!valid && Config.AFFECT_NON_ORES.getAsBoolean() || state.is(Tags.Blocks.ORES)) {
                    valid = true;
                }
                // seed is based on sum of hashes of the individual blocks; using the sum means order does not matter
                total += BuiltInRegistries.BLOCK.getKey(block).hashCode();
            }
            if (valid) {
                return OptionalInt.of(total);
            }
        }
        return OptionalInt.empty();
    }
    public static int getModifiedCount(long noiseSeed, int baseCount, BlockPos pos, ResourceKey<Level> dimension, String featureNameDebug) {
        double multiplier = getMultiplier(noiseSeed, pos, dimension);

        int countAfter = (int) (baseCount * multiplier);
        // convert fractional component into percentage chance
        // the randomness here isn't very good, but this doesn't really matter anyway
        if (new LegacyRandomSource(pos.asLong()).nextDouble() < baseCount * multiplier - countAfter) {
            countAfter++;
        }

        //OrePoor.LOGGER.info("{} count {} -> {} (multiplier {}, seed {})", featureNameDebug, baseCount, countAfter, multiplier, noiseSeed);

        return countAfter;
    }
    public static double getMultiplier(long noiseSeed, BlockPos pos, ResourceKey<Level> dimension) {
        // distribution of SimplexNoise values, tested on a 1000x1000 square grid: [573, 448, 399, 1207, 2103, 3326, 3976, 4086, 4169, 4232, 4388, 4533, 4724, 4942, 5193, 5887, 7259, 9153, 12653, 13650, 13214, 13209, 13469, 13161, 13738, 14040, 13355, 13565, 13842, 14149, 13917, 13321, 13156, 12982, 12822, 13384, 12867, 12976, 12693, 12954, 12983, 13386, 13411, 13828, 13461, 13335, 13150, 12746, 13160, 12834, 13637, 12782, 13460, 13223, 14026, 13865, 13901, 13620, 13922, 13479, 13247, 12946, 13220, 13016, 13327, 12920, 12694, 12816, 13113, 13105, 13409, 13001, 13229, 13071, 13847, 13371, 13435, 13987, 13520, 13421, 14017, 12557, 9759, 8394, 6660, 5771, 5521, 5197, 4864, 4733, 4537, 4428, 4385, 4245, 3515, 2420, 1008, 392, 414, 564]
        // note that this is non-uniform towards the edges of the range

        double noise_size;
        if (dimension == Level.NETHER) {
            noise_size = Config.NOISE_SIZE_NETHER.getAsDouble();
        }
        else if (dimension == Level.END) {
            noise_size = Config.NOISE_SIZE_END.getAsDouble();
        }
        else {
            noise_size = Config.NOISE_SIZE_OVERWORLD.getAsDouble();
        }
        noise_size = 1 / noise_size / 16.0; // from testing, a square of noise_size chunks should contain approximately 1 high region and 1 low region

        //double multiplier = ((pos.getX() % (1 / noise_size)) * noise_size * 2 - 1) * 0.75;
        double multiplier = new SimplexNoise(new SingleThreadedRandomSource(noiseSeed)).getValue(pos.getX() * noise_size, pos.getZ() * noise_size); // This seems inefficient given each seed will be used multiple times; maybe the SimplexNoise could be cached?
        multiplier /= 0.75; // this makes most of the noise range look uniformly distributed, at the cost of making the edges go past ±1; this makes the below math much simpler
        double deadzone = Config.DEADZONE.getAsDouble(); // the percentage of the noise range where count = 0; with the above scaling, this is also approximately the portion of the world where this is the case

        // the final multiplier is calibrated to be 1 on average, assuming noise is uniformly distributed (it isn't, but the above scaling makes it work for most sane deadzone values)
        // when deadzone > 0, the max function artificially raises the average; when deadzone < 0, this isn't the case, so a separate function is used to make the math work
        if (deadzone >= 0) {
            multiplier = Math.max(0, (multiplier + (1 - 2 * deadzone)) / Math.pow(1 - deadzone, 2));
        }
        else {
            multiplier = Math.max(0, multiplier / (1 - 2 * deadzone) + 1);
        }

        multiplier *= Config.GLOBAL_MULTIPLIER.getAsDouble();

        return multiplier;
    }
}
