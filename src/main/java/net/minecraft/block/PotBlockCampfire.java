package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemLoosePile;
import net.minecraft.tileentity.PotTileEntityCampfire;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockCampfire extends BlockContainer
{
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyBool HAS_RACK = PropertyBool.create("has_rack");
    public static final PropertyInteger FUEL_LEVEL = PropertyInteger.create("fuel_level", 0, 4);
    private final boolean isLit;
    private static boolean keepInventory;
    protected PotBlockCampfire(boolean isLit)
    {
        super(Material.rock);
        this.setStepSound(soundTypeWood);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(HAS_RACK, false));
        this.isLit = isLit;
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

    protected boolean canSilkHarvest()
    {
        return false;
    }

    public boolean isPassable(IBlockAccess worldIn, BlockPos pos)
    {
        return true;
    }

    public AxisAlignedBB getCollisionBoundingBox(World worldIn, BlockPos pos, IBlockState state)
    {
        return null;
    }

    public AxisAlignedBB getSelectedBoundingBox(World worldIn, BlockPos pos)
    {
        this.setBlockBoundsBasedOnState(worldIn, pos);
        return super.getSelectedBoundingBox(worldIn, pos);
    }

    public void setBlockBoundsBasedOnState(IBlockAccess worldIn, BlockPos pos)
    {
        boolean hasRack = this.getActualState(worldIn.getBlockState(pos), worldIn, pos).getValue(HAS_RACK);

        if (!hasRack)
        {
            this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 0.5F, 0.875F);
        }
        else
        {
            this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
        }
    }

    public static void setState(boolean active, World worldIn, BlockPos pos)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        TileEntity tileentity = worldIn.getTileEntity(pos);
        keepInventory = true;

        if (active)
        {
            worldIn.setBlockState(pos, Blocks.lit_campfire.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
            worldIn.setBlockState(pos, Blocks.lit_campfire.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
        }
        else
        {
            worldIn.setBlockState(pos, Blocks.campfire.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
            worldIn.setBlockState(pos, Blocks.campfire.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
        }

        keepInventory = false;

        if (tileentity != null)
        {
            tileentity.validate();
            worldIn.removeTileEntity(pos);
            worldIn.setTileEntity(pos, tileentity);
        }
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return World.doesBlockHaveSolidTopSurface(worldIn, pos.down());
    }

    public IBlockState onBlockPlaced(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer)
    {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state)
    {
        this.setDefaultFacing(worldIn, pos, state);
    }

    private void setDefaultFacing(World worldIn, BlockPos pos, IBlockState state)
    {
        if (!worldIn.isRemote)
        {
            Block block = worldIn.getBlockState(pos.north()).getBlock();
            Block block1 = worldIn.getBlockState(pos.south()).getBlock();
            Block block2 = worldIn.getBlockState(pos.west()).getBlock();
            Block block3 = worldIn.getBlockState(pos.east()).getBlock();
            EnumFacing enumfacing = (EnumFacing)state.getValue(FACING);

            if (enumfacing == EnumFacing.NORTH && block.isFullBlock() && !block1.isFullBlock())
            {
                enumfacing = EnumFacing.SOUTH;
            }
            else if (enumfacing == EnumFacing.SOUTH && block1.isFullBlock() && !block.isFullBlock())
            {
                enumfacing = EnumFacing.NORTH;
            }
            else if (enumfacing == EnumFacing.WEST && block2.isFullBlock() && !block3.isFullBlock())
            {
                enumfacing = EnumFacing.EAST;
            }
            else if (enumfacing == EnumFacing.EAST && block3.isFullBlock() && !block2.isFullBlock())
            {
                enumfacing = EnumFacing.WEST;
            }

            worldIn.setBlockState(pos, state.withProperty(FACING, enumfacing), 2);
        }
    }

    public void randomDisplayTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (this.isLit)
        {
            if (rand.nextInt(24) == 0)
            {
                worldIn.playSound((double)((float)pos.getX() + 0.5F), (double)((float)pos.getY() + 0.5F), (double)((float)pos.getZ() + 0.5F), "fire.fire", 1.0F + rand.nextFloat(), rand.nextFloat() * 0.7F + 0.3F, false);
            }
            worldIn.spawnParticle(EnumParticleTypes.FLAME, pos.getX() + 0.4D + rand.nextDouble() * 0.2D, pos.getY() + 0.25D + rand.nextDouble() * 0.2D, pos.getZ() + 0.4D + rand.nextDouble() * 0.2D, 0.0D, 0.0D, 0.0D, new int[0]);
        }
    }

    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityCampfire)
        {
            PotTileEntityCampfire tileEntityCampfire = (PotTileEntityCampfire) worldIn.getTileEntity(pos);
            if (tileEntityCampfire.onPlayerInteract(worldIn, playerIn, offHand))
            {
                return true;
            }
        }

        return false;
    }

    public boolean tryLightCampfire(World worldIn, BlockPos pos)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityCampfire)
        {
            PotTileEntityCampfire tileEntityCampfire = (PotTileEntityCampfire) worldIn.getTileEntity(pos);
            if (tileEntityCampfire.onLit())
            {
                return true;
            }
        }

        return false;
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        if (!this.canPlaceBlockAt(worldIn, pos))
        {
            this.dropBlockAsItem(worldIn, pos, state, 0);
            worldIn.setBlockToAir(pos);
        }
    }

    public TileEntity createNewTileEntity(World worldIn, int meta)
    {
        return new PotTileEntityCampfire();
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.loose_pile;
    }

    public int quantityDropped(Random random)
    {
        return 1 + random.nextInt(2);
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return PotItemLoosePile.EnumType.GRAVEL.getMetadata();
    }

    public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
    {
        if (!keepInventory)
        {
            TileEntity tileentity = worldIn.getTileEntity(pos);

            if (!worldIn.isRemote && tileentity instanceof PotTileEntityCampfire)
            {
                ItemStack stack = ((PotTileEntityCampfire) tileentity).hasRack() ? new ItemStack(Items.stick) : null;

                while (stack != null)
                {
                    float f = worldIn.rand.nextFloat() * 0.8F + 0.1F;
                    float f1 = worldIn.rand.nextFloat() * 0.8F + 0.1F;
                    float f2 = worldIn.rand.nextFloat() * 0.8F + 0.1F;

                    EntityItem entityitem = new EntityItem(worldIn, pos.getX() + (double) f, pos.getY() + (double) f1, pos.getZ() + (double) f2, stack);

                    float f3 = 0.05F;
                    entityitem.motionX = worldIn.rand.nextGaussian() * (double) f3;
                    entityitem.motionY = worldIn.rand.nextGaussian() * (double) f3 + 0.2D;
                    entityitem.motionZ = worldIn.rand.nextGaussian() * (double) f3;

                    worldIn.spawnEntityInWorld(entityitem);

                    if (((PotTileEntityCampfire) tileentity).getCookedStack() != null && stack.getItem() == Items.stick)
                    {
                        stack = ((PotTileEntityCampfire) tileentity).getCookedStack();
                    }
                    else
                    {
                        stack = null;
                    }
                }
            }
        }

        super.breakBlock(worldIn, pos, state);
    }

    public int getRenderType()
    {
        return 3;
    }

    public IBlockState getStateFromMeta(int meta)
    {
        EnumFacing enumfacing = EnumFacing.getFront(meta);

        if (enumfacing.getAxis() == EnumFacing.Axis.Y)
        {
            enumfacing = EnumFacing.NORTH;
        }

        return this.getDefaultState().withProperty(FACING, enumfacing);
    }

    public int getMetaFromState(IBlockState state)
    {
        return (state.getValue(FACING)).getIndex();
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {FACING, FUEL_LEVEL, HAS_RACK});
    }

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityCampfire)
        {
            PotTileEntityCampfire tileEntityCampfire = (PotTileEntityCampfire) worldIn.getTileEntity(pos);
            return state.withProperty(FUEL_LEVEL, tileEntityCampfire.getFuelLevel()).withProperty(HAS_RACK, tileEntityCampfire.hasRack());
        }
        return super.getActualState(state, worldIn, pos);
    }
}
