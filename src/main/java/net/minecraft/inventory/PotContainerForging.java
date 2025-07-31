package net.minecraft.inventory;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotEnumDamageType;
import net.minecraft.item.PotItemHammer;
import net.minecraft.item.crafting.PotForgingManager;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class PotContainerForging extends Container
{
    public InventoryCrafting craftMatrix = new InventoryCrafting(this, 3, 2);
    public IInventory craftResult = new InventoryCraftResult();
    private World worldObj;
    private BlockPos pos;
    private int forgeProgress;
    private int totalProgress;
    private boolean offHand = false;
    private final int level;
    private int forgeTime;

    public PotContainerForging(InventoryPlayer playerInventory, World worldIn, BlockPos posIn, int level)
    {
        this.worldObj = worldIn;
        this.pos = posIn;
        this.forgeProgress = -1;
        this.totalProgress = 9999;
        this.level = level;
        this.forgeTime = 0;

        EntityPlayer playerIn = playerInventory.player;
        if (playerIn.getHeldItem(false) != null && playerIn.getHeldItem(false).getItem() instanceof PotItemHammer)
        {
            this.offHand = false;
        }
        else if (playerIn.getHeldItem(true) != null && playerIn.getHeldItem(true).getItem() instanceof PotItemHammer)
        {
            this.offHand = true;
        }

        this.addSlotToContainer(new PotSlotForging(playerInventory.player, this.craftMatrix, this, this.craftResult, 0, 148, 35));

        for (int i = 0; i < 2; ++i)
        {
            for (int j = 0; j < 3; ++j)
            {
                this.addSlotToContainer(new PotSlotSmallItemOnly(this.craftMatrix, this, j + i * 3, 8 + j * 18, 26 + i * 18));
            }
        }

        for (int k = 0; k < 3; ++k)
        {
            for (int i1 = 0; i1 < 9; ++i1)
            {
                this.addSlotToContainer(new PotSlotPlayerInventory(playerInventory, this, i1 + (k + 1) * 9 - 1, 8 + i1 * 18, 84 + k * 18));
            }
        }

        for (int i1 = 0; i1 < 4; ++i1)
        {
            this.addSlotToContainer(new PotSlotPlayerOffhand(playerInventory, this, i1, 8 + i1 * 18, 142));
        }

        for (int i1 = 4; i1 < 8; ++i1)
        {
            this.addSlotToContainer(new PotSlotPlayerMainHand(playerInventory, this, i1, 8 + (i1 + 1) * 18, 142));
        }

        this.addSlotToContainer(new PotSlotForgingMinigame(this, -2000, -2000));

        this.onCraftMatrixChanged(this.craftMatrix);
    }

    public void onCraftMatrixChanged(IInventory inventoryIn)
    {
        if (this.forgeProgress < 0)
        {
            ItemStack resultStack = PotForgingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.worldObj);
            if (resultStack != null)
            {
                resultStack.stackSize = 1;
            }
            this.craftResult.setInventorySlotContents(0, resultStack);
        }
    }

    public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer playerIn)
    {
        boolean flag = false;

        if (slotId == 0)
        {
            PotSlotForging forgingSlot = (PotSlotForging) this.getSlot(slotId);
            PotSlotForgingMinigame minigameSlot = (PotSlotForgingMinigame) this.getSlot(42);

            if (this.forgeProgress < 0)
            {
                if (forgingSlot.getHasStack())
                {
                    if (playerIn.getHeldItem(this.offHand) != null && playerIn.getHeldItem(this.offHand).getItem() instanceof PotItemHammer)
                    {
                        this.totalProgress = PotForgingManager.getInstance().getForgingDifficulty(forgingSlot.getStack());
                        this.forgeProgress = 0;
                        forgingSlot.consumeMaterials(playerIn, forgingSlot.getStack());
                        this.setRandomMinigamePosition(playerIn);
                    }
                }
                return null;
            }

            if (this.forgeProgress < this.totalProgress)
            {
                return null;
            }
            else
            {
                this.forgeProgress = -1;
                this.totalProgress = 9999;
                this.forgeTime = 0;
                flag = true;
            }
        }
        else if (slotId == 42)
        {
            PotSlotForgingMinigame minigameSlot = (PotSlotForgingMinigame) this.getSlot(slotId);

            if (this.forgeProgress >= 0 && this.forgeProgress < this.totalProgress)
            {
                if (playerIn.getHeldItem(this.offHand) == null || !(playerIn.getHeldItem(this.offHand).getItem() instanceof PotItemHammer))
                {
                    if (playerIn.getHeldItem(!this.offHand) != null && playerIn.getHeldItem(!this.offHand).getItem() instanceof PotItemHammer)
                    {
                        this.offHand = !this.offHand;
                    }
                }

                if (playerIn.getHeldItem(this.offHand) != null && playerIn.getHeldItem(this.offHand).getItem() instanceof PotItemHammer)
                {
                    if (this.offHand)
                    {
                        playerIn.swingItemInteractOffhand();
                    }
                    else
                    {
                        playerIn.swingItemInteract();
                    }

                    playerIn.setUsingOffhand(this.offHand);
                    int hammerLevel = ((PotItemHammer) playerIn.getHeldItem(this.offHand).getItem()).getToolMaterial().getHarvestLevel();
                    this.forgeProgress += (int) Math.pow(2, hammerLevel);
                    int anvilDamageChance = hammerLevel > this.level ? 8 + this.level * 8 : 64 + this.level * 64;
                    playerIn.getHeldItem(this.offHand).damageItem(1, playerIn);

                    Block block = this.worldObj.getBlockState(this.pos).getBlock();
                    if (!(!playerIn.capabilities.isCreativeMode && !this.worldObj.isRemote && block instanceof BlockAnvil && playerIn.rand.nextInt(anvilDamageChance) == 0 && ((BlockAnvil) block).damageAnvil(this.worldObj, this.pos)))
                    {
                        if (this.forgeProgress == this.totalProgress)
                        {
                            this.worldObj.playAuxSFX(1021, this.pos, 0);
                            minigameSlot.xDisplayPosition = -2000;
                            minigameSlot.yDisplayPosition = -2000;
                        }
                        else
                        {
                            this.worldObj.playAuxSFX(1022, this.pos, 0);
                            this.setRandomMinigamePosition(playerIn);
                        }
                    }
                }
            }
            else
            {
                minigameSlot.xDisplayPosition = -2000;
                minigameSlot.yDisplayPosition = -2000;
            }

            return null;
        }

        ItemStack result = super.slotClick(slotId, clickedButton, mode, playerIn);

        if (flag)
        {
            this.onCraftMatrixChanged(this.craftMatrix);
        }

        return result;
    }

    public void onContainerClosed(EntityPlayer playerIn)
    {
        super.onContainerClosed(playerIn);

        if (!this.worldObj.isRemote)
        {
            ItemStack itemStack = this.craftResult.removeStackFromSlot(0);

            if (itemStack != null)
            {
                if (this.forgeProgress == this.totalProgress)
                {
                    playerIn.dropPlayerItemWithRandomChoice(itemStack, false);
                }
                else if (this.forgeProgress >= 0)
                {
                    this.worldObj.playAuxSFX(1020, this.pos, 0);
                }
            }

            for (int i = 0; i < 6; ++i)
            {
                itemStack = this.craftMatrix.removeStackFromSlot(i);

                if (itemStack != null)
                {
                    playerIn.dropPlayerItemWithRandomChoice(itemStack, false);
                }
            }
        }
    }

    public boolean canInteractWith(EntityPlayer playerIn)
    {
        return this.worldObj.getBlockState(this.pos).getBlock() instanceof BlockAnvil && playerIn.getDistanceSq((double) this.pos.getX() + 0.5D, (double) this.pos.getY() + 0.5D, (double) this.pos.getZ() + 0.5D) <= 64.0D;
    }

    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index)
    {
        ItemStack itemstack = null;
        Slot slot = (Slot)this.inventorySlots.get(index);

        if (slot != null && slot.getHasStack())
        {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();

            if (index == 0)
            {
                if (!this.mergeItemStack(index, itemstack1, 7, 42, true))
                {
                    return null;
                }

                slot.onSlotChange(itemstack1, itemstack);
            }
            else if (index >= 7 && index < 34)
            {
                if (!this.mergeItemStack(index, itemstack1, 34, 42, false))
                {
                    return null;
                }
            }
            else if (index >= 34 && index < 42)
            {
                if (!this.mergeItemStack(index, itemstack1, 7, 34, false))
                {
                    return null;
                }
            }
            else if (!this.mergeItemStack(index, itemstack1, 7, 42, false))
            {
                return null;
            }

            if (itemstack1.stackSize == 0)
            {
                slot.putStack((ItemStack)null);
            }
            else
            {
                slot.onSlotChanged();
            }

            if (itemstack1.stackSize == itemstack.stackSize)
            {
                return null;
            }

            slot.onPickupFromSlot(playerIn, itemstack1);
        }

        return itemstack;
    }

    public boolean canMergeSlot(ItemStack stack, Slot slotIn)
    {
        return slotIn.inventory != this.craftResult && super.canMergeSlot(stack, slotIn);
    }

    public float getForgingProgressFloat()
    {
        return this.forgeProgress < 0 || this.totalProgress == 9999 ? 0.0F : (float) this.forgeProgress / this.totalProgress;
    }

    public void setRandomMinigamePosition(EntityPlayer player)
    {
        PotSlotForgingMinigame minigameSlot = (PotSlotForgingMinigame) this.getSlot(42);
        minigameSlot.xDisplayPosition = 67 + player.rand.nextInt(60);
        minigameSlot.yDisplayPosition = 37 + 19 - player.rand.nextInt(38);
    }

    public void update()
    {
        if (this.forgeProgress >= 0 && this.forgeProgress < this.totalProgress)
        {
            ++this.forgeTime;

            ItemStack stack = this.getSlot(0).getStack();
            if (this.forgeTime % 5 == 0 && stack.getItem().getDamageType() == PotEnumDamageType.DAMAGE && this.forgeTime > this.totalProgress * 5)
            {
                stack.setItemDamage((int) ((float)stack.getMaxDamage() * (float) (this.forgeTime - this.totalProgress * 5) / (float) (this.totalProgress * 5)));
                if (stack.getItemDamage() > stack.getItem().getMaxDamage())
                {
                    this.worldObj.playAuxSFX(1020, this.pos, 0);
                    this.forgeProgress = -1;
                    this.totalProgress = 9999;
                    this.forgeTime = 0;
                    this.getSlot(0).putStack(null);
                    this.getSlot(42).xDisplayPosition = -2000;
                    this.getSlot(42).yDisplayPosition = -2000;
                }
            }
        }
    }
}
