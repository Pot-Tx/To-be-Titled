package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class PotBlockSandSlab extends PotBlockFallingSlab
{
    public static final PropertyEnum<PotBlockSandSlab.EnumType> VARIANT = PropertyEnum.<PotBlockSandSlab.EnumType>create("variant", PotBlockSandSlab.EnumType.class);

    public PotBlockSandSlab()
    {
        super(Material.sand);
        this.setStepSound(soundTypeSand);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    public String getUnlocalizedName(int meta)
    {
        return super.getUnlocalizedName() + "." + PotBlockSandSlab.EnumType.byMetadata(meta).getUnlocalizedName();
    }

    public Object getVariant(ItemStack stack)
    {
        return PotBlockSandSlab.EnumType.byMetadata(stack.getMetadata() & 3);
    }

    public void getSubBlocks(Item itemIn, CreativeTabs tab, List<ItemStack> list)
    {
        if (itemIn != Item.getItemFromBlock(Blocks.sand_slab))
        {
            for (PotBlockSandSlab.EnumType potblocksandslab$enumtype : PotBlockSandSlab.EnumType.values())
            {
                list.add(new ItemStack(itemIn, 1, potblocksandslab$enumtype.getMetadata()));
            }
        }
    }

    public IBlockState getStateFromMeta(int meta)
    {
        IBlockState iblockstate = this.getDefaultState().withProperty(VARIANT, PotBlockSandSlab.EnumType.byMetadata(meta & 3));

        return iblockstate;
    }

    public int getMetaFromState(IBlockState state)
    {
        int i = 0;
        i = i | ((PotBlockSandSlab.EnumType)state.getValue(VARIANT)).getMetadata();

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
        return ((PotBlockSandSlab.EnumType)state.getValue(VARIANT)).func_181074_c();
    }

    public IBlockState getFullBlock(IBlockState blockState)
    {
        switch (blockState.getValue(VARIANT))
        {
            case SAND:
                return Blocks.sand.getDefaultState().withProperty(BlockSand.VARIANT, BlockSand.EnumType.SAND);

            case RED_SAND:
                return Blocks.sand.getDefaultState().withProperty(BlockSand.VARIANT, BlockSand.EnumType.RED_SAND);

            case SOUL_SAND:
                return Blocks.soul_sand.getDefaultState();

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
        return state.getValue(VARIANT).getMetadata() + 2;
    }

    public AxisAlignedBB getCollisionBoundingBox(World worldIn, BlockPos pos, IBlockState state)
    {
        if (state.getValue(VARIANT) == EnumType.SOUL_SAND)
        {
            float f = 0.125F;
            return new AxisAlignedBB((double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), (double) (pos.getX() + 1), (double) ((float) (pos.getY() + 0.5D) - f), (double) (pos.getZ() + 1));
        }
        else
        {
            return super.getCollisionBoundingBox(worldIn, pos, state);
        }
    }

    public void onEntityCollidedWithBlock(World worldIn, BlockPos pos, IBlockState state, Entity entityIn)
    {
        if (state.getValue(VARIANT) == EnumType.SOUL_SAND)
        {
            entityIn.motionX *= 0.4D;
            entityIn.motionZ *= 0.4D;
        }
    }

    public static enum EnumType implements IStringSerializable
    {
        SAND(0, MapColor.sandColor, "sand"),

        RED_SAND(1, MapColor.adobeColor, "red_sand", "redSand"),
        SOUL_SAND(2, MapColor.brownColor, "soul_sand", "soulSand");

        private static final PotBlockSandSlab.EnumType[] META_LOOKUP = new PotBlockSandSlab.EnumType[values().length];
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

        public static PotBlockSandSlab.EnumType byMetadata(int meta)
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
            for (PotBlockSandSlab.EnumType PotBlockSandSlab$enumtype : values())
            {
                META_LOOKUP[PotBlockSandSlab$enumtype.getMetadata()] = PotBlockSandSlab$enumtype;
            }
        }
    }
}
