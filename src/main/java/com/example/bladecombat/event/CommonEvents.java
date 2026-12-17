package com.example.bladecombat.event;

import com.example.bladecombat.BladeMod;
import com.example.bladecombat.network.DashPacket;
import com.example.bladecombat.util.BloodData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = BladeMod.MODID)
public class CommonEvents {

    /** While dashing, damage every living entity the player passes through. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side.isClient()) return;
        if (!(event.player instanceof ServerPlayer p)) return;

        CompoundTag data = p.getPersistentData();
        int ticks = data.getInt(DashPacket.DASH_TICKS);
        if (ticks <= 0) return;
        data.putInt(DashPacket.DASH_TICKS, ticks - 1);

        ServerLevel level = (ServerLevel) p.level();
        AABB box = p.getBoundingBox().inflate(1.0D);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, x -> x != p && x.isAlive())) {
            if (e.hurt(p.damageSources().playerAttack(p), 6.0F)) {
                BloodData.add(p, 8);
            }
        }
        level.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.0F), 1.0F),
                p.getX(), p.getY(0.5D), p.getZ(), 6, 0.3D, 0.4D, 0.3D, 0.0D);
    }

    /** Reset the meter on death/respawn. */
    @SubscribeEvent
    public static void onClone(net.minecraftforge.event.entity.player.PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer p) {
            p.getPersistentData().putInt("blade_blood", 0);
        }
    }
}
