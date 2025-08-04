package org.goldgomtech.extendedblocks.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.Config;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;

import java.util.HashMap;
import java.util.Map;


/**
 * 动态方块注册管理器
 * 根据配置文件动态注册半砖和楼梯版本
 */
public class DynamicBlockRegistry {
    
    // 存储注册的半砖
    public static final Map<String, RegistryObject<Block>> SLABS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> SLAB_ITEMS = new HashMap<>();
    
    // 存储注册的楼梯
    public static final Map<String, RegistryObject<Block>> STAIRS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> STAIR_ITEMS = new HashMap<>();
    
    /**
     * 注册配置中指定的方块的半砖和楼梯版本
     * 这个方法在模组初始化时调用
     */
    public static void registerBlocks() {
        // 初始化独立的配置管理器
        BlockConfigManager.initialize();
        // 从独立配置文件读取方块列表来注册
        registerConfiguredExtensions();
    }
    
    /**
     * 根据配置注册扩展方块
     * 从独立的配置文件读取方块列表
     */
    private static void registerConfiguredExtensions() {
        try {
            // 从BlockConfigManager读取半砖配置
            for (String blockName : BlockConfigManager.getSlabBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                // 直接注册，使用延迟加载的Supplier来处理模组方块
                // 这样在方块实际被访问时才会解析基础方块
                registerSlabExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        // 如果找不到方块，记录警告并使用石头作为替代
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using stone as fallback", blockName);
                        return Blocks.STONE;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered slab extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取楼梯配置
            for (String blockName : BlockConfigManager.getStairBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                // 直接注册，使用延迟加载的Supplier来处理模组方块
                registerStairExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        // 如果找不到方块，记录警告并使用石头作为替代
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using stone as fallback", blockName);
                        return Blocks.STONE;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered stair extension for: {}", blockName);
            }
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error while registering blocks from config files", e);
            // 如果读取配置失败，记录错误但不注册任何方块
            Extendedblocks.LOGGER.error("Failed to load block configuration. No blocks will be registered.");
        }
    }

    
    /**
     * 为指定方块注册半砖版本
     */
    private static void registerSlabExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String slabName = blockName + "_slab_extended";
        
        // 注册半砖
        RegistryObject<Block> slab = Extendedblocks.BLOCKS.register(slabName,
            () -> new SlabBlock(BlockBehaviour.Properties.copy(baseBlockSupplier.get())));
        RegistryObject<Item> slabItem = Extendedblocks.ITEMS.register(slabName,
            () -> new BlockItem(slab.get(), new Item.Properties()));

        DynamicBlockRegistry.SLABS.put(slabName, slab);
        DynamicBlockRegistry.SLAB_ITEMS.put(slabName, slabItem);
    }
    
    /**
     * 为指定方块注册楼梯版本
     */
    private static void registerStairExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String stairName = blockName + "_stairs_extended";
        
        // 注册楼梯
        RegistryObject<Block> stairs = Extendedblocks.BLOCKS.register(stairName,
            () -> new StairBlock(() -> baseBlockSupplier.get().defaultBlockState(),
                               BlockBehaviour.Properties.copy(baseBlockSupplier.get())));
        RegistryObject<Item> stairItem = Extendedblocks.ITEMS.register(stairName,
            () -> new BlockItem(stairs.get(), new Item.Properties()));

        DynamicBlockRegistry.STAIRS.put(stairName, stairs);
        DynamicBlockRegistry.STAIR_ITEMS.put(stairName, stairItem);
    }
    
    /**
     * 为指定方块注册半砖和楼梯版本（兼容性方法）
     */
    private static void registerBlockExtensions(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        registerSlabExtension(blockName, baseBlockSupplier);
        registerStairExtension(blockName, baseBlockSupplier);
        
        Extendedblocks.LOGGER.info("Registered slab and stairs for block: {}", blockName);
    }
    
    /**
     * 获取所有注册的半砖方块
     */
    public static Map<String, RegistryObject<Block>> getAllSlabs() {
        return DynamicBlockRegistry.SLABS;
    }
    
    /**
     * 获取配置中指定的半砖方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredSlabs() {
        Map<String, RegistryObject<Block>> configuredSlabs = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getSlabBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String slabName = blockName + "_slab_extended";
            if (SLABS.containsKey(slabName)) {
                configuredSlabs.put(slabName, SLABS.get(slabName));
            }
        }
        return configuredSlabs;
    }
    
    /**
     * 获取所有注册的楼梯方块
     */
    public static Map<String, RegistryObject<Block>> getAllStairs() {
        return DynamicBlockRegistry.STAIRS;
    }
    
    /**
     * 获取配置中指定的楼梯方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredStairs() {
        Map<String, RegistryObject<Block>> configuredStairs = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getStairBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String stairName = blockName + "_stairs_extended";
            if (STAIRS.containsKey(stairName)) {
                configuredStairs.put(stairName, STAIRS.get(stairName));
            }
        }
        return configuredStairs;
    }
    
    /**
     * 获取所有注册的半砖物品
     */
    public static Map<String, RegistryObject<Item>> getAllSlabItems() {
        return DynamicBlockRegistry.SLAB_ITEMS;
    }
    
    /**
     * 获取所有注册的楼梯物品
     */
    public static Map<String, RegistryObject<Item>> getAllStairItems() {
        return DynamicBlockRegistry.STAIR_ITEMS;
    }
}
