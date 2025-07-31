package net.minecraft.item;

import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

import java.util.Set;

public class ItemAxe extends ItemTool
{
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet(new Block[] {Blocks.planks, Blocks.bookshelf, Blocks.log, Blocks.log2, Blocks.stripped_log, Blocks.stripped_log2, Blocks.chopped_log, Blocks.chopped_log2, Blocks.chest, Blocks.pumpkin, Blocks.lit_pumpkin, Blocks.melon_block, Blocks.ladder});

    protected ItemAxe(Item.ToolMaterial material)
    {
        super(3.0F, material, EFFECTIVE_ON, 1.2F);
    }

    public float getStrVsBlock(ItemStack stack, Block state)
    {
        return state.getMaterial() != Material.wood && state.getMaterial() != Material.plants && state.getMaterial() != Material.vine && state.getMaterial() != Material.leaves && state.getMaterial() != Material.cactus ? super.getStrVsBlock(stack, state) : this.efficiencyOnProperMaterial * 8.0F;
    }

    public boolean canHarvestBlock(Block blockIn)
    {
        return this.effectiveBlocks.contains(blockIn);
    }
}
