package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.PotTileEntityImmolation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockRedstoneCircle extends Block implements ITileEntityProvider
{
    public static final PropertyInteger DIRECTION = PropertyInteger.create("direction", 0, 7);
    private final boolean isOn;

    public PotBlockRedstoneCircle(boolean isOn)
    {
        super(Material.circuits);
        this.isOn = isOn;
        this.setDefaultState(this.blockState.getBaseState().withProperty(DIRECTION, 0));
        this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    public boolean canProvidePower()
    {
        return true;
    }

    public AxisAlignedBB getCollisionBoundingBox(World worldIn, BlockPos pos, IBlockState state)
    {
        return null;
    }

    public boolean isOpaqueCube()
    {
        return false;
    }

    public boolean isFullCube()
    {
        return false;
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT;
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.redstone;
    }

    public int colorMultiplier(IBlockAccess worldIn, BlockPos pos, int renderPass)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        return iblockstate.getBlock() != this ? super.colorMultiplier(worldIn, pos, renderPass) : this.colorMultiplier();
    }

    private int colorMultiplier()
    {
        float f = this.isOn ? 1.0F : 0.0F;
        float f1 = this.isOn ? 1.0F : 0.3F;

        float f2 = f * 0.7F - 0.5F;
        float f3 = f * 0.6F - 0.7F;

        if (f2 < 0.0F)
        {
            f2 = 0.0F;
        }

        if (f3 < 0.0F)
        {
            f3 = 0.0F;
        }

        int i = MathHelper.clamp_int((int)(f1 * 255.0F), 0, 255);
        int j = MathHelper.clamp_int((int)(f2 * 255.0F), 0, 255);
        int k = MathHelper.clamp_int((int)(f3 * 255.0F), 0, 255);
        return -16777216 | i << 16 | j << 8 | k;
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return World.doesBlockHaveSolidTopSurface(worldIn, pos.down()) || worldIn.getBlockState(pos.down()).getBlock() == Blocks.glowstone;
    }

    public IBlockState getStateFromMeta(int meta)
    {
        return this.getDefaultState().withProperty(DIRECTION, meta);
    }

    public int getMetaFromState(IBlockState state)
    {
        return state.getValue(DIRECTION);
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {DIRECTION});
    }

    public int tickRate(World worldIn)
    {
        return 4;
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        PotTileEntityImmolation immolation = this.tryFindImmolation(worldIn, pos, state);
        if (immolation != null)
        {
            immolation.updateOutputState();
        }
    }

    public int getWeakPower(IBlockAccess worldIn, BlockPos pos, IBlockState state, EnumFacing side)
    {
        if (getFacingFromDirection(state.getValue(DIRECTION)) == side.getOpposite())
        {
            PotTileEntityImmolation immolation = this.tryFindImmolation(worldIn, pos, state);
            if (immolation != null)
            {
                return immolation.getOutputPower();
            }
        }
        return 0;
    }

    public static boolean isAttached(World world, BlockPos pos, IBlockState state)
    {
        EnumFacing side = getFacingFromDirection(state.getValue(DIRECTION));

        if (side == null)
        {
            return false;
        }

        Block block = world.getBlockState(pos.offset(side)).getBlock();

        if (block == Blocks.redstone_wire || block instanceof PotBlockPowerBank)
        {
            return true;
        }
        else if (!block.isBlockNormalCube())
        {
            return world.getBlockState(pos.offset(side).down()).getBlock() == Blocks.redstone_wire;
        }

        return false;
    }

    public static EnumFacing getFacingFromDirection(int dir)
    {
        switch (dir)
        {
            case 0:
            default:
                return EnumFacing.NORTH;

            case 2:
                return EnumFacing.EAST;

            case 4:
                return EnumFacing.SOUTH;

            case 6:
                return EnumFacing.WEST;
        }
    }

    public TileEntity createNewTileEntity(World worldIn, int meta)
    {
        if (this.getStateFromMeta(meta).getValue(DIRECTION) == 7)
        {
            return new PotTileEntityImmolation();
        }
        return null;
    }

    public static void constructCircle(World world, BlockPos pos, int sideX, int sideZ)
    {
        world.setBlockState(pos, Blocks.redstone_circle.getDefaultState().withProperty(DIRECTION, 7));
        TileEntity tileEntity = world.getTileEntity(pos);
        if (tileEntity instanceof PotTileEntityImmolation)
        {
            ((PotTileEntityImmolation) tileEntity).setSides(sideX, sideZ);
        }
    }

    private PotTileEntityImmolation tryFindImmolation(IBlockAccess world, BlockPos pos, IBlockState state)
    {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos(pos.getX(), pos.getY(), pos.getZ());
        int dir = state.getValue(DIRECTION);

        if (dir < 4)
        {
            while (dir != 7)
            {
                if (dir >= 4)
                {
                    return null;
                }
                if (dir % 2 != 0)
                {
                    --dir;
                }
                EnumFacing side = (getFacingFromDirection(dir)).rotateYCCW();
                mutablePos.move(side.getFrontOffsetX(), side.getFrontOffsetY(), side.getFrontOffsetZ());
                IBlockState state1 = world.getBlockState(mutablePos);
                if (state1.getBlock() instanceof PotBlockRedstoneCircle)
                {
                    dir = state1.getValue(DIRECTION);
                }
                else
                {
                    return null;
                }
            }
        }
        else
        {
            while (dir != 7)
            {
                if (dir < 4)
                {
                    return null;
                }
                if (dir % 2 != 0)
                {
                    ++dir;
                }
                EnumFacing side = (getFacingFromDirection(dir)).rotateY();
                mutablePos.move(side.getFrontOffsetX(), side.getFrontOffsetY(), side.getFrontOffsetZ());
                IBlockState state1 = world.getBlockState(mutablePos);
                if (state1.getBlock() instanceof PotBlockRedstoneCircle)
                {
                    dir = state1.getValue(DIRECTION);
                }
                else
                {
                    return null;
                }
            }
        }

        TileEntity tileEntity = world.getTileEntity(mutablePos);
        if (tileEntity instanceof PotTileEntityImmolation)
        {
            return (PotTileEntityImmolation) tileEntity;
        }
        return null;
    }
}
