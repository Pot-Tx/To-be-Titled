package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

import java.io.IOException;

public class C09PacketHeldItemChange implements Packet<INetHandlerPlayServer>
{
    private int slotId;
    private boolean usingOffhand;

    public C09PacketHeldItemChange()
    {
    }

    public C09PacketHeldItemChange(int slotId, boolean usingOffhand)
    {
        this.slotId = slotId;
        this.usingOffhand = usingOffhand;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.slotId = buf.readShort();
        this.usingOffhand = buf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeShort(this.slotId);
        buf.writeBoolean(this.usingOffhand);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.processHeldItemChange(this);
    }

    public int getSlotId()
    {
        return this.slotId;
    }

    public boolean isUsingOffhand()
    {
        return this.usingOffhand;
    }
}
