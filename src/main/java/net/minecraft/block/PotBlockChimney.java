package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class PotBlockChimney extends BlockFalling
{
    public static final PropertyDirection CONNECTION = PropertyDirection.create("connection", new Predicate<EnumFacing>()
    {
        public boolean apply(EnumFacing p_apply_1_)
        {
            return p_apply_1_ != EnumFacing.UP;
        }
    });

    protected PotBlockChimney(Material materialIn)
    {
        super(materialIn);
        this.setDefaultState(this.blockState.getBaseState().withProperty(CONNECTION, EnumFacing.DOWN));
    }

    public boolean isOpaqueCube()
    {
        return false;
    }

    public boolean isFullCube()
    {
        return false;
    }

    public IBlockState onBlockPlaced(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer)
    {
        if (facing.getAxis().isVertical())
        {
            return this.getDefaultState().withProperty(CONNECTION, EnumFacing.DOWN);
        }
        else
        {
            return this.getDefaultState().withProperty(CONNECTION, facing.getOpposite());
        }
    }

    public void setBlockBoundsBasedOnState(IBlockAccess worldIn, BlockPos pos)
    {
        switch (worldIn.getBlockState(pos).getValue(CONNECTION))
        {
            case NORTH:
                this.setBlockBounds(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 0.875F);
                break;

            case WEST:
                this.setBlockBounds(0.0F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
                break;

            case SOUTH:
                this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 1.0F);
                break;

            case EAST:
                this.setBlockBounds(0.125F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
                break;

            case DOWN:
            default:
                this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
        }
    }

    public void addCollisionBoxesToList(World worldIn, BlockPos pos, IBlockState state, AxisAlignedBB mask, List<AxisAlignedBB> list, Entity collidingEntity)
    {
        this.setBlockBounds(0.125F, 0.0F, 0.125F, 0.875F, 1.0F, 0.875F);
        super.addCollisionBoxesToList(worldIn, pos, state, mask, list, collidingEntity);
        this.setAdditionalBoundsBasedOnState(worldIn, pos);
        super.addCollisionBoxesToList(worldIn, pos, state, mask, list, collidingEntity);

        this.setBlockBoundsBasedOnState(worldIn, pos);
    }

    public void setAdditionalBoundsBasedOnState(IBlockAccess worldIn, BlockPos pos)
    {
        switch (worldIn.getBlockState(pos).getValue(CONNECTION))
        {
            case NORTH:
                this.setBlockBounds(0.125F, 0.0F, 0.0F, 0.875F, 0.75F, 0.125F);
                break;

            case WEST:
                this.setBlockBounds(0.0F, 0.0F, 0.125F, 0.125F, 0.75F, 0.875F);
                break;

            case SOUTH:
                this.setBlockBounds(0.125F, 0.0F, 0.875F, 0.875F, 0.75F, 1.0F);
                break;

            case EAST:
                this.setBlockBounds(0.875F, 0.0F, 0.125F, 1.0F, 0.75F, 0.875F);
                break;

            case DOWN:
            default:
                break;
        }
    }

    public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        if (this.getMaterial() == Material.clay)
        {
            Block block = worldIn.getBlockState(pos.down()).getBlock();
            return block instanceof PotBlockChimney || block instanceof PotBlockOvenTop || World.doesBlockHaveSolidTopSurface(worldIn, pos.down());
        }
        return true;
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (this.getMaterial() == Material.clay)
        {
            super.updateTick(worldIn, pos, state, rand);
        }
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

    public IBlockState getStateFromMeta(int meta)
    {
        EnumFacing enumfacing = EnumFacing.getFront(meta);

        if (enumfacing == EnumFacing.UP)
        {
            enumfacing = EnumFacing.DOWN;
        }

        return this.getDefaultState().withProperty(CONNECTION, enumfacing);
    }

    public int getMetaFromState(IBlockState state)
    {
        return (state.getValue(CONNECTION)).getIndex();
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {CONNECTION});
    }

    public Block getMatchingOvenTop()
    {
        if (this.getMaterial() == Material.clay)
        {
            return Blocks.clay_oven_top;
        }
        else if (this.getMaterial() == Material.rock)
        {
            return Blocks.hardened_clay_oven_top;
        }
        return null;
    }
}
