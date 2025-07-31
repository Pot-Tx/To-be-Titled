package net.minecraft.inventory;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class PotSlotPlayerOffhand extends Slot
{
    public PotSlotPlayerOffhand(IInventory inventoryIn, Container container, int index, int xPosition, int yPosition)
    {
        super(inventoryIn, container, index, xPosition, yPosition);
    }

    public boolean ignoreItemSize()
    {
        return true;
    }

    public boolean canReceiveStack(ItemStack itemStack)
    {
        if (this.container.getSlotFromInventory(this.inventory, 7 - this.getSlotIndex()).getHasStack() && this.container.getSlotFromInventory(this.inventory, 7 - this.getSlotIndex()).getStack().getItem().requireBothHands())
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
            this.inventory.setInventorySlotContents(this.getSlotIndex(), new ItemStack(Items.placeholder, 1, 7 - this.getSlotIndex()));
            this.inventory.setInventorySlotContents(7 - this.getSlotIndex(), stack);
        }
    }
}
