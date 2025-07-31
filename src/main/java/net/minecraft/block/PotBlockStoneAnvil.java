package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class PotBlockStoneAnvil extends BlockAnvil
{
    public static final PropertyEnum<PotBlockCobblestone.EnumType> VARIANT = PropertyEnum.create("variant", PotBlockCobblestone.EnumType.class);

    protected PotBlockStoneAnvil()
    {
        super(0);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(VARIANT, PotBlockCobblestone.EnumType.STONE));
    }

    public MapColor getMapColor(IBlockState state)
    {
        return state.getValue(VARIANT).getMapColor();
    }

    public IBlockState onBlockPlaced(World worldIn, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer)
    {
        EnumFacing enumfacing = placer.getHorizontalFacing().rotateY();
        return this.getDefaultState().withProperty(FACING, enumfacing).withProperty(VARIANT, PotBlockCobblestone.EnumType.byMetadata(meta >> 2));
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.rock;
    }

    public int quantityDropped(Random random)
    {
        return 4;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return state.getValue(VARIANT).getMetadata();
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        for (PotBlockCobblestone.EnumType type : PotBlockCobblestone.EnumType.values())
        {
            list.add(new ItemStack(itemIn, 1, type.getMetadata()));
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta & 3)).withProperty(VARIANT, PotBlockCobblestone.EnumType.byMetadata(meta >> 2));
    }

    public int getMetaFromState(IBlockState state)
    {
        int i = 0;
        i = i | ((EnumFacing)state.getValue(FACING)).getHorizontalIndex();
        i = i | state.getValue(VARIANT).getMetadata() << 2;
        return i;
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {FACING, VARIANT});
    }

    public boolean damageAnvil(World world, BlockPos pos)
    {
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() == this)
        {
            world.setBlockToAir(pos);
            this.dropBlockAsItem(world, pos, state, 0);
        }
        return false;
    }
}
