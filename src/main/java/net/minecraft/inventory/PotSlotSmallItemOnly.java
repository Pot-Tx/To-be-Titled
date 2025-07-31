package net.minecraft.inventory;

public class PotSlotSmallItemOnly extends Slot
{
    public PotSlotSmallItemOnly(IInventory inventoryIn, Container container, int index, int xPosition, int yPosition)
    {
        super(inventoryIn, container, index, xPosition, yPosition);
    }

    public int getRowWidth()
    {
        return 1;
    }
}
