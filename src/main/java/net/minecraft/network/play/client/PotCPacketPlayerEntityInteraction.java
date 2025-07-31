package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

import java.io.IOException;

public class PotCPacketPlayerEntityInteraction implements Packet<INetHandlerPlayServer>
{
    private int entityId;
    private PotCPacketPlayerEntityInteraction.Status status;

    public PotCPacketPlayerEntityInteraction()
    {
    }

    public PotCPacketPlayerEntityInteraction(int entityId, PotCPacketPlayerEntityInteraction.Status status)
    {
        this.entityId = entityId;
        this.status = status;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.entityId = buf.readInt();
        this.status = buf.readEnumValue(PotCPacketPlayerEntityInteraction.Status.class);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeInt(this.entityId);
        buf.writeEnumValue(this.status);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.processPlayerEntityInteraction(this);
    }

    public int getEntityId()
    {
        return this.entityId;
    }

    public PotCPacketPlayerEntityInteraction.Status getStatus()
    {
        return this.status;
    }

    public static enum Status
    {
        START,
        ABORT,
        ANNOY;
    }
}
