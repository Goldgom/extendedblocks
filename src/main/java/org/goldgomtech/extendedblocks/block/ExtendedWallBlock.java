package org.goldgomtech.extendedblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 扩展墙方块，支持与其他扩展墙连接
 */
public class ExtendedWallBlock extends WallBlock {
    
    public ExtendedWallBlock(Properties properties) {
        super(properties);
    }
    
    public WallSide getWallShape(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighborState = level.getBlockState(neighborPos);
        Block neighborBlock = neighborState.getBlock();
        // 检查是否为墙方块（原版或扩展）
        if (neighborState.is(BlockTags.WALLS) || isExtendedWall(neighborBlock)) {
            return WallSide.LOW;
        }
        // 否则不连接
        return WallSide.NONE;
    }
    
    /**
     * 检查方块是否为扩展墙
     */
    private boolean isExtendedWall(Block block) {
        // 检查所有已注册的扩展墙
        for (var wallEntry : DynamicBlockRegistry.getAllWalls().entrySet()) {
            if (wallEntry.getValue().get() == block) {
                return true;
            }
        }
        return false;
    }
}
