package net.minecraft.tileentity;

import com.google.common.collect.Sets;
import net.minecraft.block.PotBlockRedstoneCircle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ITickable;

import java.util.Set;

public class PotTileEntityImmolation extends TileEntity implements ITickable
{
    private int sideX = 0;
    private int sideZ = 0;
    private AxisAlignedBB range;
    private final Set<BlockPos> lines = Sets.<BlockPos>newHashSet();
    private int outputCount;
    private int power = 0;

    public PotTileEntityImmolation()
    {
    }

    public void readFromNBT(NBTTagCompound compound)
    {
        super.readFromNBT(compound);

        this.sideX = compound.getInteger("SideX");
        this.sideZ = compound.getInteger("SideZ");
    }

    public void writeToNBT(NBTTagCompound compound)
    {
        super.writeToNBT(compound);

        compound.setInteger("SideX", this.sideX);
        compound.setInteger("SideZ", this.sideZ);
    }

    public Packet getDescriptionPacket()
    {
        NBTTagCompound nbttagcompound = new NBTTagCompound();
        this.writeToNBT(nbttagcompound);
        return new S35PacketUpdateTileEntity(this.pos, 12, nbttagcompound);
    }

    public void update()
    {
        if (this.lines.isEmpty() || this.range == null)
        {
            this.initCircle();
            this.range = new AxisAlignedBB(this.pos.add(1, 0, 1), this.pos.add(sideX, 1, sideZ));
        }

        if (this.sideX + this.sideZ > 0)
        {
            int power = 0;

            for (EntityLivingBase entity : this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, this.range))
            {
                if (entity.isEntityAlive() && entity.isBurningFiendFire())
                {
                    power += 16;
                }
            }

            if ((power == 0) != (this.power == 0))
            {
                this.power = power;
                this.setCircleState(this.power > 0);
            }
        }
    }

    public int getOutputPower()
    {
        return this.outputCount > 0 ? Math.min(16, this.power / this.outputCount) : 16;
    }

    public void setSides(int sideX, int sideZ)
    {
        if (this.sideX == 0 || this.sideZ == 0)
        {
            this.sideX = sideX;
            this.sideZ = sideZ;
        }
    }

    private void initCircle()
    {
        BlockPos pos1 = this.pos;
        BlockPos.MutableBlockPos mutablePos= new BlockPos.MutableBlockPos();

        for (int x = 0; x < sideX; x++)
        {
            mutablePos.set(pos1.getX() + x, pos1.getY(), pos1.getZ());
            IBlockState state = this.worldObj.getBlockState(mutablePos);
            if (state.getBlock() == Blocks.redstone_wire || state.getBlock() instanceof PotBlockRedstoneCircle)
            {
                this.lines.add(new BlockPos(mutablePos));
                if (state.getBlock() == Blocks.redstone_wire)
                {
                    this.worldObj.setBlockState(mutablePos, Blocks.redstone_circle.getDefaultState().withProperty(PotBlockRedstoneCircle.DIRECTION, x == 0 ? 7 : 0));
                }
            }
        }
        pos1 = pos1.add(sideX, 0, 0);

        for (int z = 0; z < sideZ; z++)
        {
            mutablePos.set(pos1.getX(), pos1.getY(), pos1.getZ() + z);
            IBlockState state = this.worldObj.getBlockState(mutablePos);
            if (state.getBlock() == Blocks.redstone_wire || state.getBlock() instanceof PotBlockRedstoneCircle)
            {
                this.lines.add(new BlockPos(mutablePos));
                if (state.getBlock() == Blocks.redstone_wire)
                {
                    this.worldObj.setBlockState(mutablePos, Blocks.redstone_circle.getDefaultState().withProperty(PotBlockRedstoneCircle.DIRECTION, z == 0 ? 1 : 2));
                }
            }
        }
        pos1 = pos1.add(0, 0, sideZ);

        for (int x = 0; x < sideX; x++)
        {
            mutablePos.set(pos1.getX() - x, pos1.getY(), pos1.getZ());
            IBlockState state = this.worldObj.getBlockState(mutablePos);
            if (state.getBlock() == Blocks.redstone_wire || state.getBlock()  instanceof PotBlockRedstoneCircle)
            {
                this.lines.add(new BlockPos(mutablePos));
                if (state.getBlock() == Blocks.redstone_wire)
                {
                    this.worldObj.setBlockState(mutablePos, Blocks.redstone_circle.getDefaultState().withProperty(PotBlockRedstoneCircle.DIRECTION, x == 0 ? 3 : 4));
                }
            }
        }
        pos1 = pos1.add(-sideX, 0, 0);

        for (int z = 0; z < sideZ; z++)
        {
            mutablePos.set(pos1.getX(), pos1.getY(), pos1.getZ() - z);
            IBlockState state = this.worldObj.getBlockState(mutablePos);
            if (state.getBlock() == Blocks.redstone_wire || state.getBlock()  instanceof PotBlockRedstoneCircle)
            {
                this.lines.add(new BlockPos(mutablePos));
                if (state.getBlock() == Blocks.redstone_wire)
                {
                    this.worldObj.setBlockState(mutablePos, Blocks.redstone_circle.getDefaultState().withProperty(PotBlockRedstoneCircle.DIRECTION, z == 0 ? 5 : 6));
                }
            }
        }
    }

    public void updateOutputState()
    {
        this.outputCount = 0;
        for (BlockPos pos1 : this.lines)
        {
            IBlockState state = this.worldObj.getBlockState(pos1);
            if (state.getBlock() instanceof PotBlockRedstoneCircle)
            {
                if (PotBlockRedstoneCircle.isAttached(this.worldObj, pos1, state))
                {
                    ++this.outputCount;
                }
            }
            else
            {
                this.setCircleState(false);
                this.worldObj.removeTileEntity(this.pos);
                return;
            }
        }
    }

    private void setCircleState(boolean on)
    {
        PotBlockRedstoneCircle circle = on ? Blocks.lit_redstone_circle : Blocks.redstone_circle;
        for (BlockPos pos1 : this.lines)
        {
            IBlockState state = this.worldObj.getBlockState(pos1);
            if (state.getBlock() instanceof PotBlockRedstoneCircle)
            {
                int dir = state.getValue(PotBlockRedstoneCircle.DIRECTION);
                this.worldObj.setBlockState(pos1, circle.getDefaultState().withProperty(PotBlockRedstoneCircle.DIRECTION, dir));
            }
        }
    }
}
