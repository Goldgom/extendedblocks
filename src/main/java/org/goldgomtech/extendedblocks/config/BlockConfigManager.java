package org.goldgomtech.extendedblocks.config;

import net.minecraft.resources.ResourceLocation;
import org.goldgomtech.extendedblocks.Extendedblocks;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 独立的方块配置管理器
 * 管理半砖和楼梯的方块配置文件
 */
public class BlockConfigManager {
    
    private static final String CONFIG_FOLDER = "config/extendedblocks";
    private static final String SLABS_CONFIG_FILE = "slabs.txt";
    private static final String STAIRS_CONFIG_FILE = "stairs.txt";
    
    private static List<String> slabBlocks = new ArrayList<>();
    private static List<String> stairBlocks = new ArrayList<>();
    
    /**
     * 初始化配置文件和默认值
     */
    public static void initialize() {
        try {
            createConfigDirectory();
            loadOrCreateSlabsConfig();
            loadOrCreateStairsConfig();
            Extendedblocks.LOGGER.info("Block configuration loaded successfully");
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to initialize block configuration", e);
            loadDefaultConfiguration();
        }
    }
    
    /**
     * 创建配置文件夹
     */
    private static void createConfigDirectory() throws IOException {
        Path configPath = Paths.get(CONFIG_FOLDER);
        if (!Files.exists(configPath)) {
            Files.createDirectories(configPath);
            Extendedblocks.LOGGER.info("Created config directory: {}", CONFIG_FOLDER);
        }
    }
    
    /**
     * 加载或创建半砖配置文件
     */
    private static void loadOrCreateSlabsConfig() throws IOException {
        Path slabsPath = Paths.get(CONFIG_FOLDER, SLABS_CONFIG_FILE);
        
        if (!Files.exists(slabsPath)) {
            createDefaultSlabsConfig(slabsPath);
        }
        
        slabBlocks = loadBlocksFromFile(slabsPath);
        Extendedblocks.LOGGER.info("Loaded {} slab blocks from config", slabBlocks.size());
    }
    
    /**
     * 加载或创建楼梯配置文件
     */
    private static void loadOrCreateStairsConfig() throws IOException {
        Path stairsPath = Paths.get(CONFIG_FOLDER, STAIRS_CONFIG_FILE);
        
        if (!Files.exists(stairsPath)) {
            createDefaultStairsConfig(stairsPath);
        }
        
        stairBlocks = loadBlocksFromFile(stairsPath);
        Extendedblocks.LOGGER.info("Loaded {} stair blocks from config", stairBlocks.size());
    }
    
    /**
     * 创建默认的半砖配置文件
     */
    private static void createDefaultSlabsConfig(Path filePath) throws IOException {
        List<String> defaultSlabs = List.of(
            "# ExtendedBlocks - 半砖配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "minecraft:stone",
            "minecraft:dirt",
            "minecraft:cobblestone",
            "minecraft:glass",
            "minecraft:sand",
            "minecraft:gravel",
            "minecraft:netherrack",
            "minecraft:end_stone",
            "minecraft:obsidian",
            "minecraft:ice",
            "minecraft:packed_ice",
            "minecraft:blue_ice",
            "minecraft:terracotta",
            "minecraft:white_terracotta",
            "minecraft:orange_terracotta",
            "minecraft:magenta_terracotta",
            "minecraft:light_blue_terracotta",
            "minecraft:yellow_terracotta",
            "minecraft:lime_terracotta",
            "minecraft:pink_terracotta",
            "minecraft:gray_terracotta",
            "minecraft:light_gray_terracotta",
            "minecraft:cyan_terracotta",
            "minecraft:purple_terracotta",
            "minecraft:blue_terracotta",
            "minecraft:brown_terracotta",
            "minecraft:green_terracotta",
            "minecraft:red_terracotta",
            "minecraft:black_terracotta"
        );
        
        Files.write(filePath, defaultSlabs, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default slabs config: {}", filePath);
    }
    
    /**
     * 创建默认的楼梯配置文件
     */
    private static void createDefaultStairsConfig(Path filePath) throws IOException {
        List<String> defaultStairs = List.of(
            "# ExtendedBlocks - 楼梯配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "minecraft:stone",
            "minecraft:dirt",
            "minecraft:cobblestone",
            "minecraft:glass",
            "minecraft:sand",
            "minecraft:gravel",
            "minecraft:netherrack",
            "minecraft:end_stone",
            "minecraft:obsidian",
            "minecraft:ice",
            "minecraft:packed_ice",
            "minecraft:blue_ice",
            "minecraft:terracotta",
            "minecraft:white_terracotta",
            "minecraft:orange_terracotta",
            "minecraft:magenta_terracotta",
            "minecraft:light_blue_terracotta",
            "minecraft:yellow_terracotta",
            "minecraft:lime_terracotta",
            "minecraft:pink_terracotta",
            "minecraft:gray_terracotta",
            "minecraft:light_gray_terracotta",
            "minecraft:cyan_terracotta",
            "minecraft:purple_terracotta",
            "minecraft:blue_terracotta",
            "minecraft:brown_terracotta",
            "minecraft:green_terracotta",
            "minecraft:red_terracotta",
            "minecraft:black_terracotta"
        );
        
        Files.write(filePath, defaultStairs, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default stairs config: {}", filePath);
    }
    
    /**
     * 从文件加载方块列表
     */
    private static List<String> loadBlocksFromFile(Path filePath) throws IOException {
        List<String> blocks = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        
        for (String line : lines) {
            line = line.trim();
            // 跳过空行和注释行
            if (!line.isEmpty() && !line.startsWith("#")) {
                // 验证方块ID格式
                if (isValidBlockId(line)) {
                    blocks.add(line);
                } else {
                    Extendedblocks.LOGGER.warn("Invalid block ID format: {} (expected format: namespace:block_name)", line);
                }
            }
        }
        
        return blocks;
    }
    
    /**
     * 验证方块ID格式是否正确
     */
    private static boolean isValidBlockId(String blockId) {
        try {
            ResourceLocation location = new ResourceLocation(blockId);
            // 检查是否包含命名空间和路径
            return location.getNamespace() != null && 
                   location.getPath() != null && 
                   !location.getNamespace().isEmpty() && 
                   !location.getPath().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 加载默认配置（当文件读取失败时使用）
     */
    private static void loadDefaultConfiguration() {
        Extendedblocks.LOGGER.warn("Loading minimal default configuration");
        
        slabBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:dirt"
        );
        
        stairBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:dirt"
        );
    }
    
    /**
     * 获取半砖方块列表
     */
    public static List<String> getSlabBlocks() {
        return new ArrayList<>(slabBlocks);
    }
    
    /**
     * 获取楼梯方块列表
     */
    public static List<String> getStairBlocks() {
        return new ArrayList<>(stairBlocks);
    }
    
    /**
     * 重新加载配置文件
     */
    public static void reload() {
        try {
            loadOrCreateSlabsConfig();
            loadOrCreateStairsConfig();
            Extendedblocks.LOGGER.info("Configuration reloaded successfully");
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to reload configuration", e);
        }
    }
    
    /**
     * 调试方法：检查配置中的方块是否在注册表中
     */
    public static void debugBlockAvailability() {
        Extendedblocks.LOGGER.info("=== Debugging Block Availability ===");
        
        Extendedblocks.LOGGER.info("Checking slab blocks:");
        for (String blockName : getSlabBlocks()) {
            try {
                ResourceLocation blockId = new ResourceLocation(blockName);
                boolean exists = net.minecraftforge.registries.ForgeRegistries.BLOCKS.containsKey(blockId);
                Extendedblocks.LOGGER.info("  {} -> {}", blockName, exists ? "FOUND" : "NOT FOUND");
            } catch (Exception e) {
                Extendedblocks.LOGGER.warn("  {} -> INVALID FORMAT: {}", blockName, e.getMessage());
            }
        }
        
        Extendedblocks.LOGGER.info("Checking stair blocks:");
        for (String blockName : getStairBlocks()) {
            try {
                ResourceLocation blockId = new ResourceLocation(blockName);
                boolean exists = net.minecraftforge.registries.ForgeRegistries.BLOCKS.containsKey(blockId);
                Extendedblocks.LOGGER.info("  {} -> {}", blockName, exists ? "FOUND" : "NOT FOUND");
            } catch (Exception e) {
                Extendedblocks.LOGGER.warn("  {} -> INVALID FORMAT: {}", blockName, e.getMessage());
            }
        }
        
        Extendedblocks.LOGGER.info("=== End Debug ===");
    }
}
