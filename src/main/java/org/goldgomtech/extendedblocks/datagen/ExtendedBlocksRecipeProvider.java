package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Config;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

import java.util.function.Consumer;

/**
 * 自动生成配方文件
 */
public class ExtendedBlocksRecipeProvider extends RecipeProvider {
    
    public ExtendedBlocksRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }
    
    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        // 为所有动态注册的半砖和楼梯生成配方
        generateDynamicRecipes(consumer);
    }
    
    private void generateDynamicRecipes(Consumer<FinishedRecipe> consumer) {
        // 为所有注册的半砖和楼梯生成配方
        for (var entry : DynamicBlockRegistry.getAllSlabs().entrySet()) {
            String slabName = entry.getKey();
            String baseBlockName = slabName.replace("_slab_extended", "");
            
            // 获取基础方块
            Block baseBlock = getBaseBlock(baseBlockName);
            if (baseBlock == null) continue;
            
            RegistryObject<Item> slabItem = DynamicBlockRegistry.getAllSlabItems().get(slabName);
            if (slabItem != null) {
                // 半砖配方：3个基础方块 -> 6个半砖
                ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, slabItem.get(), 6)
                    .pattern("BBB")
                    .define('B', baseBlock)
                    .unlockedBy("has_" + baseBlockName, has(baseBlock))
                    .save(consumer, new ResourceLocation("extendedblocks", slabName));
            }
        }
        
        for (var entry : DynamicBlockRegistry.getAllStairs().entrySet()) {
            String stairName = entry.getKey();
            String baseBlockName = stairName.replace("_stairs_extended", "");
            
            // 获取基础方块
            Block baseBlock = getBaseBlock(baseBlockName);
            if (baseBlock == null) continue;
            
            RegistryObject<Item> stairItem = DynamicBlockRegistry.getAllStairItems().get(stairName);
            if (stairItem != null) {
                // 楼梯配方：6个基础方块 -> 4个楼梯
                ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, stairItem.get(), 4)
                    .pattern("B  ")
                    .pattern("BB ")
                    .pattern("BBB")
                    .define('B', baseBlock)
                    .unlockedBy("has_" + baseBlockName, has(baseBlock))
                    .save(consumer, new ResourceLocation("extendedblocks", stairName));
            }
        }
    }
    
    private Block getBaseBlock(String blockName) {
        ResourceLocation blockId = new ResourceLocation("minecraft", blockName);
        return ForgeRegistries.BLOCKS.getValue(blockId);
    }
}
