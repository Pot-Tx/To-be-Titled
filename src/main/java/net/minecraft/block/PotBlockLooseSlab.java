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
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class PotBlockLooseSlab extends PotBlockFallingSlab
{
    public static final PropertyEnum<EnumType> VARIANT = PropertyEnum.<PotBlockLooseSlab.EnumType>create("variant", PotBlockLooseSlab.EnumType.class);

    public PotBlockLooseSlab()
    {
        super(Material.ground);
        this.setStepSound(soundTypeGravel);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName() + "." + PotBlockLooseSlab.EnumType.byMetadata(meta).getUnlocalizedName();
    }

    public Object getVariant(ItemStack stack)
    {
        return PotBlockLooseSlab.EnumType.byMetadata(stack.getMetadata() & 7);
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        if (itemIn != Item.getItemFromBlock(Blocks.loose_slab))
        {
            for (PotBlockLooseSlab.EnumType potblocklooseslab$enumtype : PotBlockLooseSlab.EnumType.values())
            {
                list.add(new ItemStack(itemIn, 1, potblocklooseslab$enumtype.getMetadata()));
            }
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        IBlockState iblockstate = this.getDefaultState().withProperty(VARIANT, PotBlockLooseSlab.EnumType.byMetadata(meta & 7));

        return iblockstate;
    }

    public int getMetaFromState(IBlockState state)
    {
        int i = 0;
        i = i | ((PotBlockLooseSlab.EnumType)state.getValue(VARIANT)).getMetadata();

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
        return ((PotBlockLooseSlab.EnumType)state.getValue(VARIANT)).func_181074_c();
    }

    public IBlockState getFullBlock(IBlockState blockState)
    {
        switch (blockState.getValue(VARIANT))
        {
            case DIRT:
                return Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT);

            case COARSE_DIRT:
                return Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT);

            case PODZOL:
                return Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.PODZOL);

            case GRAVEL:
                return Blocks.gravel.getDefaultState();

            default:
                return null;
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
        return state.getValue(VARIANT) == EnumType.GRAVEL ? PotItemLoosePile.EnumType.GRAVEL.getMetadata() : PotItemLoosePile.EnumType.DIRT.getMetadata();
    }

    public void dropBlockAsItemWithChance(World worldIn, BlockPos pos, IBlockState state, float chance, int fortune, EnumFacing facing)
    {
        if (!worldIn.isRemote)
        {
            int i = this.quantityDroppedWithBonus(fortune, worldIn.rand);
            int k = MathHelper.floor_float(((float) i) / 4.0F + (worldIn.rand.nextInt(4) == 0 ? 0.0F : 0.26F));

            for (int j = 0; j < i; ++j)
            {
                if (worldIn.rand.nextFloat() <= chance)
                {
                    Item item = this.getItemDropped(state, worldIn.rand, fortune);

                    if (item != null)
                    {
                        if (state.getValue(VARIANT) == EnumType.COARSE_DIRT && j < k)
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(item, 1, PotItemLoosePile.EnumType.GRAVEL.getMetadata()), facing);
                        }
                        else if (state.getValue(VARIANT) == EnumType.GRAVEL && worldIn.rand.nextInt(64) < 1 + fortune)
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(Items.flint), facing);
                        }
                        else
                        {
                            spawnAsEntity(worldIn, pos, new ItemStack(item, 1, this.damageDropped(state, fortune)), facing);
                        }
                    }
                }
            }
        }
    }

    public static enum EnumType implements IStringSerializable
    {
        DIRT(0, MapColor.dirtColor, "dirt"),
        COARSE_DIRT(1, MapColor.dirtColor, "coarse_dirt", "coarseDirt"),
        PODZOL(2, MapColor.obsidianColor, "podzol"),
        GRAVEL(3, MapColor.grayColor, "gravel");

        private static final PotBlockLooseSlab.EnumType[] META_LOOKUP = new PotBlockLooseSlab.EnumType[values().length];
        private final int meta;
        private final MapColor field_181075_k;
        private final String name;
        private final String unlocalizedName;

        private EnumType(int p_i46381_3_, MapColor p_i46381_4_, String p_i46381_5_)
        {
            this(p_i46381_3_, p_i46381_4_, p_i46381_5_, p_i46381_5_);
        }

        private EnumType(int p_i46382_3_, MapColor p_i46382_4_, String p_i46382_5_, String p_i46382_6_)
        {
            this.meta = p_i46382_3_;
            this.field_181075_k = p_i46382_4_;
            this.name = p_i46382_5_;
            this.unlocalizedName = p_i46382_6_;
        }

        public int getMetadata()
        {
            return this.meta;
        }

        public MapColor func_181074_c()
        {
            return this.field_181075_k;
        }

        public String toString()
        {
            return this.name;
        }

        public static PotBlockLooseSlab.EnumType byMetadata(int meta)
        {
            if (meta < 0 || meta >= META_LOOKUP.length)
            {
                meta = 0;
            }

            return META_LOOKUP[meta];
        }

        public String getName()
        {
            return this.name;
        }

        public String getUnlocalizedName()
        {
            return this.unlocalizedName;
        }

        static {
            for (PotBlockLooseSlab.EnumType PotBlockLooseSlab$enumtype : values())
            {
                META_LOOKUP[PotBlockLooseSlab$enumtype.getMetadata()] = PotBlockLooseSlab$enumtype;
            }
        }
    }
}
