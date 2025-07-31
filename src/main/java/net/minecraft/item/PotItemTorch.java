package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockCampfire;
import net.minecraft.block.PotBlockOvenBottom;
import net.minecraft.block.PotBlockTorch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.PotTileEntityTorch;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class PotItemTorch extends ItemBlock
{
    public PotItemTorch(Block block)
    {
        super(block);
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer playerIn, World worldIn, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        Block block1 = worldIn.getBlockState(pos).getBlock();

        if (this.block == Blocks.burning_torch)
        {
            if (block1 == Blocks.campfire && ((PotBlockCampfire) block1).tryLightCampfire(worldIn, pos))
            {
                worldIn.playSoundEffect((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, "mob.ghast.fireball", 0.75F, itemRand.nextFloat() * 0.4F + 0.8F);
                return true;
            }
            else if (block1 instanceof PotBlockOvenBottom && side == worldIn.getBlockState(pos).getValue(PotBlockOvenBottom.FACING) && ((PotBlockOvenBottom) block1).tryLightOven(worldIn, pos))
            {
                worldIn.playSoundEffect((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, "mob.ghast.fireball", 0.75F, itemRand.nextFloat() * 0.4F + 0.8F);
                return true;
            }
            else if (block1 == Blocks.torch)
            {
                worldIn.playSoundEffect((double) pos.getX() + 0.5D, (double) pos.getY() + 0.5D, (double) pos.getZ() + 0.5D, "mob.ghast.fireball", 0.75F, itemRand.nextFloat() * 0.4F + 0.8F);
                PotBlockTorch.setState(true, worldIn, pos);
                return true;
            }
        }

        if (this.block == Blocks.torch)
        {
            if (block1 == Blocks.burning_torch || block1 == Blocks.lit_campfire || (block1 instanceof PotBlockOvenBottom && side == worldIn.getBlockState(pos).getValue(PotBlockOvenBottom.FACING) && ((PotBlockOvenBottom) block1).isLit()))
            {
                playerIn.playSound("mob.ghast.fireball", 0.75F, itemRand.nextFloat() * 0.4F + 0.8F);
                stack.setItem(Item.getItemFromBlock(Blocks.burning_torch));
                return true;
            }
        }

        if (super.onItemUse(stack, playerIn, worldIn, pos, side, hitX, hitY, hitZ, offHand))
        {
            TileEntity tileEntity = worldIn.getTileEntity(pos.offset(side));
            if (this.block == Blocks.burning_torch && tileEntity instanceof PotTileEntityTorch)
            {
                ((PotTileEntityTorch) tileEntity).setBurnTime((stack.getMaxDamage() - stack.getItemDamage()) * 80);
            }
            return true;
        }

        return false;
    }

    public int getMaxDamage()
    {
        return this.block == Blocks.burning_torch ? 300 : 0;
    }

    public void onUpdate(ItemStack itemStack, World world)
    {
        if (this.block == Blocks.burning_torch && !world.isRemote && itemStack.getItem().getMaxDamage() > 0 && world.getWorldTime() % 80 == 0)
        {
            itemStack.attemptDamageItem(1, world.rand);

            if (itemStack.getItemDamage() >= itemStack.getItem().getMaxDamage())
            {
                itemStack.setItem(Item.getItemFromBlock(Blocks.extinguished_torch));
                itemStack.setItemDamage(0);
            }
        }
    }

    public PotEnumDamageType getDamageType()
    {
        return PotEnumDamageType.DECAY;
    }

    public boolean hasOtherUses()
    {
        return true;
    }
}
