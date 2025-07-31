package net.minecraft.item;

import net.minecraft.block.BlockPlanks;
import net.minecraft.creativetab.CreativeTabs;

import java.util.List;

public class PotItemLumber extends Item
{
    public PotItemLumber()
    {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    public String getUnlocalizedName(ItemStack stack)
    {
        return "item." + BlockPlanks.EnumType.byMetadata(stack.getMetadata()).getUnlocalizedName() + "Lumber";
    }

    public void getSubItems(Item itemIn, CreativeTabs tab, List<ItemStack> subItems)
    {
        for (int i = 0; i < 6; i++)
        {
            subItems.add(new ItemStack(itemIn, 1, i));
        }
    }
}
