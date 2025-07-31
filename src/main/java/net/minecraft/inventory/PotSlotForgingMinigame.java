package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public class PotSlotForgingMinigame extends Slot
{
    public PotSlotForgingMinigame(Container container, int xPosition, int yPosition)
    {
        super(null, container, 0, xPosition, yPosition);
    }

    public boolean isItemValid(ItemStack stack)
    {
        return false;
    }

    public ItemStack getStack()
    {
        return null;
    }

    public void putStack(ItemStack stack)
    {
    }
}
