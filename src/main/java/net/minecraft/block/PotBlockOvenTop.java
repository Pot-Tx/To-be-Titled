package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.PotTileEntityOvenTop;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockOvenTop extends BlockContainer
{
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    protected PotBlockOvenTop(Material materialIn)
    {
        super(materialIn);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
    }

    public boolean isOpaqueCube()
    {
        return false;
    }

    public boolean isFullCube()
    {
        return false;
    }

    public static void setHardened(World worldIn, BlockPos pos)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        TileEntity tileentity = worldIn.getTileEntity(pos);

        if (iblockstate.getBlock() == Blocks.clay_oven_top)
        {
            worldIn.setBlockState(pos, Blocks.hardened_clay_oven_top.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
            worldIn.setBlockState(pos, Blocks.hardened_clay_oven_top.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
        }

        if (tileentity != null)
        {
            tileentity.validate();
            worldIn.removeTileEntity(pos);
            worldIn.setTileEntity(pos, tileentity);
        }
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

    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityOvenTop && side == state.getValue(FACING))
        {
            PotTileEntityOvenTop tileEntityOvenTop = (PotTileEntityOvenTop) worldIn.getTileEntity(pos);
            if (tileEntityOvenTop.onPlayerInteract(worldIn, playerIn, side, offHand))
            {
                return true;
            }
        }

        return false;
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return this.canBlockStay(worldIn, pos);
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (this.getMaterial() == Material.clay)
        {
            super.updateTick(worldIn, pos, state, rand);
        }
    }

    public void onNeighborBlockChange(World worldIn, BlockPos pos, IBlockState state, Block neighborBlock)
    {
        if (!this.canBlockStay(worldIn, pos))
        {
            this.dropBlockAsItem(worldIn, pos, state, 0);
            worldIn.setBlockToAir(pos);
        }
    }

    public boolean canBlockStay(World worldIn, BlockPos pos)
    {
        if (this.getMaterial() == Material.clay)
        {
            return World.doesBlockHaveSolidTopSurface(worldIn, pos.down());
        }
        return true;
    }

    public TileEntity createNewTileEntity(World worldIn, int meta)
    {
        return new PotTileEntityOvenTop();
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        if (this.blockMaterial == Material.clay)
        {
            return Items.clay_ball;
        }
        return null;
    }

    public int quantityDropped(Random random)
    {
        if (this.blockMaterial == Material.clay)
        {
            return 4;
        }
        return 0;
    }

    public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
    {
        TileEntity tileentity = worldIn.getTileEntity(pos);

        if (!worldIn.isRemote && tileentity instanceof PotTileEntityOvenTop)
        {
            ItemStack stack = ((PotTileEntityOvenTop) tileentity).getCookedStack();

            if (stack != null)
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
        return new BlockState(this, new IProperty[] {FACING});
    }


}
