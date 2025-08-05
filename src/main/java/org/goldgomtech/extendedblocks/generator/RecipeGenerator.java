package org.goldgomtech.extendedblocks.generator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * 配方生成器
 * 负责为所有扩展方块生成合成配方
 */
public class RecipeGenerator {
    
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();
    
    // 从DataAndResourcePackGenerator获取数据包路径
    private static final Path DATA_PACK_TEMP = DataAndResourcePackGenerator.DATA_PACK_TEMP;
    
    /**
     * 生成所有方块的合成配方
     */
    public static void generateAllRecipes() throws IOException {
        Extendedblocks.LOGGER.info("开始生成扩展方块的合成配方...");
        
        // 确保配方目录存在
        Files.createDirectories(DATA_PACK_TEMP.resolve("data/extendedblocks/recipes"));
        
        // 生成各种方块类型的配方
        generateSlabRecipes();
        generateStairRecipes();
        generateWallRecipes();
        generateFenceRecipes();
        generateFenceGateRecipes();
        generatePressurePlateRecipes();
        generateIronBarRecipes();
        generateButtonRecipes();
        generateTrapdoorRecipes();
        
        Extendedblocks.LOGGER.info("合成配方生成完成！");
    }
    
    /**
     * 生成半砖配方
     * 模式：3个基础方块横向排列 -> 6个半砖
     */
    private static void generateSlabRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredSlabs().keySet()) {
            String baseBlockName = name.replace("_slab_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("###");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 6);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成楼梯配方
     * 模式：阶梯状排列 -> 4个楼梯
     */
    private static void generateStairRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredStairs().keySet()) {
            String baseBlockName = name.replace("_stairs_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式（楼梯形状）
            JsonArray pattern = new JsonArray();
            pattern.add("#  ");
            pattern.add("## ");
            pattern.add("###");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 4);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成墙壁配方
     * 模式：2x3排列 -> 6个墙壁
     */
    private static void generateWallRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredWalls().keySet()) {
            String baseBlockName = name.replace("_wall_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("###");
            pattern.add("###");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 6);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成栅栏配方
     * 模式：基础方块和木棍组合 -> 3个栅栏
     */
    private static void generateFenceRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredFences().keySet()) {
            String baseBlockName = name.replace("_fence_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("#S#");
            pattern.add("#S#");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject blockIngredient = new JsonObject();
            blockIngredient.addProperty("item", baseBlockName);
            key.add("#", blockIngredient);
            
            JsonObject stickIngredient = new JsonObject();
            stickIngredient.addProperty("item", "minecraft:stick");
            key.add("S", stickIngredient);
            
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 3);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成栅栏门配方
     * 模式：木棍和基础方块交替排列 -> 1个栅栏门
     */
    private static void generateFenceGateRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredFenceGates().keySet()) {
            String baseBlockName = name.replace("_fence_gate_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("S#S");
            pattern.add("S#S");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject blockIngredient = new JsonObject();
            blockIngredient.addProperty("item", baseBlockName);
            key.add("#", blockIngredient);
            
            JsonObject stickIngredient = new JsonObject();
            stickIngredient.addProperty("item", "minecraft:stick");
            key.add("S", stickIngredient);
            
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 1);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成压力板配方
     * 模式：2个基础方块横向排列 -> 1个压力板
     */
    private static void generatePressurePlateRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredPressurePlates().keySet()) {
            String baseBlockName = name.replace("_pressure_plate_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("##");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 1);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成栏杆配方
     * 模式：6个基础方块竖向排列 -> 16个栏杆
     */
    private static void generateIronBarRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredIronBars().keySet()) {
            String baseBlockName = name.replace("_iron_bar_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("###");
            pattern.add("###");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 16);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成按钮配方
     * 模式：1个基础方块 -> 1个按钮
     */
    private static void generateButtonRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredButtons().keySet()) {
            String baseBlockName = name.replace("_button_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shapeless");
            
            // 设置无形状配方的材料
            JsonArray ingredients = new JsonArray();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            ingredients.add(ingredient);
            recipe.add("ingredients", ingredients);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 1);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成活板门配方
     * 模式：2x3排列 -> 2个活板门
     */
    private static void generateTrapdoorRecipes() throws IOException {
        for (String name : DynamicBlockRegistry.getConfiguredTrapdoors().keySet()) {
            String baseBlockName = name.replace("_trapdoor_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:crafting_shaped");
            
            // 设置配方模式
            JsonArray pattern = new JsonArray();
            pattern.add("###");
            pattern.add("###");
            recipe.add("pattern", pattern);
            
            // 设置键值对应
            JsonObject key = new JsonObject();
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            key.add("#", ingredient);
            recipe.add("key", key);
            
            // 设置结果
            JsonObject result = new JsonObject();
            result.addProperty("item", "extendedblocks:" + name);
            result.addProperty("count", 2);
            recipe.add("result", result);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + ".json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
    }
    
    /**
     * 生成切石机配方（用于半砖和楼梯的替代合成方式）
     */
    public static void generateStonecuttingRecipes() throws IOException {
        Extendedblocks.LOGGER.info("开始生成切石机配方...");
        
        // 为半砖生成切石机配方：1个基础方块 -> 2个半砖
        for (String name : DynamicBlockRegistry.getConfiguredSlabs().keySet()) {
            String baseBlockName = name.replace("_slab_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:stonecutting");
            
            // 设置材料
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            recipe.add("ingredient", ingredient);
            
            // 设置结果
            recipe.addProperty("result", "extendedblocks:" + name);
            recipe.addProperty("count", 2);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + "_from_" + baseBlockName.replace(":", "_") + "_stonecutting.json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
        
        // 为楼梯生成切石机配方：1个基础方块 -> 1个楼梯
        for (String name : DynamicBlockRegistry.getConfiguredStairs().keySet()) {
            String baseBlockName = name.replace("_stairs_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:stonecutting");
            
            // 设置材料
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            recipe.add("ingredient", ingredient);
            
            // 设置结果
            recipe.addProperty("result", "extendedblocks:" + name);
            recipe.addProperty("count", 1);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + "_from_" + baseBlockName.replace(":", "_") + "_stonecutting.json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
        
        // 为墙壁生成切石机配方：1个基础方块 -> 1个墙壁
        for (String name : DynamicBlockRegistry.getConfiguredWalls().keySet()) {
            String baseBlockName = name.replace("_wall_extended", "");
            
            JsonObject recipe = new JsonObject();
            recipe.addProperty("type", "minecraft:stonecutting");
            
            // 设置材料
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", baseBlockName);
            recipe.add("ingredient", ingredient);
            
            // 设置结果
            recipe.addProperty("result", "extendedblocks:" + name);
            recipe.addProperty("count", 1);
            
            // 写入文件
            Path recipePath = DATA_PACK_TEMP.resolve("data/extendedblocks/recipes/" + name + "_from_" + baseBlockName.replace(":", "_") + "_stonecutting.json");
            Files.writeString(recipePath, GSON.toJson(recipe));
        }
        
        Extendedblocks.LOGGER.info("切石机配方生成完成！");
    }
}
