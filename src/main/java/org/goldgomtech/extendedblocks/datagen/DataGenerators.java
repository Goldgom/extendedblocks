package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.goldgomtech.extendedblocks.Extendedblocks;

/**
 * 数据生成事件处理器
 * 用于自动生成模型、配方等游戏数据
 * 运行时资源包生成由 RuntimeResourcePackGenerator 处理
 */
@Mod.EventBusSubscriber(modid = Extendedblocks.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        
        // 添加数据生成器 - 这些用于开发时生成到 src/generated/resources
        generator.addProvider(event.includeServer(), new ExtendedBlocksRecipeProvider(packOutput));
        generator.addProvider(event.includeServer(), new ExtendedBlocksLootTableProvider(packOutput));
        generator.addProvider(event.includeClient(), new ExtendedBlocksBlockStateProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ExtendedBlocksItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new ExtendedBlocksLanguageProvider(packOutput, "zh_cn"));
        generator.addProvider(event.includeClient(), new ExtendedBlocksLanguageProvider(packOutput, "en_us"));
    }
}
