package net.minecraft.item;

import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.PotBlockCobbledOre;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;

import java.util.Set;

public class ItemPickaxe extends ItemTool
{
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet(new Block[] {Blocks.activator_rail, Blocks.coal_ore, Blocks.cobblestone, Blocks.detector_rail, Blocks.diamond_block, Blocks.diamond_ore, Blocks.double_stone_slab, Blocks.golden_rail, Blocks.gold_block, Blocks.gold_ore, Blocks.ice, Blocks.iron_block, Blocks.iron_ore, Blocks.lapis_block, Blocks.lapis_ore, Blocks.lit_redstone_ore, Blocks.mossy_cobblestone, Blocks.netherrack, Blocks.packed_ice, Blocks.rail, Blocks.redstone_ore, Blocks.sandstone, Blocks.red_sandstone, Blocks.stone, Blocks.stone_slab, Blocks.copper_ore, Blocks.copper_block, Blocks.cobblestone_slab, Blocks.cobbled_coal_ore, Blocks.cobbled_copper_ore, Blocks.cobbled_redstone_ore, Blocks.cobbled_iron_ore, Blocks.cobbled_lapis_ore, Blocks.cobbled_diamond_ore, Blocks.cobbled_gold_ore, Blocks.cobbled_emerald_ore, Blocks.lit_cobbled_redstone_ore});

    protected ItemPickaxe(Item.ToolMaterial material)
    {
        super(2.0F, material, EFFECTIVE_ON, 1.2F);
    }

    /**
     * Check whether this Item can harvest the given Block
     */
    public boolean canHarvestBlock(Block blockIn)
    {
        if (blockIn instanceof PotBlockCobbledOre)
        {
            return this.toolMaterial.getHarvestLevel() >= ((PotBlockCobbledOre) blockIn).getOreType().getHarvestLevel();
        }
        else
        {
            return super.canHarvestBlock(blockIn);
        }
    }

    public float getStrVsBlock(ItemStack stack, Block state)
    {
        return state.getMaterial() != Material.iron && state.getMaterial() != Material.anvil && state.getMaterial() != Material.rock ? super.getStrVsBlock(stack, state) : this.efficiencyOnProperMaterial * 8.0F;
    }
}
