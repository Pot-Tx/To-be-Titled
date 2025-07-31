package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

import java.io.IOException;

public class PotCPacketPlayerDig implements Packet<INetHandlerPlayServer>
{
    private BlockPos position;
    private float damage;
    private EnumFacing directionFacing;

    /** Status of the digging (started, ongoing, broken). */
    private PotCPacketPlayerDig.Action status;

    public PotCPacketPlayerDig()
    {
    }

    public PotCPacketPlayerDig(PotCPacketPlayerDig.Action statusIn, BlockPos posIn, float damage, EnumFacing directionFacing)
    {
        this.status = statusIn;
        this.position = posIn;
        this.damage = damage;
        this.directionFacing = directionFacing;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.status = (PotCPacketPlayerDig.Action)buf.readEnumValue(PotCPacketPlayerDig.Action.class);
        this.position = buf.readBlockPos();
        this.damage = buf.readFloat();
        this.directionFacing = buf.readEnumValue(EnumFacing.class);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeEnumValue(this.status);
        buf.writeBlockPos(this.position);
        buf.writeFloat(this.damage);
        buf.writeEnumValue(this.directionFacing);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.processPlayerDig(this);
    }

    public BlockPos getPosition()
    {
        return this.position;
    }

    public float getDamage()
    {
        return this.damage;
    }

    public EnumFacing getDirectionFacing()
    {
        return this.directionFacing;
    }

    public PotCPacketPlayerDig.Action getStatus()
    {
        return this.status;
    }

    public static enum Action
    {
        HIT_BLOCK,
        HIT_BLOCK_CREATIVE;
    }
}
