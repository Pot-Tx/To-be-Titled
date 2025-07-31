package net.minecraft.item;

import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IStringSerializable;

import java.util.List;

public class PotItemLoosePile extends Item
{
    public static final PropertyEnum<EnumType> VARIANT = PropertyEnum.<EnumType>create("variant", EnumType.class);

    public PotItemLoosePile()
    {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    public String getUnlocalizedName(ItemStack stack)
    {
        return "item." + EnumType.byMetadata(stack.getMetadata()).getUnlocalizedName() + "Pile";
    }

    public void getSubItems(Item itemIn, CreativeTabs tab, List<ItemStack> subItems)
    {
        for (int i = 0; i < 5; i++)
        {
            subItems.add(new ItemStack(itemIn, 1, i));
        }
    }

    public static enum EnumType implements IStringSerializable
    {
        DIRT(0, "dirt"),
        GRAVEL(1, "gravel"),
        SAND(2, "sand"),
        RED_SAND(3, "red_sand", "redSand"),
        SOUL_SAND(4, "soul_sand", "soulSand");
        private final int meta;
        private final String name;
        private final String unlocalizedName;
        private static final EnumType[] META_LOOKUP = new EnumType[values().length];

        private EnumType(int p_i46384_3_, String p_i46384_5_)
        {
            this(p_i46384_3_, p_i46384_5_, p_i46384_5_);
        }

        private EnumType(int p_i46384_3_, String p_i46384_5_, String unlocalizedName)
        {
            this.meta = p_i46384_3_;
            this.name = p_i46384_5_;
            this.unlocalizedName = unlocalizedName;
        }

        public int getMetadata()
        {
            return this.meta;
        }

        public String toString()
        {
            return this.name;
        }

        public String getName()
        {
            return this.name;
        }

        public String getUnlocalizedName()
        {
            return this.unlocalizedName;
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
