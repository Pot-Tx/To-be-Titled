package net.minecraft.tileentity;

import net.minecraft.block.PotBlockTorch;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.ITickable;

public class PotTileEntityTorch extends TileEntity implements ITickable
{
    private int burnTime = 24000;

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.burnTime = compound.getInteger("burnTime");
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setInteger("burnTime", this.burnTime);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 10, nbttagcompound);
    }

    public void setBurnTime(int burnTime)
    {
        this.burnTime = burnTime;
    }

    public int getBurnTime()
    {
        return burnTime;
    }

    public void update()
    {
        if (this.worldObj.isRainingAt(this.pos))
        {
            this.burnTime -= 7;
        }

        if (--this.burnTime <= 0)
        {
            PotBlockTorch.setState(false, this.worldObj, this.pos);
            this.worldObj.removeTileEntity(this.pos);
        }
    }
}
