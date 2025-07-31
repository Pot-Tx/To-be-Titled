package net.minecraft.network.play.client;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

import java.io.IOException;

public class PotCPacketAddExhaustion implements Packet<INetHandlerPlayServer>
{
    private float exhaustion;

    public PotCPacketAddExhaustion()
    {
    }

    public PotCPacketAddExhaustion(float exhaustion)
    {
        this.exhaustion = exhaustion;
    }

    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.exhaustion = buf.readFloat();
    }

    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeFloat(this.exhaustion);
    }

    public void processPacket(INetHandlerPlayServer handler)
    {
        handler.processExhaustionAddition(this);
    }

    public float getExhaustion()
    {
        return this.exhaustion;
    }
}
