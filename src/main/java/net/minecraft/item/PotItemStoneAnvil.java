package net.minecraft.item;

import net.minecraft.block.Block;

public class PotItemStoneAnvil extends ItemMultiTexture
{
    public PotItemStoneAnvil(Block block)
    {
        super(block, block, new String[] {"stone", "granite", "diorite", "andesite"});
    }

    /**
     * Converts the given ItemStack damage value into a metadata value to be placed in the world when this Item is
     * placed as a Block (mostly used with ItemBlocks).
     */
    public int getMetadata(int damage)
    {
        return damage << 2;
    }
}
