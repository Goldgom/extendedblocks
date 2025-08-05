package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.registries.ForgeRegistries;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 自动生成语言文件
 */
public class ExtendedBlocksLanguageProvider extends LanguageProvider {
    
    public ExtendedBlocksLanguageProvider(PackOutput output, String locale) {
        super(output, Extendedblocks.MODID, locale);
    }
    
    @Override
    protected void addTranslations() {
        // 基础翻译
        add("item.extendedblocks.example_item", "示例物品");
        add("itemGroup.extendedblocks.extendedblocks", "扩展方块");
        
        // 为配置中的方块自动生成翻译
        generateDynamicTranslations();
    }
    
    private void generateDynamicTranslations() {
        // 为所有注册的方块生成翻译
        for (String slabName : DynamicBlockRegistry.getAllSlabs().keySet()) {
            String baseBlockName = slabName.replace("_slab_extended", "");
            String displayName = getDisplayName(baseBlockName);
            add("block.extendedblocks." + slabName, displayName + "半砖");
        }
        
        for (String stairName : DynamicBlockRegistry.getAllStairs().keySet()) {
            String baseBlockName = stairName.replace("_stairs_extended", "");
            String displayName = getDisplayName(baseBlockName);
            add("block.extendedblocks." + stairName, displayName + "楼梯");
        }
    }
    
    /**
     * 根据方块路径生成显示名称
     */
    private String getDisplayName(String path) {
        return switch (path) {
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
            default -> capitalize(path.replace("_", " "));
        };
    }
    
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
