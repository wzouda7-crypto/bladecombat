package com.example.bladecombat.item;

import com.example.bladecombat.util.BloodData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import org.joml.Vector3f;

public class DaywalkerSword extends SwordItem {
    private static final String COMBO = "blade_combo";
    private static final String COMBO_TIME = "blade_combo_time";
    private static final int COMBO_WINDOW = 25; // ticks allowed between hits

    public DaywalkerSword(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && attacker instanceof ServerPlayer player) {
            CompoundTag data = player.getPersistentData();
            long now = player.level().getGameTime();
            int combo = data.getInt(COMBO);
            if (now - data.getLong(COMBO_TIME) > COMBO_WINDOW) combo = 0;
            combo++;

            ServerLevel level = (ServerLevel) player.level();
            DustParticleOptions blood = new DustParticleOptions(new Vector3f(0.7F, 0.0F, 0.0F), 1.2F);

            if (combo >= 3) {
                combo = 0;
                // Finisher: extra damage + strong knockback
                target.invulnerableTime = 0;
                target.hurt(player.damageSources().playerAttack(player), 4.0F);
                target.knockback(1.2D, player.getX() - target.getX(), player.getZ() - target.getZ());
                level.sendParticles(blood, target.getX(), target.getY(0.5D), target.getZ(),
                        25, 0.3D, 0.4D, 0.3D, 0.05D);
                level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG,
                        SoundSource.PLAYERS, 1.0F, 0.8F);
                BloodData.add(player, 15);
            } else {
                level.sendParticles(blood, target.getX(), target.getY(0.5D), target.getZ(),
                        8, 0.2D, 0.3D, 0.2D, 0.02D);
                BloodData.add(player, 6);
            }

            data.putInt(COMBO, combo);
            data.putLong(COMBO_TIME, now);
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
