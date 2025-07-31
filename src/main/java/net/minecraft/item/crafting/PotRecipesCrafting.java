package net.minecraft.item.crafting;

import net.minecraft.block.*;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemLoosePile;

public class PotRecipesCrafting
{
    public void addRecipes(CraftingManager craftingManager)
    {
        ItemStack dirtPile = new ItemStack(Items.loose_pile, 1, PotItemLoosePile.EnumType.DIRT.getMetadata());
        ItemStack gravelPile = new ItemStack(Items.loose_pile, 1, PotItemLoosePile.EnumType.GRAVEL.getMetadata());
        ItemStack sandPile = new ItemStack(Items.loose_pile, 1, PotItemLoosePile.EnumType.SAND.getMetadata());
        ItemStack redSandPile = new ItemStack(Items.loose_pile, 1, PotItemLoosePile.EnumType.RED_SAND.getMetadata());
        ItemStack soulSandPile = new ItemStack(Items.loose_pile, 1, PotItemLoosePile.EnumType.SOUL_SAND.getMetadata());
        ItemStack dirtSlab = new ItemStack(Blocks.loose_slab, 1, PotBlockLooseSlab.EnumType.DIRT.getMetadata());
        ItemStack coarseDirtSlab = new ItemStack(Blocks.loose_slab, 1, PotBlockLooseSlab.EnumType.COARSE_DIRT.getMetadata());
        ItemStack gravelSlab = new ItemStack(Blocks.loose_slab, 1, PotBlockLooseSlab.EnumType.GRAVEL.getMetadata());
        ItemStack sandSlab = new ItemStack(Blocks.sand_slab, 1, PotBlockSandSlab.EnumType.SAND.getMetadata());
        ItemStack redSandSlab = new ItemStack(Blocks.sand_slab, 1, PotBlockSandSlab.EnumType.RED_SAND.getMetadata());
        ItemStack soulSandSlab = new ItemStack(Blocks.sand_slab, 1, PotBlockSandSlab.EnumType.SOUL_SAND.getMetadata());


        craftingManager.addShapelessRecipe(dirtSlab, new Object[] {dirtPile, dirtPile, dirtPile, dirtPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.dirt, 1, BlockDirt.DirtType.DIRT.getMetadata()),
                new Object[] {dirtPile, dirtPile, dirtPile, dirtPile, dirtPile, dirtPile, dirtPile, dirtPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.dirt, 1, BlockDirt.DirtType.DIRT.getMetadata()),
                new Object[] {dirtSlab, dirtSlab});
        craftingManager.addShapelessRecipe(coarseDirtSlab, new Object[] {dirtPile, dirtPile, dirtPile, gravelPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.dirt, 1, BlockDirt.DirtType.COARSE_DIRT.getMetadata()),
                new Object[] {dirtPile, dirtPile, dirtPile, dirtPile, dirtPile, dirtPile, gravelPile, gravelPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.dirt, 1, BlockDirt.DirtType.COARSE_DIRT.getMetadata()),
                new Object[] {coarseDirtSlab, coarseDirtSlab});
        craftingManager.addShapelessRecipe(gravelSlab, new Object[] {gravelPile, gravelPile, gravelPile, gravelPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.gravel),
                new Object[] {gravelPile, gravelPile, gravelPile, gravelPile, gravelPile, gravelPile, gravelPile, gravelPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.gravel), new Object[] {gravelSlab, gravelSlab});
        craftingManager.addShapelessRecipe(sandSlab, new Object[] {sandPile, sandPile, sandPile, sandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.sand, 1, BlockSand.EnumType.SAND.getMetadata()),
                new Object[] {sandPile, sandPile, sandPile, sandPile, sandPile, sandPile, sandPile, sandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.sand, 1, BlockSand.EnumType.SAND.getMetadata()),
                new Object[] {sandSlab, sandSlab});
        craftingManager.addShapelessRecipe(redSandSlab, new Object[] {redSandPile, redSandPile, redSandPile, redSandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.sand, 1, BlockSand.EnumType.RED_SAND.getMetadata()),
                new Object[] {redSandPile, redSandPile, redSandPile, redSandPile, redSandPile, redSandPile, redSandPile, redSandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.sand, 1, BlockSand.EnumType.RED_SAND.getMetadata()),
                new Object[] {redSandSlab, redSandSlab});
        craftingManager.addShapelessRecipe(soulSandSlab, new Object[] {soulSandPile, soulSandPile, soulSandPile, soulSandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.soul_sand),
                new Object[] {soulSandPile, soulSandPile, soulSandPile, soulSandPile, soulSandPile, soulSandPile, soulSandPile, soulSandPile});
        craftingManager.addShapelessRecipe(new ItemStack(Blocks.soul_sand), new Object[] {soulSandSlab, soulSandSlab});

        craftingManager.addRecipe(new ItemStack(Blocks.campfire), new Object[]{"--", "##", '-', Items.stick, '#', Items.rock});

        for (int i = 0; i < BlockPlanks.EnumType.values().length; i++)
        {
            craftingManager.addRecipe(new ItemStack(Blocks.planks, 1, i), "##", "##", '#', new ItemStack(Items.lumber, 1, i));
        }

        for (int i = 0; i < BlockPlanks.EnumType.values().length; i++)
        {
            craftingManager.addRecipe(new ItemStack(Blocks.wooden_slab, 1, i), "##", '#', new ItemStack(Items.lumber, 1, i));
        }

        craftingManager.addRecipe(new ItemStack(Blocks.oak_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.OAK.getMetadata()));
        craftingManager.addRecipe(new ItemStack(Blocks.spruce_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.SPRUCE.getMetadata()));
        craftingManager.addRecipe(new ItemStack(Blocks.birch_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.BIRCH.getMetadata()));
        craftingManager.addRecipe(new ItemStack(Blocks.jungle_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.JUNGLE.getMetadata()));
        craftingManager.addRecipe(new ItemStack(Blocks.acacia_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.ACACIA.getMetadata()));
        craftingManager.addRecipe(new ItemStack(Blocks.dark_oak_stairs), "# ", "##", '#', new ItemStack(Items.lumber, 1, BlockPlanks.EnumType.DARK_OAK.getMetadata()));

        craftingManager.addShapelessRecipe(new ItemStack(Items.sharp_bone), new Object[] {Items.bone});
        craftingManager.addShapelessRecipe(new ItemStack(Items.rope_braiding), new Object[] {Items.straw, Items.straw, Items.straw, Items.straw});

        craftingManager.addShapelessRecipe(new ItemStack(Items.rock_hammer), new Object[] {Items.rock, Items.rope, Items.stick});

        craftingManager.addShapelessRecipe(new ItemStack(Items.flint_knife), new Object[] {Items.flint, Items.rope});

        craftingManager.addRecipe(new ItemStack(Blocks.copper_anvil), new Object[] {"$$$", " $ ", "###", '$', Items.copper_ingot, '#', Items.copper_plate});
        craftingManager.addRecipe(new ItemStack(Blocks.anvil), new Object[] {"$$$", " $ ", "###", '$', Items.iron_ingot, '#', Items.iron_plate});

        craftingManager.addRecipe(new ItemStack(Blocks.clay_chimney), new Object[] {"# #", "# #", "# #", '#', Items.clay_ball});
        craftingManager.addRecipe(new ItemStack(Blocks.clay_oven_bottom), new Object[] {"###", "#$#", "###", '#', Items.clay_ball, '$', Items.straw});
    }
}
