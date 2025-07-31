package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemHoe extends Item
{
    protected Item.ToolMaterial theToolMaterial;

    public ItemHoe(Item.ToolMaterial material)
    {
        this.theToolMaterial = material;
        this.maxStackSize = 1;
        this.setMaxDamage(material.getMaxUses());
        this.setCreativeTab(CreativeTabs.tabTools);

        this.attackSpeed = 1.6F;
    }

    @SuppressWarnings("incomplete-switch")

    /**
     * Called when a Block is right-clicked with this Item
     */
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
            boolean flag = block == Blocks.grass || block == Blocks.dirt;
            if (flag && side == EnumFacing.UP && worldIn.getBlockState(pos.up()).getBlock().getMaterial() == Material.air)
            {
                playerIn.setItemInUse(stack, this.getMaxItemUseDuration(stack), offHand);
                return true;
            }
            return false;
        }
    }

    protected boolean useHoe(ItemStack stack, EntityPlayer player, World worldIn, BlockPos target, IBlockState newState)
    {
        worldIn.playSoundEffect((double)((float)target.getX() + 0.5F), (double)((float)target.getY() + 0.5F), (double)((float)target.getZ() + 0.5F), newState.getBlock().stepSound.getStepSound(), (newState.getBlock().stepSound.getVolume() + 1.0F) / 2.0F, newState.getBlock().stepSound.getFrequency() * 0.8F);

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

    /**
     * Returns True is the item is renderer in full 3D when hold.
     */
    public boolean isFull3D()
    {
        return true;
    }

    /**
     * Returns the name of the material this tool is made from as it is declared in EnumToolMaterial (meaning diamond
     * would return "EMERALD")
     */
    public String getMaterialName()
    {
        return this.theToolMaterial.toString();
    }

    /** New: For hoe actions. */
    public PotEnumBlockAction getItemBlockAction()
    {
        return PotEnumBlockAction.HOE;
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

    public int getMaxItemUseDuration(ItemStack stack)
    {
        return 50 - (int) this.theToolMaterial.getEfficiencyOnProperMaterial();
    }

    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityPlayer playerIn, BlockPos pos)
    {
        IBlockState iblockstate = worldIn.getBlockState(pos);
        Block block = iblockstate.getBlock();
        if (block == Blocks.grass)
        {
            this.useHoe(stack, playerIn, worldIn, pos, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT));
        }
        if (block == Blocks.dirt)
        {
            switch (iblockstate.getValue(BlockDirt.VARIANT))
            {
                case DIRT:
                    this.useHoe(stack, playerIn, worldIn, pos, Blocks.farmland.getDefaultState());
                    break;
                case COARSE_DIRT:
                    this.useHoe(stack, playerIn, worldIn, pos, Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT));
            }
        }
        return stack;
    }

    public float getLength()
    {
        return 3.5F;
    }

    public PotEnumDamageType getDamageType()
    {
        return PotEnumDamageType.DAMAGE;
    }
}
