package org.goldgomtech.extendedblocks.resourcepack;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Config;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * 运行时资源包生成器
 * 在模组启动时动态生成资源包到 resourcepacks 文件夹
 */
public class RuntimeResourcePackGenerator {
    
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()  // 禁用HTML转义，避免=被转义为\u003d
            .create();
    private static final Path RESOURCEPACK_PATH = Paths.get("resourcepacks/ExtendedBlocks_Generated");
    
    /**
     * 生成完整的资源包
     */
    public static void generateResourcePack() {
        try {
            Extendedblocks.LOGGER.info("开始生成运行时资源包到: {}", RESOURCEPACK_PATH.toAbsolutePath());
            
            // 创建资源包目录结构
            createDirectoryStructure();
            
            // 生成 pack.mcmeta
            generatePackMcmeta();
            
            // 生成方块状态文件
            generateBlockstates();
            
            // 生成方块模型
            generateBlockModels();
            
            // 生成物品模型
            generateItemModels();
            
            // 生成语言文件
            generateLanguageFiles();
            
            Extendedblocks.LOGGER.info("Resource pack generation completed!");
            
            // 根据配置决定是否自动启用生成的资源包
            if (Config.autoEnableResourcePack) {
                tryEnableResourcePack();
            } else {
                Extendedblocks.LOGGER.info("Auto-enable resource pack feature is disabled in configuration");
            }
            
            // 标记资源包生成完成
            Extendedblocks.markResourcePackGenerated();
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error occurred while generating resource pack", e);
        }
    }
    
    private static void createDirectoryStructure() throws IOException {
        // 创建基础目录
        Files.createDirectories(RESOURCEPACK_PATH);
        Files.createDirectories(RESOURCEPACK_PATH.resolve("assets/extendedblocks/blockstates"));
        Files.createDirectories(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block"));
        Files.createDirectories(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/item"));
        Files.createDirectories(RESOURCEPACK_PATH.resolve("assets/extendedblocks/lang"));
    }
    
    private static void generatePackMcmeta() throws IOException {
        JsonObject packMeta = new JsonObject();
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", 15); // 1.20.1 格式
        pack.addProperty("description", "Extended Blocks - Runtime Generated Resources\\n自动生成的扩展方块资源包");
        packMeta.add("pack", pack);
        
        Path packMetaFile = RESOURCEPACK_PATH.resolve("pack.mcmeta");
        Files.writeString(packMetaFile, GSON.toJson(packMeta));
    }
    
    private static void generateBlockstates() throws IOException {
        // 生成配置中指定的半砖的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            generateSlabBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的楼梯的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            generateStairBlockstate(entry.getKey(), entry.getValue().get());
        }
    }
    
    private static void generateSlabBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        // bottom slab
        JsonObject bottom = new JsonObject();
        bottom.addProperty("model", "extendedblocks:block/" + name);
        variants.add("type=bottom", bottom);
        
        // top slab
        JsonObject top = new JsonObject();
        top.addProperty("model", "extendedblocks:block/" + name + "_top");
        variants.add("type=top", top);
        
        // double slab
        JsonObject doubleVariant = new JsonObject();
        doubleVariant.addProperty("model", "extendedblocks:block/" + name + "_double");
        variants.add("type=double", doubleVariant);
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateStairBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        // 生成所有楼梯状态的变体
        String[] facings = {"east", "west", "south", "north"};
        String[] halfs = {"bottom", "top"};
        String[] shapes = {"straight", "inner_left", "inner_right", "outer_left", "outer_right"};
        
        for (String facing : facings) {
            for (String half : halfs) {
                for (String shape : shapes) {
                    JsonObject variant = new JsonObject();
                    String modelName = switch (shape) {
                        case "inner_left", "inner_right" -> "extendedblocks:block/" + name + "_inner";
                        case "outer_left", "outer_right" -> "extendedblocks:block/" + name + "_outer";
                        default -> "extendedblocks:block/" + name;
                    };
                    variant.addProperty("model", modelName);
                    
                    // 添加旋转
                    int yRot = switch (facing) {
                        case "east" -> 0;
                        case "south" -> 90;
                        case "west" -> 180;
                        case "north" -> 270;
                        default -> 0;
                    };
                    if (yRot != 0) variant.addProperty("y", yRot);
                    
                    if ("top".equals(half)) {
                        variant.addProperty("x", 180);
                        variant.addProperty("uvlock", true);
                    }
                    
                    String key = String.format("facing=%s,half=%s,shape=%s", facing, half, shape);
                    variants.add(key, variant);
                }
            }
        }
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateBlockModels() throws IOException {
        // 生成配置中指定的半砖模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            generateSlabModels(entry.getKey());
        }
        
        // 生成配置中指定的楼梯模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            generateStairModels(entry.getKey());
        }
    }
    
    private static void generateSlabModels(String name) throws IOException {
        String baseBlockName = name.replace("_slab_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // bottom slab
        JsonObject bottomSlab = createSlabModel(texture, false);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(bottomSlab));
        
        // top slab
        JsonObject topSlab = createSlabModel(texture, true);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_top.json"), 
                         GSON.toJson(topSlab));
        
        // double slab
        JsonObject doubleSlab = createCubeModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_double.json"), 
                         GSON.toJson(doubleSlab));
    }
    
    private static void generateStairModels(String name) throws IOException {
        String baseBlockName = name.replace("_stairs_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // main stairs
        JsonObject stairs = createStairModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(stairs));
        
        // inner stairs
        JsonObject innerStairs = createInnerStairModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_inner.json"), 
                         GSON.toJson(innerStairs));
        
        // outer stairs
        JsonObject outerStairs = createOuterStairModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_outer.json"), 
                         GSON.toJson(outerStairs));
    }
    
    /**
     * 根据方块名称获取基础方块的材质路径
     * 自动从配置中的方块名称推导纹理路径，支持模组方块
     */
    private static String getBaseBlockTexture(String blockName) {
        // 从配置中的半砖方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getSlabBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                // 返回完整的纹理路径，包含命名空间
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.info("Found texture for slab {}: {}:block/{}", blockName, namespace, path);
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的楼梯方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getStairBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                // 返回完整的纹理路径，包含命名空间
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.info("Found texture for stairs {}: {}:block/{}", blockName, namespace, path);
                return namespace + ":block/" + path;
            }

        }
        
        // 如果没有在配置中找到，尝试从所有已注册的方块中查找
        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
            if (blockId != null && blockId.getPath().equals(blockName)) {
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.warn("Block {} not found in config, using fallback texture: {}:block/{}", blockName, namespace, blockName);
                return namespace + ":block/" + blockName;
            }
        }
        
        // 最后的后备方案，使用minecraft命名空间
        Extendedblocks.LOGGER.warn("Could not find block {} in registry, using minecraft fallback", blockName);
        return "minecraft:block/" + blockName;
    }
    
    private static JsonObject createSlabModel(String texture, boolean isTop) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", isTop ? "minecraft:block/slab_top" : "minecraft:block/slab");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture);
        textures.addProperty("top", texture);
        textures.addProperty("side", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createCubeModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("all", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createStairModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/stairs");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture);
        textures.addProperty("top", texture);
        textures.addProperty("side", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createInnerStairModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/inner_stairs");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture);
        textures.addProperty("top", texture);
        textures.addProperty("side", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createOuterStairModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/outer_stairs");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture);
        textures.addProperty("top", texture);
        textures.addProperty("side", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static void generateItemModels() throws IOException {
        // 生成配置中指定的半砖物品模型
        for (String name : DynamicBlockRegistry.getConfiguredSlabs().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 生成配置中指定的楼梯物品模型
        for (String name : DynamicBlockRegistry.getConfiguredStairs().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
    }
    
    private static void generateLanguageFiles() throws IOException {
        // 生成中文语言文件
        generateChineseLanguageFile();
        // 生成英文语言文件
        generateEnglishLanguageFile();
    }
    
    private static void generateChineseLanguageFile() throws IOException {
        JsonObject langZhCn = new JsonObject();
        
        // 生成配置中指定的半砖翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_slab_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "半砖";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的楼梯翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_stairs_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "楼梯";
            langZhCn.addProperty(translationKey, translation);
        }
        
        Path langPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/lang/zh_cn.json");
        Files.writeString(langPath, GSON.toJson(langZhCn));
    }
    
    private static void generateEnglishLanguageFile() throws IOException {
        JsonObject langEnUs = new JsonObject();
        
        // 生成配置中指定的半砖翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_slab_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Slab";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的楼梯翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_stairs_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Stairs";
            langEnUs.addProperty(translationKey, translation);
        }
        
        Path langPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/lang/en_us.json");
        Files.writeString(langPath, GSON.toJson(langEnUs));
    }
    
    private static String getChineseName(String blockName) {
        // 首先尝试从已知的翻译映射获取
        String knownTranslation = switch (blockName) {
            case "stone" -> "石头";
            case "dirt" -> "泥土";
            case "cobblestone" -> "圆石";
            case "glass" -> "玻璃";
            case "sand" -> "沙子";
            case "gravel" -> "沙砾";
            case "netherrack" -> "地狱岩";
            case "end_stone" -> "末地石";
            case "obsidian" -> "黑曜石";
            case "ice" -> "冰";
            case "packed_ice" -> "浮冰";
            case "blue_ice" -> "蓝冰";
            case "terracotta" -> "陶瓦";
            case "white_terracotta" -> "白色陶瓦";
            case "orange_terracotta" -> "橙色陶瓦";
            case "magenta_terracotta" -> "品红色陶瓦";
            case "light_blue_terracotta" -> "淡蓝色陶瓦";
            case "yellow_terracotta" -> "黄色陶瓦";
            case "lime_terracotta" -> "黄绿色陶瓦";
            case "pink_terracotta" -> "粉红色陶瓦";
            case "gray_terracotta" -> "灰色陶瓦";
            case "light_gray_terracotta" -> "淡灰色陶瓦";
            case "cyan_terracotta" -> "青色陶瓦";
            case "purple_terracotta" -> "紫色陶瓦";
            case "blue_terracotta" -> "蓝色陶瓦";
            case "brown_terracotta" -> "棕色陶瓦";
            case "green_terracotta" -> "绿色陶瓦";
            case "red_terracotta" -> "红色陶瓦";
            case "black_terracotta" -> "黑色陶瓦";
            default -> null;
        };
        
        if (knownTranslation != null) {
            return knownTranslation;
        }
        
        // 对于模组方块，尝试生成一个合理的中文名称
        // 将下划线替换为空格，然后使用英文格式
        String[] words = blockName.split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!result.isEmpty()) result.append(" ");
            result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1).toLowerCase());
        }
        
        Extendedblocks.LOGGER.info("Generated Chinese name for mod block {}: {}", blockName, result.toString());
        return result.toString();
    }
    
    private static String getEnglishName(String blockName) {
        return switch (blockName) {
            case "stone" -> "Stone";
            case "dirt" -> "Dirt";
            case "cobblestone" -> "Cobblestone";
            case "glass" -> "Glass";
            case "sand" -> "Sand";
            case "gravel" -> "Gravel";
            case "netherrack" -> "Netherrack";
            case "end_stone" -> "End Stone";
            case "obsidian" -> "Obsidian";
            case "ice" -> "Ice";
            case "packed_ice" -> "Packed Ice";
            case "blue_ice" -> "Blue Ice";
            case "terracotta" -> "Terracotta";
            case "white_terracotta" -> "White Terracotta";
            case "orange_terracotta" -> "Orange Terracotta";
            case "magenta_terracotta" -> "Magenta Terracotta";
            case "light_blue_terracotta" -> "Light Blue Terracotta";
            case "yellow_terracotta" -> "Yellow Terracotta";
            case "lime_terracotta" -> "Lime Terracotta";
            case "pink_terracotta" -> "Pink Terracotta";
            case "gray_terracotta" -> "Gray Terracotta";
            case "light_gray_terracotta" -> "Light Gray Terracotta";
            case "cyan_terracotta" -> "Cyan Terracotta";
            case "purple_terracotta" -> "Purple Terracotta";
            case "blue_terracotta" -> "Blue Terracotta";
            case "brown_terracotta" -> "Brown Terracotta";
            case "green_terracotta" -> "Green Terracotta";
            case "red_terracotta" -> "Red Terracotta";
            case "black_terracotta" -> "Black Terracotta";
            default -> {
                // 将下划线替换为空格并首字母大写
                String[] words = blockName.split("_");
                StringBuilder result = new StringBuilder();
                for (String word : words) {
                    if (!result.isEmpty()) result.append(" ");
                    result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1).toLowerCase());
                }
                yield result.toString();
            }
        };
    }
    
    /**
     * 尝试自动启用生成的资源包
     */
    private static void tryEnableResourcePack() {
        try {
            // 创建一个标记文件，指示需要启用资源包
            Path enableFlagFile = RESOURCEPACK_PATH.resolve(".auto_enable");
            Files.writeString(enableFlagFile, "auto_enable_on_next_launch");
            Extendedblocks.LOGGER.info("已创建资源包自动启用标记文件");
        } catch (IOException e) {
            Extendedblocks.LOGGER.error("创建资源包启用标记时出错", e);
        }
    }
}
