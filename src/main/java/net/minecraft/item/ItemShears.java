package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.network.play.client.PotCPacketPlayerEntityInteraction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class ItemShears extends Item
{
    public ItemShears()
    {
        this.setMaxStackSize(1);
        this.setMaxDamage(238);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    /**
     * Called when a Block is destroyed using this Item. Return true to trigger the "Use Item" statistic.
     */
    public boolean onBlockHit(ItemStack stack, World worldIn, Block blockIn, BlockPos pos, EntityLivingBase playerIn)
    {
        if (blockIn.getMaterial() != Material.leaves && blockIn != Blocks.web && blockIn != Blocks.tallgrass && blockIn != Blocks.vine && blockIn != Blocks.tripwire && blockIn != Blocks.wool && blockIn != Blocks.double_plant)
        {
            return super.onBlockHit(stack, worldIn, blockIn, pos, playerIn);
        }
        else
        {
            stack.damageItem(1, playerIn);
            return true;
        }
    }

    /**
     * Check whether this Item can harvest the given Block
     */
    public boolean canHarvestBlock(Block blockIn)
    {
        return blockIn == Blocks.web || blockIn == Blocks.redstone_wire || blockIn == Blocks.tripwire;
    }

    public float getStrVsBlock(ItemStack stack, Block state)
    {
        return state != Blocks.web && state.getMaterial() != Material.leaves ? (state == Blocks.wool ? 20.0F : super.getStrVsBlock(stack, state)) : 60.0F;
    }

    public PotEnumEntityAction getItemEntityAction()
    {
        return PotEnumEntityAction.SHEAR;
    }

    public void updateItemUse(EntityPlayer player, ItemStack stack, int itemInUseCount)
    {
        player.addExhaustion(0.005F);

        if (itemInUseCount % 4 == 0)
        {
            player.worldObj.playSoundAtEntity(player.getInteractEntity(), "mob.sheep.shear", 0.25F, 0.75F + player.rand.nextFloat() * 0.25F);
            if (player.isUsingOffhand())
            {
                player.swingItemInteractOffhand();
            }
            else
            {
                player.swingItemInteract();
            }

            if (itemInUseCount % 8 == 0)
            {
                stack.damageItem(1, player);
                player.getInteractEntity().attackEntityFrom(DamageSource.causePlayerDamage(player), 0.0F);
                if (player instanceof EntityPlayerSP)
                {
                    ((EntityPlayerSP) player).sendQueue.addToSendQueue(new PotCPacketPlayerEntityInteraction(player.getInteractEntity().getEntityId(), PotCPacketPlayerEntityInteraction.Status.ANNOY));
                }
            }
        }
    }

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 32;
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, Entity entity)
    {
        if (stack.getItem() == Items.shears && entity instanceof EntitySheep)
        {
            playerIn.interactWith(entity, playerIn.isUsingOffhand());
        }
        return stack;
    }

    public PotEnumDamageType getDamageType()
    {
        return PotEnumDamageType.DAMAGE;
    }
}
