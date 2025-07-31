package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.PotTileEntityPowerBank;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class BlockRedstoneTorch extends BlockTorchBase
{
    private static Map<World, List<BlockRedstoneTorch.Toggle>> toggles = Maps.<World, List<BlockRedstoneTorch.Toggle>>newHashMap();
    private final boolean isOn;

    private boolean isBurnedOut(World worldIn, BlockPos pos, boolean turnOff)
    {
        if (!toggles.containsKey(worldIn))
        {
            toggles.put(worldIn, Lists.<BlockRedstoneTorch.Toggle>newArrayList());
        }

        List<BlockRedstoneTorch.Toggle> list = (List)toggles.get(worldIn);

        if (turnOff)
        {
            list.add(new BlockRedstoneTorch.Toggle(pos, worldIn.getTotalWorldTime()));
        }

        int i = 0;

        for (int j = 0; j < list.size(); ++j)
        {
            BlockRedstoneTorch.Toggle blockredstonetorch$toggle = (BlockRedstoneTorch.Toggle)list.get(j);

            if (blockredstonetorch$toggle.pos.equals(pos))
            {
                ++i;

                if (i >= 8)
                {
                    return true;
                }
            }
        }

        return false;
    }

    protected BlockRedstoneTorch(boolean isOn)
    {
        this.isOn = isOn;
        this.setTickRandomly(true);
        this.setCreativeTab((CreativeTabs)null);
    }

    /**
     * How many world ticks before ticking
     */
    public int tickRate(World worldIn)
    {
        return 4;
    }

    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
    {
        super.onBlockAdded(worldIn, pos, state);
        worldIn.scheduleUpdate(pos, worldIn.getBlockState(pos).getBlock(), this.tickRate(worldIn));
    }

    public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
    {
        if (this.isOn)
        {
            for (EnumFacing enumfacing : EnumFacing.values())
            {
                worldIn.notifyNeighborsOfStateChange(pos.offset(enumfacing), this);
            }
        }
    }

    public int getWeakPower(IBlockAccess worldIn, BlockPos pos, IBlockState state, EnumFacing side)
    {
        return this.isOn && state.getValue(FACING) == side.getOpposite() ? 16 : 0;
    }

    private boolean shouldBeOff(World worldIn, BlockPos pos, IBlockState state)
    {
        EnumFacing facing = ((EnumFacing)state.getValue(FACING)).getOpposite();
        IBlockState state1 = worldIn.getBlockState(pos.offset(facing));
        if (state1.getBlock() instanceof PotBlockPowerBank)
        {
            return state1.getValue(PotBlockPowerBank.LEVEL) < 8;
        }
        return true;
    }

    /**
     * Called randomly when setTickRandomly is set to true (used by e.g. crops to grow, etc.)
     */
    public void randomTick(World worldIn, BlockPos pos, IBlockState state, Random random)
    {
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        boolean flag = this.shouldBeOff(worldIn, pos, state);
        List<BlockRedstoneTorch.Toggle> list = (List)toggles.get(worldIn);

        while (list != null && !list.isEmpty() && worldIn.getTotalWorldTime() - ((BlockRedstoneTorch.Toggle)list.get(0)).time > 60L)
        {
            list.remove(0);
        }

        if (this.isOn)
        {
            if (flag)
            {
                worldIn.setBlockState(pos, Blocks.unlit_redstone_torch.getDefaultState().withProperty(FACING, state.getValue(FACING)), 3);

                if (this.isBurnedOut(worldIn, pos, true))
                {
                    worldIn.playSoundEffect((double)((float)pos.getX() + 0.5F), (double)((float)pos.getY() + 0.5F), (double)((float)pos.getZ() + 0.5F), "random.fizz", 0.5F, 2.6F + (worldIn.rand.nextFloat() - worldIn.rand.nextFloat()) * 0.8F);

                    for (int i = 0; i < 5; ++i)
                    {
                        double d0 = (double)pos.getX() + rand.nextDouble() * 0.6D + 0.2D;
                        double d1 = (double)pos.getY() + rand.nextDouble() * 0.6D + 0.2D;
                        double d2 = (double)pos.getZ() + rand.nextDouble() * 0.6D + 0.2D;
                        worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0, d1, d2, 0.0D, 0.0D, 0.0D, new int[0]);
                    }
                    worldIn.scheduleUpdate(pos, worldIn.getBlockState(pos).getBlock(), 160);
                }
            }
            else
            {
                EnumFacing side = state.getValue(FACING);
                if (!worldIn.isRemote && !canConnectTo(worldIn.getBlockState(pos.offset(side)), side.getOpposite()))
                {
                    worldIn.spawnEntityInWorld(getEruptedXPOrb(worldIn, pos, side));
                }
                TileEntity tileEntity = worldIn.getTileEntity(pos.offset(side.getOpposite()));
                if (tileEntity instanceof PotTileEntityPowerBank)
                {
                    ((PotTileEntityPowerBank) tileEntity).extractInGroup(1);
                }
                worldIn.scheduleUpdate(pos, worldIn.getBlockState(pos).getBlock(), this.tickRate(worldIn));
            }
        }
        else if (!flag && !this.isBurnedOut(worldIn, pos, false))
        {
            worldIn.setBlockState(pos, Blocks.redstone_torch.getDefaultState().withProperty(FACING, state.getValue(FACING)), 3);
        }
    }

    /**
     * Called when a neighboring block changes.
     */
    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        if (!this.onNeighborChangeInternal(worldIn, pos, state))
        {
            if (this.isOn == this.shouldBeOff(worldIn, pos, state))
            {
                worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn));
            }
        }
    }

    public int getStrongPower(IBlockAccess worldIn, BlockPos pos, IBlockState state, EnumFacing side)
    {
        return side == EnumFacing.DOWN ? this.getWeakPower(worldIn, pos, state, side) : 0;
    }

    /**
     * Get the Item that this Block should drop when harvested.
     */
    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Item.getItemFromBlock(Blocks.unlit_redstone_torch);
    }

    /**
     * Can this block provide power. Only wire currently seems to have this change based on its state.
     */
    public boolean canProvidePower()
    {
        return true;
    }

    public void randomDisplayTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (this.isOn)
        {
            double x = (double)pos.getX() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
            double y = (double)pos.getY() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;
            double z = (double)pos.getZ() + 0.5D + (rand.nextDouble() - 0.5D) * 0.2D;

            EnumFacing enumfacing = (EnumFacing)state.getValue(FACING);
            double d = 0.0625D;
            if (enumfacing == EnumFacing.EAST)
            {
                x += d;
            }
            else if (enumfacing == EnumFacing.WEST)
            {
                x -= d;
            }
            else if (enumfacing == EnumFacing.SOUTH)
            {
                z += d;
            }
            else if (enumfacing == EnumFacing.NORTH)
            {
                z -= d;
            }
            else if (enumfacing == EnumFacing.DOWN)
            {
                y -= d;
            }
            else
            {
                y += d;
            }

            worldIn.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 0.0D, 0.0D, 0.0D, new int[0]);
        }
    }

    public Item getItem(World worldIn, BlockPos pos)
    {
        return Item.getItemFromBlock(Blocks.unlit_redstone_torch);
    }

    public boolean isAssociatedBlock(Block other)
    {
        return other == Blocks.unlit_redstone_torch || other == Blocks.redstone_torch;
    }

    public void setBlockBoundsBasedOnState(IBlockAccess worldIn, BlockPos pos)
    {
        EnumFacing enumfacing = (EnumFacing) worldIn.getBlockState(pos).getValue(FACING);
        float f = 0.1F;

        if (enumfacing == EnumFacing.EAST)
        {
            this.setBlockBounds(0.0F, 0.5F - f, 0.5F - f, 0.6F, 0.5F + f, 0.5F + f);
        }
        else if (enumfacing == EnumFacing.WEST)
        {
            this.setBlockBounds(0.4F, 0.5F - f, 0.5F - f, 1.0F, 0.5F + f, 0.5F + f);
        }
        else if (enumfacing == EnumFacing.SOUTH)
        {
            this.setBlockBounds(0.5F - f, 0.5F - f, 0.0F, 0.5F + f, 0.5F + f, 0.6F);
        }
        else if (enumfacing == EnumFacing.NORTH)
        {
            this.setBlockBounds(0.5F - f, 0.5F - f, 0.4F, 0.5F + f, 0.5F + f, 1.0F);
        }
        else if (enumfacing == EnumFacing.DOWN)
        {
            this.setBlockBounds(0.5F - f, 0.4F, 0.5F - f, 0.5F + f, 1.0F, 0.5F + f);
        }
        else
        {
            this.setBlockBounds(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
        }
    }

    protected boolean canPlaceAt(World worldIn, BlockPos pos, EnumFacing facing)
    {
        BlockPos blockpos = pos.offset(facing.getOpposite());
        boolean flag = facing.equals(EnumFacing.UP);
        return !flag && worldIn.isBlockNormalCube(blockpos, true) || flag && this.canPlaceOn(worldIn, blockpos);
    }

    public IBlockState getStateFromMeta(int meta)
    {
        IBlockState iblockstate = this.getDefaultState();

        return meta == 6 ? iblockstate.withProperty(FACING, EnumFacing.DOWN) : super.getStateFromMeta(meta);
    }

    public int getMetaFromState(IBlockState state)
    {
        return state.getValue(FACING) == EnumFacing.DOWN ? 6 : super.getMetaFromState(state);
    }

    private static boolean canConnectTo(IBlockState blockState, EnumFacing side)
    {
        Block block = blockState.getBlock();

        if (block == Blocks.redstone_wire)
        {
            return true;
        }
        return false;
    }

    private static EntityXPOrb getEruptedXPOrb(World worldIn, BlockPos pos, EnumFacing side)
    {
        double x = (double) pos.getX() + 0.5D;
        double y = (double) pos.getY() + 0.5D;
        double z = (double) pos.getZ() + 0.5D;

        switch (side)
        {
            case NORTH:
                z -= 0.1D;
                break;

            case SOUTH:
                z += 0.1D;
                break;

            case EAST:
                x += 0.1D;
                break;

            case WEST:
                x -= 0.1D;
                break;

            case UP:
                y += 0.1D;
                break;

            case DOWN:
                y -= 0.1D;
                break;
        }
        EntityXPOrb xpOrb = new EntityXPOrb(worldIn, x, y, z, 1);

        switch (side)
        {
            case NORTH:
                xpOrb.motionZ -= 0.3F;
                break;

            case SOUTH:
                xpOrb.motionZ += 0.3F;
                break;

            case EAST:
                xpOrb.motionX += 0.3F;
                break;

            case WEST:
                xpOrb.motionX -= 0.3F;
                break;

            case UP:
                xpOrb.motionY += 0.3D;
                break;

            case DOWN:
                xpOrb.motionY -= 0.3D;
                break;
        }
        return xpOrb;
    }

    static class Toggle
    {
        BlockPos pos;
        long time;

        public Toggle(BlockPos pos, long time)
        {
            this.pos = pos;
            this.time = time;
        }
    }
}
