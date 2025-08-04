package org.goldgomtech.extendedblocks.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.HashMap;
import java.util.Map;

/**
 * 扩展方块配置类
 * 定义了哪些方块需要添加半砖和楼梯版本
 */
public class ExtendedBlocksConfig {
    
    /**
     * 要生成半砖的方块映射
     * Key: 基础方块
     * Value: 注册名称前缀
     * 这个映射是从配置文件动态生成的
     */
    private static Map<Block, String> blocksForSlabsCache = null;
    
    /**
     * 要生成楼梯的方块映射
     * Key: 基础方块
     * Value: 注册名称前缀
     * 这个映射是从配置文件动态生成的
     */
    private static Map<Block, String> blocksForStairsCache = null;
    
    /**
     * 获取要生成半砖的方块映射
     * 从配置文件中动态生成映射
     */
    private static Map<Block, String> getBlocksForSlabs() {
        if (blocksForSlabsCache == null) {
            blocksForSlabsCache = new HashMap<>();
            
            // 从BlockConfigManager获取方块列表并生成映射
            for (String blockName : BlockConfigManager.getSlabBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                Block block = ForgeRegistries.BLOCKS.getValue(blockId);
                if (block != null) {
                    // 生成注册名称前缀，将冒号替换为下划线，并添加 _slab_extended 后缀
                    String prefix = blockId.toString().replace(":", "_") + "_slab_extended";
                    blocksForSlabsCache.put(block, prefix);
                }
            }
        }
        return blocksForSlabsCache;
    }

    /**
     * 获取要生成楼梯的方块映射
     * 从配置文件中动态生成映射
     */
    private static Map<Block, String> getBlocksForStairs() {
        if (blocksForStairsCache == null) {
            blocksForStairsCache = new HashMap<>();
            
            // 从BlockConfigManager获取方块列表并生成映射
            for (String blockName : BlockConfigManager.getStairBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                Block block = ForgeRegistries.BLOCKS.getValue(blockId);
                if (block != null) {
                    // 生成注册名称前缀，将冒号替换为下划线，并添加 _stairs_extended 后缀
                    String prefix = blockId.toString().replace(":", "_") + "_stairs_extended";
                    blocksForStairsCache.put(block, prefix);
                }
            }
        }
        return blocksForStairsCache;
    }
    
    /**
     * 检查一个方块是否需要生成半砖
     */
    public static boolean shouldGenerateSlab(Block block) {
        return getBlocksForSlabs().containsKey(block);
    }

    /**
     * 检查一个方块是否需要生成楼梯
     */
    public static boolean shouldGenerateStairs(Block block) {
        return getBlocksForStairs().containsKey(block);
    }
    
    /**
     * 获取方块的半砖注册名称前缀
     */
    public static String getSlabRegistryPrefix(Block block) {
        return getBlocksForSlabs().get(block);
    }
    
    /**
     * 获取方块的楼梯注册名称前缀
     */
    public static String getStairsRegistryPrefix(Block block) {
        return getBlocksForStairs().get(block);
    }
    
    /**
     * 清除缓存，用于配置重新加载时
     */
    public static void clearCache() {
        blocksForSlabsCache = null;
        blocksForStairsCache = null;
    }
}
