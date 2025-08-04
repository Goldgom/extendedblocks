package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 自动生成物品模型文件
 */
public class ExtendedBlocksItemModelProvider extends ItemModelProvider {
    
    public ExtendedBlocksItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Extendedblocks.MODID, existingFileHelper);
    }
    
    @Override
    protected void registerModels() {
        // 为所有动态注册的半砖物品生成模型
        for (var entry : DynamicBlockRegistry.getAllSlabItems().entrySet()) {
            String name = entry.getKey();
            withExistingParent(name, modLoc("block/" + name));
        }
        
        // 为所有动态注册的楼梯物品生成模型
        for (var entry : DynamicBlockRegistry.getAllStairItems().entrySet()) {
            String name = entry.getKey();
            withExistingParent(name, modLoc("block/" + name));
        }
    }
}
