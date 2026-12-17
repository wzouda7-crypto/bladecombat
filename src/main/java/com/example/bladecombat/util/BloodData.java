package com.example.bladecombat.util;

import com.example.bladecombat.network.BloodSyncPacket;
import com.example.bladecombat.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/** Blood meter stored in the player's persistent data (server side), synced to the client for the HUD. */
public final class BloodData {
    public static final int MAX = 100;
    private static final String KEY = "blade_blood";

    private BloodData() {}

    public static int get(Player p) {
        return p.getPersistentData().getInt(KEY);
    }

    public static void set(ServerPlayer p, int value) {
        value = Mth.clamp(value, 0, MAX);
        p.getPersistentData().putInt(KEY, value);
        final int v = value;
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new BloodSyncPacket(v));
    }

    public static void add(ServerPlayer p, int amount) {
        set(p, get(p) + amount);
    }
}
