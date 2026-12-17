package com.example.bladecombat.client;

import com.example.bladecombat.BladeMod;
import com.example.bladecombat.item.DaywalkerSword;
import com.example.bladecombat.network.DashPacket;
import com.example.bladecombat.network.ModNetwork;
import com.example.bladecombat.util.BloodData;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public class ClientModEvents {

    public static final KeyMapping DASH_KEY =
            new KeyMapping("key.bladecombat.dash", GLFW.GLFW_KEY_G, "key.categories.bladecombat");

    @Mod.EventBusSubscriber(modid = BladeMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBus {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(DASH_KEY);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("blood_meter", (gui, graphics, partialTick, width, height) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui) return;
                if (!(mc.player.getMainHandItem().getItem() instanceof DaywalkerSword)) return;

                int barW = 100, barH = 6;
                int x = width / 2 - barW / 2;
                int y = height - 62;
                int filled = barW * ClientBlood.value / BloodData.MAX;

                graphics.fill(x - 1, y - 1, x + barW + 1, y + barH + 1, 0xFF000000);
                graphics.fill(x, y, x + barW, y + barH, 0xFF330000);
                graphics.fill(x, y, x + filled, y + barH, 0xFFCC0000);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = BladeMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            while (DASH_KEY.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    ModNetwork.CHANNEL.sendToServer(new DashPacket());
                }
            }
        }
    }
}
