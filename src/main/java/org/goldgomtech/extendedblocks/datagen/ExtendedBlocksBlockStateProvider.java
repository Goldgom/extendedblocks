package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 自动生成方块状态和模型文件
 */
public class ExtendedBlocksBlockStateProvider extends BlockStateProvider {
    
    public ExtendedBlocksBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Extendedblocks.MODID, exFileHelper);
    }
    
    @Override
    protected void registerStatesAndModels() {
        // 为所有动态注册的半砖生成blockstate和模型
        for (var entry : DynamicBlockRegistry.getAllSlabs().entrySet()) {
            String name = entry.getKey();
            RegistryObject<Block> slabBlock = entry.getValue();
            
            // 获取基础方块的材质
            String baseBlockName = name.replace("_slab_extended", "");
            ResourceLocation baseTexture = getBaseBlockTexture(baseBlockName);
            
            generateSlabBlockState(slabBlock.get(), name, baseTexture);
        }
        
        // 为所有动态注册的楼梯生成blockstate和模型
        for (var entry : DynamicBlockRegistry.getAllStairs().entrySet()) {
            String name = entry.getKey();
            RegistryObject<Block> stairBlock = entry.getValue();
            
            // 获取基础方块的材质
            String baseBlockName = name.replace("_stairs_extended", "");
            ResourceLocation baseTexture = getBaseBlockTexture(baseBlockName);
            
            generateStairBlockState(stairBlock.get(), name, baseTexture);
        }
    }
    
    /**
     * 生成半砖的blockstate和模型
     */
    private void generateSlabBlockState(Block slab, String name, ResourceLocation texture) {
        ModelFile slabBottom = models().slab(name, texture, texture, texture);
        ModelFile slabTop = models().slabTop(name + "_top", texture, texture, texture);
        ModelFile slabFull = models().cubeAll(name + "_double", texture);
        
        slabBlock((SlabBlock) slab, slabBottom, slabTop, slabFull);
    }
    
    /**
     * 生成楼梯的blockstate和模型
     */
    private void generateStairBlockState(Block stairs, String name, ResourceLocation texture) {
        ModelFile stairsModel = models().stairs(name, texture, texture, texture);
        ModelFile stairsInner = models().stairsInner(name + "_inner", texture, texture, texture);
        ModelFile stairsOuter = models().stairsOuter(name + "_outer", texture, texture, texture);
        
        stairsBlock((StairBlock) stairs, stairsModel, stairsInner, stairsOuter);
    }
    
    /**
     * 根据方块名称获取基础方块的材质路径
     */
    private ResourceLocation getBaseBlockTexture(String blockName) {
        // 处理特殊的材质路径映射
        return switch (blockName) {
            case "glass" -> new ResourceLocation("minecraft", "block/glass");
            case "ice" -> new ResourceLocation("minecraft", "block/ice");
            case "packed_ice" -> new ResourceLocation("minecraft", "block/packed_ice");
            case "blue_ice" -> new ResourceLocation("minecraft", "block/blue_ice");
            default -> new ResourceLocation("minecraft", "block/" + blockName);
        };
    }
}
