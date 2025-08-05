package org.goldgomtech.extendedblocks.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.goldgomtech.extendedblocks.registry.DynamicBlockRegistry;

/**
 * 扩展栅栏门方块，支持与扩展栅栏连接
 */
public class ExtendedFenceGateBlock extends FenceGateBlock {
    
    public ExtendedFenceGateBlock(Properties properties, WoodType woodType) {
        super(properties, woodType);
    }
    
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                 net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        // 更新in_wall属性基于相邻方块
        Direction.Axis axis = direction.getAxis();
        Direction.Axis gateAxis = state.getValue(FACING).getAxis();
        
        if (gateAxis != axis) {
            boolean inWall = this.isWall(neighborState) || this.isExtendedWall(neighborState.getBlock());
            return state.setValue(IN_WALL, inWall);
        }
        
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
    
    private boolean isWall(BlockState state) {
        return state.is(BlockTags.WALLS);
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
