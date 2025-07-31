package net.minecraft.item.crafting;

import com.google.common.collect.Maps;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Map;

public class PotCampfireRecipes
{
    private static final PotCampfireRecipes campfireRecipesInstance = new PotCampfireRecipes();
    private Map<Item, Item> cookingMap = Maps.<Item, Item>newHashMap();
    private Map<Item, Integer> cookTimeMap = Maps.<Item, Integer>newHashMap();

    public PotCampfireRecipes()
    {
        this.addRecipe(Items.porkchop, Items.cooked_porkchop, 4800);
        this.addRecipe(Items.cooked_porkchop, Items.burnt_meat, 300);
        this.addRecipe(Items.fish, Items.cooked_fish, 4800);
        this.addRecipe(Items.cooked_fish, Items.burnt_meat, 300);
        this.addRecipe(Items.rabbit, Items.cooked_rabbit, 4800);
        this.addRecipe(Items.cooked_rabbit, Items.burnt_meat, 300);
        this.addRecipe(Items.beef, Items.cooked_beef, 4800);
        this.addRecipe(Items.cooked_beef, Items.burnt_meat, 300);
        this.addRecipe(Items.mutton, Items.cooked_mutton, 4800);
        this.addRecipe(Items.cooked_mutton, Items.burnt_meat, 300);
        this.addRecipe(Items.chicken, Items.cooked_chicken, 4800);
        this.addRecipe(Items.cooked_chicken, Items.burnt_meat, 300);
    }

    public static PotCampfireRecipes getInstance()
    {
        return campfireRecipesInstance;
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
        }

        return 0;
    }
}
