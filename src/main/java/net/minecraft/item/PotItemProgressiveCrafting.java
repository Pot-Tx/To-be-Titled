package net.minecraft.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class PotItemProgressiveCrafting extends Item
{
    private Item result;

    public PotItemProgressiveCrafting(int maxProgress, int resultId)
    {
        this.setMaxDamage(maxProgress);
        this.result = Item.getItemById(resultId);
        this.setMaxStackSize(1);
    }

    public EnumAction getItemUseAction()
    {
        return EnumAction.CRAFT;
    }

    public void updateItemUse(EntityPlayer player, ItemStack stack, int itemInUseCount)
    {
        if (itemInUseCount <= 25 && itemInUseCount % 4 == 0)
        {
            player.playSound("step.grass", 0.5F, player.rand.nextFloat() * 0.1F + 0.9F);
        }

        stack.damageItem(1, player);

        if (stack.getItemDamage() >= stack.getItem().getMaxDamage())
        {
            player.onItemUseFinish();
        }
    }

    public PotEnumDamageType getDamageType()
    {
        return PotEnumDamageType.PROGRESS;
    }

    public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer playerIn, boolean offHand)
    {
        playerIn.setItemInUse(itemStackIn, 32, offHand);
        return itemStackIn;
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn)
    {
        playerIn.playSound("step.grass", 1.0F, playerIn.rand.nextFloat() * 0.1F + 0.9F);
        ItemStack resultStack = new ItemStack(this.result);
        if (!this.result.requireBothHands())
        {
            playerIn.inventory.mainInventory[playerIn.inventory.currentItemOffhand] = null;
        }
        return resultStack;
    }

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 32;
    }

    public boolean requireBothHands()
    {
        return true;
    }
}
