package net.minecraft.network.play.server;

import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

import java.io.IOException;

public class S06PacketUpdateHealth implements Packet<INetHandlerPlayClient>
{
    private float health;
    private float foodLevel;
    private float saturationLevel;
    private float exhaustionLevel;

    public S06PacketUpdateHealth()
    {
    }

    public S06PacketUpdateHealth(float healthIn, float foodLevelIn, float saturationIn, float exhaustionLevel)
    {
        this.health = healthIn;
        this.foodLevel = foodLevelIn;
        this.saturationLevel = saturationIn;
        this.exhaustionLevel = exhaustionLevel;
    }

    /**
     * Reads the raw packet data from the data stream.
     */
    public void readPacketData(PacketBuffer buf) throws IOException
    {
        this.health = buf.readFloat();
        this.foodLevel = buf.readFloat();
        this.saturationLevel = buf.readFloat();
        this.exhaustionLevel = buf.readFloat();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    public void writePacketData(PacketBuffer buf) throws IOException
    {
        buf.writeFloat(this.health);
        buf.writeFloat(this.foodLevel);
        buf.writeFloat(this.saturationLevel);
        buf.writeFloat(this.exhaustionLevel);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void processPacket(INetHandlerPlayClient handler)
    {
        handler.handleUpdateHealth(this);
    }

    public float getHealth()
    {
        return this.health;
    }

    public float getFoodLevel()
    {
        return this.foodLevel;
    }

    public float getSaturationLevel()
    {
        return this.saturationLevel;
    }

    public float getExhaustionLevel()
    {
        return this.exhaustionLevel;
    }
}
