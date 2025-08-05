package org.goldgomtech.extendedblocks.client;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 客户端渲染层设置
 * 确保透明方块使用正确的渲染层
 */
@Mod.EventBusSubscriber(modid = Extendedblocks.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientRenderLayerHandler {
    
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            setupRenderLayers();
        });
    }
    
    /**
     * 公共方法：设置所有扩展方块的渲染层
     */
    public static void setupRenderLayers() {
        setupRenderLayersInternal();
    }
    
    private static void setupRenderLayersInternal() {
        Extendedblocks.LOGGER.info("Setting up render layers for extended blocks...");
        
        // 设置半砖的渲染层
        for (RegistryObject<Block> slabRegistry : DynamicBlockRegistry.SLABS.values()) {
            Block slab = slabRegistry.get();
            setRenderLayerForExtendedBlock(slab);
        }
        
        // 设置楼梯的渲染层
        for (RegistryObject<Block> stairRegistry : DynamicBlockRegistry.STAIRS.values()) {
            Block stair = stairRegistry.get();
            setRenderLayerForExtendedBlock(stair);
        }
        
        // 设置墙的渲染层
        for (RegistryObject<Block> wallRegistry : DynamicBlockRegistry.WALLS.values()) {
            Block wall = wallRegistry.get();
            setRenderLayerForExtendedBlock(wall);
        }
        
        // 设置栅栏的渲染层
        for (RegistryObject<Block> fenceRegistry : DynamicBlockRegistry.FENCES.values()) {
            Block fence = fenceRegistry.get();
            setRenderLayerForExtendedBlock(fence);
        }
        
        // 设置栅栏门的渲染层
        for (RegistryObject<Block> fenceGateRegistry : DynamicBlockRegistry.FENCE_GATES.values()) {
            Block fenceGate = fenceGateRegistry.get();
            setRenderLayerForExtendedBlock(fenceGate);
        }
        
        Extendedblocks.LOGGER.info("Render layers setup completed for all extended blocks");
    }
    
    private static void setRenderLayerForExtendedBlock(Block extendedBlock) {
        try {
            // 获取扩展方块对应的源方块
            Block sourceBlock = getSourceBlockForExtended(extendedBlock);
            
            if (sourceBlock != null) {
                // 检查源方块的渲染层
                RenderType sourceRenderType = ItemBlockRenderTypes.getChunkRenderType(sourceBlock.defaultBlockState());
                
                // 设置扩展方块使用相同的渲染层
                ItemBlockRenderTypes.setRenderLayer(extendedBlock, sourceRenderType);
                
                // 额外检查：如果源方块是透明的，确保使用正确的渲染层
                if (!sourceBlock.defaultBlockState().canOcclude()) {
                    // 透明方块应该使用 TRANSLUCENT 或 CUTOUT 渲染层
                    String blockName = ForgeRegistries.BLOCKS.getKey(sourceBlock).toString();
                    
                    if (blockName.contains("glass") || blockName.contains("ice")) {
                        // 玻璃和冰类方块使用半透明渲染
                        ItemBlockRenderTypes.setRenderLayer(extendedBlock, RenderType.translucent());
                        Extendedblocks.LOGGER.info("Set translucent render layer for: {}", extendedBlock);
                    } else if (blockName.contains("leaves")) {
                        // 叶子方块使用镂空渲染
                        ItemBlockRenderTypes.setRenderLayer(extendedBlock, RenderType.cutoutMipped());
                        Extendedblocks.LOGGER.info("Set cutout mipped render layer for: {}", extendedBlock);
                    } else {
                        // 其他透明方块使用镂空渲染
                        ItemBlockRenderTypes.setRenderLayer(extendedBlock, RenderType.cutout());
                        Extendedblocks.LOGGER.info("Set cutout render layer for: {}", extendedBlock);
                    }
                } else {
                    Extendedblocks.LOGGER.debug("Set default render layer for: {}", extendedBlock);
                }
            }
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to set render layer for block: {}", extendedBlock, e);
        }
    }
    
    private static Block getSourceBlockForExtended(Block extendedBlock) {
        try {
            String extendedBlockName = ForgeRegistries.BLOCKS.getKey(extendedBlock).getPath();
            
            // 移除扩展后缀来获取源方块名称
            String sourceBlockName = extendedBlockName;
            if (sourceBlockName.endsWith("_slab_extended")) {
                sourceBlockName = sourceBlockName.replace("_slab_extended", "");
            } else if (sourceBlockName.endsWith("_stairs_extended")) {
                sourceBlockName = sourceBlockName.replace("_stairs_extended", "");
            } else if (sourceBlockName.endsWith("_wall_extended")) {
                sourceBlockName = sourceBlockName.replace("_wall_extended", "");
            } else if (sourceBlockName.endsWith("_fence_extended")) {
                sourceBlockName = sourceBlockName.replace("_fence_extended", "");
            } else if (sourceBlockName.endsWith("_fence_gate_extended")) {
                sourceBlockName = sourceBlockName.replace("_fence_gate_extended", "");
            }
            
            // 从配置中查找对应的源方块
            for (String configBlockName : BlockConfigManager.getSlabBlocks()) {
                if (configBlockName.endsWith(":" + sourceBlockName)) {
                    return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(configBlockName));
                }
            }
            
            for (String configBlockName : BlockConfigManager.getStairBlocks()) {
                if (configBlockName.endsWith(":" + sourceBlockName)) {
                    return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(configBlockName));
                }
            }
            
            for (String configBlockName : BlockConfigManager.getWallBlocks()) {
                if (configBlockName.endsWith(":" + sourceBlockName)) {
                    return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(configBlockName));
                }
            }
            
            for (String configBlockName : BlockConfigManager.getFenceBlocks()) {
                if (configBlockName.endsWith(":" + sourceBlockName)) {
                    return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(configBlockName));
                }
            }
            
            for (String configBlockName : BlockConfigManager.getFenceGateBlocks()) {
                if (configBlockName.endsWith(":" + sourceBlockName)) {
                    return ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation(configBlockName));
                }
            }
            
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to find source block for: {}", extendedBlock, e);
        }
        
        return null;
    }
}
