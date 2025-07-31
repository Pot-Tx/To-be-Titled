package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Random;

public class PotBlockCobblestoneSlab extends PotBlockFallingSlab
{
    public static final PropertyEnum<PotBlockCobblestone.EnumType> VARIANT = PropertyEnum.<PotBlockCobblestone.EnumType>create("variant", PotBlockCobblestone.EnumType.class);

    public PotBlockCobblestoneSlab()
    {
        super(Material.rock);
        this.setStepSound(soundTypePiston);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName() + "." + PotBlockCobblestone.EnumType.byMetadata(meta).getName();
    }

    public Object getVariant(ItemStack stack)
    {
        return PotBlockCobblestone.EnumType.byMetadata(stack.getMetadata() & 7);
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        if (itemIn != Item.getItemFromBlock(Blocks.cobblestone_slab))
        {
            for (PotBlockCobblestone.EnumType potblocksand$enumtype : PotBlockCobblestone.EnumType.values())
            {
                list.add(new ItemStack(itemIn, 1, potblocksand$enumtype.getMetadata()));
            }
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        IBlockState iblockstate = this.getDefaultState().withProperty(VARIANT, PotBlockCobblestone.EnumType.byMetadata(meta & 7));

        return iblockstate;
    }

    public int getMetaFromState(IBlockState state)
    {
        int i = 0;
        i = i | ((PotBlockCobblestone.EnumType)state.getValue(VARIANT)).getMetadata();

        return i;
    }

    public IProperty<?> getVariantProperty()
    {
        return VARIANT;
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {HALF, VARIANT});
    }

    public MapColor getMapColor(IBlockState state)
    {
        return ((PotBlockCobblestone.EnumType)state.getValue(VARIANT)).getMapColor();
    }

    public IBlockState getFullBlock(IBlockState blockState)
    {
        return Blocks.cobblestone.getDefaultState().withProperty(PotBlockCobblestone.VARIANT, blockState.getValue(VARIANT));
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
        return Items.rock;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return state.getValue(VARIANT).getMetadata();
    }
}
