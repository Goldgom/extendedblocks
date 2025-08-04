package org.goldgomtech.extendedblocks.util;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 工具类用于简化为现有方块创建半砖和楼梯版本的过程
 */
public class BlockExtensions {
    
    /**
     * 为指定的方块创建半砖版本
     * @param blocks 方块注册器
     * @param items 物品注册器
     * @param baseBlock 基础方块
     * @param name 注册名称
     * @return 半砖方块的注册对象
     */
    public static RegistryObject<Block> createSlab(DeferredRegister<Block> blocks, 
                                                  DeferredRegister<Item> items,
                                                  Block baseBlock, 
                                                  String name) {
        RegistryObject<Block> slab = blocks.register(name + "_slab", 
            () -> new SlabBlock(BlockBehaviour.Properties.copy(baseBlock)));
        
        items.register(name + "_slab", 
            () -> new BlockItem(slab.get(), new Item.Properties()));
        
        return slab;
    }
    
    /**
     * 为指定的方块创建楼梯版本
     * @param blocks 方块注册器
     * @param items 物品注册器
     * @param baseBlock 基础方块
     * @param name 注册名称
     * @return 楼梯方块的注册对象
     */
    public static RegistryObject<Block> createStairs(DeferredRegister<Block> blocks, 
                                                    DeferredRegister<Item> items,
                                                    Block baseBlock, 
                                                    String name) {
        RegistryObject<Block> stairs = blocks.register(name + "_stairs", 
            () -> new StairBlock(() -> baseBlock.defaultBlockState(), 
                               BlockBehaviour.Properties.copy(baseBlock)));
        
        items.register(name + "_stairs", 
            () -> new BlockItem(stairs.get(), new Item.Properties()));
        
        return stairs;
    }
    
    /**
     * 为指定的方块创建半砖和楼梯版本
     * @param blocks 方块注册器
     * @param items 物品注册器
     * @param baseBlock 基础方块
     * @param name 注册名称
     * @return 包含半砖和楼梯的数组 [slab, stairs]
     */
    public static RegistryObject<Block>[] createSlabAndStairs(DeferredRegister<Block> blocks, 
                                                             DeferredRegister<Item> items,
                                                             Block baseBlock, 
                                                             String name) {
        RegistryObject<Block> slab = createSlab(blocks, items, baseBlock, name);
        RegistryObject<Block> stairs = createStairs(blocks, items, baseBlock, name);
        
        return new RegistryObject[]{slab, stairs};
    }
}
