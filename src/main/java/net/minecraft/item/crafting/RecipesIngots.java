package net.minecraft.item.crafting;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;

public class RecipesIngots
{
    private Object[][] recipeItems = new Object[][] {{Blocks.gold_block, new ItemStack(Items.gold_ingot, 8)}, {Blocks.iron_block, new ItemStack(Items.iron_ingot, 8)}, {Blocks.diamond_block, new ItemStack(Items.diamond, 8)}, {Blocks.emerald_block, new ItemStack(Items.emerald, 8)}, {Blocks.lapis_block, new ItemStack(Items.dye, 8, EnumDyeColor.BLUE.getDyeDamage())}, {Blocks.redstone_block, new ItemStack(Items.redstone, 8)}, {Blocks.coal_block, new ItemStack(Items.coal, 8, 0)}, {Blocks.hay_block, new ItemStack(Items.wheat, 8)}, {Blocks.slime_block, new ItemStack(Items.slime_ball, 8)}, {Blocks.copper_block, new ItemStack(Items.copper_ingot, 8)}, {Blocks.snow, new ItemStack(Items.snowball, 8)}, {Blocks.clay, new ItemStack(Items.clay_ball, 8)}};

    /**
     * Adds the ingot recipes to the CraftingManager.
     */
    public void addRecipes(CraftingManager p_77590_1_)
    {
        for (int i = 0; i < this.recipeItems.length; ++i)
        {
            Block block = (Block)this.recipeItems[i][0];
            ItemStack itemstack = (ItemStack)this.recipeItems[i][1];
            p_77590_1_.addShapelessRecipe(new ItemStack(block), new Object[] {itemstack, itemstack, itemstack, itemstack, itemstack, itemstack, itemstack, itemstack});
            p_77590_1_.addRecipe(itemstack, new Object[] {"#", '#', block});
        }
    }
}
