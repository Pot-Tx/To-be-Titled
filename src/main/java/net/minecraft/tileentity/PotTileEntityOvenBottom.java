package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.PotBlockOvenBottom;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotItemWoodenStick;
import net.minecraft.item.crafting.PotCampfireRecipes;
import net.minecraft.item.crafting.PotOvenRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class PotTileEntityOvenBottom extends TileEntity implements ITickable
{
    private boolean isLit;
    private int burnTime;
    private int prevBurnTime;
    private int totalBurnTime = 0;

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.isLit = compound.getBoolean("isLit");
        this.burnTime = compound.getShort("BurnTime");
        this.totalBurnTime = compound.getShort("TotalBurnTime");
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setBoolean("isLit", this.isLit);
        compound.setShort("BurnTime", (short)this.burnTime);
        compound.setShort("TotalBurnTime", (short)this.totalBurnTime);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 9, nbttagcompound);
    }

    public void update()
    {
        boolean shouldUpdateBlock = false;

        if (this.burnTime > 0 && this.isLit)
        {
            this.prevBurnTime = this.burnTime;
            --this.burnTime;

            if (burnTime > 14500)
            {
                --this.burnTime;
            }

            if (this.worldObj.getBlockState(this.pos).getBlock().getMaterial() == Material.clay)
            {
                if (++this.totalBurnTime > 19200)
                {
                    PotBlockOvenBottom.setHardened(this.worldObj, this.pos);
                }
            }
        }
        else
        {
            Block block = this.worldObj.getBlockState(this.pos).getBlock();
            if (this.isLit && block instanceof PotBlockOvenBottom && ((PotBlockOvenBottom) block).isLit())
            {
                this.isLit = false;
                PotBlockOvenBottom.setState(false, this.worldObj, this.pos);
            }
        }

        if (getFuelLevel(burnTime) != getFuelLevel(prevBurnTime))
        {
            shouldUpdateBlock = true;
        }

        if (this.worldObj.isRemote && shouldUpdateBlock)
        {
            this.worldObj.markBlockForUpdate(this.pos);
        }
    }

    public boolean onPlayerInteract(World world, EntityPlayer player, boolean offHand)
    {
        ItemStack heldStack = player.getHeldItem(offHand);

        if (heldStack != null)
        {
            if (!this.isLit && (PotItemWoodenStick.isPlayerHoldingIgniterSet(player, offHand) || heldStack.getItem() == Item.getItemFromBlock(Blocks.torch)))
            {
                return false;
            }
            else if (PotOvenRecipes.getInstance().getBurnTime(heldStack) > 0 && this.burnTime < 19300)
            {
                int i = Math.min(heldStack.stackSize, (19300 - this.burnTime) / PotOvenRecipes.getInstance().getBurnTime(heldStack));
                if (i > 0)
                {
                    this.burnTime += PotCampfireRecipes.getInstance().getBurnTime(heldStack) * i;
                    heldStack.stackSize -= i;

                    world.markBlockForUpdate(pos);
                    return true;
                }
            }
        }

        return false;
    }

    public boolean onLit()
    {
        Block block = this.worldObj.getBlockState(this.pos).getBlock();
        if (!this.isLit && this.burnTime > 0 && block instanceof PotBlockOvenBottom && !((PotBlockOvenBottom) block).isLit())
        {
            this.isLit = true;
            PotBlockOvenBottom.setState(true, this.worldObj, this.pos);

            return true;
        }

        return false;
    }

    public int getFuelLevel()
    {
        return MathHelper.clamp_int((this.burnTime + 4700) / 4800, 0, 4);
    }

    private static int getFuelLevel(int burnTime)
    {
        return MathHelper.clamp_int((burnTime + 4700) / 4800, 0, 4);
    }
}
