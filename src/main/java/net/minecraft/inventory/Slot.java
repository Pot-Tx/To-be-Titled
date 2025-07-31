package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.Arrays;

public class Slot
{
    /** The index of the slot in the inventory. */
    private final int slotIndex;

    /** The inventory we want to extract a slot from. */
    public final IInventory inventory;

    /** the id of the slot(also the index in the inventory arraylist) */
    public int slotNumber;

    /** display position of the inventory slot on the screen x axis */
    public int xDisplayPosition;

    /** display position of the inventory slot on the screen y axis */
    public int yDisplayPosition;

    /** New: The Container the slot belongs to. */
    public Container container;

    public Slot(IInventory inventoryIn, Container container, int index, int xPosition, int yPosition)
    {
        this.inventory = inventoryIn;
        this.container = container;
        this.slotIndex = index;
        this.xDisplayPosition = xPosition;
        this.yDisplayPosition = yPosition;
    }

    /**
     * if par2 has more items than par1, onCrafting(item,countIncrease) is called
     */
    public void onSlotChange(ItemStack p_75220_1_, ItemStack p_75220_2_)
    {
        if (p_75220_1_ != null && p_75220_2_ != null)
        {
            if (p_75220_1_.getItem() == p_75220_2_.getItem())
            {
                int i = p_75220_2_.stackSize - p_75220_1_.stackSize;

                if (i > 0)
                {
                    this.onCrafting(p_75220_1_, i);
                }
            }
        }
    }

    /**
     * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood. Typically increases an
     * internal count then calls onCrafting(item).
     */
    protected void onCrafting(ItemStack stack, int amount)
    {
    }

    /**
     * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood.
     */
    protected void onCrafting(ItemStack stack)
    {
    }

    public void onPickupFromSlot(EntityPlayer playerIn, ItemStack stack)
    {
        this.onSlotChanged();
    }

    /**
     * Check if the stack is a valid item for this slot. Always true beside for the armor slots.
     */
    public boolean isItemValid(ItemStack stack)
    {
        return true;
    }

    /**
     * Helper fnct to get the stack in the slot.
     */
    public ItemStack getStack()
    {
        return this.inventory.getStackInSlot(this.slotIndex);
    }

    /**
     * Returns if this slot contains a stack.
     */
    public boolean getHasStack()
    {
        return this.getStack() != null;
    }

    /**
     * Helper method to put a stack in the slot.
     */
    public void putStack(ItemStack stack)
    {
        this.inventory.setInventorySlotContents(this.slotIndex, stack);
        this.onSlotChanged();
    }

    /**
     * Called when the stack in a Slot changes
     */
    public void onSlotChanged()
    {
        this.inventory.markDirty();
    }

    /**
     * Returns the maximum stack size for a given slot (usually the same as getInventoryStackLimit(), but 1 in the case
     * of armor slots)
     */
    public int getSlotStackLimit()
    {
        return this.inventory.getInventoryStackLimit();
    }

    public int getItemStackLimit(ItemStack stack)
    {
        return this.getSlotStackLimit();
    }

    public String getSlotTexture()
    {
        return null;
    }

    /**
     * Decrease the size of the stack in slot (first int arg) by the amount of the second int arg. Returns the new
     * stack.
     */
    public ItemStack decrStackSize(int amount)
    {
        return this.inventory.decrStackSize(this.slotIndex, amount);
    }

    /**
     * returns true if the slot exists in the given inventory and location
     */
    public boolean isHere(IInventory inv, int slotIn)
    {
        return inv == this.inventory && slotIn == this.slotIndex;
    }

    /**
     * Return whether this slot's stack can be taken from this slot.
     */
    public boolean canTakeStack(EntityPlayer playerIn)
    {
        return true;
    }

    /**
     * Actualy only call when we want to render the white square effect over the slots. Return always True, except for
     * the armor slot of the Donkey/Mule (we can't interact with the Undead and Skeleton horses)
     */
    public boolean canBeHovered()
    {
        return true;
    }

    /** New: Gets the slot's index. */
    public int getSlotIndex()
    {
        return this.slotIndex;
    }

    /** New: If the slot can hold a particular ItemStack, according to its size. */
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
                else if (this.getStack().getItem().getSizeInInv()[0] + this.getStack().getItem().getSizeInInv()[1] > 0)
                {
                    return false;
                }
            }

            if (itemSize[0] + itemSize[1] > 0)
            {
                int i = this.slotIndex - itemSize[0] - itemSize[1] * this.container.getRowWidth(this);

                if (i < 0 || i >= this.inventory.getSizeInventory() || this.slotIndex % this.container.getRowWidth(this) < itemSize[0])
                {
                    return false;
                }

                ItemStack checkedStack;
                for (int j = 0; j <= itemSize[0]; j++)
                {
                    for (int k = 0; k <= itemSize[1]; k++)
                    {
                        checkedStack = this.inventory.getStackInSlot(this.slotIndex - j - k * this.container.getRowWidth(this));

                        if (checkedStack != null)
                        {
                            return false;
                        }

                        if (this.container.getSlotFromInventory(this.inventory, this.slotIndex - j - k * this.container.getRowWidth(this)).ignoreItemSize())
                        {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }

    /** New: If the slot ignores item size in inventory. */
    public boolean ignoreItemSize()
    {
        return false;
    }

    public void fillBigItem(ItemStack stack)
    {
        int[] itemSize = stack.getItem().getSizeInInv();
        if (!this.ignoreItemSize() && itemSize[0] + itemSize[1] != 0)
        {
            ItemStack placeholder = new ItemStack(Items.placeholder, 1, this.slotIndex);
            for (int i = 0; i <= itemSize[0]; i++)
            {
                for (int j = 0; j <= itemSize[1]; j++)
                {
                    if (i + j != 0)
                    {
                        this.inventory.setInventorySlotContents(this.slotIndex - i - j * this.container.getRowWidth(this), placeholder);
                    }
                }
            }
        }
    }

    public void clearBigItem()
    {
        int[] itemSize = this.getHasStack() ? this.getStack().getItem().getSizeInInv() : new int[] {0, 0};

        if (!this.ignoreItemSize() && itemSize[0] + itemSize[1] != 0)
        {
            for (int i = 0; i <= itemSize[0]; i++)
            {
                for (int j = 0; j <= itemSize[1]; j++)
                {
                    if (i + j != 0)
                    {
                        this.inventory.setInventorySlotContents(this.slotIndex - i - j * this.container.getRowWidth(this), null);
                    }
                }
            }
        }
    }

    public int getRowWidth()
    {
        return 9;
    }
}
