package net.minecraft.item;

import net.minecraft.block.BlockSlab;
import net.minecraft.block.PotBlockFallingSlab;
import net.minecraft.block.PotBlockLooseSlab;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class PotItemLooseSlab extends ItemSlab
{
    public PotItemLooseSlab()
    {
        super(Blocks.loose_slab, Blocks.loose_slab, Blocks.dirt);
    }

    public boolean canPlaceBlockOnSide(World worldIn, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack)
    {
        BlockPos blockpos = pos;
        IProperty iproperty = this.singleSlab.getVariantProperty();
        Object object = this.singleSlab.getVariant(stack);
        IBlockState iblockstate = worldIn.getBlockState(pos);

        if (iblockstate.getBlock() == this.singleSlab)
        {
            boolean flag = iblockstate.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP;

            if ((side == EnumFacing.UP && !flag || side == EnumFacing.DOWN && flag) && object == iblockstate.getValue(iproperty))
            {
                return true;
            }
        }

        pos = pos.offset(side);
        IBlockState iblockstate1 = worldIn.getBlockState(pos);
        return (iblockstate1.getBlock() == this.singleSlab && object == iblockstate1.getValue(iproperty)) || iblockstate1.getBlock() == Blocks.grass_slab || super.canPlaceBlockOnSide(worldIn, blockpos, side, player, stack);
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
            PotBlockLooseSlab.EnumType object = (PotBlockLooseSlab.EnumType) this.singleSlab.getVariant(stack);
            IBlockState iblockstate = worldIn.getBlockState(pos);

            if (iblockstate.getBlock() == this.singleSlab || iblockstate.getBlock() == Blocks.grass_slab)
            {
                BlockSlab.EnumBlockHalf blockslab$enumblockhalf = (BlockSlab.EnumBlockHalf)iblockstate.getValue(BlockSlab.HALF);

                boolean canOverplace = false;
                if (iblockstate.getBlock() == this.singleSlab)
                {
                    canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == object;
                    canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.DIRT && object == PotBlockLooseSlab.EnumType.PODZOL;
                    canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.PODZOL && object == PotBlockLooseSlab.EnumType.DIRT;
                }
                else
                {
                    canOverplace = object == PotBlockLooseSlab.EnumType.DIRT || object == PotBlockLooseSlab.EnumType.PODZOL;
                }

                if (canOverplace)
                {
                    IBlockState iblockstate1 = null;

                    if (side == EnumFacing.UP && blockslab$enumblockhalf == BlockSlab.EnumBlockHalf.BOTTOM)
                    {
                        iblockstate1 = ((PotBlockFallingSlab) this.singleSlab).getFullBlock(this.singleSlab.getDefaultState().withProperty(PotBlockLooseSlab.VARIANT, object));
                    }
                    else if (side == EnumFacing.DOWN && blockslab$enumblockhalf == BlockSlab.EnumBlockHalf.TOP)
                    {
                        if (iblockstate.getBlock() == Blocks.grass_slab)
                        {
                            iblockstate1 = Blocks.grass.getDefaultState();
                        }
                    }

                    if (iblockstate1 != null)
                    {
                        if (worldIn.checkNoEntityCollision(iblockstate1.getBlock().getCollisionBoundingBox(worldIn, pos, iblockstate1)) && worldIn.setBlockState(pos, iblockstate1, 3))
                        {
                            worldIn.playSoundEffect((double) ((float) pos.getX() + 0.5F), (double) ((float) pos.getY() + 0.5F), (double) ((float) pos.getZ() + 0.5F), iblockstate1.getBlock().stepSound.getPlaceSound(), (iblockstate1.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iblockstate1.getBlock().stepSound.getFrequency() * 0.8F);
                            --stack.stackSize;
                        }

                        return true;
                    }
                }
            }

            return this.tryPlace(stack, worldIn, pos.offset(side), object) ? true : super.onItemUse(stack, playerIn, worldIn, pos, side, hitX, hitY, hitZ, offHand);
        }
    }

    boolean tryPlace(ItemStack stack, World worldIn, BlockPos pos, Object variantInStack)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);

        if (iblockstate.getBlock() == this.singleSlab || iblockstate.getBlock() == Blocks.grass_slab)
        {
            BlockSlab.EnumBlockHalf blockslab$enumblockhalf = (BlockSlab.EnumBlockHalf)iblockstate.getValue(BlockSlab.HALF);

            boolean canOverplace = false;
            if (iblockstate.getBlock() == this.singleSlab)
            {
                canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == variantInStack;
                canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.DIRT && variantInStack == PotBlockLooseSlab.EnumType.PODZOL;
                canOverplace |= iblockstate.getValue(PotBlockLooseSlab.VARIANT) == PotBlockLooseSlab.EnumType.PODZOL && variantInStack == PotBlockLooseSlab.EnumType.DIRT;
            }
            else
            {
                canOverplace = variantInStack == PotBlockLooseSlab.EnumType.DIRT || variantInStack == PotBlockLooseSlab.EnumType.PODZOL;
            }

            if (canOverplace)
            {
                IBlockState iblockstate1 = null;

                if (blockslab$enumblockhalf == BlockSlab.EnumBlockHalf.BOTTOM)
                {
                    iblockstate1 = ((PotBlockFallingSlab) this.singleSlab).getFullBlock(this.singleSlab.getDefaultState().withProperty(PotBlockLooseSlab.VARIANT, (PotBlockLooseSlab.EnumType) variantInStack));
                }
                else if (blockslab$enumblockhalf == BlockSlab.EnumBlockHalf.TOP)
                {
                    if (iblockstate.getBlock() == Blocks.grass_slab)
                    {
                        iblockstate1 = Blocks.grass.getDefaultState();
                    }
                }

                if (iblockstate1 != null)
                {
                    if (worldIn.checkNoEntityCollision(iblockstate1.getBlock().getCollisionBoundingBox(worldIn, pos, iblockstate1)) && worldIn.setBlockState(pos, iblockstate1, 3))
                    {
                        worldIn.playSoundEffect((double) ((float) pos.getX() + 0.5F), (double) ((float) pos.getY() + 0.5F), (double) ((float) pos.getZ() + 0.5F), iblockstate1.getBlock().stepSound.getPlaceSound(), (iblockstate1.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, iblockstate1.getBlock().stepSound.getFrequency() * 0.8F);
                        --stack.stackSize;
                    }

                    return true;
                }
            }
        }

        return false;
    }
}
