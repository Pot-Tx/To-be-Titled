package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockOvenBottom;
import net.minecraft.block.PotBlockOvenTop;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.PotCampfireRecipes;
import net.minecraft.item.crafting.PotOvenRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;

public class PotTileEntityOvenTop extends TileEntity implements ITickable
{
    private ItemStack cookedStack;
    private int cookTime;
    private int neededCookTime;
    private int totalBurnTime = 0;

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.cookTime = compound.getShort("CookTime");
        this.totalBurnTime = compound.getShort("TotalBurnTime");

        NBTTagCompound itemCompound = (NBTTagCompound) compound.getTag("Item");
        this.cookedStack = ItemStack.loadItemStackFromNBT(itemCompound);

        this.neededCookTime = this.cookedStack == null ? 0 : PotCampfireRecipes.getInstance().getCookTime(this.cookedStack);
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setShort("CookTime", (short)this.cookTime);
        compound.setShort("TotalBurnTime", (short)this.totalBurnTime);

        NBTTagCompound itemCompound = new NBTTagCompound();
        if (this.cookedStack != null)
        {
            this.cookedStack.writeToNBT(itemCompound);
        }
        compound.setTag("Item", itemCompound);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 8, nbttagcompound);
    }

    public void update()
    {
        Block bottomBlock = this.worldObj.getBlockState(this.pos.down()).getBlock();

        if (bottomBlock instanceof PotBlockOvenBottom && ((PotBlockOvenBottom) bottomBlock).isLit())
        {
            int i = bottomBlock.getMaterial() == Material.clay ? 1 : 2;
            for (EnumFacing side : EnumFacing.Plane.HORIZONTAL.facings())
            {
                bottomBlock = this.worldObj.getBlockState(this.pos.down().offset(side)).getBlock();
                if (bottomBlock instanceof PotBlockOvenBottom && ((PotBlockOvenBottom) bottomBlock).isLit())
                {
                    ++i;
                }
            }

            if (this.isCooking())
            {
                this.cookTime += i;

                if (this.cookTime > neededCookTime)
                {
                    this.cookItem();
                    this.cookTime = 0;
                    this.neededCookTime = PotOvenRecipes.getInstance().getCookTime(this.cookedStack);
                }
            }

            if (++this.totalBurnTime > 19200)
            {
                PotBlockOvenTop.setHardened(this.worldObj, this.pos);
            }
        }
    }

    public boolean isCooking()
    {
        return this.cookedStack != null && PotOvenRecipes.getInstance().getCookedStack(this.cookedStack) != null;
    }

    public void cookItem()
    {
        this.cookedStack = PotOvenRecipes.getInstance().getCookedStack(this.cookedStack);
    }

    public ItemStack getCookedStack()
    {
        return this.cookedStack;
    }

    public boolean onPlayerInteract(World world, EntityPlayer player, EnumFacing side, boolean offHand)
    {
        ItemStack heldStack = player.getHeldItem(offHand);

        if (heldStack != null)
        {
            if (this.cookedStack == null && PotOvenRecipes.getInstance().getCookedStack(heldStack) != null)
            {
                this.cookedStack = new ItemStack(heldStack.getItem(), 1, heldStack.getMetadata());
                this.neededCookTime = PotOvenRecipes.getInstance().getCookTime(heldStack);
                --heldStack.stackSize;

                return true;
            }
        }

        if (this.cookedStack != null)
        {
            double dx = side == EnumFacing.EAST ? 0.4D : (side == EnumFacing.WEST ? -0.4D : 0.0D);
            double dz = side == EnumFacing.SOUTH ? 0.4D : (side == EnumFacing.NORTH ? -0.4D : 0.0D);
            if (!world.isRemote)
            {
                EntityItem entityitem = new EntityItem(world, pos.getX() + 0.5D + dx, pos.getY() + 0.25D, pos.getZ() + 0.5D + dz, this.cookedStack);
                entityitem.motionX += dx * 0.25D;
                entityitem.motionZ += dz * 0.25D;
                world.spawnEntityInWorld(entityitem);
            }
            this.cookedStack = null;

            return true;
        }

        return false;
    }
}
