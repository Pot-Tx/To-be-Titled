package net.minecraft.util;

import com.google.common.collect.Lists;
import net.minecraft.tileentity.PotTileEntityPowerBank;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.List;
import java.util.Set;

public class PotCircuitUtils
{
    public static Set<BlockPos> getPowerBankGroupFrom(World world, BlockPos pos, Set<BlockPos> group)
    {
        group.add(pos);
        for (EnumFacing side : EnumFacing.values())
        {
            BlockPos adjacentPos = pos.offset(side);
            if (!group.contains(adjacentPos) && world.getTileEntity(adjacentPos) instanceof PotTileEntityPowerBank)
            {
                getPowerBankGroupFrom(world, adjacentPos, group);
            }
        }
        return group;
    }

    public static List<PotTileEntityPowerBank> getNonFullBanksFromGroup(World world, Set<BlockPos> group)
    {
        List<PotTileEntityPowerBank> list = Lists.<PotTileEntityPowerBank>newArrayList();
        for (BlockPos pos : group)
        {
            TileEntity tileEntity = world.getTileEntity(pos);
            if (tileEntity instanceof PotTileEntityPowerBank)
            {
                if (((PotTileEntityPowerBank) tileEntity).getPower() < ((PotTileEntityPowerBank) tileEntity).getMaxPower())
                {
                    list.add((PotTileEntityPowerBank) tileEntity);
                }
            }
        }
        return list;
    }

    public static List<PotTileEntityPowerBank> getNonEmptyBanksFromGroup(World world, Set<BlockPos> group)
    {
        List<PotTileEntityPowerBank> list = Lists.<PotTileEntityPowerBank>newArrayList();
        for (BlockPos pos : group)
        {
            TileEntity tileEntity = world.getTileEntity(pos);
            if (tileEntity instanceof PotTileEntityPowerBank)
            {
                if (((PotTileEntityPowerBank) tileEntity).getPower() > 0)
                {
                    list.add((PotTileEntityPowerBank) tileEntity);
                }
            }
        }
        return list;
    }
}
