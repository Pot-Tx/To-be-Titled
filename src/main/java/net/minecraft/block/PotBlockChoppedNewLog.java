package net.minecraft.block;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.PotTreeUtils;
import net.minecraft.world.IBlockAccess;

public class PotBlockChoppedNewLog extends PotBlockStrippedNewLog
{
    public static final PropertyEnum<PotTreeUtils.EnumConnection> CONNECTED = PropertyEnum.<PotTreeUtils.EnumConnection>create("connected", PotTreeUtils.EnumConnection.class);

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
    {
        PotTreeUtils.EnumConnection connection = PotTreeUtils.EnumConnection.NONE;

        if (state.getValue(LOG_AXIS) != EnumAxis.NONE)
        {
            IBlockState adjacentState;

            adjacentState = worldIn.getBlockState(pos.offset(EnumFacing.getFacingFromAxis(EnumFacing.AxisDirection.NEGATIVE, EnumFacing.Axis.byName(state.getValue(LOG_AXIS).getName()))));

            if ((adjacentState.getBlock() == Blocks.log2 || adjacentState.getBlock() == Blocks.stripped_log2) && adjacentState.getValue(VARIANT) == state.getValue(VARIANT))
            {
                connection = PotTreeUtils.EnumConnection.NEGATIVE;
            }

            adjacentState = worldIn.getBlockState(pos.offset(EnumFacing.getFacingFromAxis(EnumFacing.AxisDirection.POSITIVE, EnumFacing.Axis.byName(state.getValue(LOG_AXIS).getName()))));

            if ((adjacentState.getBlock() == Blocks.log2 || adjacentState.getBlock() == Blocks.stripped_log2) && adjacentState.getValue(VARIANT) == state.getValue(VARIANT))
            {
                if (connection == PotTreeUtils.EnumConnection.NEGATIVE)
                {
                    connection = PotTreeUtils.EnumConnection.BOTH;
                }
                else
                {
                    connection = PotTreeUtils.EnumConnection.POSITIVE;
                }
            }
        }

        return state.withProperty(CONNECTED, connection);
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {VARIANT, LOG_AXIS, CHOPPABLE, CONNECTED});
    }

    public IBlockState getSucceeder(IBlockState state)
    {
        return Blocks.air.getDefaultState();
    }
}
