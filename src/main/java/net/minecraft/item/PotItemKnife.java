package net.minecraft.item;

import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.PotBlockLeather;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import java.util.Set;

public class PotItemKnife extends ItemTool
{
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet(new Block[] {Blocks.tallgrass, Blocks.red_flower, Blocks.yellow_flower, Blocks.double_plant, Blocks.web, Blocks.log, Blocks.log2, Blocks.leaves, Blocks.leaves2});
    protected PotItemKnife(Item.ToolMaterial material)
    {
        super(1.0F, material, EFFECTIVE_ON, 2.5F);
    }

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

    public boolean canHarvestBlock(Block blockIn)
    {
        return this.effectiveBlocks.contains(blockIn);
    }

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return (int) (128F / (this.toolMaterial.getEfficiencyOnProperMaterial() / 2.0F));
    }

    public PotEnumEntityAction getItemEntityAction()
    {
        return PotEnumEntityAction.DISMEMBER;
    }

    public PotEnumBlockAction getItemBlockAction()
    {
        return PotEnumBlockAction.CARVE;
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
            IBlockState upperstate = worldIn.getBlockState(pos.up());
            boolean flag = false;
            flag |= block == Blocks.leather && iblockstate.getValue(PotBlockLeather.VARIANT) == PotBlockLeather.EnumType.HIDE;
            flag |= block == Blocks.planks && upperstate.getBlock() == Blocks.leather && upperstate.getValue(PotBlockLeather.VARIANT) != PotBlockLeather.EnumType.HIDE;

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
            else if (player.getInteractEntity() != null)
            {
                player.worldObj.playSoundAtEntity(player.getInteractEntity(), "mob.slime.attack", 0.4F, 0.5F + player.rand.nextFloat() * 0.25F);
            }

            if (itemInUseCount % 8 == 0)
            {
                stack.damageItem(1, player);
            }
        }
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, BlockPos pos)
    {
        this.carve(stack, playerIn, worldIn, pos);
        return stack;
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, Entity entity)
    {
        if (stack.getItem() instanceof PotItemKnife && entity instanceof EntityLivingBase && !((EntityLivingBase) entity).isEntityAlive())
        {
            playerIn.interactWith(entity, playerIn.isUsingOffhand());
        }
        return stack;
    }

    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer playerIn, EntityLivingBase target)
    {
        if (target.deathTime > 20)
        {
            target.worldObj.playSoundAtEntity(target, "mob.slime.big", 0.8F, 1.0F);
            if (target.isServerWorld())
            {
                target.setDead();
                target.dropSelfLoot(EnchantmentHelper.getLootingModifier(playerIn));
            }
            return true;
        }
        return false;
    }

    protected boolean carve(ItemStack stack, EntityPlayer player, World worldIn, BlockPos target)
    {
        IBlockState iblockstate = worldIn.getBlockState(target);
        Block block = iblockstate.getBlock();
        IBlockState upperstate = worldIn.getBlockState(target.up());
        IBlockState newState = null;

        if (block == Blocks.leather && iblockstate.getValue(PotBlockLeather.VARIANT) == PotBlockLeather.EnumType.HIDE)
        {
            newState = Blocks.leather.getDefaultState().withProperty(PotBlockLeather.VARIANT, PotBlockLeather.EnumType.LEATHER).withProperty(PotBlockLeather.FACING, iblockstate.getValue(PotBlockLeather.FACING));
        }
        else if (block == Blocks.planks && upperstate.getBlock() == Blocks.leather && upperstate.getValue(PotBlockLeather.VARIANT) != PotBlockLeather.EnumType.HIDE)
        {
            if (!worldIn.isRemote)
            {
                worldIn.setBlockToAir(target.up());
            }
            newState = Blocks.crafting_table.getDefaultState().withProperty(BlockWorkbench.VARIANT, iblockstate.getValue(BlockPlanks.VARIANT));
        }

        if (newState != null)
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
}
