package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

import java.io.IOException;

public class C0APacketAnimation implements Packet<INetHandlerPlayServer>
{
    private C0APacketAnimation.Status status;

    private boolean offHand;

    public C0APacketAnimation()
    {
    }

    public C0APacketAnimation(Status status, boolean offHand)
    {
        this.status = status;
        this.offHand = offHand;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.status = buf.readEnumValue(C0APacketAnimation.Status.class);
        this.offHand = buf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeEnumValue(this.status);
        buf.writeBoolean(this.offHand);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.handleAnimation(this);
    }

    public C0APacketAnimation.Status getStatus()
    {
        return this.status;
    }

    public boolean isOffhand()
    {
        return this.offHand;
    }

    public static enum Status
    {
        HIT,
        INTERACT;
    }
}
