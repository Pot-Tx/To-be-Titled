package net.minecraft.block;

import com.google.common.collect.Lists;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class BlockDynamicLiquid extends BlockLiquid
{
    int adjacentSourceBlocks;

    protected BlockDynamicLiquid(Material materialIn)
    {
        super(materialIn);

        this.setDefaultState(this.getBlockState().getBaseState().withProperty(LEVEL, 8));
    }

    private void placeStaticBlock(World worldIn, BlockPos pos, IBlockState currentState)
    {
        worldIn.setBlockState(pos, getStaticBlock(this.blockMaterial).getDefaultState().withProperty(LEVEL, currentState.getValue(LEVEL)), 2);
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        int curLevel = ((Integer)state.getValue(LEVEL)).intValue();
        int unitLevel = 1;

        if (this.blockMaterial == Material.lava && !worldIn.provider.doesWaterVaporize())
        {
            unitLevel = 2;
        }

        int k = this.tickRate(worldIn);
        int adjacentLevel = -1;
        BlockPos sourcePos = this.tryFindSource(worldIn, pos, state);
        this.adjacentSourceBlocks = 0;

        boolean shouldTurnStatic = true;

        if (curLevel < 8)
        {
            int nextLevel = curLevel;

            if (curLevel >= 0)
            {
                for (EnumFacing enumfacing : EnumFacing.Plane.HORIZONTAL)
                {
                    adjacentLevel = this.checkAdjacentBlock(worldIn, pos.offset(enumfacing), adjacentLevel);
                }

                if ((this.isBlocked(worldIn, pos.down(), worldIn.getBlockState(pos.down())) || this.getLevel(worldIn, pos.down()) > 7) && this.adjacentSourceBlocks > 0)
                {
                    nextLevel = 8;
                }
                else
                {
                    if (curLevel > 0)
                    {
                        if (adjacentLevel > 7)
                        {
                            adjacentLevel = 0;
                        }

                        nextLevel = adjacentLevel + unitLevel;

                        if (nextLevel > 7 || adjacentLevel < 0)
                        {
                            nextLevel = -1;
                        }
                    }
                    else
                    {
                        if (sourcePos == null && this.getLevel(worldIn, pos.up()) < 0)
                        {
                            if (adjacentLevel == 0)
                            {
                                nextLevel = -1;
                            }
                            else
                            {
                                if (adjacentLevel > 7)
                                {
                                    adjacentLevel = 0;
                                }

                                nextLevel = adjacentLevel + unitLevel;

                                if (nextLevel > 7 || adjacentLevel < 0)
                                {
                                    nextLevel = -1;
                                }
                            }
                        }
                    }
                }
            }
            else
            {
                nextLevel = -1;
            }

            if (this.blockMaterial == Material.lava && nextLevel > curLevel && rand.nextInt(4) != 0)
            {
                k *= 4;
            }

            if (nextLevel != curLevel)
            {
                if (nextLevel > 0)
                {
                    IBlockState nextState = state.withProperty(LEVEL, nextLevel);
                    worldIn.setBlockState(pos, nextState, 2);
                    worldIn.scheduleUpdate(pos, this, k);
                }
                else
                {
                    worldIn.setBlockToAir(pos);
                }

                shouldTurnStatic = false;

                curLevel = nextLevel;
                worldIn.notifyNeighborsOfStateChange(pos, this);
            }
        }
        else
        {
            boolean flag = true;

            for (EnumFacing enumFacing : EnumFacing.values())
            {
                if (enumFacing != EnumFacing.UP && (!this.isBlocked(worldIn, pos.offset(enumFacing), state) || this.getLevel(worldIn, pos.offset(enumFacing)) < 8))
                {
                    flag = false;
                    break;
                }
            }

            if (flag)
            {
                placeStaticBlock(worldIn, pos, state);
            }
        }

        if (curLevel < 0)
        {
            return;
        }

        IBlockState adjacentState = worldIn.getBlockState(pos.down());

        if (this.canFlowInto(worldIn, pos.down(), adjacentState, 0))
        {
            shouldTurnStatic = false;

            if (this.blockMaterial == Material.lava && worldIn.getBlockState(pos.down()).getBlock().getMaterial() == Material.water)
            {
                worldIn.setBlockState(pos.down(), Blocks.stone.getDefaultState());
                this.triggerMixEffects(worldIn, pos.down());
            }

            if (this.tryFlowInto(worldIn, pos.down(), adjacentState, 0))
            {
                if (sourcePos != null)
                {
                    IBlockState sourceState = worldIn.getBlockState(sourcePos);

                    if (sourceState.getValue(LEVEL) == 8)
                    {
                        if (!worldIn.isRemote)
                        {
                            worldIn.addSourceFlowCandidate(sourcePos, pos.down());
                        }
                    }
                }
            }
        }
        else if (this.isBlocked(worldIn, pos.down(), state) || this.getLevel(worldIn, pos.down()) > 7)
        {
            int flowLevel = curLevel < 8 ? curLevel + unitLevel : unitLevel;

            if (flowLevel < 8)
            {
                for (EnumFacing enumfacing : EnumFacing.Plane.HORIZONTAL)
                {
                    if (this.tryFlowInto(worldIn, pos.offset(enumfacing), worldIn.getBlockState(pos.offset(enumfacing)), flowLevel))
                    {
                        shouldTurnStatic = false;

                        worldIn.scheduleUpdate(pos.offset(enumfacing), this, this.tickRate(worldIn));
                    }
                }
            }
        }

        if (shouldTurnStatic)
        {
            placeStaticBlock(worldIn, pos, state);
        }
    }

    private boolean tryFlowInto(World worldIn, BlockPos pos, IBlockState state, int level)
    {
        if (this.canFlowInto(worldIn, pos, state, level))
        {
            if (state.getBlock() != Blocks.air)
            {
                if (this.blockMaterial == Material.lava)
                {
                    this.triggerMixEffects(worldIn, pos);
                }
                else
                {
                    state.getBlock().dropBlockAsItem(worldIn, pos, state, -1);
                }
            }
            return worldIn.setBlockState(pos, this.getDefaultState().withProperty(LEVEL, Integer.valueOf(level)), 3);
        }
        else
        {
            return false;
        }
    }

    private int func_176374_a(World worldIn, BlockPos pos, int distance, EnumFacing calculateFlowCost)
    {
        int i = 1000;

        for (EnumFacing enumfacing : EnumFacing.Plane.HORIZONTAL)
        {
            if (enumfacing != calculateFlowCost)
            {
                BlockPos blockpos = pos.offset(enumfacing);
                IBlockState iblockstate = worldIn.getBlockState(blockpos);

                if (!this.isBlocked(worldIn, blockpos, iblockstate) && (iblockstate.getBlock().getMaterial() != this.blockMaterial || ((Integer)iblockstate.getValue(LEVEL)).intValue() < 8))
                {
                    if (!this.isBlocked(worldIn, blockpos.down(), iblockstate))
                    {
                        return distance;
                    }

                    if (distance < 4)
                    {
                        int j = this.func_176374_a(worldIn, blockpos, distance + 1, enumfacing.getOpposite());

                        if (j < i)
                        {
                            i = j;
                        }
                    }
                }
            }
        }

        return i;
    }

    private Set<EnumFacing> getPossibleFlowDirections(World worldIn, BlockPos pos)
    {
        int i = 1000;
        Set<EnumFacing> set = EnumSet.<EnumFacing>noneOf(EnumFacing.class);

        for (EnumFacing enumfacing : EnumFacing.Plane.HORIZONTAL)
        {
            BlockPos blockpos = pos.offset(enumfacing);
            IBlockState iblockstate = worldIn.getBlockState(blockpos);

            if (!this.isBlocked(worldIn, blockpos, iblockstate) && (iblockstate.getBlock().getMaterial() != this.blockMaterial || ((Integer)iblockstate.getValue(LEVEL)).intValue() /*> 0*/< 8))
            {
                int j;

                if (this.isBlocked(worldIn, blockpos.down(), worldIn.getBlockState(blockpos.down())) || this.getLevel(worldIn, blockpos.down()) > 7)
                {
                    j = this.func_176374_a(worldIn, blockpos, 1, enumfacing.getOpposite());
                }
                else
                {
                    j = 0;
                }

                if (j < i)
                {
                    set.clear();
                }

                if (j <= i)
                {
                    set.add(enumfacing);
                    i = j;
                }
            }
        }

        return set;
    }

    private boolean isBlocked(World worldIn, BlockPos pos, IBlockState state)
    {
        Block block = worldIn.getBlockState(pos).getBlock();
        return !(block instanceof BlockDoor) && block != Blocks.standing_sign && block != Blocks.ladder && block != Blocks.reeds ? (block.blockMaterial == Material.portal ? true : block.blockMaterial.blocksMovement()) : true;
    }

    protected int checkAdjacentBlock(World worldIn, BlockPos pos, int currentMinLevel)
    {
        int i = this.getLevel(worldIn, pos);

        if (i < 0)
        {
            return currentMinLevel;
        }
        else
        {
            if (i == 9)
            {
                ++this.adjacentSourceBlocks;
            }
            int minLevel = currentMinLevel < 8 ? currentMinLevel : 0;
            return currentMinLevel >= 0 && i >= minLevel && i < 8 ? currentMinLevel : i;
        }
    }

    public boolean canFlowInto(World worldIn, BlockPos pos, IBlockState state, int level)
    {
        Material material = state.getBlock().getMaterial();
        level = level > 7 ? 0 : level;
        int level1 = this.getLevel(worldIn, pos);
        level1 = level1 > 7 ? -1 : (level1 < 0 ? 7 : level1);
        return (material != this.blockMaterial || level1 > level) && (this.getMaterial() == Material.lava || material != Material.lava) && !this.isBlocked(worldIn, pos, state);
    }

    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
    {
        if (!this.checkForMixing(worldIn, pos, state))
        {
            worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn));
        }
    }

    /** New: Tries to find the nearest source block, for fluid physics. */
    private BlockPos tryFindSource(World worldIn, BlockPos pos, IBlockState state)
    {
        if (state.getValue(LEVEL) < 0)
        {
            return null;
        }

        if (state.getValue(LEVEL) > 7)
        {
            return pos;
        }

        List<BlockPos> checkedPosList = Lists.newArrayList();
        checkedPosList.add(pos);
        int index = 0;

        for (int i = 0; i < 8; i++)
        {
            int max = checkedPosList.size();

            for (int j = index; j < max; j++)
            {
                BlockPos startPos = checkedPosList.get(j);
                BlockPos adjacentPos = startPos.up();
                IBlockState adjacentState = worldIn.getBlockState(adjacentPos);

                if (adjacentState.getBlock().getMaterial() == this.blockMaterial)
                {
                    if (adjacentState.getValue(LEVEL) > 7)
                    {
                        return adjacentPos;
                    }
                    else if (!checkedPosList.contains(adjacentPos))
                    {
                        checkedPosList.add(adjacentPos);
                    }
                }

                for (EnumFacing facing : EnumFacing.Plane.HORIZONTAL.facings())
                {
                    adjacentPos = startPos.offset(facing);
                    adjacentState = worldIn.getBlockState(adjacentPos);

                    if (adjacentState.getBlock().getMaterial() == this.blockMaterial)
                    {
                        int adjacentLevel = adjacentState.getValue(LEVEL) > 7 ? 0 : adjacentState.getValue(LEVEL);

                        if (adjacentLevel < state.getValue(LEVEL))
                        {
                            if (adjacentState.getValue(LEVEL) > 7)
                            {
                                return adjacentPos;
                            }
                            else if (!checkedPosList.contains(adjacentPos))
                            {
                                checkedPosList.add(adjacentPos);
                            }
                        }
                    }
                }
            }

            index = max;
        }

        return null;
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn));
    }
}
