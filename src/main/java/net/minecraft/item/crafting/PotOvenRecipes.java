package net.minecraft.item.crafting;

import com.google.common.collect.Maps;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Map;

public class PotOvenRecipes
{
    private static final PotOvenRecipes ovenRecipesInstance = new PotOvenRecipes();
    private Map<Item, Item> cookingMap = Maps.<Item, Item>newHashMap();
    private Map<Item, Integer> cookTimeMap = Maps.<Item, Integer>newHashMap();

    public PotOvenRecipes()
    {
        this.addRecipe(Items.porkchop, Items.cooked_porkchop, 4800);
        this.addRecipe(Items.fish, Items.cooked_fish, 4800);
        this.addRecipe(Items.rabbit, Items.cooked_rabbit, 4800);
        this.addRecipe(Items.beef, Items.cooked_beef, 4800);
        this.addRecipe(Items.mutton, Items.cooked_mutton, 4800);
        this.addRecipe(Items.chicken, Items.cooked_chicken, 4800);

        this.addRecipe(Items.raw_copper, Items.copper_nugget, 19200);
        this.addRecipe(Items.raw_iron, Items.iron_nugget, 76800);
    }

    public static PotOvenRecipes getInstance()
    {
        return ovenRecipesInstance;
    }

    public void addRecipe(Item input, Item output, int cookTime)
    {
        this.cookingMap.put(input, output);
        this.cookTimeMap.put(input, cookTime);
    }

    public ItemStack getCookedStack(ItemStack itemStack)
    {
        return this.cookTimeMap.containsKey(itemStack.getItem()) ? new ItemStack(this.cookingMap.get(itemStack.getItem())) : null;
    }

    public int getCookTime(ItemStack itemStack)
    {
        return this.cookTimeMap.getOrDefault(itemStack.getItem(), 0);
    }

    public int getBurnTime(ItemStack itemStack)
    {
        if (itemStack == null)
        {
            return 0;
        }
        else
        {
            Item item = itemStack.getItem();

            if (item == Items.stick || item == Items.saw_dust)
            {
                return 300;
            }
            else if (item == Items.bark || item == Items.straw)
            {
                return 600;
            }
            else if (item == Items.lumber || item == Items.rope_braiding || item == Items.rope)
            {
                return 1200;
            }
            else if (item == Item.getItemFromBlock(Blocks.wooden_slab))
            {
                return 2400;
            }
            else if (Block.getBlockFromItem(item) != null && Block.getBlockFromItem(item).getMaterial() == Material.wood && Block.getBlockFromItem(item) instanceof BlockStairs)
            {
                return 3600;
            }
            else if (item == Item.getItemFromBlock(Blocks.planks))
            {
                return 4800;
            }
            else if (item == Item.getItemFromBlock(Blocks.log) || item == Item.getItemFromBlock(Blocks.log2))
            {
                return 9600;
            }
        }

        return 0;
    }
}
