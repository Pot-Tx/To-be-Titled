package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

import java.util.Arrays;

public class PotSlotPlayerInventory extends Slot
{
    public PotSlotPlayerInventory(IInventory inventoryIn, Container container, int index, int xPosition, int yPosition)
    {
        super(inventoryIn, container, index, xPosition, yPosition);
    }

    public boolean canReceiveStack(ItemStack itemStack)
    {
        int[] itemSize = itemStack.getItem().getSizeInInv();

        if (!this.ignoreItemSize())
        {
            if (this.getHasStack())
            {
                if (Arrays.equals(itemSize, this.getStack().getItem().getSizeInInv()))
                {
                    return true;
                }
                else
                {
                    return false;
                }
            }

            if (itemSize[0] + itemSize[1] > 0)
            {
                int i = this.getSlotIndex() - itemSize[0] - itemSize[1] * this.container.getRowWidth(this);

                if (i < 0 || i >= this.inventory.getSizeInventory() || (this.getSlotIndex() + 1) % this.container.getRowWidth(this) < itemSize[0])
                {
                    return false;
                }

                ItemStack checkedStack;
                for (int j = 0; j <= itemSize[0]; j++)
                {
                    for (int k = 0; k <= itemSize[1]; k++)
                    {
                        checkedStack = this.inventory.getStackInSlot(this.getSlotIndex() - j - k * this.container.getRowWidth(this));

                        if (checkedStack != null)
                        {
                            return false;
                        }

                        if (this.container.getSlotFromInventory(this.inventory, this.getSlotIndex() - j - k * this.container.getRowWidth(this)).ignoreItemSize())
                        {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }
}
