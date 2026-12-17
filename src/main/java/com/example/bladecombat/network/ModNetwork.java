package com.example.bladecombat.network;

import com.example.bladecombat.BladeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BladeMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, DashPacket.class,
                DashPacket::encode, DashPacket::decode, DashPacket::handle);
        CHANNEL.registerMessage(id++, BloodSyncPacket.class,
                BloodSyncPacket::encode, BloodSyncPacket::decode, BloodSyncPacket::handle);
    }
}
