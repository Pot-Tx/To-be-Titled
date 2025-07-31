package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemLoosePile;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

import java.util.Random;

public class PotBlockGrassSlab extends BlockSlab
{
    public static final PropertyBool SNOWY = PropertyBool.create("snowy");

    public PotBlockGrassSlab()
    {
        super(Material.grass);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HALF, EnumBlockHalf.BOTTOM).withProperty(SNOWY, false));
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName();
    }

    public boolean isDouble()
    {
        return false;
    }

    public IProperty<?> getVariantProperty()
    {
        return SNOWY;
    }

    public Object getVariant(ItemStack stack)
    {
        return false;
    }

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos)
    {
        Block block = worldIn.getBlockState(pos.up()).getBlock();
        return state.withProperty(SNOWY, state.getValue(HALF) == EnumBlockHalf.TOP && Boolean.valueOf(block == Blocks.snow || block == Blocks.snow_layer));
    }

    public int getBlockColor()
    {
        return ColorizerGrass.getGrassColor(0.5D, 1.0D);
    }

    public int getRenderColor(IBlockState state)
    {
        return this.getBlockColor();
    }

    public int colorMultiplier(IBlockAccess worldIn, BlockPos pos, int renderPass)
    {
        return BiomeColorHelper.getGrassColorAtPos(worldIn, pos);
    }

    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
    {
        if (!worldIn.isRemote)
        {
            IBlockState state1 = worldIn.getBlockState(pos.up());
            AxisAlignedBB collision = state1.getBlock().getCollisionBoundingBox(worldIn, pos.up(), state1);

            if (state.getValue(HALF) == EnumBlockHalf.TOP && ((collision != null && collision.minY == pos.up().getY()) || (worldIn.getLightFromNeighbors(pos.up()) < 4 && worldIn.getBlockState(pos.up()).getBlock().getLightOpacity() > 2)))
            {
                int i = 32;
                worldIn.setBlockState(pos, Blocks.air.getDefaultState());

                if (!BlockFalling.fallInstantly && worldIn.isAreaLoaded(pos.add(-i, -i, -i), pos.add(i, i, i)))
                {
                    EntityFallingBlock entityfallingblock = new EntityFallingBlock(worldIn, (double) pos.getX() + 0.5D, (double) pos.getY() + (state.getValue(HALF) == EnumBlockHalf.TOP ? 0.5F : 0.0F), (double) pos.getZ() + 0.5D, Blocks.loose_slab.getDefaultState().withProperty(PotBlockLooseSlab.VARIANT, PotBlockLooseSlab.EnumType.DIRT));
                    worldIn.spawnEntityInWorld(entityfallingblock);
                }
            }
            else
            {
                if (worldIn.getLightFromNeighbors(pos.up()) >= 9)
                {
                    for (int i = 0; i < 4; ++i)
                    {
                        BlockPos blockpos = pos.add(rand.nextInt(3) - 1, rand.nextInt(5) - 3, rand.nextInt(3) - 1);
                        Block block = worldIn.getBlockState(blockpos.up()).getBlock();
                        IBlockState iblockstate = worldIn.getBlockState(blockpos);

                        if (worldIn.getLightFromNeighbors(blockpos.up()) >= 4 && block.getLightOpacity() <= 2)
                        {
                            if (iblockstate.getBlock() == Blocks.dirt && iblockstate.getValue(BlockDirt.VARIANT) == BlockDirt.DirtType.DIRT)
                            {
                                worldIn.setBlockState(blockpos, Blocks.grass.getDefaultState());
                            }
                            else if (iblockstate.getBlock() == Blocks.loose_slab && iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.DIRT)
                            {
                                worldIn.setBlockState(blockpos, Blocks.grass_slab.getDefaultState().withProperty(HALF, EnumBlockHalf.BOTTOM));
                            }
                        }
                    }
                }
            }
        }
    }

    public int quantityDropped(Random random)
    {
        return 3;
    }

    public int quantityDroppedWithBonus(int fortune, Random random)
    {
        return fortune > 0 ? 4 : this.quantityDropped(random);
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.loose_pile;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return PotItemLoosePile.EnumType.DIRT.getMetadata();
    }

    public void dropBlockAsItemWithChance(World worldIn, BlockPos pos, IBlockState state, float chance, int fortune, EnumFacing facing)
    {
        Blocks.dirt.dropBlockAsItemWithChance(worldIn, pos, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT), chance, fortune, facing);
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT_MIPPED;
    }

    public IBlockState getStateFromMeta(int meta)
    {
        IBlockState iblockstate = this.getDefaultState().withProperty(SNOWY, (meta & 1) > 0);

        iblockstate = iblockstate.withProperty(HALF, (meta & 2) == 0 ? BlockSlab.EnumBlockHalf.BOTTOM : BlockSlab.EnumBlockHalf.TOP);

        return iblockstate;
    }

    public int getMetaFromState(IBlockState state)
    {
        int i = state.getValue(SNOWY) ? 1 : 0;

        if (state.getValue(HALF) == BlockSlab.EnumBlockHalf.TOP)
        {
            i |= 2;
        }

        return i;
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {HALF, SNOWY});
    }
}
