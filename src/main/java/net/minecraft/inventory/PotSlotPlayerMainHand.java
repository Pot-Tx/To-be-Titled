package net.minecraft.inventory;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class PotSlotPlayerMainHand extends Slot
{
    public PotSlotPlayerMainHand(IInventory inventoryIn, Container container, int index, int xPosition, int yPosition)
    {
        super(inventoryIn, container, index, xPosition, yPosition);
    }

    public boolean ignoreItemSize()
    {
        return true;
    }

    public boolean canReceiveStack(ItemStack itemStack)
    {
        if (this.getHasStack() && this.getStack().getItem().requireBothHands())
        {
            if (!itemStack.getItem().requireBothHands())
            {
                return false;
            }
        }
        else if (itemStack.getItem().requireBothHands())
        {
            if (this.getHasStack() || this.container.getSlotFromInventory(this.inventory, 7 - this.getSlotIndex()).getHasStack())
            {
                return false;
            }
        }

        return true;
    }

    public void fillBigItem(ItemStack stack)
    {
        if (stack.getItem().requireBothHands())
        {
            this.inventory.setInventorySlotContents(7 - this.getSlotIndex(), new ItemStack(Items.placeholder, 1, this.getSlotIndex()));
        }
    }

    public void clearBigItem()
    {
        if (this.getHasStack() && this.getStack().getItem().requireBothHands())
        {
            this.inventory.setInventorySlotContents(7 - this.getSlotIndex(), null);
        }
    }
}
