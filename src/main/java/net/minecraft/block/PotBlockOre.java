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
import net.minecraft.item.PotItemLoosePile;
import net.minecraft.util.EnumWorldBlockLayer;

import java.util.List;
import java.util.Random;

public class PotBlockOre extends Block
{
    public static final PropertyEnum<PotBlockCobblestone.EnumType> VARIANT = PropertyEnum.create("variant", PotBlockCobblestone.EnumType.class);

    private EnumOreType oreType;

    public PotBlockOre()
    {
        super(Material.rock);
        this.setDefaultState(this.blockState.getBaseState().withProperty(VARIANT, PotBlockCobblestone.EnumType.STONE));
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public EnumOreType getOreType()
    {
        return oreType;
    }

    public void setOreType(EnumOreType oreType)
    {
        this.oreType = oreType;
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName() + "." + PotBlockCobblestone.EnumType.byMetadata(meta).getName();
    }

    public MapColor getMapColor(IBlockState state)
    {
        return (state.getValue(VARIANT)).getMapColor();
    }

    protected boolean canSilkHarvest()
    {
        return false;
    }

    public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
        return Items.loose_pile;
    }

    public int damageDropped(IBlockState state, int fortune)
    {
        return PotItemLoosePile.EnumType.GRAVEL.getMetadata();
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        for (PotBlockCobblestone.EnumType potblockcobblestone$enumtype : PotBlockCobblestone.EnumType.values())
        {
            list.add(new ItemStack(itemIn, 1, potblockcobblestone$enumtype.getMetadata()));
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        return this.getDefaultState().withProperty(VARIANT, PotBlockCobblestone.EnumType.byMetadata(meta));
    }

    public int getMetaFromState(IBlockState state)
    {
        return (state.getValue(VARIANT)).getMetadata();
    }

    protected BlockState createBlockState()
    {
        return new BlockState(this, new IProperty[] {VARIANT});
    }

    public IBlockState getSucceeder(IBlockState blockState)
    {
        return this.oreType.getCobbledOre().getDefaultState().withProperty(PotBlockCobblestone.VARIANT, blockState.getValue(VARIANT));
    }

    public EnumWorldBlockLayer getBlockLayer()
    {
        return EnumWorldBlockLayer.CUTOUT_MIPPED;
    }

    public static enum EnumOreType
    {
        COAL(0, Blocks.coal_ore, Blocks.cobbled_coal_ore, Items.coal, null, Items.coal, Blocks.coal_block, "coal"),
        COPPER(0, Blocks.copper_ore, Blocks.cobbled_copper_ore, Items.raw_copper, Items.copper_nugget, Items.copper_ingot, Blocks.copper_block, "copper"),
        IRON(1, Blocks.iron_ore, Blocks.cobbled_iron_ore, Items.raw_iron, Items.iron_nugget, Items.iron_ingot, Blocks.iron_block, "iron"),
        GOLD(1, Blocks.gold_ore, Blocks.cobbled_gold_ore, Items.raw_gold, Items.gold_nugget, Items.gold_ingot, Blocks.gold_block, "gold"),
        LAPIS(1, Blocks.lapis_ore, Blocks.cobbled_lapis_ore, Items.dye, null, Items.dye, Blocks.lapis_block, "lapis"),
        DIAMOND(2, Blocks.diamond_ore, Blocks.cobbled_diamond_ore, Items.diamond, null, Items.diamond, Blocks.diamond_block, "diamond"),
        EMERALD(2, Blocks.emerald_ore, Blocks.cobbled_emerald_ore, Items.emerald, null, Items.emerald, Blocks.emerald_block, "emerald"),
        REDSTONE(2, Blocks.redstone_ore, Blocks.cobbled_redstone_ore, Items.redstone, null, Items.redstone, Blocks.redstone_block, "redstone");

        private final int harvestLevel;
        private final PotBlockOre ore;
        private final PotBlockCobbledOre cobbledOre;
        private final Item rawOre;
        private final Item nugget;
        private final Item ingot;
        private final Block block;
        private final String name;

        EnumOreType(int harvestLevel, PotBlockOre ore, PotBlockCobbledOre cobbledOre, Item rawOre, Item nugget, Item ingot, Block block, String name)
        {
            this.harvestLevel = harvestLevel;
            this.ore = ore;
            this.cobbledOre = cobbledOre;
            this.rawOre = rawOre;
            this.nugget = nugget;
            this.ingot = ingot;
            this.block = block;
            this.name = name;
        }

        public int getHarvestLevel()
        {
            return harvestLevel;
        }

        public PotBlockOre getOre()
        {
            return ore;
        }

        public PotBlockCobbledOre getCobbledOre()
        {
            return cobbledOre;
        }

        public Item getRawOre()
        {
            return rawOre;
        }

        public Item getNugget()
        {
            return nugget;
        }

        public Item getIngot()
        {
            return ingot;
        }

        public Block getBlock()
        {
            return block;
        }

        public String getName()
        {
            return name;
        }

    }
}
