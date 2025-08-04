package org.goldgomtech.extendedblocks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

import java.util.List;
import java.util.Set;

/**
 * 自动生成掉落物表
 */
public class ExtendedBlocksLootTableProvider extends LootTableProvider {
    
    public ExtendedBlocksLootTableProvider(PackOutput pOutput) {
        super(pOutput, Set.of(), List.of(
            new SubProviderEntry(ExtendedBlocksBlockLootTables::new, LootContextParamSets.BLOCK)
        ));
    }
    
    public static class ExtendedBlocksBlockLootTables extends BlockLootSubProvider {
        
        public ExtendedBlocksBlockLootTables() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }
        
        @Override
        protected void generate() {
            // 为所有动态注册的半砖生成掉落物表
            for (RegistryObject<Block> slabBlock : DynamicBlockRegistry.getAllSlabs().values()) {
                dropSelf(slabBlock.get());
            }
            
            // 为所有动态注册的楼梯生成掉落物表
            for (RegistryObject<Block> stairBlock : DynamicBlockRegistry.getAllStairs().values()) {
                dropSelf(stairBlock.get());
            }
        }
        
        @Override
        protected Iterable<Block> getKnownBlocks() {
            java.util.List<Block> blocks = new java.util.ArrayList<>();
            DynamicBlockRegistry.getAllSlabs().values().forEach(block -> blocks.add(block.get()));
            DynamicBlockRegistry.getAllStairs().values().forEach(block -> blocks.add(block.get()));
            return blocks;
        }
    }
}
