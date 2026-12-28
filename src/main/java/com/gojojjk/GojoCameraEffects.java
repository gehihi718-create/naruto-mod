package com.gojojjk;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only camera juice (trauma shake, dynamic FOV zoom, anime speedlines, impact frames) & GUI bridge.
 */
@Mod.EventBusSubscriber(modid = GojoJJKMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GojoCameraEffects {

    private static float shakeTrauma = 0.0F;
    private static float fovOffset = 0.0F;
    private static int speedlineTicks = 0;
    private static int speedlineColor = 0x2CE8FF;
    private static int impactFrameTicks = 0;
    private static int impactColor = 0xFF1A38;

    public static void addShake(float amount) {
        if (amount <= 0.0F) {
            return;
        }
        shakeTrauma = Math.min(1.5F, Math.max(shakeTrauma, amount));
    }

    public static void addFovPulse(float delta) {
        if (Math.abs(delta) <= 0.001F) {
            return;
        }
        fovOffset = Math.max(-0.28F, Math.min(0.35F, delta));
    }

    public static void addSpeedlines(int ticks, int rgb) {
        if (ticks <= 0) {
            return;
        }
        speedlineTicks = Math.max(speedlineTicks, ticks);
        speedlineColor = rgb & 0x00FFFFFF;
    }

    public static void addImpactFrame(int ticks, int rgb) {
        if (ticks <= 0) {
            return;
        }
        impactFrameTicks = Math.max(impactFrameTicks, ticks);
        impactColor = rgb & 0x00FFFFFF;
    }

    public static void openScreen(int screenId, int arg1, int arg2) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (screenId == 1) {
            mc.setScreen(new GojoScreens.GojoMenuScreen());
        } else if (screenId == 2) {
            mc.setScreen(new GojoScreens.GojoBoonScreen(arg1, arg2));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (shakeTrauma > 0.0F) {
            shakeTrauma *= 0.80F;
            if (shakeTrauma < 0.01F) {
                shakeTrauma = 0.0F;
            }
        }
        if (Math.abs(fovOffset) > 0.0F) {
            fovOffset *= 0.82F;
            if (Math.abs(fovOffset) < 0.005F) {
                fovOffset = 0.0F;
            }
        }
        if (speedlineTicks > 0) {
            speedlineTicks--;
        }
        if (impactFrameTicks > 0) {
            impactFrameTicks--;
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (shakeTrauma <= 0.01F) {
            return;
        }
        if ((GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_NO_FLASH) != 0) {
            return;
        }
        float shake = shakeTrauma * shakeTrauma * 4.5F;
        double t = (System.nanoTime() * 1.0e-9) * 58.0;
        float pitchOff = (float) (Math.sin(t * 1.37) + Math.cos(t * 2.91) * 0.45) * shake * 0.65F;
        float yawOff = (float) (Math.cos(t * 1.73) + Math.sin(t * 3.17) * 0.45) * shake * 0.65F;
        float rollOff = (float) (Math.sin(t * 2.29)) * shake * 0.50F;
        event.setPitch(event.getPitch() + pitchOff);
        event.setYaw(event.getYaw() + yawOff);
        event.setRoll(event.getRoll() + rollOff);
    }

    @SubscribeEvent
    public static void onComputeFov(ComputeFovModifierEvent event) {
        if (Math.abs(fovOffset) <= 0.005F) {
            return;
        }
        event.setNewFovModifier(Math.max(0.55F, Math.min(1.45F, event.getNewFovModifier() + fovOffset)));
    }

    public static void renderSpeedlines(GuiGraphics g, int w, int h) {
        if ((GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_NO_FLASH) != 0) {
            return;
        }
        // High-contrast 2-tick anime comic impact frame
        if (impactFrameTicks > 0) {
            boolean whiteFrame = (impactFrameTicks % 2 == 0);
            int bg = whiteFrame ? 0x6606030C : 0x55FFFFFF;
            int border = (0xE6 << 24) | (whiteFrame ? impactColor : 0x050209);
            g.fill(0, 0, w, h, bg);
            int bw = Math.max(8, w / 64);
            g.fill(0, 0, w, bw, border);
            g.fill(0, h - bw, w, h, border);
            g.fill(0, 0, bw, h, border);
            g.fill(w - bw, 0, w, h, border);
        }

        boolean clashing = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_BEAM_CLASH) != 0;
        if (speedlineTicks <= 0 && !clashing) {
            return;
        }
        long frame = System.currentTimeMillis() / 42L;
        int alpha = clashing ? 120 : Math.min(140, speedlineTicks * 12);
        int rgb = clashing ? (((frame & 1L) == 0L) ? 0xB83BFF : 0xFF2842) : speedlineColor;
        int col = (alpha << 24) | rgb;
        int white = (Math.min(220, alpha + 45) << 24) | 0xFFFFFF;
        int cx = w / 2;
        int cy = h / 2;
        int count = 24;

        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0 * i) / count + ((frame * 37 + i * 19) % 100) * 0.0022;
            float rIn = 0.34F + (((i * 29 + frame * 13) % 10) * 0.015F);
            float cos = (float) Math.cos(ang);
            float sin = (float) Math.sin(ang);
            float reach = Math.max(w, h) * 0.62F;
            int sx = cx + Math.round(cos * w * rIn * 0.62F);
            int sy = cy + Math.round(sin * h * rIn * 0.68F);
            int ex = cx + Math.round(cos * reach);
            int ey = cy + Math.round(sin * reach);
            int steps = 4;
            for (int s = 0; s < steps; s++) {
                float u = s / (float) steps;
                int px = sx + Math.round((ex - sx) * u);
                int py = sy + Math.round((ey - sy) * u);
                int thick = 1 + (s >= 2 ? 1 : 0);
                g.fill(px - thick, py - thick, px + thick + 1, py + thick + 1, (s == steps - 1) ? white : col);
            }
        }
    }
}
