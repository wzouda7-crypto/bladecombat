package com.example.bladecombat.network;

import com.example.bladecombat.client.ClientBlood;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client: current blood meter value for the HUD. */
public class BloodSyncPacket {
    private final int value;

    public BloodSyncPacket(int value) {
        this.value = value;
    }

    public static void encode(BloodSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.value);
    }

    public static BloodSyncPacket decode(FriendlyByteBuf buf) {
        return new BloodSyncPacket(buf.readInt());
    }

    public static void handle(BloodSyncPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientBlood.value = msg.value));
        ctx.setPacketHandled(true);
    }
}
