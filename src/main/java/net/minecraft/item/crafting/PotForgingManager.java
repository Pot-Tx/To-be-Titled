package net.minecraft.item.crafting;

import com.google.common.collect.Maps;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Map;

public class PotForgingManager extends CraftingManager
{
    private static final PotForgingManager instance = new PotForgingManager();
    private Map<Item, Integer> forgeDifficultyMap;

    public static PotForgingManager getInstance()
    {
        return instance;
    }

    protected void addAllRecipes()
    {
        this.forgeDifficultyMap = Maps.<Item, Integer>newHashMap();
        this.addShapelessRecipe(new ItemStack(Items.copper_ingot), 8, new Object[] {Items.copper_nugget, Items.copper_nugget, Items.copper_nugget, Items.copper_nugget});
        this.addShapelessRecipe(new ItemStack(Items.copper_plate), 12, new Object[] {Items.copper_nugget, Items.copper_nugget, Items.copper_nugget, Items.copper_nugget, Items.copper_nugget, Items.copper_nugget});
        this.addRecipe(new ItemStack(Items.copper_plate),  new Object[] {"$#$", '$', Items.copper_nugget, '#', Items.copper_ingot});
        this.addRecipe(new ItemStack(Items.copper_knife), 8, new Object[] {"#", "/", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_knife), new Object[] {"/#", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_hammer), 40, new Object[] {"###", "#/#", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_chisel), 10, new Object[] {"#", "$", '#', Items.copper_ingot, '$', Items.copper_nugget});
        this.addRecipe(new ItemStack(Items.copper_chisel), 10, new Object[] {"$#", '#', Items.copper_ingot, '$', Items.copper_nugget});
        this.addRecipe(new ItemStack(Items.copper_pickaxe), 24, new Object[] {"###", " / ", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_axe), 24, new Object[] {"##", "#/", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_axe), new Object[] {"/#", "##", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_hoe), 16, new Object[] {"##", " /", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_hoe), new Object[] {" #", "/#", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_hoe), new Object[] {"/#", " #", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_shovel), 12, new Object[] {"#", "/", '#', Items.copper_plate, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_shovel), new Object[] {"/#", '#', Items.copper_plate, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_sword), 16, new Object[] {"/##", '#', Items.copper_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.copper_helmet), 36, new Object[] {" # ", "# #", '#', Items.copper_plate});
        this.addRecipe(new ItemStack(Items.copper_chestplate), 60, new Object[] {"# #", "###", '#', Items.copper_plate});
        this.addRecipe(new ItemStack(Items.copper_leggings), 60, new Object[] {"###", "# #", '#', Items.copper_plate});
        this.addRecipe(new ItemStack(Items.copper_boots), 48, new Object[] {"# #", "# #", '#', Items.copper_plate});
        this.addShapelessRecipe(new ItemStack(Items.iron_ingot), 16, new Object[] {Items.iron_nugget, Items.iron_nugget, Items.iron_nugget, Items.iron_nugget});
        this.addShapelessRecipe(new ItemStack(Items.iron_plate), 24, new Object[] {Items.iron_nugget, Items.iron_nugget, Items.iron_nugget, Items.iron_nugget, Items.iron_nugget, Items.iron_nugget});
        this.addRecipe(new ItemStack(Items.iron_plate),  new Object[] {"$#$", '$', Items.iron_nugget, '#', Items.iron_ingot});
        this.addRecipe(new ItemStack(Items.iron_knife), 16, new Object[] {"#", "/", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_knife), new Object[] {"/#", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_hammer), 80, new Object[] {"###", "#/#", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_chisel), 20, new Object[] {"#", "$", '#', Items.iron_ingot, '$', Items.iron_nugget});
        this.addRecipe(new ItemStack(Items.iron_chisel), 20, new Object[] {"$#", '#', Items.iron_ingot, '$', Items.iron_nugget});
        this.addRecipe(new ItemStack(Items.iron_pickaxe), 48, new Object[] {"###", " / ", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_axe), 48, new Object[] {"##", "#/", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_axe), new Object[] {"/#", "##", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_hoe), 32, new Object[] {"##", " /", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_hoe), new Object[] {" #", "/#", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_hoe), new Object[] {"/#", " #", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_shovel), 24, new Object[] {"#", "/", '#', Items.iron_plate, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_shovel), new Object[] {"/#", '#', Items.iron_plate, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_sword), 32, new Object[] {"/##", '#', Items.iron_ingot, '/', Items.stick});
        this.addRecipe(new ItemStack(Items.iron_helmet), 72, new Object[] {" # ", "# #", '#', Items.iron_plate});
        this.addRecipe(new ItemStack(Items.iron_chestplate), 120, new Object[] {"# #", "###", '#', Items.iron_plate});
        this.addRecipe(new ItemStack(Items.iron_leggings), 120, new Object[] {"###", "# #", '#', Items.iron_plate});
        this.addRecipe(new ItemStack(Items.iron_boots), 96, new Object[] {"# #", "# #", '#', Items.iron_plate});
    }

    public void addShapelessRecipe(ItemStack stack, int difficulty, Object... recipeComponents)
    {
        super.addShapelessRecipe(stack, recipeComponents);
        this.forgeDifficultyMap.put(stack.getItem(), difficulty);
    }

    public ShapedRecipes addRecipe(ItemStack stack, int difficulty, Object... recipeComponents)
    {
        this.forgeDifficultyMap.put(stack.getItem(), difficulty);
        return super.addRecipe(stack, recipeComponents);
    }

    public int getForgingDifficulty(ItemStack itemStack)
    {
        return this.forgeDifficultyMap.getOrDefault(itemStack.getItem(), 8);
    }
}
