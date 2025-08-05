package org.goldgomtech.extendedblocks.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import org.goldgomtech.extendedblocks.Extendedblocks;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 独立的方块配置管理器
 * 管理半砖和楼梯的方块配置文件
 */
public class BlockConfigManager {
    
    private static final String CONFIG_FOLDER = "config/extendedblocks";
    private static final String SLABS_CONFIG_FILE = "slabs.txt";
    private static final String STAIRS_CONFIG_FILE = "stairs.txt";
    private static final String WALLS_CONFIG_FILE = "walls.txt";
    private static final String FENCES_CONFIG_FILE = "fences.txt";
    private static final String FENCE_GATES_CONFIG_FILE = "fence_gates.txt";
    private static final String PRESSURE_PLATES_CONFIG_FILE = "pressure_plates.txt";
    private static final String IRON_BARS_CONFIG_FILE = "iron_bars.txt";
    private static final String BUTTONS_CONFIG_FILE = "buttons.txt";
    private static final String TRAPDOORS_CONFIG_FILE = "trapdoors.txt";
    
    private static List<String> slabBlocks = new ArrayList<>();
    private static List<String> stairBlocks = new ArrayList<>();
    private static List<String> wallBlocks = new ArrayList<>();
    private static List<String> fenceBlocks = new ArrayList<>();
    private static List<String> fenceGateBlocks = new ArrayList<>();
    private static List<String> pressurePlateBlocks = new ArrayList<>();
    private static List<String> ironBarBlocks = new ArrayList<>();
    private static List<String> buttonBlocks = new ArrayList<>();
    private static List<String> trapdoorBlocks = new ArrayList<>();
    
    /**
     * 初始化配置文件和默认值
     */
    public static void initialize() {
        try {
            createConfigDirectory();
            loadOrCreateSlabsConfig();
            loadOrCreateStairsConfig();
            loadOrCreateWallsConfig();
            loadOrCreateFencesConfig();
            loadOrCreateFenceGatesConfig();
            loadOrCreatePressurePlatesConfig();
            loadOrCreateIronBarsConfig();
            loadOrCreateButtonsConfig();
            loadOrCreateTrapdoorsConfig();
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
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "# 例如: minecraft:*_terracotta 匹配所有陶瓦方块",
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
            "",
            "# 使用通配符匹配所有陶瓦方块",
            "minecraft:*_terracotta"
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
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "# 例如: minecraft:*_terracotta 匹配所有陶瓦方块",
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
            "",
            "# 使用通配符匹配所有陶瓦方块",
            "minecraft:*_terracotta"
        );
        
        Files.write(filePath, defaultStairs, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default stairs config: {}", filePath);
    }
    
    /**
     * 加载或创建墙配置文件
     */
    private static void loadOrCreateWallsConfig() throws IOException {
        Path wallsPath = Paths.get(CONFIG_FOLDER, WALLS_CONFIG_FILE);
        
        if (!Files.exists(wallsPath)) {
            createDefaultWallsConfig(wallsPath);
        }
        
        wallBlocks = loadBlocksFromFile(wallsPath);
        Extendedblocks.LOGGER.info("Loaded {} wall blocks from config", wallBlocks.size());
    }
    
    /**
     * 加载或创建栅栏配置文件
     */
    private static void loadOrCreateFencesConfig() throws IOException {
        Path fencesPath = Paths.get(CONFIG_FOLDER, FENCES_CONFIG_FILE);
        
        if (!Files.exists(fencesPath)) {
            createDefaultFencesConfig(fencesPath);
        }
        
        fenceBlocks = loadBlocksFromFile(fencesPath);
        Extendedblocks.LOGGER.info("Loaded {} fence blocks from config", fenceBlocks.size());
    }
    
    /**
     * 加载或创建栅栏门配置文件
     */
    private static void loadOrCreateFenceGatesConfig() throws IOException {
        Path fenceGatesPath = Paths.get(CONFIG_FOLDER, FENCE_GATES_CONFIG_FILE);
        
        if (!Files.exists(fenceGatesPath)) {
            createDefaultFenceGatesConfig(fenceGatesPath);
        }
        
        fenceGateBlocks = loadBlocksFromFile(fenceGatesPath);
        Extendedblocks.LOGGER.info("Loaded {} fence gate blocks from config", fenceGateBlocks.size());
    }
    
    /**
     * 加载或创建压力板配置文件
     */
    private static void loadOrCreatePressurePlatesConfig() throws IOException {
        Path pressurePlatesPath = Paths.get(CONFIG_FOLDER, PRESSURE_PLATES_CONFIG_FILE);
        
        if (!Files.exists(pressurePlatesPath)) {
            createDefaultPressurePlatesConfig(pressurePlatesPath);
        }
        
        pressurePlateBlocks = loadBlocksFromFile(pressurePlatesPath);
        Extendedblocks.LOGGER.info("Loaded {} pressure plate blocks from config", pressurePlateBlocks.size());
    }
    
    /**
     * 加载或创建铁栏杆配置文件
     */
    private static void loadOrCreateIronBarsConfig() throws IOException {
        Path ironBarsPath = Paths.get(CONFIG_FOLDER, IRON_BARS_CONFIG_FILE);
        
        if (!Files.exists(ironBarsPath)) {
            createDefaultIronBarsConfig(ironBarsPath);
        }
        
        ironBarBlocks = loadBlocksFromFile(ironBarsPath);
        Extendedblocks.LOGGER.info("Loaded {} iron bar blocks from config", ironBarBlocks.size());
    }
    
    /**
     * 加载或创建按钮配置文件
     */
    private static void loadOrCreateButtonsConfig() throws IOException {
        Path buttonsPath = Paths.get(CONFIG_FOLDER, BUTTONS_CONFIG_FILE);
        
        if (!Files.exists(buttonsPath)) {
            createDefaultButtonsConfig(buttonsPath);
        }
        
        buttonBlocks = loadBlocksFromFile(buttonsPath);
        Extendedblocks.LOGGER.info("Loaded {} button blocks from config", buttonBlocks.size());
    }
    
    /**
     * 加载或创建活板门配置文件
     */
    private static void loadOrCreateTrapdoorsConfig() throws IOException {
        Path trapdoorsPath = Paths.get(CONFIG_FOLDER, TRAPDOORS_CONFIG_FILE);
        
        if (!Files.exists(trapdoorsPath)) {
            createDefaultTrapdoorsConfig(trapdoorsPath);
        }
        
        trapdoorBlocks = loadBlocksFromFile(trapdoorsPath);
        Extendedblocks.LOGGER.info("Loaded {} trapdoor blocks from config", trapdoorBlocks.size());
    }
    
    /**
     * 创建默认的墙配置文件
     */
    private static void createDefaultWallsConfig(Path filePath) throws IOException {
        List<String> defaultWalls = List.of(
            "# ExtendedBlocks - 墙配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "# 例如: minecraft:*_terracotta 匹配所有陶瓦方块",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:mossy_stone_bricks",
            "minecraft:cracked_stone_bricks",
            "minecraft:granite",
            "minecraft:polished_granite",
            "minecraft:diorite",
            "minecraft:polished_diorite",
            "minecraft:andesite",
            "minecraft:polished_andesite",
            "",
            "# 使用通配符匹配所有陶瓦方块",
            "minecraft:*_terracotta"
        );
        
        Files.write(filePath, defaultWalls, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default walls config: {}", filePath);
    }
    
    /**
     * 创建默认的栅栏配置文件
     */
    private static void createDefaultFencesConfig(Path filePath) throws IOException {
        List<String> defaultFences = List.of(
            "# ExtendedBlocks - 栅栏配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:netherrack",
            "minecraft:end_stone",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultFences, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default fences config: {}", filePath);
    }
    
    /**
     * 创建默认的栅栏门配置文件
     */
    private static void createDefaultFenceGatesConfig(Path filePath) throws IOException {
        List<String> defaultFenceGates = List.of(
            "# ExtendedBlocks - 栅栏门配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultFenceGates, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default fence gates config: {}", filePath);
    }
    
    /**
     * 创建默认的压力板配置文件
     */
    private static void createDefaultPressurePlatesConfig(Path filePath) throws IOException {
        List<String> defaultPressurePlates = List.of(
            "# ExtendedBlocks - 压力板配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:blackstone",
            "minecraft:polished_blackstone",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultPressurePlates, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default pressure plates config: {}", filePath);
    }
    
    /**
     * 创建默认的铁栏杆配置文件
     */
    private static void createDefaultIronBarsConfig(Path filePath) throws IOException {
        List<String> defaultIronBars = List.of(
            "# ExtendedBlocks - 铁栏杆配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:blackstone",
            "minecraft:polished_blackstone",
            "minecraft:bricks",
            "minecraft:nether_bricks",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultIronBars, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default iron bars config: {}", filePath);
    }
    
    /**
     * 创建默认的按钮配置文件
     */
    private static void createDefaultButtonsConfig(Path filePath) throws IOException {
        List<String> defaultButtons = List.of(
            "# ExtendedBlocks - 按钮配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:blackstone",
            "minecraft:polished_blackstone",
            "minecraft:sandstone",
            "minecraft:red_sandstone",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultButtons, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default buttons config: {}", filePath);
    }
    
    /**
     * 创建默认的活板门配置文件
     */
    private static void createDefaultTrapdoorsConfig(Path filePath) throws IOException {
        List<String> defaultTrapdoors = List.of(
            "# ExtendedBlocks - 活板门配置文件",
            "# 每行一个方块ID，格式: namespace:block_name",
            "# 例如: minecraft:stone 或 modname:custom_block",
            "# 以 # 开头的行是注释",
            "",
            "# 支持通配符:",
            "# * 匹配任意字符序列",
            "# ? 匹配单个字符",
            "",
            "minecraft:stone",
            "minecraft:cobblestone",
            "minecraft:stone_bricks",
            "minecraft:granite",
            "minecraft:diorite",
            "minecraft:andesite",
            "minecraft:glass",
            "minecraft:ice",
            "minecraft:packed_ice",
            "minecraft:blue_ice",
            "",
            "# 使用通配符匹配所有木板方块",
            "minecraft:*_planks"
        );
        
        Files.write(filePath, defaultTrapdoors, StandardCharsets.UTF_8);
        Extendedblocks.LOGGER.info("Created default trapdoors config: {}", filePath);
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
                // 检查是否包含通配符
                if (line.contains("*") || line.contains("?")) {
                    // 处理通配符
                    List<String> matchedBlocks = expandWildcard(line);
                    blocks.addAll(matchedBlocks);
                    Extendedblocks.LOGGER.info("Wildcard '{}' expanded to {} blocks", line, matchedBlocks.size());
                } else {
                    // 验证方块ID格式
                    if (isValidBlockId(line)) {
                        blocks.add(line);
                    } else {
                        Extendedblocks.LOGGER.warn("Invalid block ID format: {} (expected format: namespace:block_name)", line);
                    }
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
     * 展开通配符模式，返回匹配的方块列表
     * 支持的通配符：
     * * - 匹配任意字符序列
     * ? - 匹配单个字符
     * 
     * 例如：
     * minecraft:*_terracotta - 匹配所有陶瓦方块
     * minecraft:?ed_* - 匹配红色相关方块
     * *:stone - 匹配所有模组的石头方块
     */
    private static List<String> expandWildcard(String pattern) {
        List<String> matchedBlocks = new ArrayList<>();
        
        try {
            // 将通配符模式转换为正则表达式
            String regexPattern = wildcardToRegex(pattern);
            Pattern compiledPattern = Pattern.compile(regexPattern);
            
            // 遍历所有注册的方块
            for (ResourceLocation blockLocation : ForgeRegistries.BLOCKS.getKeys()) {
                String blockId = blockLocation.toString();
                if (compiledPattern.matcher(blockId).matches()) {
                    matchedBlocks.add(blockId);
                }
            }
            
            if (matchedBlocks.isEmpty()) {
                Extendedblocks.LOGGER.warn("Wildcard pattern '{}' matched no blocks", pattern);
            } else {
                Extendedblocks.LOGGER.debug("Wildcard pattern '{}' matched blocks: {}", pattern, matchedBlocks);
            }
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error processing wildcard pattern '{}': {}", pattern, e.getMessage());
        }
        
        return matchedBlocks;
    }
    
    /**
     * 将通配符模式转换为正则表达式
     */
    private static String wildcardToRegex(String wildcard) {
        StringBuilder regex = new StringBuilder();
        
        for (int i = 0; i < wildcard.length(); i++) {
            char c = wildcard.charAt(i);
            switch (c) {
                case '*':
                    regex.append(".*");
                    break;
                case '?':
                    regex.append(".");
                    break;
                case '.':
                case '^':
                case '$':
                case '+':
                case '{':
                case '}':
                case '[':
                case ']':
                case '(':
                case ')':
                case '|':
                case '\\':
                    // 转义正则表达式特殊字符
                    regex.append("\\").append(c);
                    break;
                default:
                    regex.append(c);
                    break;
            }
        }
        
        return regex.toString();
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
        
        wallBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        fenceBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        fenceGateBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        pressurePlateBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        ironBarBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        buttonBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
        );
        
        trapdoorBlocks = List.of(
            "minecraft:stone",
            "minecraft:cobblestone"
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
     * 获取墙方块列表
     */
    public static List<String> getWallBlocks() {
        return new ArrayList<>(wallBlocks);
    }
    
    /**
     * 获取栅栏方块列表
     */
    public static List<String> getFenceBlocks() {
        return new ArrayList<>(fenceBlocks);
    }
    
    /**
     * 获取栅栏门方块列表
     */
    public static List<String> getFenceGateBlocks() {
        return new ArrayList<>(fenceGateBlocks);
    }
    
    /**
     * 获取压力板方块列表
     */
    public static List<String> getPressurePlateBlocks() {
        return new ArrayList<>(pressurePlateBlocks);
    }
    
    /**
     * 获取铁栏杆方块列表
     */
    public static List<String> getIronBarBlocks() {
        return new ArrayList<>(ironBarBlocks);
    }
    
    /**
     * 获取按钮方块列表
     */
    public static List<String> getButtonBlocks() {
        return new ArrayList<>(buttonBlocks);
    }
    
    /**
     * 获取活板门方块列表
     */
    public static List<String> getTrapdoorBlocks() {
        return new ArrayList<>(trapdoorBlocks);
    }
    
    /**
     * 重新加载配置文件
     */
    public static void reload() {
        try {
            loadOrCreateSlabsConfig();
            loadOrCreateStairsConfig();
            loadOrCreateWallsConfig();
            loadOrCreateFencesConfig();
            loadOrCreateFenceGatesConfig();
            loadOrCreatePressurePlatesConfig();
            loadOrCreateIronBarsConfig();
            loadOrCreateButtonsConfig();
            loadOrCreateTrapdoorsConfig();
            Extendedblocks.LOGGER.info("Configuration reloaded successfully");
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to reload configuration", e);
        }
    }
    
    /**
     * 保存半砖方块列表到文件
     */
    public static void saveSlabBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, SLABS_CONFIG_FILE);
        slabBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} slab blocks to configuration", blocks.size());
    }
    
    /**
     * 保存楼梯方块列表到文件
     */
    public static void saveStairBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, STAIRS_CONFIG_FILE);
        stairBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} stair blocks to configuration", blocks.size());
    }
    
    /**
     * 保存墙方块列表到文件
     */
    public static void saveWallBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, WALLS_CONFIG_FILE);
        wallBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} wall blocks to configuration", blocks.size());
    }
    
    /**
     * 保存栅栏方块列表到文件
     */
    public static void saveFenceBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, FENCES_CONFIG_FILE);
        fenceBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} fence blocks to configuration", blocks.size());
    }
    
    /**
     * 保存栅栏门方块列表到文件
     */
    public static void saveFenceGateBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, FENCE_GATES_CONFIG_FILE);
        fenceGateBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} fence gate blocks to configuration", blocks.size());
    }
    
    /**
     * 保存压力板方块列表到文件
     */
    public static void savePressurePlateBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, PRESSURE_PLATES_CONFIG_FILE);
        pressurePlateBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} pressure plate blocks to configuration", blocks.size());
    }
    
    /**
     * 保存铁栏杆方块列表到文件
     */
    public static void saveIronBarBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, IRON_BARS_CONFIG_FILE);
        ironBarBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} iron bar blocks to configuration", blocks.size());
    }
    
    /**
     * 保存按钮方块列表到文件
     */
    public static void saveButtonBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, BUTTONS_CONFIG_FILE);
        buttonBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} button blocks to configuration", blocks.size());
    }
    
    /**
     * 保存活板门方块列表到文件
     */
    public static void saveTrapdoorBlocks(List<String> blocks) throws IOException {
        saveBlocksToFile(blocks, TRAPDOORS_CONFIG_FILE);
        trapdoorBlocks = new ArrayList<>(blocks);
        Extendedblocks.LOGGER.info("Saved {} trapdoor blocks to configuration", blocks.size());
    }
    
    /**
     * 保存方块列表到指定文件
     */
    private static void saveBlocksToFile(List<String> blocks, String fileName) throws IOException {
        Path filePath = Paths.get(CONFIG_FOLDER, fileName);
        
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            // 写入文件头注释
            if (fileName.equals(SLABS_CONFIG_FILE)) {
                writer.write("# Configuration file for slab blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_terracotta matches all terracotta blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(STAIRS_CONFIG_FILE)) {
                writer.write("# Configuration file for stair blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_terracotta matches all terracotta blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(WALLS_CONFIG_FILE)) {
                writer.write("# Configuration file for wall blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_terracotta matches all terracotta blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(FENCES_CONFIG_FILE)) {
                writer.write("# Configuration file for fence blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(FENCE_GATES_CONFIG_FILE)) {
                writer.write("# Configuration file for fence gate blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(PRESSURE_PLATES_CONFIG_FILE)) {
                writer.write("# Configuration file for pressure plate blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(IRON_BARS_CONFIG_FILE)) {
                writer.write("# Configuration file for iron bar blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(BUTTONS_CONFIG_FILE)) {
                writer.write("# Configuration file for button blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            } else if (fileName.equals(TRAPDOORS_CONFIG_FILE)) {
                writer.write("# Configuration file for trapdoor blocks\n");
                writer.write("# Add one block ID per line (format: modid:blockname)\n");
                writer.write("# Example: minecraft:stone\n");
                writer.write("# Wildcards are supported:\n");
                writer.write("#   * matches any sequence of characters\n");
                writer.write("#   ? matches a single character\n");
                writer.write("# Example: minecraft:*_planks matches all plank blocks\n");
                writer.write("# Lines starting with # are comments\n\n");
            }
            
            // 写入方块ID
            for (String blockId : blocks) {
                if (blockId != null && !blockId.trim().isEmpty()) {
                    writer.write(blockId.trim());
                    writer.newLine();
                }
            }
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
