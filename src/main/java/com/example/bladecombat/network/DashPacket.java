package com.example.bladecombat.network;

import com.example.bladecombat.item.DaywalkerSword;
import com.example.bladecombat.item.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> Server: the player pressed the dash key. */
public class DashPacket {
    public static final String DASH_TICKS = "blade_dash";
    private static final int COOLDOWN = 60;

    public DashPacket() {}

    public static void encode(DashPacket msg, FriendlyByteBuf buf) {}

    public static DashPacket decode(FriendlyByteBuf buf) {
        return new DashPacket();
    }

    public static void handle(DashPacket msg, Supplier<NetworkEvent.Context> ctxSup) {
        NetworkEvent.Context ctx = ctxSup.get();
        ctx.enqueueWork(() -> {
            ServerPlayer p = ctx.getSender();
            if (p == null) return;
            if (!(p.getMainHandItem().getItem() instanceof DaywalkerSword)) return;
            if (p.getCooldowns().isOnCooldown(ModItems.DAYWALKER_SWORD.get())) return;

            Vec3 look = p.getLookAngle();
            Vec3 dir = new Vec3(look.x, 0, look.z);
            if (dir.lengthSqr() < 1.0E-4) return;
            dir = dir.normalize();

            p.setDeltaMovement(dir.x * 2.0D, 0.1D, dir.z * 2.0D);
            p.hurtMarked = true; // force velocity sync to client
            p.getPersistentData().putInt(DASH_TICKS, 8);
            p.getCooldowns().addCooldown(ModItems.DAYWALKER_SWORD.get(), COOLDOWN);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 1.0F, 1.2F);
        });
        ctx.setPacketHandled(true);
    }
}
