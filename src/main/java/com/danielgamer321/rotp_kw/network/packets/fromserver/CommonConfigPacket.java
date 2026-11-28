package com.danielgamer321.rotp_kw.network.packets.fromserver;

import com.danielgamer321.rotp_kw.RotpKraftWorkConfig;
import com.github.standobyte.jojo.network.packets.IModPacketHandler;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class CommonConfigPacket {
    private final RotpKraftWorkConfig.Common.SyncedValues values;
    
    public CommonConfigPacket(RotpKraftWorkConfig.Common.SyncedValues values) {
        this.values = values;
    }
    
    
    
    public static class Handler implements IModPacketHandler<CommonConfigPacket> {
        
        @Override
        public void encode(CommonConfigPacket msg, PacketBuffer buf) {
            msg.values.writeToBuf(buf);
        }

        @Override
        public CommonConfigPacket decode(PacketBuffer buf) {
            return new CommonConfigPacket(new RotpKraftWorkConfig.Common.SyncedValues(buf));
        }

        @Override
        public void handle(CommonConfigPacket msg, Supplier<NetworkEvent.Context> ctx) {
            msg.values.changeConfigValues();
        }

        @Override
        public Class<CommonConfigPacket> getPacketClass() {
            return CommonConfigPacket.class;
        }
    }
}
