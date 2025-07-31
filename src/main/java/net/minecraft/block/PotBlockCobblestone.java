package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;

import java.util.List;
import java.util.Random;

public class PotBlockCobblestone extends BlockFalling
{
    public static final PropertyEnum<EnumType> VARIANT = PropertyEnum.create("variant", EnumType.class);

    public PotBlockCobblestone()
    {
        super(Material.rock);
        this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, EnumType.STONE));
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName() + "." + EnumType.byMetadata(meta).getName();
    }

    public MapColor getMapColor(IBlockState state)
    {
        return (state.getValue(VARIANT)).getMapColor();
    }

    public int quantityDropped(Random random)
    {
        return 6;
    }

    public int quantityDroppedWithBonus(int fortune, Random random)
    {
        return fortune > 0 ? 8 : this.quantityDropped(random);
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.rock;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return state.getValue(VARIANT).getMetadata();
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        for (EnumType potblockcobblestone$enumtype : EnumType.values())
        {
            list.add(new ItemStack(itemIn, 1, potblockcobblestone$enumtype.getMetadata()));
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        return this.getDefaultState().withProperty(VARIANT, EnumType.byMetadata(meta));
    }

    public int getMetaFromState(IBlockState state)
    {
        return (state.getValue(VARIANT)).getMetadata();
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {VARIANT});
    }

    public static enum EnumType implements IStringSerializable
    {
        STONE(0, MapColor.stoneColor, "stone"),
        GRANITE(1, MapColor.dirtColor, "granite"),
        DIORITE(2, MapColor.quartzColor, "diorite"),
        ANDESITE(3, MapColor.stoneColor, "andesite");
        private final int meta;
        private final String name;
        private final MapColor mapColor;
        private static final EnumType[] META_LOOKUP = new EnumType[values().length];

        private EnumType(int p_i46384_3_, MapColor mapColor, String p_i46384_5_)
        {
            this.meta = p_i46384_3_;
            this.mapColor = mapColor;
            this.name = p_i46384_5_;
        }

        public int getMetadata()
        {
            return this.meta;
        }

        public MapColor getMapColor()
        {
            return this.mapColor;
        }

        public String toString()
        {
            return this.name;
        }

        public String getName()
        {
            return this.name;
        }

        public static EnumType byMetadata(int meta)
        {
            if (meta < 0 || meta >= META_LOOKUP.length)
            {
                meta = 0;
            }

            return META_LOOKUP[meta];
        }

        static {
            for (EnumType enumtype : values())
            {
                META_LOOKUP[enumtype.getMetadata()] = enumtype;
            }
        }
    }
}
