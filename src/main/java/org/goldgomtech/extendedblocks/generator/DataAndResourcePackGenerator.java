package org.goldgomtech.extendedblocks.generator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Config;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;

/**
 * 综合数据包和资源包生成器
 * 负责生成数据包和资源包到临时位置，然后根据配置复制到目标位置
 */
public class DataAndResourcePackGenerator {
    
    static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();
    
    // 生成根目录
    private static final Path GENERATED_ROOT = Paths.get("extendedblocks_generated");
    
    // 资源包和数据包的临时生成位置
    static final Path RESOURCE_PACK_TEMP = GENERATED_ROOT.resolve("resourcepack");
    static final Path DATA_PACK_TEMP = GENERATED_ROOT.resolve("datapack");
    
    // 目标位置
    private static final Path RESOURCE_PACK_TARGET = Paths.get("resourcepacks/ExtendedBlocks_Generated");
    
    /**
     * 生成所有包（资源包和数据包）
     */
    public static void generateAllPacks() {
        try {
            Extendedblocks.LOGGER.info("开始生成扩展方块的资源包和数据包到: {}", GENERATED_ROOT.toAbsolutePath());
            
            // 清理并创建目录结构
            createDirectoryStructure();
            
            // 生成资源包
            generateResourcePack();
            
            // 生成数据包
            generateDataPack();
            
            // 根据配置复制到目标位置
            copyToTargetLocations();
            
            // 保存版本信息用于下次启动时比较
            saveVersionInfo();
            
            Extendedblocks.LOGGER.info("资源包和数据包生成完成！");
            
            // 标记生成完成
            Extendedblocks.markResourcePackGenerated();
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("生成资源包和数据包时出错", e);
        }
    }
    
    private static void createDirectoryStructure() throws IOException {
        // 清理旧文件
        if (Files.exists(GENERATED_ROOT)) {
            deleteRecursively(GENERATED_ROOT);
        }
        
        // 创建基础目录
        Files.createDirectories(GENERATED_ROOT);
        
        // 创建资源包目录结构
        Files.createDirectories(RESOURCE_PACK_TEMP);
        Files.createDirectories(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates"));
        Files.createDirectories(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/block"));
        Files.createDirectories(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item"));
        Files.createDirectories(RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/lang"));
        
        // 创建数据包目录结构
        Files.createDirectories(DATA_PACK_TEMP);
        Files.createDirectories(DATA_PACK_TEMP.resolve("data/extendedblocks/tags/blocks"));
        Files.createDirectories(DATA_PACK_TEMP.resolve("data/extendedblocks/tags/items"));
        Files.createDirectories(DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks"));
        Files.createDirectories(DATA_PACK_TEMP.resolve("data/minecraft/tags/items"));
    }
    
    private static void generateResourcePack() throws IOException {
        Extendedblocks.LOGGER.info("生成资源包...");
        
        // 生成 pack.mcmeta
        generateResourcePackMeta();
        
        // 生成方块状态文件
        generateBlockstates();
        
        // 生成方块模型
        generateBlockModels();
        
        // 生成物品模型
        generateItemModels();
        
        // 生成语言文件
        generateLanguageFiles();
    }
    
    private static void generateDataPack() throws IOException {
        Extendedblocks.LOGGER.info("生成数据包...");
        
        // 生成 pack.mcmeta
        generateDataPackMeta();
        
        // 生成方块标签
        generateBlockTags();
        
        // 生成物品标签
        generateItemTags();
        
        // 生成合成配方
        RecipeGenerator.generateAllRecipes();
        
        // 生成切石机配方
        RecipeGenerator.generateStonecuttingRecipes();
    }
    
    private static void generateResourcePackMeta() throws IOException {
        JsonObject packMeta = new JsonObject();
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", 15); // 1.20.1 格式
        pack.addProperty("description", "Extended Blocks - Generated Resources\\n扩展方块自动生成资源包");
        packMeta.add("pack", pack);
        
        Path packMetaFile = RESOURCE_PACK_TEMP.resolve("pack.mcmeta");
        Files.writeString(packMetaFile, GSON.toJson(packMeta));
    }
    
    private static void generateDataPackMeta() throws IOException {
        JsonObject packMeta = new JsonObject();
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", 15); // 1.20.1 格式
        pack.addProperty("description", "Extended Blocks - Generated Data\\n扩展方块自动生成数据包");
        packMeta.add("pack", pack);
        
        Path packMetaFile = DATA_PACK_TEMP.resolve("pack.mcmeta");
        Files.writeString(packMetaFile, GSON.toJson(packMeta));
    }
    
    private static void generateBlockTags() throws IOException {
        // 生成 minecraft:slabs 标签
        generateSlabTags();
        
        // 生成 minecraft:stairs 标签
        generateStairTags();
        
        // 生成 minecraft:walls 标签
        generateWallTags();
        
        // 生成 minecraft:fences 标签
        generateFenceTags();
        
        // 生成 minecraft:fence_gates 标签
        generateFenceGateTags();
        
        // 生成 minecraft:buttons 标签
        generateButtonTags();
        
        // 生成 minecraft:trapdoors 标签
        generateTrapdoorTags();
        
        // 生成自定义栏杆标签
        generateIronBarTags();
    }
    
    private static void generateSlabTags() throws IOException {
        JsonObject slabTag = new JsonObject();
        slabTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredSlabs().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        slabTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/slabs.json");
        Files.writeString(tagFile, GSON.toJson(slabTag));
    }
    
    private static void generateStairTags() throws IOException {
        JsonObject stairTag = new JsonObject();
        stairTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredStairs().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        stairTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/stairs.json");
        Files.writeString(tagFile, GSON.toJson(stairTag));
    }
    
    private static void generateWallTags() throws IOException {
        JsonObject wallTag = new JsonObject();
        wallTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredWalls().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        wallTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/walls.json");
        Files.writeString(tagFile, GSON.toJson(wallTag));
    }
    
    private static void generateFenceTags() throws IOException {
        JsonObject fenceTag = new JsonObject();
        fenceTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredFences().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        fenceTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/fences.json");
        Files.writeString(tagFile, GSON.toJson(fenceTag));
    }
    
    private static void generateFenceGateTags() throws IOException {
        JsonObject fenceGateTag = new JsonObject();
        fenceGateTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredFenceGates().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        fenceGateTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/fence_gates.json");
        Files.writeString(tagFile, GSON.toJson(fenceGateTag));
    }
    
    private static void generateButtonTags() throws IOException {
        JsonObject buttonTag = new JsonObject();
        buttonTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredButtons().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        buttonTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/buttons.json");
        Files.writeString(tagFile, GSON.toJson(buttonTag));
    }
    
    private static void generateTrapdoorTags() throws IOException {
        JsonObject trapdoorTag = new JsonObject();
        trapdoorTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredTrapdoors().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        trapdoorTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/trapdoors.json");
        Files.writeString(tagFile, GSON.toJson(trapdoorTag));
    }
    
    private static void generateIronBarTags() throws IOException {
        // 栏杆没有专门的minecraft标签，但我们可以创建自定义标签
        JsonObject ironBarTag = new JsonObject();
        ironBarTag.addProperty("replace", false);
        JsonArray values = new JsonArray();
        
        for (String name : DynamicBlockRegistry.getConfiguredIronBars().keySet()) {
            values.add("extendedblocks:" + name);
        }
        
        ironBarTag.add("values", values);
        
        Path tagFile = DATA_PACK_TEMP.resolve("data/extendedblocks/tags/blocks/iron_bars.json");
        Files.writeString(tagFile, GSON.toJson(ironBarTag));
    }
    
    private static void generateItemTags() throws IOException {
        // 复制方块标签到物品标签（大部分情况下物品标签和方块标签一致）
        copyBlockTagsToItemTags();
    }
    
    private static void copyBlockTagsToItemTags() throws IOException {
        String[] tagNames = {"slabs", "stairs", "walls", "fences", "fence_gates", "buttons", "trapdoors"};
        
        for (String tagName : tagNames) {
            Path blockTagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/blocks/" + tagName + ".json");
            Path itemTagFile = DATA_PACK_TEMP.resolve("data/minecraft/tags/items/" + tagName + ".json");
            
            if (Files.exists(blockTagFile)) {
                Files.copy(blockTagFile, itemTagFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        
        // 复制自定义栏杆标签
        Path ironBarBlockTag = DATA_PACK_TEMP.resolve("data/extendedblocks/tags/blocks/iron_bars.json");
        Path ironBarItemTag = DATA_PACK_TEMP.resolve("data/extendedblocks/tags/items/iron_bars.json");
        if (Files.exists(ironBarBlockTag)) {
            Files.copy(ironBarBlockTag, ironBarItemTag, StandardCopyOption.REPLACE_EXISTING);
        }
    }
    
    private static void copyToTargetLocations() throws IOException {
        // 根据配置复制资源包
        if (Config.autoEnableResourcePack) {
            copyResourcePackToTarget();
        } else {
            Extendedblocks.LOGGER.info("Auto-copy resource pack to resourcepacks folder is disabled in configuration");
        }
        
        // 根据配置复制数据包到所有存档
        if (Config.autoCopyDatapackToWorlds) {
            copyDataPackToWorlds();
        } else {
            Extendedblocks.LOGGER.info("Auto-copy datapack to worlds is disabled in configuration");
        }
    }
    
    private static void copyResourcePackToTarget() throws IOException {
        if (Files.exists(RESOURCE_PACK_TEMP)) {
            Extendedblocks.LOGGER.info("复制资源包到: {}", RESOURCE_PACK_TARGET);
            
            // 确保目标目录存在
            Files.createDirectories(RESOURCE_PACK_TARGET.getParent());
            
            // 删除旧的资源包
            if (Files.exists(RESOURCE_PACK_TARGET)) {
                deleteRecursively(RESOURCE_PACK_TARGET);
            }
            
            // 复制新的资源包
            copyRecursively(RESOURCE_PACK_TEMP, RESOURCE_PACK_TARGET);
            
            Extendedblocks.LOGGER.info("资源包复制完成");
        }
    }
    
    private static void copyDataPackToWorlds() throws IOException {
        if (!Files.exists(DATA_PACK_TEMP)) {
            return;
        }
        
        Path savesDir = Paths.get("saves");
        if (!Files.exists(savesDir)) {
            Extendedblocks.LOGGER.warn("存档目录不存在: {}", savesDir);
            return;
        }
        
        try {
            Files.list(savesDir)
                    .filter(Files::isDirectory)
                    .forEach(worldDir -> {
                        try {
                            Path datapacksDir = worldDir.resolve("datapacks");
                            Path targetDatapack = datapacksDir.resolve("ExtendedBlocks_Generated");
                            
                            // 确保 datapacks 目录存在
                            Files.createDirectories(datapacksDir);
                            
                            // 删除旧的数据包
                            if (Files.exists(targetDatapack)) {
                                deleteRecursively(targetDatapack);
                            }
                            
                            // 复制新的数据包
                            copyRecursively(DATA_PACK_TEMP, targetDatapack);
                            
                            // 创建版本文件以跟踪数据包版本
                            String currentConfigHash = generateConfigHash();
                            Path versionFile = targetDatapack.resolve(".version");
                            Files.writeString(versionFile, currentConfigHash);
                            
                            Extendedblocks.LOGGER.info("数据包已复制到存档: {}", worldDir.getFileName());
                            
                        } catch (IOException e) {
                            Extendedblocks.LOGGER.error("复制数据包到存档 {} 时出错", worldDir.getFileName(), e);
                        }
                    });
        } catch (IOException e) {
            Extendedblocks.LOGGER.error("列出存档目录时出错", e);
        }
    }
    
    /**
     * 将数据包复制到指定的世界
     * @param worldName 世界名称（用于客户端的相对路径）
     */
    public static void copyDataPackToWorld(String worldName) {
        Path worldDir = Paths.get("saves").resolve(worldName);
        copyDataPackToWorldPath(worldDir, worldName);
    }
    
    /**
     * 将数据包复制到指定路径的世界
     * @param worldPath 世界的绝对路径
     * @param worldName 世界名称（用于日志）
     */
    public static void copyDataPackToWorldPath(Path worldPath, String worldName) {
        if (!Config.autoCopyDatapackToWorlds) {
            Extendedblocks.LOGGER.debug("Auto-copy datapack to worlds is disabled, skipping copy to world: {}", worldName);
            return;
        }
        
        if (!Files.exists(DATA_PACK_TEMP)) {
            Extendedblocks.LOGGER.warn("Generated datapack not found, cannot copy to world: {}", worldName);
            return;
        }
        
        if (!Files.exists(worldPath)) {
            Extendedblocks.LOGGER.warn("World directory not found: {}", worldPath);
            return;
        }
        
        try {
            Path datapacksDir = worldPath.resolve("datapacks");
            Path targetDatapack = datapacksDir.resolve("ExtendedBlocks_Generated");
            
            // 确保 datapacks 目录存在
            Files.createDirectories(datapacksDir);
            
            // 删除旧的数据包
            if (Files.exists(targetDatapack)) {
                deleteRecursively(targetDatapack);
            }
            
            // 复制新的数据包
            copyRecursively(DATA_PACK_TEMP, targetDatapack);
            
            // 创建版本文件以跟踪数据包版本
            String currentConfigHash = generateConfigHash();
            Path versionFile = targetDatapack.resolve(".version");
            Files.writeString(versionFile, currentConfigHash);
            
            Extendedblocks.LOGGER.info("数据包已复制到世界: {} (路径: {})", worldName, worldPath);
            
        } catch (IOException e) {
            Extendedblocks.LOGGER.error("复制数据包到世界 {} 时出错", worldName, e);
        }
    }
    
    // 以下方法复用 RuntimeResourcePackGenerator 中的实现
    private static void generateBlockstates() throws IOException {
        // 生成配置中指定的半砖的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            generateSlabBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的楼梯的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            generateStairBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的墙壁的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredWalls().entrySet()) {
            generateWallBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的栅栏的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFences().entrySet()) {
            generateFenceBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的栅栏门的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFenceGates().entrySet()) {
            generateFenceGateBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的压力板的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredPressurePlates().entrySet()) {
            generatePressurePlateBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的栏杆的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredIronBars().entrySet()) {
            generateIronBarBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的按钮的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredButtons().entrySet()) {
            generateButtonBlockstate(entry.getKey(), entry.getValue().get());
        }
        
        // 生成配置中指定的活板门的 blockstate
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredTrapdoors().entrySet()) {
            generateTrapdoorBlockstate(entry.getKey(), entry.getValue().get());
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
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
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
                    
                    // 基础朝向旋转
                    int yRot = switch (facing) {
                        case "east" -> 0;
                        case "south" -> 90;
                        case "west" -> 180;
                        case "north" -> 270;
                        default -> 0;
                    };
                    
                    // 内角和外角楼梯需要额外的旋转调整
                    if ("inner_left".equals(shape)) {
                        yRot = (yRot + 270) % 360;
                    } else if ("outer_left".equals(shape)) {
                        yRot = (yRot + 270) % 360;
                    }
                    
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
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateWallBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonArray multipart = new JsonArray();
        
        // 墙壁中心柱
        JsonObject postPart = new JsonObject();
        JsonObject postWhen = new JsonObject();
        postWhen.addProperty("up", "true");
        postPart.add("when", postWhen);
        JsonObject postModel = new JsonObject();
        postModel.addProperty("model", "extendedblocks:block/" + name + "_post");
        postPart.add("apply", postModel);
        multipart.add(postPart);
        
        // 墙壁连接面
        String[] directions = {"north", "south", "east", "west"};
        for (String direction : directions) {
            // 低连接状态
            JsonObject sidePart = new JsonObject();
            JsonObject when = new JsonObject();
            when.addProperty(direction, "low");
            sidePart.add("when", when);

            JsonObject sideModel = new JsonObject();
            sideModel.addProperty("model", "extendedblocks:block/" + name + "_side");
            int yRot = switch (direction) {
                case "south" -> 180;
                case "west" -> 270;
                case "north" -> 0;
                case "east" -> 90;
                default -> 0;
            };
            if (yRot != 0) sideModel.addProperty("y", yRot);
            sidePart.add("apply", sideModel);
            multipart.add(sidePart);

            // 高连接状态
            JsonObject tallSidePart = new JsonObject();
            JsonObject tallWhen = new JsonObject();
            tallWhen.addProperty(direction, "tall");
            tallSidePart.add("when", tallWhen);

            JsonObject tallSideModel = new JsonObject();
            tallSideModel.addProperty("model", "extendedblocks:block/" + name + "_side_tall");
            if (yRot != 0) tallSideModel.addProperty("y", yRot);
            tallSidePart.add("apply", tallSideModel);
            multipart.add(tallSidePart);
        }
        
        blockstate.add("multipart", multipart);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateFenceBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonArray multipart = new JsonArray();
        
        // 栅栏中心柱
        JsonObject postPart = new JsonObject();
        JsonObject postModel = new JsonObject();
        postModel.addProperty("model", "extendedblocks:block/" + name + "_post");
        postPart.add("apply", postModel);
        multipart.add(postPart);
        
        // 栅栏连接面
        String[] directions = {"north", "south", "east", "west"};
        for (String direction : directions) {
            JsonObject sidePart = new JsonObject();
            JsonObject when = new JsonObject();
            when.addProperty(direction, "true");
            sidePart.add("when", when);

            JsonObject sideModel = new JsonObject();
            sideModel.addProperty("model", "extendedblocks:block/" + name + "_side");
            int yRot = switch (direction) {
                case "south" -> 180;
                case "west" -> 270;
                case "north" -> 0;
                case "east" -> 90;
                default -> 0;
            };
            if (yRot != 0) sideModel.addProperty("y", yRot);
            sidePart.add("apply", sideModel);
            multipart.add(sidePart);
        }
        
        blockstate.add("multipart", multipart);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateFenceGateBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        String[] facings = {"north", "south", "east", "west"};
        String[] inWalls = {"true", "false"};
        String[] opens = {"true", "false"};

        for (String facing : facings) {
            for (String inWall : inWalls) {
                for (String open : opens) {
                    JsonObject variant = new JsonObject();
                    String modelSuffix = "true".equals(open) ? "_open" : "";
                    if ("true".equals(inWall)) modelSuffix += "_wall";

                    variant.addProperty("model", "extendedblocks:block/" + name + modelSuffix);

                    int yRot = switch (facing) {
                        case "north" -> 180;
                        case "south" -> 0;
                        case "west" -> 90;
                        case "east" -> 270;
                        default -> 0;
                    };
                    if (yRot != 0) variant.addProperty("y", yRot);

                    String key = String.format("facing=%s,in_wall=%s,open=%s", facing, inWall, open);
                    variants.add(key, variant);
                }
            }
        }
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generatePressurePlateBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        // pressure plate not powered
        JsonObject notPowered = new JsonObject();
        notPowered.addProperty("model", "extendedblocks:block/" + name);
        variants.add("powered=false", notPowered);
        
        // pressure plate powered
        JsonObject powered = new JsonObject();
        powered.addProperty("model", "extendedblocks:block/" + name + "_down");
        variants.add("powered=true", powered);
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateIronBarBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonArray multipart = new JsonArray();
        
        // 栏杆中心柱
        JsonObject postPart = new JsonObject();
        JsonObject postModel = new JsonObject();
        postModel.addProperty("model", "extendedblocks:block/" + name + "_post");
        postPart.add("apply", postModel);
        multipart.add(postPart);
        
        // 栏杆连接面 - 每个方向只添加一个侧面模型
        String[] directions = {"north", "south", "east", "west"};
        for (String direction : directions) {
            JsonObject sidePart = new JsonObject();
            JsonObject when = new JsonObject();
            when.addProperty(direction, "true");
            sidePart.add("when", when);

            JsonObject sideModel = new JsonObject();
            sideModel.addProperty("model", "extendedblocks:block/" + name + "_side");
            int yRot = switch (direction) {
                case "south" -> 180;
                case "west" -> 270;
                case "north" -> 0;
                case "east" -> 90;
                default -> 0;
            };
            if (yRot != 0) sideModel.addProperty("y", yRot);
            
            sidePart.add("apply", sideModel);
            multipart.add(sidePart);
        }
        
        blockstate.add("multipart", multipart);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateButtonBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        String[] faces = {"floor", "wall", "ceiling"};
        String[] facings = {"north", "south", "east", "west"};
        String[] poweredStates = {"true", "false"};
        
        for (String face : faces) {
            for (String facing : facings) {
                for (String powered : poweredStates) {
                    JsonObject variant = new JsonObject();
                    
                    String modelName = "extendedblocks:block/" + name;
                    if ("true".equals(powered)) {
                        modelName += "_pressed";
                    }
                    variant.addProperty("model", modelName);
                    
                    // 设置旋转
                    if ("wall".equals(face)) {
                        variant.addProperty("x", 90);
                        variant.addProperty("uvlock", true);
                        int yRot = switch (facing) {
                            case "north" -> 180;
                            case "south" -> 0;
                            case "west" -> 90;
                            case "east" -> 270;
                            default -> 0;
                        };
                        if (yRot != 0) variant.addProperty("y", yRot);
                    } else if ("ceiling".equals(face)) {
                        variant.addProperty("x", 180);
                        int yRot = switch (facing) {
                            case "north" -> 180;
                            case "south" -> 0;
                            case "west" -> 90;
                            case "east" -> 270;
                            default -> 0;
                        };
                        if (yRot != 0) variant.addProperty("y", yRot);
                    } else { // floor
                        int yRot = switch (facing) {
                            case "north" -> 180;
                            case "south" -> 0;
                            case "west" -> 90;
                            case "east" -> 270;
                            default -> 0;
                        };
                        if (yRot != 0) variant.addProperty("y", yRot);
                    }
                    
                    String key = String.format("face=%s,facing=%s,powered=%s", face, facing, powered);
                    variants.add(key, variant);
                }
            }
        }
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateTrapdoorBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        String[] facings = {"north", "south", "east", "west"};
        String[] halfs = {"bottom", "top"};
        String[] opens = {"true", "false"};
        
        for (String facing : facings) {
            for (String half : halfs) {
                for (String open : opens) {
                    JsonObject variant = new JsonObject();
                    
                    if ("true".equals(open)) {
                        variant.addProperty("model", "extendedblocks:block/" + name + "_open");
                        
                        // 活板门打开时的旋转：facing表示活板门附着的方块面
                        // 修正旋转方向，确保活板门向正确方向打开
                        int yRot = switch (facing) {
                            case "north" -> 0;    // 附着在北面，向南打开
                            case "south" -> 180;  // 附着在南面，向北打开
                            case "east" -> 90;    // 附着在东面，向西打开
                            case "west" -> 270;   // 附着在西面，向东打开
                            default -> 0;
                        };
                        if (yRot != 0) variant.addProperty("y", yRot);
                        
                        if ("top".equals(half)) {
                            variant.addProperty("x", 180);
                            variant.addProperty("z", 180);
                        }
                    } else {
                        if ("top".equals(half)) {
                            variant.addProperty("model", "extendedblocks:block/" + name + "_top");
                        } else {
                            variant.addProperty("model", "extendedblocks:block/" + name + "_bottom");
                        }
                    }
                    
                    String key = String.format("facing=%s,half=%s,open=%s", facing, half, open);
                    variants.add(key, variant);
                }
            }
        }
        
        blockstate.add("variants", variants);
        
        Path blockstatePath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    // 这里需要继续实现 generateBlockModels, generateItemModels, generateLanguageFiles 等方法
    // 为了保持文件大小合理，我将在下一个文件中继续实现这些方法
    
    private static void generateBlockModels() throws IOException {
        // 复用现有的模型生成逻辑，但输出到新的路径
        // 这里先实现基本框架，具体实现可以从 RuntimeResourcePackGenerator 复制
        
        // 生成配置中指定的半砖模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredSlabs().entrySet()) {
            generateSlabModels(entry.getKey());
        }
        
        // 生成配置中指定的楼梯模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredStairs().entrySet()) {
            generateStairModels(entry.getKey());
        }
        
        // 生成配置中指定的墙壁模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredWalls().entrySet()) {
            generateWallModels(entry.getKey());
        }
        
        // 生成配置中指定的栅栏模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFences().entrySet()) {
            generateFenceModels(entry.getKey());
        }
        
        // 生成配置中指定的栅栏门模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredFenceGates().entrySet()) {
            generateFenceGateModels(entry.getKey());
        }
        
        // 生成配置中指定的压力板模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredPressurePlates().entrySet()) {
            generatePressurePlateModels(entry.getKey());
        }
        
        // 生成配置中指定的栏杆模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredIronBars().entrySet()) {
            generateIronBarModels(entry.getKey());
        }
        
        // 生成配置中指定的按钮模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredButtons().entrySet()) {
            generateButtonModels(entry.getKey());
        }
        
        // 生成配置中指定的活板门模型
        for (Map.Entry<String, RegistryObject<Block>> entry : DynamicBlockRegistry.getConfiguredTrapdoors().entrySet()) {
            generateTrapdoorModels(entry.getKey());
        }
    }
    
    private static void generateItemModels() throws IOException {
        // 实现物品模型生成逻辑
        // 半砖物品模型
        for (String name : DynamicBlockRegistry.getConfiguredSlabs().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 楼梯物品模型
        for (String name : DynamicBlockRegistry.getConfiguredStairs().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 墙壁物品模型
        for (String name : DynamicBlockRegistry.getConfiguredWalls().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_inventory");
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 栅栏物品模型
        for (String name : DynamicBlockRegistry.getConfiguredFences().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_inventory");
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 栅栏门物品模型
        for (String name : DynamicBlockRegistry.getConfiguredFenceGates().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 压力板物品模型
        for (String name : DynamicBlockRegistry.getConfiguredPressurePlates().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name);
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 栏杆物品模型
        for (String name : DynamicBlockRegistry.getConfiguredIronBars().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            
            // 获取基础方块纹理用于物品图标
            String baseBlockName = name.replace("_iron_bar_extended", "");
            String texture = PackGeneratorHelper.getBaseBlockTexture(baseBlockName);
            textures.addProperty("layer0", texture);
            itemModel.add("textures", textures);
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 按钮物品模型
        for (String name : DynamicBlockRegistry.getConfiguredButtons().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_inventory");
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 活板门物品模型
        for (String name : DynamicBlockRegistry.getConfiguredTrapdoors().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_bottom");
            
            Path itemModelPath = RESOURCE_PACK_TEMP.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
    }
    
    private static void generateLanguageFiles() throws IOException {
        // 实现语言文件生成逻辑
        generateChineseLanguageFile();
        generateEnglishLanguageFile();
    }
    
    // 工具方法
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.exists(path)) {
            Files.walk(path)
                    .sorted((a, b) -> b.compareTo(a)) // 逆序删除，先删除子文件再删除父目录
                    .forEach(p -> {
                        try {
                            Files.delete(p);
                        } catch (IOException e) {
                            Extendedblocks.LOGGER.error("删除文件失败: {}", p, e);
                        }
                    });
        }
    }
    
    private static void copyRecursively(Path source, Path target) throws IOException {
        Files.walk(source)
                .forEach(src -> {
                    try {
                        Path dest = target.resolve(source.relativize(src));
                        if (Files.isDirectory(src)) {
                            Files.createDirectories(dest);
                        } else {
                            Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
                        }
                    } catch (IOException e) {
                        Extendedblocks.LOGGER.error("复制文件失败: {} -> {}", src, target, e);
                    }
                });
    }
    
    // 委托给辅助类进行具体实现
    private static void generateSlabModels(String name) throws IOException {
        PackGeneratorHelper.generateSlabModels(name);
    }
    
    private static void generateStairModels(String name) throws IOException {
        PackGeneratorHelper.generateStairModels(name);
    }
    
    private static void generateWallModels(String name) throws IOException {
        PackGeneratorHelper.generateWallModels(name);
    }
    
    private static void generateFenceModels(String name) throws IOException {
        PackGeneratorHelper.generateFenceModels(name);
    }
    
    private static void generateFenceGateModels(String name) throws IOException {
        PackGeneratorHelper.generateFenceGateModels(name);
    }
    
    private static void generatePressurePlateModels(String name) throws IOException {
        PackGeneratorHelper.generatePressurePlateModels(name);
    }
    
    private static void generateIronBarModels(String name) throws IOException {
        PackGeneratorHelper.generateIronBarModels(name);
    }
    
    private static void generateButtonModels(String name) throws IOException {
        PackGeneratorHelper.generateButtonModels(name);
    }
    
    private static void generateTrapdoorModels(String name) throws IOException {
        PackGeneratorHelper.generateTrapdoorModels(name);
    }
    
    private static void generateChineseLanguageFile() throws IOException {
        PackGeneratorHelper.generateChineseLanguageFile();
    }
    
    private static void generateEnglishLanguageFile() throws IOException {
        PackGeneratorHelper.generateEnglishLanguageFile();
    }
    
    /**
     * 保存版本信息用于下次启动时比较
     */
    private static void saveVersionInfo() {
        try {
            String configHash = generateConfigHash();
            
            // 保存到资源包目录
            Path resourcePackVersionFile = RESOURCE_PACK_TARGET.resolve(".version");
            Files.createDirectories(RESOURCE_PACK_TARGET);
            Files.writeString(resourcePackVersionFile, configHash);
            
            Extendedblocks.LOGGER.info("Saved resource pack version: {}", configHash);
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error saving version info", e);
        }
    }
    
    /**
     * 生成配置哈希值用于版本比较
     */
    public static String generateConfigHash() {
        try {
            StringBuilder configData = new StringBuilder();
            
            // 添加所有配置数据
            configData.append("slabs:").append(BlockConfigManager.getSlabBlocks().toString());
            configData.append("stairs:").append(BlockConfigManager.getStairBlocks().toString());
            configData.append("walls:").append(BlockConfigManager.getWallBlocks().toString());
            configData.append("fences:").append(BlockConfigManager.getFenceBlocks().toString());
            configData.append("fence_gates:").append(BlockConfigManager.getFenceGateBlocks().toString());
            configData.append("pressure_plates:").append(BlockConfigManager.getPressurePlateBlocks().toString());
            configData.append("iron_bars:").append(BlockConfigManager.getIronBarBlocks().toString());
            configData.append("buttons:").append(BlockConfigManager.getButtonBlocks().toString());
            configData.append("trapdoors:").append(BlockConfigManager.getTrapdoorBlocks().toString());
            
            // 添加配置选项
            configData.append("auto_enable:").append(Config.autoEnableResourcePack);
            configData.append("auto_copy_datapack:").append(Config.autoCopyDatapackToWorlds);
            
            // 计算哈希值
            String data = configData.toString();
            return String.valueOf(data.hashCode());
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error generating config hash", e);
            return "error";
        }
    }
}
