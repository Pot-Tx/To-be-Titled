package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;

import java.io.IOException;

public class PotCPacketPlayerBlockInteraction implements Packet<INetHandlerPlayServer>
{
    private BlockPos position;
    private PotCPacketPlayerBlockInteraction.Status status;

    public PotCPacketPlayerBlockInteraction()
    {
    }

    public PotCPacketPlayerBlockInteraction(BlockPos position, PotCPacketPlayerBlockInteraction.Status status)
    {
        this.position = position;
        this.status = status;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.position = buf.readBlockPos();
        this.status = buf.readEnumValue(PotCPacketPlayerBlockInteraction.Status.class);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeBlockPos(this.position);
        buf.writeEnumValue(this.status);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.processPlayerBlockInteraction(this);
    }

    public BlockPos getPosition()
    {
        return this.position;
    }

    public PotCPacketPlayerBlockInteraction.Status getStatus()
    {
        return this.status;
    }

    public static enum Status
    {
        START,
        ABORT;
    }
}
