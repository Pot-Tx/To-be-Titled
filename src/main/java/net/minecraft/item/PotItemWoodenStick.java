package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockCampfire;
import net.minecraft.block.PotBlockOvenBottom;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class PotItemWoodenStick extends PotItemStick
{
    public PotEnumBlockAction getItemBlockAction()
    {
        return PotEnumBlockAction.IGNITE;
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer playerIn, World worldIn, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (!playerIn.canPlayerEdit(pos.offset(side), side, stack))
        {
            return false;
        }
        else
        {
            if (playerIn.getHeldItem(!offHand) == null)
            {
                return false;
            }

            Block block = worldIn.getBlockState(pos).getBlock();

            boolean flag = false;
            flag |= block == Blocks.campfire;
            flag |= block instanceof PotBlockOvenBottom && side == worldIn.getBlockState(pos).getValue(PotBlockOvenBottom.FACING) && !((PotBlockOvenBottom)block).isLit();

            if (isPlayerHoldingIgniterSet(playerIn, offHand) && flag && worldIn.getBlockState(pos.offset(side)).getBlock().getMaterial() == Material.air)
            {
                playerIn.setItemInUse(stack, this.getMaxItemUseDuration(stack), offHand);
                return true;
            }
            return false;
        }
    }

    public void updateItemUse(EntityPlayer player, ItemStack stack, int itemInUseCount)
    {
        if (!isPlayerHoldingIgniterSet(player, player.isUsingOffhand()))
        {
            player.stopUsingItem();
            return;
        }

        player.addExhaustion(0.005F);

        if (itemInUseCount % 4 == 0)
        {
            BlockPos pos = player.getInteractBlockPos();
            player.worldObj.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, "random.eat", 0.5F, player.rand.nextFloat() * 0.25F + 1.75F, false);
            if (player.isUsingOffhand())
            {
                player.swingItemInteractOffhand();
            }
            else
            {
                player.swingItemInteract();
            }
        }
    }

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 256;
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, BlockPos pos)
    {
        ItemStack ignition = playerIn.getHeldItem(!playerIn.isUsingOffhand());

        if (isPlayerHoldingIgniterSet(playerIn, playerIn.isUsingOffhand()))
        {
            worldIn.playSoundEffect((double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, "mob.ghast.fireball", 0.75F, itemRand.nextFloat() * 0.4F + 0.8F);
            if (--ignition.stackSize == 0)
            {
                int i = !playerIn.isUsingOffhand() ? playerIn.inventory.currentItemOffhand : playerIn.inventory.currentItem;
                playerIn.inventory.mainInventory[i] = null;
            }

            if (worldIn.getBlockState(pos).getBlock() == Blocks.campfire)
            {
                ((PotBlockCampfire) Blocks.campfire).tryLightCampfire(worldIn, pos);
            }
            else if (worldIn.getBlockState(pos).getBlock() instanceof PotBlockOvenBottom)
            {
                ((PotBlockOvenBottom) worldIn.getBlockState(pos).getBlock()).tryLightOven(worldIn, pos);
            }
        }

        return stack.stackSize == 0 ? null : stack;
    }

    public static boolean isPlayerHoldingIgniterSet(EntityPlayer player, boolean offHand)
    {
        if (player.getHeldItem(offHand) != null && player.getHeldItem(!offHand) != null)
        {
            Item mainItem = player.getHeldItem(offHand).getItem();
            Item offItem = player.getHeldItem(offHand).getItem();

            if (mainItem == Items.stick)
            {
                return offItem == Items.stick || offItem == Items.straw || offItem == Items.lumber;
            }

            if (offItem == Items.stick)
            {
                return mainItem == Items.straw || mainItem == Items.lumber;
            }
        }

        return false;
    }
}
