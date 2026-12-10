package com.darkcosmos.block;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A weathered standing stone covered in marks. Each stone gives one rubbing, then it is worn smooth. */
public class GlyphStoneBlock extends Block {
    public static final BooleanProperty WORN = BooleanProperty.create("worn");

    public GlyphStoneBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(WORN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORN);
    }

    /** Hand-placed stones start worn so players cannot farm rubbings from one stone. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(WORN, true);
    }
}
