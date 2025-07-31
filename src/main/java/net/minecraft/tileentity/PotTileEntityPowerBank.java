package net.minecraft.tileentity;

import com.google.common.collect.Sets;
import net.minecraft.block.PotBlockPowerBank;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.PotCircuitUtils;

import java.util.List;
import java.util.Set;

public class PotTileEntityPowerBank extends TileEntity
{
    private int maxPower = 1024;
    private int power = 0;

    public PotTileEntityPowerBank()
    {
    }

    public PotTileEntityPowerBank(int maxPower)
    {
        this.maxPower = maxPower;
    }

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.maxPower = compound.getInteger("MaxPower");
        this.power = compound.getInteger("Power");
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setInteger("MaxPower", this.maxPower);
        compound.setInteger("Power", this.power);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 11, nbttagcompound);
    }

    public void storeInGroup(int amount)
    {
        Set<BlockPos> group = PotCircuitUtils.getPowerBankGroupFrom(this.worldObj, this.pos, Sets.<BlockPos>newHashSet());
        List<PotTileEntityPowerBank> nonFullBanks = PotCircuitUtils.getNonFullBanksFromGroup(this.worldObj, group);

        if (!nonFullBanks.isEmpty())
        {
            while (amount > 0)
            {
                PotTileEntityPowerBank bankToFill = nonFullBanks.get(this.worldObj.rand.nextInt(nonFullBanks.size()));
                amount = bankToFill.store(amount);
                ((PotBlockPowerBank) bankToFill.worldObj.getBlockState(bankToFill.pos).getBlock()).updateState(bankToFill.worldObj, bankToFill.pos);
                nonFullBanks.remove(bankToFill);
            }
        }
    }

    public void extractInGroup(int amount)
    {
        Set<BlockPos> group = PotCircuitUtils.getPowerBankGroupFrom(this.worldObj, this.pos, Sets.<BlockPos>newHashSet());
        List<PotTileEntityPowerBank> nonEmptyBanks = PotCircuitUtils.getNonEmptyBanksFromGroup(this.worldObj, group);

        if (!nonEmptyBanks.isEmpty())
        {
            while (amount > 0)
            {
                PotTileEntityPowerBank bankToRob = nonEmptyBanks.get(this.worldObj.rand.nextInt(nonEmptyBanks.size()));
                amount = bankToRob.extract(amount);
                ((PotBlockPowerBank) bankToRob.worldObj.getBlockState(bankToRob.pos).getBlock()).updateState(bankToRob.worldObj, bankToRob.pos);
                nonEmptyBanks.remove(bankToRob);
            }
        }
    }

    private int store(int amount)
    {
        this.power += amount;
        if (this.power > this.maxPower)
        {
            int remainder = this.power - this.maxPower;
            this.power = this.maxPower;
            return remainder;
        }
        return 0;
    }

    private int extract(int amount)
    {
        this.power -= amount;
        if (this.power < 0)
        {
            int remainder = -this.power;
            this.power = 0;
            return remainder;
        }
        return 0;
    }

    public int getPower()
    {
        return this.power;
    }

    public int getMaxPower()
    {
        return this.maxPower;
    }
}
