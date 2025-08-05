package org.goldgomtech.extendedblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 扩展栅栏方块，支持与其他扩展栅栏连接
 */
public class ExtendedFenceBlock extends FenceBlock {
    
    public ExtendedFenceBlock(Properties properties) {
        super(properties);
    }
    
    @Override
    public boolean connectsTo(BlockState state, boolean isSideSolid, Direction direction) {
        // 检查是否为栅栏门（包括扩展栅栏门）
        if (state.getBlock() instanceof FenceGateBlock) {
            return true;
        }
        
        // 检查是否为原版栅栏
        if (state.is(BlockTags.FENCES)) {
            return true;
        }
        
        // 检查是否为扩展栅栏
        if (isExtendedFence(state.getBlock())) {
            return true;
        }
        
        // 原版连接逻辑（与固体方块连接）
        return super.connectsTo(state, isSideSolid, direction);
    }
    
    /**
     * 检查方块是否为扩展栅栏
     */
    private boolean isExtendedFence(Block block) {
        // 检查所有已注册的扩展栅栏
        for (var fenceEntry : DynamicBlockRegistry.getAllFences().entrySet()) {
            if (fenceEntry.getValue().get() == block) {
                return true;
            }
        }
        return false;
    }
}
