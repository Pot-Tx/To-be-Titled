package net.minecraft.item;

import net.minecraft.block.PotBlockCobblestone;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.creativetab.CreativeTabs;

import java.util.List;

public class PotItemRock extends Item
{
    public static final PropertyEnum<PotBlockCobblestone.EnumType> VARIANT = PropertyEnum.<PotBlockCobblestone.EnumType>create("variant", PotBlockCobblestone.EnumType.class);

    public PotItemRock()
    {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    public String getUnlocalizedName(ItemStack stack)
    {
        return "item." + PotBlockCobblestone.EnumType.byMetadata(stack.getMetadata()).getName() + "Rock";
    }

    public void getSubItems(Item itemIn, CreativeTabs tab, List<ItemStack> subItems)
    {
        for (int i = 0; i < 4; i++)
        {
            subItems.add(new ItemStack(itemIn, 1, i));
        }
    }
}
