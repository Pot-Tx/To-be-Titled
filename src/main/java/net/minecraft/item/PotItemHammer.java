package net.minecraft.item;

import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.PotBlockCobbledOre;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

import java.util.Set;

public class PotItemHammer extends ItemTool
{
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet(new Block[] {Blocks.coal_ore, Blocks.cobblestone, Blocks.diamond_ore, Blocks.double_stone_slab, Blocks.gold_ore, Blocks.ice, Blocks.iron_ore, Blocks.lapis_ore, Blocks.lit_redstone_ore, Blocks.mossy_cobblestone, Blocks.netherrack, Blocks.packed_ice, Blocks.redstone_ore, Blocks.sandstone, Blocks.red_sandstone, Blocks.stone, Blocks.stone_slab, Blocks.copper_ore, Blocks.copper_block, Blocks.cobblestone_slab, Blocks.cobbled_coal_ore, Blocks.cobbled_copper_ore, Blocks.cobbled_redstone_ore, Blocks.cobbled_iron_ore, Blocks.cobbled_lapis_ore, Blocks.cobbled_diamond_ore, Blocks.cobbled_gold_ore, Blocks.cobbled_emerald_ore, Blocks.lit_cobbled_redstone_ore});

    protected PotItemHammer(Item.ToolMaterial material)
    {
        super(3.0F, material, EFFECTIVE_ON, 0.8F);
    }

    public boolean canHarvestBlock(Block blockIn)
    {
        if (blockIn instanceof PotBlockCobbledOre)
        {
            return this.toolMaterial.getHarvestLevel() >= ((PotBlockCobbledOre) blockIn).getOreType().getHarvestLevel();
        }
        else if (blockIn == Blocks.stripped_log || blockIn == Blocks.stripped_log2)
        {
            return true;
        }
        else
        {
            return super.canHarvestBlock(blockIn);
        }
    }

    public float getStrVsBlock(ItemStack stack, Block state)
    {
        if (this.effectiveBlocks.contains(state))
        {
            if (state instanceof PotBlockCobbledOre && !this.canHarvestBlock(state))
            {
                return this.efficiencyOnProperMaterial;
            }
            else
            {
                return this.efficiencyOnProperMaterial * 6.0F;
            }
        }
        else if (state.getMaterial() == Material.rock || state.getMaterial() == Material.wood)
        {
            return this.efficiencyOnProperMaterial * 6.0F;
        }
        return 1.0F;
    }
}
