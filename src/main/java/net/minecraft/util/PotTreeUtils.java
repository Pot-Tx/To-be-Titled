package net.minecraft.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PotTreeUtils
{
    public static List<BlockPos> getTrunkFromBottom(World world, BlockPos pos, List<BlockPos> trunk)
    {
        for (BlockPos adjacentLogPos : lookForTrunkAdjacent(world, pos))
        {
            if (!trunk.contains(adjacentLogPos))
            {
                trunk.add(adjacentLogPos);

                getTrunkFromBottom(world, adjacentLogPos, trunk);
            }
        }

        return trunk;
    }

    private static List<BlockPos> lookForTrunkAdjacent(World world, BlockPos logPos)
    {
        List<BlockPos> logs = Lists.<BlockPos>newArrayList();

        BlockPos posToCheck;

        for (int dx = -1; dx <= 1; dx++)
        {
            for (int dz = -1; dz <= 1; dz++)
            {
                posToCheck = logPos.add(dx, 1, dz);

                if (areLogVariantsSame(world.getBlockState(posToCheck), world.getBlockState(logPos)))
                {
                    logs.add(posToCheck);
                }
            }
        }

        BlockLog.EnumAxis axis = (BlockLog.EnumAxis) world.getBlockState(logPos).getProperties().get(BlockLog.LOG_AXIS);
        if (axis != BlockLog.EnumAxis.Y)
        {
            posToCheck = logPos.offset(EnumFacing.getFacingFromAxis(EnumFacing.AxisDirection.NEGATIVE, EnumFacing.Axis.byName(axis.getName())));

            if (areLogVariantsSame(world.getBlockState(posToCheck), world.getBlockState(logPos)))
            {
                logs.add(posToCheck);
            }

            posToCheck = logPos.offset(EnumFacing.getFacingFromAxis(EnumFacing.AxisDirection.POSITIVE, EnumFacing.Axis.byName(axis.getName())));

            if (areLogVariantsSame(world.getBlockState(posToCheck), world.getBlockState(logPos)))
            {
                logs.add(posToCheck);
            }
        }

        return logs;
    }

    public static boolean areLogVariantsSame(IBlockState state1, IBlockState state2)
    {
        if (state1.getBlock() instanceof BlockLog && state1.getValue(BlockLog.CHOPPABLE))
        {
            if (state1.getBlock() instanceof BlockOldLog && state2.getBlock() instanceof BlockOldLog)
            {
                return state1.getValue(BlockOldLog.VARIANT) == state2.getValue(BlockOldLog.VARIANT);
            }
            else if (state1.getBlock() instanceof BlockNewLog && state2.getBlock() instanceof BlockNewLog)
            {
                return state1.getValue(BlockNewLog.VARIANT) == state2.getValue(BlockNewLog.VARIANT);
            }
        }

        return false;
    }

    public static boolean doLeavesMatchLog(IBlockState stateLeaf, IBlockState stateLog)
    {
        if (stateLeaf.getBlock() instanceof BlockLeaves && stateLeaf.getValue(BlockLeaves.DECAYABLE))
        {
            if (stateLeaf.getBlock() == Blocks.leaves && stateLog.getBlock() == Blocks.log)
            {
                return stateLeaf.getValue(BlockOldLeaf.VARIANT) == stateLog.getValue(BlockOldLog.VARIANT);
            }
            else if (stateLeaf.getBlock() == Blocks.leaves2 && stateLog.getBlock() == Blocks.log2)
            {
                return stateLeaf.getValue(BlockNewLeaf.VARIANT) == stateLog.getValue(BlockNewLog.VARIANT);
            }
        }

        return false;
    }

    public static boolean areLeavesVariantsSame(IBlockState state1, IBlockState state2)
    {
        if (state1.getBlock() instanceof BlockLeaves && state1.getValue(BlockLeaves.DECAYABLE))
        {
            if (state1.getBlock() == Blocks.leaves && state2.getBlock() == Blocks.leaves)
            {
                return state1.getValue(BlockOldLeaf.VARIANT) == state2.getValue(BlockOldLeaf.VARIANT);
            }
            else if (state1.getBlock() == Blocks.leaves2 && state2.getBlock() == Blocks.leaves2)
            {
                return state1.getValue(BlockNewLeaf.VARIANT) == state2.getValue(BlockNewLeaf.VARIANT);
            }
        }

        return false;
    }

    private static List<BlockPos> lookForConnectedLeaves(World world, BlockPos logPos)
    {
        List<BlockPos> leaves = Lists.newArrayList();

        leaves.add(logPos);

        int i = 0;
        for (int step = 0; step < 4; step++)
        {
            int j = i;
            i = leaves.size();

            for ( ; j < i; j++)
            {
                for (BlockPos pos : leaves.get(j).getAdjacentPos())
                {
                    if (!leaves.contains(pos) && doLeavesMatchLog(world.getBlockState(pos), world.getBlockState(logPos)) && pos.distanceSq(logPos.getX(), logPos.getY(), logPos.getZ()) <= 8.0D)
                    {
                        leaves.add(pos);
                    }
                }
            }
        }

        leaves.remove(logPos);

        return leaves;
    }

    private static List<BlockPos> getLeavesOfTrunk(World world, List<BlockPos> trunk)
    {
        List<BlockPos> leaves = Lists.newArrayList();

        List<BlockPos> otherTreesLogs = Lists.newArrayList();

        IBlockState logState = world.getBlockState(trunk.get(0));

        for (BlockPos logPos : trunk)
        {
            for (BlockPos pos : logPos.getAdjacentPos())
            {
                if (!leaves.contains(pos) && doLeavesMatchLog(world.getBlockState(pos), logState))
                {
                    leaves.add(pos);
                }
            }
        }

        int i = 0;

        for (int step = 2; step < 9; step++)
        {
            int j = i;
            i = leaves.size();

            for ( ; j < i; j++)
            {
                for (BlockPos pos : leaves.get(j).getAdjacentPos())
                {
                    if (!leaves.contains(pos) && doLeavesMatchLog(world.getBlockState(pos), logState))
                    {
                        leaves.add(pos);
                    }
                    else if (step > 4 && areLogVariantsSame(world.getBlockState(pos), logState) && !trunk.contains(pos) && !otherTreesLogs.contains(pos))
                    {
                        otherTreesLogs.add(pos);
                    }
                }
            }
        }

        for (BlockPos otherTreesLog : otherTreesLogs)
        {
            for (BlockPos pos : lookForConnectedLeaves(world, otherTreesLog))
            {
                leaves.remove(pos);
            }
        }

        return leaves;
    }

    public static boolean collapseTree(World world, List<BlockPos> trunk, EnumFacing dir)
    {
        if (dir.getAxis().isVertical())
        {
            return false;
        }

        Map<Integer, List<BlockPos>> slicedTrunkMap = sliceBlocksByY(trunk);

        int minY = 256;
        for (int y : slicedTrunkMap.keySet())
        {
            if (y < minY)
            {
                minY = y;
            }
        }

        int roots = 0;
        for (BlockPos rootPos : slicedTrunkMap.get(minY))
        {
            if (areLogVariantsSame(world.getBlockState(rootPos.down()), world.getBlockState(rootPos)) && ++roots > 1)
            {
                return false;
            }
        }

        List<BlockPos> leaves = getLeavesOfTrunk(world, trunk);
        IBlockState leavesState = leaves.isEmpty() ? null : world.getBlockState(leaves.get(0));
        Map<Integer, List<BlockPos>> slicedLeavesMap = sliceBlocksByY(leaves);

        Set<Integer> removingLayers = Sets.newHashSet();
        for (Map.Entry<Integer, List<BlockPos>> leavesLayer : slicedLeavesMap.entrySet())
        {
            if (leavesLayer.getKey() < minY)
            {
                removingLayers.add(leavesLayer.getKey());
            }
        }
        for (int y : removingLayers)
        {
            slicedLeavesMap.remove(y);
        }

        List<BlockPos> tree = Lists.newArrayList();

        boolean shouldContinue = true;
        for (int y = minY; shouldContinue; y++)
        {
            shouldContinue = false;

            if (slicedTrunkMap.containsKey(y))
            {
                tree.addAll(slicedTrunkMap.get(y));
                shouldContinue = true;
            }

            if (slicedLeavesMap.containsKey(y))
            {
                tree.addAll(slicedLeavesMap.get(y));
                shouldContinue = true;
            }
        }

        Vector3d center = new Vector3d();
        center.y = (double) minY - 0.5D;
        center.x = slicedTrunkMap.get(minY).get(0).getX();
        center.z = slicedTrunkMap.get(minY).get(0).getZ();

        switch (dir.getAxis())
        {
            case X:
                switch (dir.getAxisDirection())
                {
                    case NEGATIVE:
                        for (int i = 1; i < slicedTrunkMap.get(minY).size(); i++)
                        {
                            if (slicedTrunkMap.get(minY).get(i).getX() < center.x)
                            {
                                center.x = slicedTrunkMap.get(minY).get(i).getX();
                            }
                        }
                        center.x -= 0.5D;
                        break;

                    case POSITIVE:
                        for (int i = 1; i < slicedTrunkMap.get(minY).size(); i++)
                        {
                            if (slicedTrunkMap.get(minY).get(i).getX() > center.x)
                            {
                                center.x = slicedTrunkMap.get(minY).get(i).getX();
                            }
                        }
                        center.x += 0.5D;
                        break;
                }
                break;

            case Z:
                switch (dir.getAxisDirection())
                {
                    case NEGATIVE:
                        for (int i = 1; i < slicedTrunkMap.get(minY).size(); i++)
                        {
                            if (slicedTrunkMap.get(minY).get(i).getZ() < center.z)
                            {
                                center.z = slicedTrunkMap.get(minY).get(i).getZ();
                            }
                        }
                        center.z -= 0.5D;
                        break;

                    case POSITIVE:
                        for (int i = 1; i < slicedTrunkMap.get(minY).size(); i++)
                        {
                            if (slicedTrunkMap.get(minY).get(i).getZ() > center.z)
                            {
                                center.z = slicedTrunkMap.get(minY).get(i).getZ();
                            }
                        }
                        center.z += 0.5D;
                        break;
                }
                break;
        }

        Map<BlockPos, IBlockState> fallingTrunkMap = Maps.newHashMap();
        List<BlockPos> fallingLeaves = Lists.newArrayList();

        int maxY = 0;
        for (int y : slicedTrunkMap.keySet())
        {
            if (y > maxY)
            {
                maxY = y;
            }
        }
        for (int y : slicedLeavesMap.keySet())
        {
            if (y > maxY)
            {
                maxY = y;
            }
        }

        boolean shouldTilt = true;
        int dy = -1;
        int d = 0;

        for (int y = minY; y <= maxY; y++)
        {
            Map<BlockPos, IBlockState> fallingTrunkLayerMap = Maps.newHashMap();

            List<BlockPos> trunkLayer = slicedTrunkMap.getOrDefault(y, null);

            if (shouldTilt)
            {
                if (trunkLayer != null)
                {
                    for (BlockPos originalPos : trunkLayer)
                    {
                        IBlockState logState = world.getBlockState(originalPos).withProperty(BlockLog.CHOPPABLE, false);
                        BlockPos fallingLogPos = getRotatedPos(originalPos, center, dir).add(0, y - minY + 1, 0);

                        if (logState.getValue(BlockLog.LOG_AXIS) == BlockLog.EnumAxis.Y)
                        {
                            logState = logState.withProperty(BlockLog.LOG_AXIS, BlockLog.EnumAxis.fromFacingAxis(dir.getAxis()));
                        }
                        else if (logState.getValue(BlockLog.LOG_AXIS) == BlockLog.EnumAxis.fromFacingAxis(dir.getAxis()))
                        {
                            logState = logState.withProperty(BlockLog.LOG_AXIS, BlockLog.EnumAxis.Y);
                        }

                        if (BlockFalling.canFallInto(world, fallingLogPos) || tree.contains(fallingLogPos))
                        {
                            fallingTrunkLayerMap.put(fallingLogPos, logState);
                        }
                        else
                        {
                            fallingTrunkLayerMap.clear();
                            shouldTilt = false;
                            break;
                        }
                    }
                }

                if (shouldTilt && slicedLeavesMap.containsKey(y))
                {
                    for (BlockPos originalPos : slicedLeavesMap.get(y))
                    {
                        BlockPos fallingLeafPos = getRotatedPos(originalPos, center, dir).add(0, y - minY + 1, 0);

                        if (BlockFalling.canFallInto(world, fallingLeafPos) || tree.contains(fallingLeafPos))
                        {
                            fallingLeaves.add(fallingLeafPos);
                        }
                    }
                }
            }

            if (!shouldTilt)
            {
                int sign = dir.getAxisDirection() == EnumFacing.AxisDirection.NEGATIVE ? -1 : 1;

                if (dy < 0)
                {
                    shouldContinue = true;
                    for (dy = 0; shouldContinue; dy++)
                    {
                        shouldContinue = false;

                        if (trunkLayer != null)
                        {
                            for (BlockPos originalPos : trunkLayer)
                            {
                                BlockPos posToCheck = originalPos;

                                switch (dir.getAxis())
                                {
                                    case X:
                                        posToCheck = originalPos.add(sign * (y - minY + 1), dy, 0);
                                        break;

                                    case Z:
                                        posToCheck = originalPos.add(0, dy, sign * (y - minY + 1));
                                        break;
                                }

                                if (fallingTrunkMap.containsKey(posToCheck))
                                {
                                    shouldContinue = true;
                                    break;
                                }
                            }
                        }
                    }
                }

                shouldContinue = true;
                for (d++; shouldContinue; )
                {
                    shouldContinue = false;

                    if (trunkLayer != null)
                    {
                        for (BlockPos originalPos : trunkLayer)
                        {
                            BlockPos posToCheck = originalPos;

                            switch (dir.getAxis())
                            {
                                case X:
                                    posToCheck = originalPos.add(sign * (y - minY + 1 - d), dy, 0);
                                    break;

                                case Z:
                                    posToCheck = originalPos.add(0, dy, sign * (y - minY + 1 - d));
                                    break;
                            }

                            if (!BlockFalling.canFallInto(world, posToCheck) && !tree.contains(posToCheck))
                            {
                                d++;
                                shouldContinue = true;
                                break;
                            }
                        }
                    }
                }

                if (trunkLayer != null)
                {
                    for (BlockPos originalPos : trunkLayer)
                    {
                        switch (dir.getAxis())
                        {
                            case X:
                                fallingTrunkLayerMap.put(originalPos.add(sign * (y - minY + 1 - d), dy, 0), world.getBlockState(originalPos).withProperty(BlockLog.CHOPPABLE, false));
                                break;

                            case Z:
                                fallingTrunkLayerMap.put(originalPos.add(0, dy, sign * (y - minY + 1 - d)), world.getBlockState(originalPos).withProperty(BlockLog.CHOPPABLE, false));
                                break;
                        }
                    }
                }

                if (slicedLeavesMap.containsKey(y))
                {
                    for (BlockPos originalPos : slicedLeavesMap.get(y))
                    {
                        BlockPos posToCheck = originalPos;

                        switch (dir.getAxis())
                        {
                            case X:
                                posToCheck = originalPos.add(sign * (y - minY + 1 - d), dy, 0);
                                break;

                            case Z:
                                posToCheck = originalPos.add(0, dy, sign * (y - minY + 1 - d));
                                break;
                        }

                        if (!fallingLeaves.contains(posToCheck) && (BlockFalling.canFallInto(world, posToCheck) || tree.contains(posToCheck)))
                        {
                            fallingLeaves.add(posToCheck);
                        }
                    }
                }
            }

            fallingTrunkMap.putAll(fallingTrunkLayerMap);
        }

        for (BlockPos originalLogPos : trunk)
        {
            world.setBlockToAir(originalLogPos);
        }

        for (BlockPos originalLeavesPos : leaves)
        {
            world.setBlockToAir(originalLeavesPos);
        }

        for (Map.Entry<BlockPos, IBlockState> fallingLog : fallingTrunkMap.entrySet())
        {
            BlockPos fallingLogPos = fallingLog.getKey();
            EntityFallingBlock fallingLogEntity = new EntityFallingBlock(world, fallingLogPos.getX() + 0.5D, fallingLogPos.getY(), fallingLogPos.getZ() + 0.5D, fallingLog.getValue());
            world.spawnEntityInWorld(fallingLogEntity);
        }

        for (BlockPos fallingLeavesPos : fallingLeaves)
        {
            EntityFallingBlock fallingLeavesEntity = new EntityFallingBlock(world, fallingLeavesPos.getX() + 0.5D, fallingLeavesPos.getY(), fallingLeavesPos.getZ() + 0.5D, leavesState);
            world.spawnEntityInWorld(fallingLeavesEntity);
        }

        return true;
    }

    public static BlockPos getRotatedPos(BlockPos pos, Vector3d center, EnumFacing dir)
    {
        Vector3d vec0 = new Vector3d();
        Vector3d vec1 = new Vector3d();
        vec0.x = pos.getX();
        vec0.y = pos.getY();
        vec0.z = pos.getZ();

        switch (dir.getAxis())
        {
            case X:
                vec1.z = vec0.z;

                switch (dir.getAxisDirection())
                {
                    case NEGATIVE:
                        vec1.x = center.x + center.y - vec0.y;
                        vec1.y = - center.x + center.y + vec0.x;
                        break;

                    case POSITIVE:
                        vec1.x = center.x - center.y + vec0.y;
                        vec1.y = center.x + center.y - vec0.x;
                        break;
                }

                break;

            case Z:
                vec1.x = vec0.x;

                switch (dir.getAxisDirection())
                {
                    case NEGATIVE:
                        vec1.z = center.z + center.y - vec0.y;
                        vec1.y = - center.z + center.y + vec0.z;
                        break;

                    case POSITIVE:
                        vec1.z = center.z - center.y + vec0.y;
                        vec1.y = center.z + center.y - vec0.z;
                        break;
                }

                break;
        }

        return new BlockPos(vec1.x, vec1.y, vec1.z);
    }

    private static Map<Integer, List<BlockPos>> sliceBlocksByY(List<BlockPos> blocks)
    {
        Map<Integer, List<BlockPos>> slicedBlocksMap = Maps.newHashMap();

        for (BlockPos pos : blocks)
        {
            if (slicedBlocksMap.containsKey(pos.getY()))
            {
                slicedBlocksMap.get(pos.getY()).add(pos);
            }
            else
            {
                slicedBlocksMap.put(pos.getY(), new ArrayList<>());
                slicedBlocksMap.get(pos.getY()).add(pos);
            }
        }

        return slicedBlocksMap;
    }

    public static enum EnumConnection implements IStringSerializable
    {
        NONE("none"),
        NEGATIVE("negative"),
        POSITIVE("positive"),
        BOTH("both");


        private final String name;

        private EnumConnection(String name)
        {
            this.name = name;
        }

        public String toString()
        {
            return this.name;
        }

        public String getName()
        {
            return this.name;
        }
    }
}
