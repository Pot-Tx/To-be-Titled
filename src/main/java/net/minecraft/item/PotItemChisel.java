package net.minecraft.item;

import com.google.common.collect.Sets;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Set;

public class PotItemChisel extends ItemTool
{
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet(new Block[] {Blocks.coal_ore, Blocks.cobblestone, Blocks.diamond_ore, Blocks.double_stone_slab, Blocks.gold_ore, Blocks.ice, Blocks.iron_ore, Blocks.lapis_ore, Blocks.lit_redstone_ore, Blocks.mossy_cobblestone, Blocks.netherrack, Blocks.packed_ice, Blocks.redstone_ore, Blocks.sandstone, Blocks.red_sandstone, Blocks.stone, Blocks.stone_slab, Blocks.copper_ore, Blocks.copper_block, Blocks.cobblestone_slab, Blocks.cobbled_coal_ore, Blocks.cobbled_copper_ore, Blocks.cobbled_redstone_ore, Blocks.cobbled_iron_ore, Blocks.cobbled_lapis_ore, Blocks.cobbled_diamond_ore, Blocks.cobbled_gold_ore, Blocks.cobbled_emerald_ore, Blocks.lit_cobbled_redstone_ore});

    protected PotItemChisel(Item.ToolMaterial material)
    {
        super(1.0F, material, EFFECTIVE_ON, 2.5F);
    }

    public boolean canHarvestBlock(Block blockIn)
    {
        if (blockIn instanceof PotBlockCobbledOre)
        {
            return this.toolMaterial.getHarvestLevel() >= ((PotBlockCobbledOre) blockIn).getOreType().getHarvestLevel();
        }
        else
        {
            return super.canHarvestBlock(blockIn);
        }
    }

    public float getStrVsBlock(ItemStack stack, Block state)
    {
        if (this.effectiveBlocks.contains(state))
        {
            if (state instanceof PotBlockCobbledOre && !this.canHarvestBlock(state))
            {
                return 1.0F;
            }
            else
            {
                return this.efficiencyOnProperMaterial * 2.0F;
            }
        }
        else if (state.getMaterial() == Material.rock || state.getMaterial() == Material.wood)
        {
            return this.efficiencyOnProperMaterial * 2.0F;
        }
        return 1.0F;
    }

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 256 - (int) (this.toolMaterial.getEfficiencyOnProperMaterial() * 64F);
    }

    public PotEnumBlockAction getItemBlockAction()
    {
        return PotEnumBlockAction.CHISEL;
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer playerIn, World worldIn, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, boolean offHand)
    {
        if (!playerIn.canPlayerEdit(pos.offset(side), side, stack))
        {
            return false;
        }
        else
        {
            IBlockState iblockstate = worldIn.getBlockState(pos);
            Block block = iblockstate.getBlock();
            boolean flag = false;
            flag |= block == Blocks.stone;

            if (flag)
            {
                playerIn.setItemInUse(stack, this.getMaxItemUseDuration(stack), offHand);
                return true;
            }
            return false;
        }
    }

    public void updateItemUse(EntityPlayer player, ItemStack stack, int itemInUseCount)
    {
        player.addExhaustion(0.005F);

        if (itemInUseCount % 4 == 0)
        {
            if (player.isUsingOffhand())
            {
                player.swingItemInteractOffhand();
            }
            else
            {
                player.swingItemInteract();
            }

            if (player.getInteractBlockPos() != null)
            {
                BlockPos pos = player.getInteractBlockPos();
                IBlockState state = player.worldObj.getBlockState(pos);
                player.worldObj.playSoundEffect((double) ((float) pos.getX() + 0.5F), (double) ((float) pos.getY() + 0.5F), (double) ((float) pos.getZ() + 0.5F), state.getBlock().stepSound.getStepSound(), (state.getBlock().stepSound.getVolume() + 1.0F) / 8.0F, state.getBlock().stepSound.getFrequency() * 0.8F);
            }

            if (itemInUseCount % 8 == 0)
            {
                stack.damageItem(1, player);
            }
        }
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, BlockPos pos)
    {
        this.chisel(stack, playerIn, worldIn, pos);
        return stack;
    }

    protected boolean chisel(ItemStack stack, EntityPlayer player, World worldIn, BlockPos target)
    {
        IBlockState iblockstate = worldIn.getBlockState(target);
        Block block = iblockstate.getBlock();
        IBlockState newState = iblockstate;

        if (block == Blocks.stone)
        {
            newState = BlockStone.getSmoothenedState(iblockstate);
            if (newState.getBlock() == Blocks.stone_anvil)
            {
                EnumFacing enumfacing = player.getHorizontalFacing().rotateY();
                newState = newState.withProperty(PotBlockStoneAnvil.FACING, enumfacing);
            }
        }

        if (!newState.equals(iblockstate))
        {
            worldIn.playSoundEffect((double) ((float) target.getX() + 0.5F), (double) ((float) target.getY() + 0.5F), (double) ((float) target.getZ() + 0.5F), newState.getBlock().stepSound.getStepSound(), (newState.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, newState.getBlock().stepSound.getFrequency() * 0.8F);

            if (worldIn.isRemote)
            {
                return true;
            }
            else
            {
                worldIn.setBlockState(target, newState);
                return true;
            }
        }
        return false;
    }

    public float getLength()
    {
        return 3.0F;
    }
}
