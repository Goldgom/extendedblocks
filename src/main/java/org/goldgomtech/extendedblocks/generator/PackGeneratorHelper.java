package org.goldgomtech.extendedblocks.generator;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 数据和资源包生成器的辅助类
 * 包含模型和语言文件生成的具体实现
 */
public class PackGeneratorHelper {
    
    private static final Gson GSON = DataAndResourcePackGenerator.GSON;
    private static final Path RESOURCE_PACK_TEMP = DataAndResourcePackGenerator.RESOURCE_PACK_TEMP;
    
    public static void generateSlabModels(String name) throws IOException {
        String baseBlockName = name.replace("_slab_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // bottom slab
        JsonObject bottomSlab = createSlabModel(texture, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(bottomSlab));
        
        // top slab
        JsonObject topSlab = createSlabModel(texture, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_top.json"), 
                         GSON.toJson(topSlab));
        
        // double slab
        JsonObject doubleSlab = createCubeModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_double.json"), 
                         GSON.toJson(doubleSlab));
    }
    
    public static void generateStairModels(String name) throws IOException {
        String baseBlockName = name.replace("_stairs_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // main stairs
        JsonObject stairs = createStairModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(stairs));
        
        // inner stairs
        JsonObject innerStairs = createInnerStairModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_inner.json"), 
                         GSON.toJson(innerStairs));
        
        // outer stairs
        JsonObject outerStairs = createOuterStairModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_outer.json"), 
                         GSON.toJson(outerStairs));
    }
    
    public static void generateWallModels(String name) throws IOException {
        String baseBlockName = name.replace("_wall_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // wall post
        JsonObject wallPost = createWallPostModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_post.json"), 
                         GSON.toJson(wallPost));
        
        // wall side
        JsonObject wallSide = createWallSideModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_side.json"), 
                         GSON.toJson(wallSide));
        
        // wall side tall
        JsonObject wallSideTall = createWallSideTallModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_side_tall.json"), 
                         GSON.toJson(wallSideTall));
        
        // wall inventory model
        JsonObject wallInventory = createWallInventoryModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_inventory.json"), 
                         GSON.toJson(wallInventory));
    }
    
    public static void generateFenceModels(String name) throws IOException {
        String baseBlockName = name.replace("_fence_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // fence post
        JsonObject fencePost = createFencePostModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_post.json"), 
                         GSON.toJson(fencePost));
        
        // fence side
        JsonObject fenceSide = createFenceSideModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_side.json"), 
                         GSON.toJson(fenceSide));
        
        // fence inventory model
        JsonObject fenceInventory = createFenceInventoryModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_inventory.json"), 
                         GSON.toJson(fenceInventory));
    }
    
    public static void generateFenceGateModels(String name) throws IOException {
        String baseBlockName = name.replace("_fence_gate_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // fence gate closed
        JsonObject fenceGate = createFenceGateModel(texture, false, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(fenceGate));
        
        // fence gate open
        JsonObject fenceGateOpen = createFenceGateModel(texture, true, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_open.json"), 
                         GSON.toJson(fenceGateOpen));
        
        // fence gate wall
        JsonObject fenceGateWall = createFenceGateModel(texture, false, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_wall.json"), 
                         GSON.toJson(fenceGateWall));
        
        // fence gate wall open
        JsonObject fenceGateWallOpen = createFenceGateModel(texture, true, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_wall_open.json"), 
                         GSON.toJson(fenceGateWallOpen));
    }
    
    public static void generatePressurePlateModels(String name) throws IOException {
        String baseBlockName = name.replace("_pressure_plate_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // pressure plate up
        JsonObject pressurePlateUp = createPressurePlateModel(texture, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(pressurePlateUp));
        
        // pressure plate down
        JsonObject pressurePlateDown = createPressurePlateModel(texture, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_down.json"), 
                         GSON.toJson(pressurePlateDown));
    }
    
    public static void generateIronBarModels(String name) throws IOException {
        String baseBlockName = name.replace("_iron_bar_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // iron bar post
        JsonObject ironBarPost = createIronBarPostModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_post.json"), 
                         GSON.toJson(ironBarPost));
        
        // iron bar side
        JsonObject ironBarSide = createIronBarSideModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_side.json"), 
                         GSON.toJson(ironBarSide));
        
        // iron bar side alt
        JsonObject ironBarSideAlt = createIronBarSideAltModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_side_alt.json"), 
                         GSON.toJson(ironBarSideAlt));
    }
    
    public static void generateButtonModels(String name) throws IOException {
        String baseBlockName = name.replace("_button_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // button normal
        JsonObject button = createButtonModel(texture, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(button));
        
        // button pressed
        JsonObject buttonPressed = createButtonModel(texture, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_pressed.json"), 
                         GSON.toJson(buttonPressed));
        
        // button inventory
        JsonObject buttonInventory = createButtonInventoryModel(texture);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_inventory.json"), 
                         GSON.toJson(buttonInventory));
    }
    
    public static void generateTrapdoorModels(String name) throws IOException {
        String baseBlockName = name.replace("_trapdoor_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // trapdoor bottom
        JsonObject trapdoorBottom = createTrapdoorModel(texture, false, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_bottom.json"), 
                         GSON.toJson(trapdoorBottom));
        
        // trapdoor top
        JsonObject trapdoorTop = createTrapdoorModel(texture, false, true);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_top.json"), 
                         GSON.toJson(trapdoorTop));
        
        // trapdoor open
        JsonObject trapdoorOpen = createTrapdoorModel(texture, true, false);
        Files.writeString(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block/" + name + "_open.json"), 
                         GSON.toJson(trapdoorOpen));
    }
    
    public static void generateChineseLanguageFile() throws IOException {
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
        
        // 生成配置中指定的墙壁翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredWalls().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_wall_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "墙";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栅栏翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFences().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_fence_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "栅栏";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栅栏门翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFenceGates().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_fence_gate_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "栅栏门";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的压力板翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredPressurePlates().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_pressure_plate_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "压力板";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栏杆翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredIronBars().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_iron_bar_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "栏杆";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的按钮翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredButtons().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_button_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "按钮";
            langZhCn.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的活板门翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredTrapdoors().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_trapdoor_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getChineseName(blockName) + "活板门";
            langZhCn.addProperty(translationKey, translation);
        }
        
        Path langPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/lang/zh_cn.json");
        Files.writeString(langPath, GSON.toJson(langZhCn));
    }
    
    public static void generateEnglishLanguageFile() throws IOException {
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
        
        // 生成配置中指定的墙壁翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredWalls().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_wall_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Wall";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栅栏翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFences().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_fence_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Fence";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栅栏门翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFenceGates().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_fence_gate_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Fence Gate";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的压力板翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredPressurePlates().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_pressure_plate_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Pressure Plate";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的栏杆翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredIronBars().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_iron_bar_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Bars";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的按钮翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredButtons().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_button_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Button";
            langEnUs.addProperty(translationKey, translation);
        }
        
        // 生成配置中指定的活板门翻译
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredTrapdoors().entrySet()) {
            String name = entry.getKey();
            String blockName = name.replace("_trapdoor_extended", "");
            String translationKey = "block.extendedblocks." + name;
            String translation = getEnglishName(blockName) + " Trapdoor";
            langEnUs.addProperty(translationKey, translation);
        }
        
        Path langPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/lang/en_us.json");
        Files.writeString(langPath, GSON.toJson(langEnUs));
    }
    
    /**
     * 根据方块名称获取基础方块的材质路径
     */
    public static String getBaseBlockTexture(String blockName) {
        // 从配置中的半砖方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getSlabBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的楼梯方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getStairBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的墙壁方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getWallBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的栅栏方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getFenceBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的栅栏门方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getFenceGateBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的压力板方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getPressurePlateBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的栏杆方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getIronBarBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的按钮方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getButtonBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的活板门方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getTrapdoorBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + path;
            }
        }
        
        // 如果没有在配置中找到，尝试从所有已注册的方块中查找
        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
            if (blockId != null && blockId.getPath().equals(blockName)) {
                String namespace = blockId.getNamespace();
                return namespace + ":block/" + blockName;
            }
        }
        
        // 最后的后备方案，使用minecraft命名空间
        return "minecraft:block/" + blockName;
    }
    
    private static String getChineseName(String blockName) {
        // 首先尝试从配置中的完整方块名称获取对应的方块实例
        Block sourceBlock = getSourceBlockFromConfig(blockName);
        
        if (sourceBlock != null) {
            String translationKey = sourceBlock.getDescriptionId();
            Extendedblocks.LOGGER.info("Found source block for {}: {}, translation key: {}", blockName, sourceBlock, translationKey);
            
            // 检查是否在客户端环境
            try {
                // 只在客户端环境下才尝试获取 I18n 翻译
                Class.forName("net.minecraft.client.Minecraft");
                net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
                
                if (minecraft != null) {
                    // 在客户端环境下尝试获取中文翻译，不要求世界已加载
                    try {
                        // 尝试获取中文翻译
                        String translation = getChineseTranslationFromLanguageMap(translationKey);
                        if (translation != null && !translation.equals(translationKey)) {
                            Extendedblocks.LOGGER.info("Found Chinese translation for {}: '{}'", blockName, translation);
                            
                            // 检查翻译是否为中文，如果是则直接使用
                            if (containsChinese(translation)) {
                                Extendedblocks.LOGGER.info("Using Chinese translation for block {}: {}", blockName, translation);
                                return translation;
                            } else {
                                Extendedblocks.LOGGER.info("Translation '{}' for block {} does not contain Chinese characters", translation, blockName);
                            }
                        } else {
                            Extendedblocks.LOGGER.warn("No Chinese translation found for key: {}", translationKey);
                        }
                    } catch (Exception translationException) {
                        Extendedblocks.LOGGER.warn("Failed to get I18n translation for {}: {}", blockName, translationException.getMessage());
                    }
                } else {
                    Extendedblocks.LOGGER.info("Minecraft client not available, using fallback for: {}", blockName);
                }
            } catch (ClassNotFoundException e) {
                // 在服务端环境中，无法访问客户端类
                Extendedblocks.LOGGER.info("Running on server side, cannot access client I18n for: {}", blockName);
            } catch (Exception e) {
                // 其他异常，忽略并使用后备方案
                Extendedblocks.LOGGER.warn("Cannot access client translation for block {}: {}", blockName, e.getMessage());
            }
        } else {
            Extendedblocks.LOGGER.warn("Could not find source block in config for: {}", blockName);
        }
        
        // 如果无法获取翻译，使用方块名称的格式化版本
        String fallbackName = formatBlockNameAsChinese(blockName);
        Extendedblocks.LOGGER.info("Using fallback Chinese name for block {}: {}", blockName, fallbackName);
        return fallbackName;
    }
    
    private static Block getSourceBlockFromConfig(String blockName) {
        java.util.List<java.util.List<String>> allConfigLists = java.util.Arrays.asList(
            BlockConfigManager.getSlabBlocks(),
            BlockConfigManager.getStairBlocks(),
            BlockConfigManager.getWallBlocks(),
            BlockConfigManager.getFenceBlocks(),
            BlockConfigManager.getFenceGateBlocks(),
            BlockConfigManager.getPressurePlateBlocks(),
            BlockConfigManager.getIronBarBlocks(),
            BlockConfigManager.getButtonBlocks(),
            BlockConfigManager.getTrapdoorBlocks()
        );
        
        for (java.util.List<String> configList : allConfigLists) {
            for (String configBlockName : configList) {
                ResourceLocation blockId = new ResourceLocation(configBlockName);
                if (blockId.getPath().equals(blockName)) {
                    Block block = ForgeRegistries.BLOCKS.getValue(blockId);
                    if (block != null) {
                        return block;
                    }
                }
            }
        }
        
        return null;
    }
    
    private static boolean containsChinese(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        for (char c : text.toCharArray()) {
            if ((c >= 0x4E00 && c <= 0x9FFF) || 
                (c >= 0x3400 && c <= 0x4DBF) || 
                (c >= 0x20000 && c <= 0x2A6DF) || 
                (c >= 0x2A700 && c <= 0x2B73F) || 
                (c >= 0x2B740 && c <= 0x2B81F) || 
                (c >= 0x2B820 && c <= 0x2CEAF)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 将方块名称格式化为中文风格的后备名称
     */
    private static String formatBlockNameAsChinese(String blockName) {
        // 简单格式化：将下划线替换为空格，保持原始名称
        // 这样至少保持了方块的识别性，而不会产生错误的英文翻译
        return blockName.replace("_", " ");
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
    
    // 模型创建方法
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
    
    private static JsonObject createWallPostModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/template_wall_post");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createWallSideModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/template_wall_side");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createWallSideTallModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/template_wall_side_tall");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createWallInventoryModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/wall_inventory");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createFencePostModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/fence_post");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createFenceSideModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/fence_side");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createFenceInventoryModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/fence_inventory");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createFenceGateModel(String texture, boolean open, boolean inWall) {
        JsonObject model = new JsonObject();
        
        if (inWall) {
            model.addProperty("parent", open ? "minecraft:block/template_fence_gate_wall_open" : "minecraft:block/template_fence_gate_wall");
        } else {
            model.addProperty("parent", open ? "minecraft:block/template_fence_gate_open" : "minecraft:block/template_fence_gate");
        }
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createPressurePlateModel(String texture, boolean pressed) {
        JsonObject model = new JsonObject();
        
        model.addProperty("parent", pressed ? "minecraft:block/pressure_plate_down" : "minecraft:block/pressure_plate_up");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createIronBarPostModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/iron_bars_post");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bars", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createIronBarSideModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/iron_bars_side");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bars", texture);
        textures.addProperty("edge", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createIronBarSideAltModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/iron_bars_side_alt");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("bars", texture);
        textures.addProperty("edge", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createButtonModel(String texture, boolean pressed) {
        JsonObject model = new JsonObject();
        
        model.addProperty("parent", pressed ? "minecraft:block/button_pressed" : "minecraft:block/button");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createButtonInventoryModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/button_inventory");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    private static JsonObject createTrapdoorModel(String texture, boolean open, boolean top) {
        JsonObject model = new JsonObject();
        
        if (open) {
            model.addProperty("parent", "minecraft:block/template_orientable_trapdoor_open");
        } else if (top) {
            model.addProperty("parent", "minecraft:block/template_orientable_trapdoor_top");
        } else {
            model.addProperty("parent", "minecraft:block/template_orientable_trapdoor_bottom");
        }
        
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", texture);
        model.add("textures", textures);
        
        return model;
    }
    
    /**
     * 从中文语言映射中获取翻译
     * 专门获取中文翻译，不依赖当前游戏语言设置
     */
    private static String getChineseTranslationFromLanguageMap(String translationKey) {
        try {
            net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
            if (minecraft == null) {
                return null;
            }
            
            // 获取资源管理器
            net.minecraft.server.packs.resources.ResourceManager resourceManager = minecraft.getResourceManager();
            if (resourceManager == null) {
                return null;
            }
            
            // 尝试直接从中文语言文件读取翻译
            try {
                // 尝试从不同的来源获取中文语言文件
                ResourceLocation[] chineseLangLocations = {
                    new ResourceLocation("minecraft", "lang/zh_cn.json"),
                    new ResourceLocation("forge", "lang/zh_cn.json")
                };
                
                // 如果翻译键包含模组命名空间，也尝试从该模组的语言文件读取
                String modNamespace = extractModNamespaceFromTranslationKey(translationKey);
                if (modNamespace != null && !modNamespace.equals("minecraft") && !modNamespace.equals("forge")) {
                    // 创建新的数组，包含模组的语言文件
                    ResourceLocation[] expandedLocations = new ResourceLocation[chineseLangLocations.length + 1];
                    System.arraycopy(chineseLangLocations, 0, expandedLocations, 0, chineseLangLocations.length);
                    expandedLocations[expandedLocations.length - 1] = new ResourceLocation(modNamespace, "lang/zh_cn.json");
                    chineseLangLocations = expandedLocations;
                    Extendedblocks.LOGGER.info("Added mod language file: {}:lang/zh_cn.json", modNamespace);
                }
                
                for (ResourceLocation langLocation : chineseLangLocations) {
                    try {
                        // 尝试读取语言文件
                        var resourceOptional = resourceManager.getResource(langLocation);
                        if (resourceOptional.isPresent()) {
                            try (var inputStream = resourceOptional.get().open()) {
                                // 读取JSON内容
                                String jsonContent = new String(inputStream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                                
                                // 检查内容是否为空或空白
                                if (jsonContent == null || jsonContent.trim().isEmpty()) {
                                    Extendedblocks.LOGGER.debug("Empty language file: {}", langLocation);
                                    continue;
                                }
                                
                                // 解析JSON，使用宽松模式
                                com.google.gson.Gson gson = new com.google.gson.GsonBuilder()
                                    .setLenient()
                                    .create();
                                com.google.gson.JsonObject langMap = gson.fromJson(jsonContent, com.google.gson.JsonObject.class);
                                
                                // 查找翻译键
                                if (langMap != null && langMap.has(translationKey)) {
                                    String translation = langMap.get(translationKey).getAsString();
                                    Extendedblocks.LOGGER.info("Found Chinese translation in {} for {}: '{}'", 
                                                              langLocation, translationKey, translation);
                                    return translation;
                                }
                            }
                        }
                    } catch (Exception e) {
                        Extendedblocks.LOGGER.debug("Failed to read from {}: {}", langLocation, e.getMessage());
                    }
                }
                
                // 如果无法直接读取语言文件，尝试使用反射访问语言管理器
                try {
                    net.minecraft.client.resources.language.LanguageManager languageManager = minecraft.getLanguageManager();
                    if (languageManager != null) {
                        // 获取所有可用语言
                        for (net.minecraft.client.resources.language.LanguageInfo languageInfo : languageManager.getLanguages().values()) {
                            if ("zh_cn".equals(languageInfo.region())) {
                                Extendedblocks.LOGGER.info("Found Chinese language: {}", languageInfo.name());
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    Extendedblocks.LOGGER.debug("Failed to access language manager: {}", e.getMessage());
                }
                

                
            } catch (Exception e) {
                Extendedblocks.LOGGER.warn("Failed to access language resources for {}: {}", translationKey, e.getMessage());
            }
            
            return null;
        } catch (Exception e) {
            Extendedblocks.LOGGER.warn("Error getting translation for {}: {}", translationKey, e.getMessage());
            return null;
        }
    }
    
    /**
     * 从翻译键中提取模组命名空间
     * 例如：block.examplemod.special_stone -> examplemod
     */
    public static String extractModNamespaceFromTranslationKey(String translationKey) {
        if (translationKey == null || !translationKey.startsWith("block.")) {
            return null;
        }
        
        String[] parts = translationKey.split("\\.");
        if (parts.length >= 3) {
            String namespace = parts[1];
            // 排除minecraft和forge，因为这些已经在默认列表中
            if (!"minecraft".equals(namespace) && !"forge".equals(namespace)) {
                return namespace;
            }
        }
        
        return null;
    }
}
