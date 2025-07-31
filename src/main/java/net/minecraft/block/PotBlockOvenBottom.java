package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.PotTileEntityOvenBottom;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class PotBlockOvenBottom extends BlockContainer
{
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyInteger FUEL_LEVEL = PropertyInteger.create("fuel_level", 0, 4);
    private final boolean isLit;

    protected PotBlockOvenBottom(Material materialIn, boolean isLit)
    {
        super(materialIn);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(FUEL_LEVEL, 0));
        this.isLit = isLit;
    }

    public boolean isLit()
    {
        return this.isLit;
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT;
    }

    public static void setState(boolean active, World worldIn, BlockPos pos)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        TileEntity tileentity = worldIn.getTileEntity(pos);
        Block block;

        if (active)
        {
            block = iblockstate.getBlock().getMaterial() == Material.clay ? Blocks.lit_clay_oven_bottom : Blocks.lit_hardened_clay_oven_bottom;
            worldIn.setBlockState(pos, block.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
            worldIn.setBlockState(pos, block.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
        }
        else
        {
            block = iblockstate.getBlock().getMaterial() == Material.clay ? Blocks.clay_oven_bottom : Blocks.hardened_clay_oven_bottom;
            worldIn.setBlockState(pos, block.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
            worldIn.setBlockState(pos, block.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)), 3);
        }

        if (tileentity != null)
        {
            tileentity.validate();
            worldIn.removeTileEntity(pos);
            worldIn.setTileEntity(pos, tileentity);
        }
    }

    public static void setHardened(World worldIn, BlockPos pos)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        TileEntity tileentity = worldIn.getTileEntity(pos);

        if (iblockstate.getBlock() == Blocks.clay_oven_bottom)
        {
            worldIn.setBlockState(pos, Blocks.hardened_clay_oven_bottom.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)).withProperty(FUEL_LEVEL, iblockstate.getValue(FUEL_LEVEL)), 3);
            worldIn.setBlockState(pos, Blocks.hardened_clay_oven_bottom.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)).withProperty(FUEL_LEVEL, iblockstate.getValue(FUEL_LEVEL)), 3);
        }
        else if (iblockstate.getBlock() == Blocks.lit_clay_oven_bottom)
        {
            worldIn.setBlockState(pos, Blocks.lit_hardened_clay_oven_bottom.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)).withProperty(FUEL_LEVEL, iblockstate.getValue(FUEL_LEVEL)), 3);
            worldIn.setBlockState(pos, Blocks.lit_hardened_clay_oven_bottom.getDefaultState().withProperty(FACING, iblockstate.getValue(FACING)).withProperty(FUEL_LEVEL, iblockstate.getValue(FUEL_LEVEL)), 3);
        }

        if (tileentity != null)
        {
            tileentity.validate();
            worldIn.removeTileEntity(pos);
            worldIn.setTileEntity(pos, tileentity);
        }
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return this.canBlockStay(worldIn, pos);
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
            EnumFacing enumfacing = (EnumFacing)state.getValue(FACING);
            double d0 = (double)pos.getX() + 0.5D;
            double d1 = (double)pos.getY() + (4.0D + rand.nextDouble() * 6.0D) / 16.0D;
            double d2 = (double)pos.getZ() + 0.5D;
            double d3 = 0.52D;
            double d4 = rand.nextDouble() * 0.6D - 0.3D;

            switch (enumfacing)
            {
                case WEST:
                    worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 - d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D, new int[0]);
                    worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 - d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D, new int[0]);
                    break;

                case EAST:
                    worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D, new int[0]);
                    worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d3, d1, d2 + d4, 0.0D, 0.0D, 0.0D, new int[0]);
                    break;

                case NORTH:
                    worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d4, d1, d2 - d3, 0.0D, 0.0D, 0.0D, new int[0]);
                    worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d4, d1, d2 - d3, 0.0D, 0.0D, 0.0D, new int[0]);
                    break;

                case SOUTH:
                    worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d0 + d4, d1, d2 + d3, 0.0D, 0.0D, 0.0D, new int[0]);
                    worldIn.spawnParticle(EnumParticleTypes.FLAME, d0 + d4, d1, d2 + d3, 0.0D, 0.0D, 0.0D, new int[0]);
            }
        }
    }

    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityOvenBottom && side == state.getValue(FACING))
        {
            PotTileEntityOvenBottom tileEntityOvenBottom = (PotTileEntityOvenBottom) worldIn.getTileEntity(pos);
            if (tileEntityOvenBottom.onPlayerInteract(worldIn, playerIn, offHand))
            {
                return true;
            }
        }

        return false;
    }

    public boolean tryLightOven(World worldIn, BlockPos pos)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityOvenBottom)
        {
            PotTileEntityOvenBottom tileEntityOvenBottom = (PotTileEntityOvenBottom) worldIn.getTileEntity(pos);
            if (tileEntityOvenBottom.onLit())
            {
                return true;
            }
        }

        return false;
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
        return new PotTileEntityOvenBottom();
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
            return 6;
        }
        return 0;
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
        return new BlockState(this, new IProperty[] {FACING, FUEL_LEVEL});
    }

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
    {
        if (worldIn.getTileEntity(pos) instanceof PotTileEntityOvenBottom)
        {
            PotTileEntityOvenBottom tileEntityOvenBottom = (PotTileEntityOvenBottom) worldIn.getTileEntity(pos);
            return state.withProperty(FUEL_LEVEL, tileEntityOvenBottom.getFuelLevel());
        }
        return super.getActualState(state, worldIn, pos);
    }
}
