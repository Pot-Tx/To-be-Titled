package net.minecraft.item;

import net.minecraft.block.BlockSlab;
import net.minecraft.block.PotBlockLooseSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class PotItemGrassSlab extends ItemSlab
{
    public PotItemGrassSlab()
    {
        super(Blocks.grass_slab, Blocks.grass_slab, Blocks.grass);
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer playerIn, World worldIn, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (stack.stackSize == 0)
        {
            return false;
        }
        else if (!playerIn.canPlayerEdit(pos.offset(side), side, stack))
        {
            return false;
        }
        else
        {
            Object object = this.singleSlab.getVariant(stack);
            IBlockState iblockstate = worldIn.getBlockState(pos);

            if (iblockstate.getBlock() == this.singleSlab || (iblockstate.getBlock() == Blocks.loose_slab && iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.DIRT))
            {
                BlockSlab.EnumBlockHalf blockslab$enumblockhalf = (BlockSlab.EnumBlockHalf)iblockstate.getValue(BlockSlab.HALF);

                if (side == EnumFacing.UP && blockslab$enumblockhalf == BlockSlab.EnumBlockHalf.BOTTOM)
                {
                    IBlockState iblockstate1 = Blocks.grass.getDefaultState();

                    if (worldIn.checkNoEntityCollision(iblockstate1.getBlock().getCollisionBoundingBox(worldIn, pos, iblockstate1)) && worldIn.setBlockState(pos, iblockstate1, 3))
                    {
                        worldIn.playSoundEffect((double)((float)pos.getX() + 0.5F), (double)((float)pos.getY() + 0.5F), (double)((float)pos.getZ() + 0.5F), iblockstate1.getBlock().stepSound.getPlaceSound(), (iblockstate1.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iblockstate1.getBlock().stepSound.getFrequency() * 0.8F);
                        --stack.stackSize;
                    }

                    return true;
                }
            }

            return this.tryPlace(stack, worldIn, pos.offset(side), object) ? true : super.onItemUse(stack, playerIn, worldIn, pos, side, hitX, hitY, hitZ, offHand);
        }
    }

    boolean tryPlace(ItemStack stack, World worldIn, BlockPos pos, Object variantInStack)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);

        if (iblockstate.getBlock() == this.singleSlab)
        {
            IBlockState iblockstate1 = Blocks.grass.getDefaultState();

            if (worldIn.checkNoEntityCollision(iblockstate1.getBlock().getCollisionBoundingBox(worldIn, pos, iblockstate1)) && worldIn.setBlockState(pos, iblockstate1, 3))
            {
                worldIn.playSoundEffect((double)((float)pos.getX() + 0.5F), (double)((float)pos.getY() + 0.5F), (double)((float)pos.getZ() + 0.5F), iblockstate1.getBlock().stepSound.getPlaceSound(), (iblockstate1.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iblockstate1.getBlock().stepSound.getFrequency() * 0.8F);
                --stack.stackSize;
            }

            return true;
        }

        return false;
    }

    public int getColorFromItemStack(ItemStack stack, int renderPass)
    {
        return Blocks.grass.getRenderColor(Blocks.grass.getDefaultState());
    }
}
