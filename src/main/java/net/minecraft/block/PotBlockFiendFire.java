package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.PotTileEntityImmolation;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockFiendFire extends Block
{
    public static final PropertyBool FLIP = PropertyBool.create("flip");
    public static final PropertyBool ALT = PropertyBool.create("alt");
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyInteger UPPER = PropertyInteger.create("upper", 0, 2);

    protected PotBlockFiendFire()
    {
        super(Material.fire);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FLIP, false).withProperty(ALT, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false).withProperty(UPPER, 0));
        this.setTickRandomly(true);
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

    public int quantityDropped(Random random)
    {
        return 0;
    }

    public boolean isCollidable()
    {
        return false;
    }

    public MapColor getMapColor(IBlockState state)
    {
        return MapColor.tntColor;
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT;
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return World.doesBlockHaveSolidTopSurface(worldIn, pos.down()) || Blocks.fire.canNeighborCatchFire(worldIn, pos);
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        if (!World.doesBlockHaveSolidTopSurface(worldIn, pos.down()) && !Blocks.fire.canNeighborCatchFire(worldIn, pos))
        {
            worldIn.setBlockToAir(pos);
        }
    }

    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
    {
        if (!World.doesBlockHaveSolidTopSurface(worldIn, pos.down()) && !Blocks.fire.canNeighborCatchFire(worldIn, pos))
        {
            worldIn.setBlockToAir(pos);
        }
        else
        {
            worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn) + worldIn.rand.nextInt(10));
        }

        this.checkForCircleConstruction(worldIn, pos);
    }

    public void randomDisplayTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (rand.nextInt(24) == 0)
        {
            worldIn.playSound((double) ((float) pos.getX() + 0.5F), (double) ((float) pos.getY() + 0.5F), (double) ((float) pos.getZ() + 0.5F), "fire.fire", 1.0F + rand.nextFloat(), rand.nextFloat() * 0.7F + 0.3F, false);
        }
    }

    public int tickRate(World worldIn)
    {
        return 30;
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (worldIn.getGameRules().getBoolean("doFireTick"))
        {
            for (int x = -1; x <= 1 ; x++)
            {
                for (int y = -1; y <= 1 ; y++)
                {
                    for (int z = -1; z <= 1 ; z++)
                    {
                        if (x != 0 || y != 0 || z != 0)
                        {
                            BlockPos pos1 = new BlockPos(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                            IBlockState state1 = worldIn.getBlockState(pos1);
                            if (state1.getBlock() == Blocks.fire && rand.nextInt(8) == 0)
                            {
                                worldIn.setBlockState(pos1, this.getDefaultState().withProperty(FLIP, state1.getValue(BlockFire.FLIP)).withProperty(ALT, state1.getValue(BlockFire.ALT)).withProperty(NORTH, state1.getValue(BlockFire.NORTH)).withProperty(WEST, state1.getValue(BlockFire.WEST)).withProperty(SOUTH, state1.getValue(BlockFire.SOUTH)).withProperty(EAST, state1.getValue(BlockFire.EAST)).withProperty(UPPER, state1.getValue(BlockFire.UPPER)));
                            }
                        }
                    }
                }
            }
            worldIn.scheduleUpdate(pos, this, this.tickRate(worldIn) + rand.nextInt(10));
        }
    }

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
    {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();

        if (!World.doesBlockHaveSolidTopSurface(worldIn, pos.down()) && !Blocks.fire.canCatchFire(worldIn, pos.down()))
        {
            boolean flag = (i + j + k & 1) == 1;
            boolean flag1 = (i / 2 + j / 2 + k / 2 & 1) == 1;
            int l = 0;

            if (Blocks.fire.canCatchFire(worldIn, pos.up()))
            {
                l = flag ? 1 : 2;
            }

            return state.withProperty(NORTH, Blocks.fire.canCatchFire(worldIn, pos.north())).withProperty(EAST, Blocks.fire.canCatchFire(worldIn, pos.east())).withProperty(SOUTH, Blocks.fire.canCatchFire(worldIn, pos.south())).withProperty(WEST, Blocks.fire.canCatchFire(worldIn, pos.west())).withProperty(UPPER, l).withProperty(FLIP, flag1).withProperty(ALT, flag);
        }
        else
        {
            return this.getDefaultState();
        }
    }

    public int getMetaFromState(IBlockState state)
    {
        return 0;
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT});
    }

    private boolean checkForCircleConstruction(World world, BlockPos pos)
    {
        int sideX = 0;
        int sideZ = 0;
        BlockPos pos1 = new BlockPos(pos);
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (; sideX <= 16; sideX++)
        {
            mutablePos.set(pos1.getX() - sideX, pos1.getY(), pos1.getZ());
            if (world.getBlockState(mutablePos).getBlock() != this)
            {
                --sideX;
                break;
            }
            if (sideX == 16)
            {
                return false;
            }
        }
        pos1 = pos1.add(-sideX, 0, 0);

        for (; sideZ <= 16; sideZ++)
        {
            mutablePos.set(pos1.getX(), pos1.getY(), pos1.getZ() - sideZ);
            if (world.getBlockState(mutablePos).getBlock() != this)
            {
                --sideZ;
                break;
            }
            if (sideZ == 16)
            {
                return false;
            }
        }
        pos1 = pos1.add(-1, 0, -sideZ - 1);

        if (!(world.getTileEntity(pos1) instanceof PotTileEntityImmolation))
        {
            sideX = 0;
            sideZ = 0;
            BlockPos pos2 = new BlockPos(pos1);

            for (; sideX <= 18; sideX++)
            {
                mutablePos.set(pos2.getX() + sideX, pos2.getY(), pos2.getZ());
                if (world.getBlockState(mutablePos).getBlock() != Blocks.redstone_wire)
                {
                    if (sideX < 3)
                    {
                        return false;
                    }
                    --sideX;
                    break;
                }
                if (sideX == 18)
                {
                    return false;
                }
            }
            pos2 = pos2.add(sideX, 0, 0);

            for (; sideZ <= 18; sideZ++)
            {
                mutablePos.set(pos2.getX(), pos2.getY(), pos2.getZ() + sideZ);
                if (world.getBlockState(mutablePos).getBlock() != Blocks.redstone_wire)
                {
                    if (sideZ < 3)
                    {
                        return false;
                    }
                    --sideZ;
                    break;
                }
                if (sideZ == 18)
                {
                    return false;
                }
            }
            pos2 = pos2.add(0, 0, sideZ);

            for (int x = 0; x <= sideX; x++)
            {
                mutablePos.set(pos2.getX() - x, pos2.getY(), pos2.getZ());
                if (world.getBlockState(mutablePos).getBlock() != Blocks.redstone_wire)
                {
                    return false;
                }
            }
            pos2 = pos2.add(-sideX, 0, 0);

            for (int z = 0; z <= sideZ; z++)
            {
                mutablePos.set(pos2.getX(), pos2.getY(), pos2.getZ() - z);
                if (world.getBlockState(mutablePos).getBlock() != Blocks.redstone_wire)
                {
                    return false;
                }
            }

            for (int x = 1; x < sideX; x++)
            {
                for (int z = 1; z < sideZ; z++)
                {
                    mutablePos.set(pos1.getX() + x, pos1.getY(), pos1.getZ() + z);
                    if (world.getBlockState(mutablePos).getBlock() != this)
                    {
                        return false;
                    }
                }
            }

            PotBlockRedstoneCircle.constructCircle(world, pos1, sideX, sideZ);
            return true;
        }

        return false;
    }
}
