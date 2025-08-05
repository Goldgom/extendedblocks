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

import static org.goldgomtech.extendedblocks.generator.PackGeneratorHelper.extractModNamespaceFromTranslationKey;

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
                        // 内角左侧需要额外旋转270度
                        yRot = (yRot + 270) % 360;
                    } else if ("outer_left".equals(shape)) {
                        // 外角左侧需要额外旋转270度
                        yRot = (yRot + 270) % 360;
                    }
                    // inner_right 和 outer_right 使用基础旋转
                    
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
    
    private static void generateWallBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        com.google.gson.JsonArray multipart = new com.google.gson.JsonArray();
        
        // 墙壁中心柱 - 当up=true时显示，或当四周都没有连接时作为默认状态
        JsonObject postPart = new JsonObject();
        JsonObject postWhen = new JsonObject();
        postWhen.addProperty("up", "true");
        postPart.add("when", postWhen);
        JsonObject postModel = new JsonObject();
        postModel.addProperty("model", "extendedblocks:block/" + name + "_post");
        postPart.add("apply", postModel);
        multipart.add(postPart);
        
        // 墙壁连接面 - 每个方向独立连接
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
            int yRotTall = switch (direction) {
                case "south" -> 180;
                case "west" -> 270;
                case "north" -> 0;
                case "east" -> 90;
                default -> 0;
            };
            if (yRotTall != 0) tallSideModel.addProperty("y", yRotTall);
            tallSidePart.add("apply", tallSideModel);
            multipart.add(tallSidePart);
        }
        
        blockstate.add("multipart", multipart);
        
        Path blockstatePath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateFenceBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        com.google.gson.JsonArray multipart = new com.google.gson.JsonArray();
        
        // 栅栏中心柱 - 始终显示
        JsonObject postPart = new JsonObject();
        JsonObject postModel = new JsonObject();
        postModel.addProperty("model", "extendedblocks:block/" + name + "_post");
        postPart.add("apply", postModel);
        multipart.add(postPart);
        
        // 栅栏连接面 - 每个方向独立连接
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
        
        Path blockstatePath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/blockstates/" + name + ".json");
        Files.writeString(blockstatePath, GSON.toJson(blockstate));
    }
    
    private static void generateFenceGateBlockstate(String name, Block block) throws IOException {
        JsonObject blockstate = new JsonObject();
        JsonObject variants = new JsonObject();
        
        // 栅栏门状态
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

                    // 修正旋转：原版模型默认朝向为南，实际贴图为东，整体减去90度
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
    
    private static void generateWallModels(String name) throws IOException {
        String baseBlockName = name.replace("_wall_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // wall post
        JsonObject wallPost = createWallPostModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_post.json"), 
                         GSON.toJson(wallPost));
        
        // wall side
        JsonObject wallSide = createWallSideModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_side.json"), 
                         GSON.toJson(wallSide));
        
        // wall side tall
        JsonObject wallSideTall = createWallSideTallModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_side_tall.json"), 
                         GSON.toJson(wallSideTall));
        
        // wall inventory model
        JsonObject wallInventory = createWallInventoryModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_inventory.json"), 
                         GSON.toJson(wallInventory));
    }
    
    private static void generateFenceModels(String name) throws IOException {
        String baseBlockName = name.replace("_fence_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // fence post
        JsonObject fencePost = createFencePostModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_post.json"), 
                         GSON.toJson(fencePost));
        
        // fence side
        JsonObject fenceSide = createFenceSideModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_side.json"), 
                         GSON.toJson(fenceSide));
        
        // fence inventory model
        JsonObject fenceInventory = createFenceInventoryModel(texture);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_inventory.json"), 
                         GSON.toJson(fenceInventory));
    }
    
    private static void generateFenceGateModels(String name) throws IOException {
        String baseBlockName = name.replace("_fence_gate_extended", "");
        String texture = getBaseBlockTexture(baseBlockName);
        
        // fence gate closed
        JsonObject fenceGate = createFenceGateModel(texture, false, false);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + ".json"), 
                         GSON.toJson(fenceGate));
        
        // fence gate open
        JsonObject fenceGateOpen = createFenceGateModel(texture, true, false);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_open.json"), 
                         GSON.toJson(fenceGateOpen));
        
        // fence gate wall
        JsonObject fenceGateWall = createFenceGateModel(texture, false, true);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_wall.json"), 
                         GSON.toJson(fenceGateWall));
        
        // fence gate wall open
        JsonObject fenceGateWallOpen = createFenceGateModel(texture, true, true);
        Files.writeString(RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/block/" + name + "_wall_open.json"), 
                         GSON.toJson(fenceGateWallOpen));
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
        
        // 从配置中的墙壁方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getWallBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.info("Found texture for wall {}: {}:block/{}", blockName, namespace, path);
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的栅栏方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getFenceBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.info("Found texture for fence {}: {}:block/{}", blockName, namespace, path);
                return namespace + ":block/" + path;
            }
        }
        
        // 从配置中的栅栏门方块列表查找对应的方块
        for (String configBlockName : BlockConfigManager.getFenceGateBlocks()) {
            ResourceLocation blockId = new ResourceLocation(configBlockName);
            String path = blockId.getPath();
            if (path.equals(blockName)) {
                String namespace = blockId.getNamespace();
                Extendedblocks.LOGGER.info("Found texture for fence gate {}: {}:block/{}", blockName, namespace, path);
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
        
        // 生成配置中指定的墙壁物品模型
        for (String name : DynamicBlockRegistry.getConfiguredWalls().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_inventory");
            
            Path itemModelPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 生成配置中指定的栅栏物品模型
        for (String name : DynamicBlockRegistry.getConfiguredFences().keySet()) {
            JsonObject itemModel = new JsonObject();
            itemModel.addProperty("parent", "extendedblocks:block/" + name + "_inventory");
            
            Path itemModelPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/models/item/" + name + ".json");
            Files.writeString(itemModelPath, GSON.toJson(itemModel));
        }
        
        // 生成配置中指定的栅栏门物品模型
        for (String name : DynamicBlockRegistry.getConfiguredFenceGates().keySet()) {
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
        
        Path langPath = RESOURCEPACK_PATH.resolve("assets/extendedblocks/lang/en_us.json");
        Files.writeString(langPath, GSON.toJson(langEnUs));
    }
    
    private static String getChineseName(String blockName) {
        // 尝试从配置中的完整方块名称获取对应的方块实例
        Block sourceBlock = getSourceBlockFromConfig(blockName);
        
        if (sourceBlock != null) {
            // 获取方块的翻译键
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
    
    /**
     * 从配置中获取源方块实例
     */
    private static Block getSourceBlockFromConfig(String blockName) {
        // 检查所有配置列表中的方块
        java.util.List<java.util.List<String>> allConfigLists = java.util.Arrays.asList(
            BlockConfigManager.getSlabBlocks(),
            BlockConfigManager.getStairBlocks(),
            BlockConfigManager.getWallBlocks(),
            BlockConfigManager.getFenceBlocks(),
            BlockConfigManager.getFenceGateBlocks()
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
                                
                                // 解析JSON
                                com.google.gson.JsonObject langMap = new com.google.gson.Gson().fromJson(jsonContent, com.google.gson.JsonObject.class);
                                
                                // 查找翻译键
                                if (langMap.has(translationKey)) {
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
     * 检查字符串是否包含中文字符
     */
    private static boolean containsChinese(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        for (char c : text.toCharArray()) {
            // 检查是否为中文字符范围
            if ((c >= 0x4E00 && c <= 0x9FFF) || // CJK统一汉字
                (c >= 0x3400 && c <= 0x4DBF) || // CJK扩展A
                (c >= 0x20000 && c <= 0x2A6DF) || // CJK扩展B
                (c >= 0x2A700 && c <= 0x2B73F) || // CJK扩展C
                (c >= 0x2B740 && c <= 0x2B81F) || // CJK扩展D
                (c >= 0x2B820 && c <= 0x2CEAF)) { // CJK扩展E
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
    
    // 新的模型创建方法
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
    
    private static JsonObject createWallInventoryModel(String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/wall_inventory");
        
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", texture);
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
