package com._23848.orepoor;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.Arrays;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = OrePoor.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = OrePoor.MODID, value = Dist.CLIENT)
public class OrePoorClient {
    public OrePoorClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // get distribution of values for noise function
//        SimplexNoise noise = new SimplexNoise(new SingleThreadedRandomSource(1));
//        int bucket_count = 100;
//        int[] buckets = new int[bucket_count];
//        //double[] vals = new double[1000*1000];
//        for (int x = 0; x < 1000; x++) {
//            for (int y = 0; y < 1000; y++) {
//                double val = noise.getValue((double) x / (100), (double) y / (100));
//                OrePoor.LOGGER.info("{} done, val={}", x / 1000.0, val);
//                //vals[x*1000+y] = val;
//                buckets[(int) ((val + 1) / 2 * bucket_count)]++;
//            }
//        }
//        OrePoor.LOGGER.info(Arrays.toString(buckets));
//        throw new RuntimeException();
    }
}
