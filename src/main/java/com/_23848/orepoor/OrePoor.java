package com._23848.orepoor;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.util.DebugBuffer;
import net.minecraft.util.profiling.jfr.event.ChunkGenerationEvent;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.OreVeinifier;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.util.DebuggingHelper;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.*;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(OrePoor.MODID)
public class OrePoor {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "orepoor";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public OrePoor(IEventBus modEventBus, ModContainer modContainer) {
        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);

        //NeoForge.EVENT_BUS.register(this);
    }

    // debug function to show the noisemap as stained glass in the sky
//    @SubscribeEvent
//    public void onServerStart(PlayerTickEvent.Post event) {
//        if (!event.getEntity().isCrouching()) {
//            return;
//        }
//
//        int initY = 200;
//        int chunk_size = 16;
//        int radius = 16;
//        long seed = 8464137128877105251L;
//
//        for (int x = -radius; x < radius; x++) {
//            for (int z = -radius; z < radius; z++) {
//                ChunkPos chunkPos = event.getEntity().chunkPosition();
//                BlockPos blockPos = new BlockPos(chunkPos.getBlockX(0) + x * chunk_size, initY, chunkPos.getBlockZ(0) + z * chunk_size);
//
//                int modifiedCount = Utils.getModifiedCount(seed, 10, blockPos, event.getEntity().level().dimension(), "test");
//                if (modifiedCount > 0) {
//                    Block DebugBlock;
//                    if (modifiedCount > 25) {
//                        DebugBlock = Blocks.WHITE_STAINED_GLASS;
//                    }
//                    else if (modifiedCount > 20) {
//                        DebugBlock = Blocks.PURPLE_STAINED_GLASS;
//                    }
//                    else if (modifiedCount > 15) {
//                        DebugBlock = Blocks.BLUE_STAINED_GLASS;
//                    }
//                    else if (modifiedCount > 10) {
//                        DebugBlock = Blocks.GREEN_STAINED_GLASS;
//                    }
//                    else if (modifiedCount > 5) {
//                        DebugBlock = Blocks.YELLOW_STAINED_GLASS;
//                    }
//                    else {
//                        DebugBlock = Blocks.RED_STAINED_GLASS;
//                    }
//                    for (int xMod = 0; xMod < chunk_size; xMod++) {
//                        for (int zMod = 0; zMod < chunk_size; zMod++) {
//                            for (int yMod = 0; yMod < modifiedCount; yMod++) {
//                                event.getEntity().level().setBlock(blockPos.offset(xMod, yMod, zMod), DebugBlock.defaultBlockState(), 0);
//                            }
//                        }
//                    }
//                }
//                else {
//                    for (int xMod = 0; xMod < chunk_size; xMod++) {
//                        for (int zMod = 0; zMod < chunk_size; zMod++) {
//                            event.getEntity().level().setBlock(blockPos.offset(xMod, -1, zMod), Blocks.BLACK_STAINED_GLASS.defaultBlockState(), 0);
//                        }
//                    }
//                }
//            }
//        }
//    }
}
