package org.goldgomtech.extendedblocks.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.SoundType;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import org.goldgomtech.extendedblocks.block.ExtendedFenceBlock;
import org.goldgomtech.extendedblocks.block.ExtendedFenceGateBlock;
import org.goldgomtech.extendedblocks.block.ExtendedWallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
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
    
    // 存储注册的墙
    public static final Map<String, RegistryObject<Block>> WALLS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> WALL_ITEMS = new HashMap<>();
    
    // 存储注册的栅栏
    public static final Map<String, RegistryObject<Block>> FENCES = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> FENCE_ITEMS = new HashMap<>();
    
    // 存储注册的栅栏门
    public static final Map<String, RegistryObject<Block>> FENCE_GATES = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> FENCE_GATE_ITEMS = new HashMap<>();
    
    // 存储注册的压力板
    public static final Map<String, RegistryObject<Block>> PRESSURE_PLATES = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> PRESSURE_PLATE_ITEMS = new HashMap<>();
    
    // 存储注册的铁栏杆
    public static final Map<String, RegistryObject<Block>> BARS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> BAR_ITEMS = new HashMap<>();
    
    // 存储注册的按钮
    public static final Map<String, RegistryObject<Block>> BUTTONS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> BUTTON_ITEMS = new HashMap<>();
    
    // 存储注册的活板门
    public static final Map<String, RegistryObject<Block>> TRAPDOORS = new HashMap<>();
    public static final Map<String, RegistryObject<Item>> TRAPDOOR_ITEMS = new HashMap<>();
    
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
            
            // 从BlockConfigManager读取墙壁配置
            for (String blockName : BlockConfigManager.getWallBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerWallExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using stone as fallback", blockName);
                        return Blocks.STONE;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered wall extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取栅栏配置
            for (String blockName : BlockConfigManager.getFenceBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerFenceExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using oak planks as fallback", blockName);
                        return Blocks.OAK_PLANKS;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered fence extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取栅栏门配置
            for (String blockName : BlockConfigManager.getFenceGateBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerFenceGateExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using oak planks as fallback", blockName);
                        return Blocks.OAK_PLANKS;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered fence gate extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取压力板配置
            for (String blockName : BlockConfigManager.getPressurePlateBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerPressurePlateExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using oak planks as fallback", blockName);
                        return Blocks.OAK_PLANKS;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered pressure plate extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取栏杆配置
            for (String blockName : BlockConfigManager.getIronBarBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerIronBarExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using iron block as fallback", blockName);
                        return Blocks.IRON_BLOCK;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered iron bar extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取按钮配置
            for (String blockName : BlockConfigManager.getButtonBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerButtonExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using stone as fallback", blockName);
                        return Blocks.STONE;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered button extension for: {}", blockName);
            }
            
            // 从BlockConfigManager读取活板门配置
            for (String blockName : BlockConfigManager.getTrapdoorBlocks()) {
                ResourceLocation blockId = new ResourceLocation(blockName);
                String blockPath = blockId.getPath();
                
                registerTrapdoorExtension(blockPath, () -> {
                    Block baseBlock = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (baseBlock == null || baseBlock == Blocks.AIR) {
                        Extendedblocks.LOGGER.warn("Block '{}' not found, using oak planks as fallback", blockName);
                        return Blocks.OAK_PLANKS;
                    }
                    return baseBlock;
                });
                Extendedblocks.LOGGER.info("Registered trapdoor extension for: {}", blockName);
            }
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error while registering blocks from config files", e);
            // 如果读取配置失败，记录错误但不注册任何方块
            Extendedblocks.LOGGER.error("Failed to load block configuration. No blocks will be registered.");
        }
    }
    
    /**
     * 增强的方块属性复制方法
     * 确保透明度、光照、声音等所有重要属性都被正确复制
     */
    private static BlockBehaviour.Properties copyBlockPropertiesEnhanced(Block baseBlock) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.copy(baseBlock);
        
        // 获取源方块的关键信息
        boolean isTransparent = !baseBlock.defaultBlockState().canOcclude();
        int lightEmission = baseBlock.defaultBlockState().getLightEmission();
        
        Extendedblocks.LOGGER.info("Copying properties for block: {}", baseBlock);
        Extendedblocks.LOGGER.info("Source block transparent: {}, light emission: {}", isTransparent, lightEmission);
        
        // 强制设置透明度相关属性
        if (isTransparent) {
            // 源方块是透明的，确保扩展方块也是透明的
            properties.noOcclusion();
            
            // 检查是否是玻璃类方块（需要特殊处理）
            String blockName = ForgeRegistries.BLOCKS.getKey(baseBlock).toString();
            if (blockName.contains("glass") || blockName.contains("ice") || 
                blockName.contains("leaves") || blockName.contains("barrier")) {
                // 对于这些方块，强制设置为非遮挡并允许光传播
                properties.noOcclusion();
                properties.isSuffocating((state, world, pos) -> false);
                properties.isViewBlocking((state, world, pos) -> false);
                
                Extendedblocks.LOGGER.info("Applied special transparency settings for: {}", blockName);
            }
        }
        
        // 检查源方块的光传播属性
        try {
            if (baseBlock.propagatesSkylightDown(baseBlock.defaultBlockState(), null, null)) {
                // 源方块允许天空光传播
                properties.noOcclusion();
                properties.isSuffocating((state, world, pos) -> false);
                properties.isViewBlocking((state, world, pos) -> false);
                
                Extendedblocks.LOGGER.info("Source block propagates skylight, applied transparency");
            }
        } catch (Exception e) {
            // 某些方块可能在没有世界上下文时无法检查，忽略错误
            Extendedblocks.LOGGER.debug("Could not check skylight propagation for: {}", baseBlock);
        }
        
        // 保持与源方块相同的光照等级
        if (lightEmission > 0) {
            properties.lightLevel((state) -> lightEmission);
            Extendedblocks.LOGGER.info("Applied light emission level: {}", lightEmission);
        }
        
        // 检查源方块是否有特殊的碰撞形状
        try {
            if (baseBlock.defaultBlockState().getCollisionShape(null, null).isEmpty()) {
                // 源方块没有碰撞体积（如某些装饰方块）
                properties.noCollission();
                Extendedblocks.LOGGER.info("Applied no collision for: {}", baseBlock);
            }
        } catch (Exception e) {
            // 忽略无法检查形状的情况
            Extendedblocks.LOGGER.debug("Could not check collision shape for: {}", baseBlock);
        }
        
        // 额外的透明度检查 - 检查材质属性
        try {
            // 通过反射获取材质信息
            java.lang.reflect.Field materialField = BlockBehaviour.Properties.class.getDeclaredField("material");
            materialField.setAccessible(true);
            Object material = materialField.get(properties);
            
            if (material != null) {
                // 检查材质是否透明
                java.lang.reflect.Method isOpaqueMethod = material.getClass().getDeclaredMethod("blocksMotion");
                isOpaqueMethod.setAccessible(true);
                boolean blocksMotion = (Boolean) isOpaqueMethod.invoke(material);
                
                if (!blocksMotion) {
                    // 材质不阻挡运动，应该是透明的
                    properties.noOcclusion();
                    Extendedblocks.LOGGER.info("Material-based transparency applied for: {}", baseBlock);
                }
            }
        } catch (Exception e) {
            // 反射失败时忽略
            Extendedblocks.LOGGER.debug("Could not check material transparency for: {}", baseBlock);
        }
        
        Extendedblocks.LOGGER.info("Final properties for {}: transparent={}, light={}", 
            baseBlock, isTransparent, lightEmission);
            
        return properties;
    }

    
    /**
     * 为指定方块注册半砖版本
     */
    private static void registerSlabExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String slabName = blockName + "_slab_extended";
        
        // 注册半砖，使用增强的属性复制
        RegistryObject<Block> slab = Extendedblocks.BLOCKS.register(slabName,
            () -> new SlabBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get())));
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
        
        // 注册楼梯，使用增强的属性复制
        RegistryObject<Block> stairs = Extendedblocks.BLOCKS.register(stairName,
            () -> new StairBlock(() -> baseBlockSupplier.get().defaultBlockState(),
                               copyBlockPropertiesEnhanced(baseBlockSupplier.get())));
        RegistryObject<Item> stairItem = Extendedblocks.ITEMS.register(stairName,
            () -> new BlockItem(stairs.get(), new Item.Properties()));

        DynamicBlockRegistry.STAIRS.put(stairName, stairs);
        DynamicBlockRegistry.STAIR_ITEMS.put(stairName, stairItem);
    }
    
    /**
     * 为指定方块注册墙壁版本
     */
    private static void registerWallExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String wallName = blockName + "_wall_extended";
        
        // 注册墙壁 - 使用自定义扩展墙方块类和增强的属性复制
        RegistryObject<Block> wall = Extendedblocks.BLOCKS.register(wallName,
            () -> new ExtendedWallBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get())));
        RegistryObject<Item> wallItem = Extendedblocks.ITEMS.register(wallName,
            () -> new BlockItem(wall.get(), new Item.Properties()));

        DynamicBlockRegistry.WALLS.put(wallName, wall);
        DynamicBlockRegistry.WALL_ITEMS.put(wallName, wallItem);
    }
    
    /**
     * 为指定方块注册栅栏版本
     */
    private static void registerFenceExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String fenceName = blockName + "_fence_extended";
        
        // 注册栅栏 - 使用自定义扩展栅栏方块类和增强的属性复制
        RegistryObject<Block> fence = Extendedblocks.BLOCKS.register(fenceName,
            () -> new ExtendedFenceBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get())));
        RegistryObject<Item> fenceItem = Extendedblocks.ITEMS.register(fenceName,
            () -> new BlockItem(fence.get(), new Item.Properties()));

        DynamicBlockRegistry.FENCES.put(fenceName, fence);
        DynamicBlockRegistry.FENCE_ITEMS.put(fenceName, fenceItem);
    }
    
    /**
     * 为指定方块注册栅栏门版本
     */
    private static void registerFenceGateExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String fenceGateName = blockName + "_fence_gate_extended";
        
        // 注册栅栏门 - 根据方块名称确定木材类型，使用自定义扩展栅栏门方块类和增强的属性复制
        WoodType woodType = getWoodTypeFromBlockName(blockName);
        
        RegistryObject<Block> fenceGate = Extendedblocks.BLOCKS.register(fenceGateName,
            () -> new ExtendedFenceGateBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get()), woodType));
        RegistryObject<Item> fenceGateItem = Extendedblocks.ITEMS.register(fenceGateName,
            () -> new BlockItem(fenceGate.get(), new Item.Properties()));

        DynamicBlockRegistry.FENCE_GATES.put(fenceGateName, fenceGate);
        DynamicBlockRegistry.FENCE_GATE_ITEMS.put(fenceGateName, fenceGateItem);
    }
    
    /**
     * 为指定方块注册压力板版本
     */
    private static void registerPressurePlateExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String pressurePlateName = blockName + "_pressure_plate_extended";
        
        // 注册压力板，使用增强的属性复制
        RegistryObject<Block> pressurePlate = Extendedblocks.BLOCKS.register(pressurePlateName,
            () -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, 
                copyBlockPropertiesEnhanced(baseBlockSupplier.get()), BlockSetType.OAK));
        RegistryObject<Item> pressurePlateItem = Extendedblocks.ITEMS.register(pressurePlateName,
            () -> new BlockItem(pressurePlate.get(), new Item.Properties()));

        DynamicBlockRegistry.PRESSURE_PLATES.put(pressurePlateName, pressurePlate);
        DynamicBlockRegistry.PRESSURE_PLATE_ITEMS.put(pressurePlateName, pressurePlateItem);
    }
    
    /**
     * 为指定方块注册栏杆版本
     */
    private static void registerIronBarExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String ironBarName = blockName + "_iron_bar_extended";
        
        // 注册栏杆，使用IronBarsBlock类和增强的属性复制
        RegistryObject<Block> ironBar = Extendedblocks.BLOCKS.register(ironBarName,
            () -> new net.minecraft.world.level.block.IronBarsBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get())));
        RegistryObject<Item> ironBarItem = Extendedblocks.ITEMS.register(ironBarName,
            () -> new BlockItem(ironBar.get(), new Item.Properties()));

        DynamicBlockRegistry.BARS.put(ironBarName, ironBar);
        DynamicBlockRegistry.BAR_ITEMS.put(ironBarName, ironBarItem);
    }
    
    /**
     * 为指定方块注册按钮版本
     */
    private static void registerButtonExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String buttonName = blockName + "_button_extended";
        
        // 根据方块名称确定按钮类型和持续时间
        BlockSetType blockSetType = getBlockSetTypeFromBlockName(blockName);
        int pressTicks = blockName.contains("wood") || blockName.contains("plank") ? 30 : 20; // 木头按钮30刻，石头按钮20刻
        
        // 注册按钮，使用ButtonBlock类和增强的属性复制
        RegistryObject<Block> button = Extendedblocks.BLOCKS.register(buttonName,
            () -> new ButtonBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get()), blockSetType, pressTicks, true));
        RegistryObject<Item> buttonItem = Extendedblocks.ITEMS.register(buttonName,
            () -> new BlockItem(button.get(), new Item.Properties()));

        DynamicBlockRegistry.BUTTONS.put(buttonName, button);
        DynamicBlockRegistry.BUTTON_ITEMS.put(buttonName, buttonItem);
    }
    
    /**
     * 为指定方块注册活板门版本
     */
    private static void registerTrapdoorExtension(String blockName, java.util.function.Supplier<Block> baseBlockSupplier) {
        String trapdoorName = blockName + "_trapdoor_extended";
        
        // 根据方块名称确定方块集类型
        BlockSetType blockSetType = getBlockSetTypeFromBlockName(blockName);
        
        // 注册活板门，使用TrapDoorBlock类和增强的属性复制
        RegistryObject<Block> trapdoor = Extendedblocks.BLOCKS.register(trapdoorName,
            () -> new TrapDoorBlock(copyBlockPropertiesEnhanced(baseBlockSupplier.get()), blockSetType));
        RegistryObject<Item> trapdoorItem = Extendedblocks.ITEMS.register(trapdoorName,
            () -> new BlockItem(trapdoor.get(), new Item.Properties()));

        DynamicBlockRegistry.TRAPDOORS.put(trapdoorName, trapdoor);
        DynamicBlockRegistry.TRAPDOOR_ITEMS.put(trapdoorName, trapdoorItem);
    }
    
    /**
     * 根据方块名称推断木材类型
     */
    private static WoodType getWoodTypeFromBlockName(String blockName) {
        if (blockName.contains("oak")) return WoodType.OAK;
        if (blockName.contains("spruce")) return WoodType.SPRUCE;
        if (blockName.contains("birch")) return WoodType.BIRCH;
        if (blockName.contains("jungle")) return WoodType.JUNGLE;
        if (blockName.contains("acacia")) return WoodType.ACACIA;
        if (blockName.contains("dark_oak")) return WoodType.DARK_OAK;
        if (blockName.contains("cherry")) return WoodType.CHERRY;
        if (blockName.contains("mangrove")) return WoodType.MANGROVE;
        if (blockName.contains("bamboo")) return WoodType.BAMBOO;
        if (blockName.contains("crimson")) return WoodType.CRIMSON;
        if (blockName.contains("warped")) return WoodType.WARPED;
        // 默认使用橡木
        return WoodType.OAK;
    }
    
    /**
     * 根据方块名称推断方块集类型（用于按钮和活板门）
     */
    private static BlockSetType getBlockSetTypeFromBlockName(String blockName) {
        if (blockName.contains("oak")) return BlockSetType.OAK;
        if (blockName.contains("spruce")) return BlockSetType.SPRUCE;
        if (blockName.contains("birch")) return BlockSetType.BIRCH;
        if (blockName.contains("jungle")) return BlockSetType.JUNGLE;
        if (blockName.contains("acacia")) return BlockSetType.ACACIA;
        if (blockName.contains("dark_oak")) return BlockSetType.DARK_OAK;
        if (blockName.contains("cherry")) return BlockSetType.CHERRY;
        if (blockName.contains("mangrove")) return BlockSetType.MANGROVE;
        if (blockName.contains("bamboo")) return BlockSetType.BAMBOO;
        if (blockName.contains("crimson")) return BlockSetType.CRIMSON;
        if (blockName.contains("warped")) return BlockSetType.WARPED;
        if (blockName.contains("stone") || blockName.contains("cobblestone") || 
            blockName.contains("granite") || blockName.contains("diorite") || 
            blockName.contains("andesite") || blockName.contains("blackstone")) {
            return BlockSetType.STONE;
        }
        if (blockName.contains("iron")) return BlockSetType.IRON;
        if (blockName.contains("gold")) return BlockSetType.GOLD;
        // 默认使用橡木
        return BlockSetType.OAK;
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
    
    /**
     * 获取所有注册的墙壁方块
     */
    public static Map<String, RegistryObject<Block>> getAllWalls() {
        return DynamicBlockRegistry.WALLS;
    }
    
    /**
     * 获取配置中指定的墙壁方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredWalls() {
        Map<String, RegistryObject<Block>> configuredWalls = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getWallBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String wallName = blockName + "_wall_extended";
            if (WALLS.containsKey(wallName)) {
                configuredWalls.put(wallName, WALLS.get(wallName));
            }
        }
        return configuredWalls;
    }
    
    /**
     * 获取所有注册的墙壁物品
     */
    public static Map<String, RegistryObject<Item>> getAllWallItems() {
        return DynamicBlockRegistry.WALL_ITEMS;
    }
    
    /**
     * 获取所有注册的栅栏方块
     */
    public static Map<String, RegistryObject<Block>> getAllFences() {
        return DynamicBlockRegistry.FENCES;
    }
    
    /**
     * 获取配置中指定的栅栏方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredFences() {
        Map<String, RegistryObject<Block>> configuredFences = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getFenceBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String fenceName = blockName + "_fence_extended";
            if (FENCES.containsKey(fenceName)) {
                configuredFences.put(fenceName, FENCES.get(fenceName));
            }
        }
        return configuredFences;
    }
    
    /**
     * 获取所有注册的栅栏物品
     */
    public static Map<String, RegistryObject<Item>> getAllFenceItems() {
        return DynamicBlockRegistry.FENCE_ITEMS;
    }
    
    /**
     * 获取所有注册的栅栏门方块
     */
    public static Map<String, RegistryObject<Block>> getAllFenceGates() {
        return DynamicBlockRegistry.FENCE_GATES;
    }
    
    /**
     * 获取配置中指定的栅栏门方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredFenceGates() {
        Map<String, RegistryObject<Block>> configuredFenceGates = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getFenceGateBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String fenceGateName = blockName + "_fence_gate_extended";
            if (FENCE_GATES.containsKey(fenceGateName)) {
                configuredFenceGates.put(fenceGateName, FENCE_GATES.get(fenceGateName));
            }
        }
        return configuredFenceGates;
    }
    
    /**
     * 获取所有注册的栅栏门物品
     */
    public static Map<String, RegistryObject<Item>> getAllFenceGateItems() {
        return DynamicBlockRegistry.FENCE_GATE_ITEMS;
    }
    
    /**
     * 获取所有注册的压力板方块
     */
    public static Map<String, RegistryObject<Block>> getAllPressurePlates() {
        return DynamicBlockRegistry.PRESSURE_PLATES;
    }
    
    /**
     * 获取配置中指定的压力板方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredPressurePlates() {
        Map<String, RegistryObject<Block>> configuredPressurePlates = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getPressurePlateBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String pressurePlateName = blockName + "_pressure_plate_extended";
            if (PRESSURE_PLATES.containsKey(pressurePlateName)) {
                configuredPressurePlates.put(pressurePlateName, PRESSURE_PLATES.get(pressurePlateName));
            }
        }
        return configuredPressurePlates;
    }
    
    /**
     * 获取所有注册的压力板物品
     */
    public static Map<String, RegistryObject<Item>> getAllPressurePlateItems() {
        return DynamicBlockRegistry.PRESSURE_PLATE_ITEMS;
    }
    
    /**
     * 获取所有注册的栏杆
     */
    public static Map<String, RegistryObject<Block>> getAllIronBars() {
        return DynamicBlockRegistry.BARS;
    }
    
    /**
     * 获取启用配置的栏杆
     */
    public static Map<String, RegistryObject<Block>> getConfiguredIronBars() {
        Map<String, RegistryObject<Block>> configuredIronBars = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getIronBarBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String ironBarName = blockName + "_iron_bar_extended";
            if (BARS.containsKey(ironBarName)) {
                configuredIronBars.put(ironBarName, BARS.get(ironBarName));
            }
        }
        return configuredIronBars;
    }
    
    /**
     * 获取所有注册的栏杆物品
     */
    public static Map<String, RegistryObject<Item>> getAllIronBarItems() {
        return DynamicBlockRegistry.BAR_ITEMS;
    }
    
    /**
     * 获取所有注册的按钮方块
     */
    public static Map<String, RegistryObject<Block>> getAllButtons() {
        return DynamicBlockRegistry.BUTTONS;
    }
    
    /**
     * 获取配置中指定的按钮方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredButtons() {
        Map<String, RegistryObject<Block>> configuredButtons = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getButtonBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String buttonName = blockName + "_button_extended";
            if (BUTTONS.containsKey(buttonName)) {
                configuredButtons.put(buttonName, BUTTONS.get(buttonName));
            }
        }
        return configuredButtons;
    }
    
    /**
     * 获取所有注册的按钮物品
     */
    public static Map<String, RegistryObject<Item>> getAllButtonItems() {
        return DynamicBlockRegistry.BUTTON_ITEMS;
    }
    
    /**
     * 获取所有注册的活板门方块
     */
    public static Map<String, RegistryObject<Block>> getAllTrapdoors() {
        return DynamicBlockRegistry.TRAPDOORS;
    }
    
    /**
     * 获取配置中指定的活板门方块
     */
    public static Map<String, RegistryObject<Block>> getConfiguredTrapdoors() {
        Map<String, RegistryObject<Block>> configuredTrapdoors = new HashMap<>();
        for (String configBlockName : BlockConfigManager.getTrapdoorBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String blockName = blockId.getPath();
            String trapdoorName = blockName + "_trapdoor_extended";
            if (TRAPDOORS.containsKey(trapdoorName)) {
                configuredTrapdoors.put(trapdoorName, TRAPDOORS.get(trapdoorName));
            }
        }
        return configuredTrapdoors;
    }
    
    /**
     * 获取所有注册的活板门物品
     */
    public static Map<String, RegistryObject<Item>> getAllTrapdoorItems() {
        return DynamicBlockRegistry.TRAPDOOR_ITEMS;
    }
}
