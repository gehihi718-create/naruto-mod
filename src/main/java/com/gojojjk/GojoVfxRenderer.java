package com.gojojjk;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Real 3D OpenGL additive-blended Anime VFX renderer (Client-side, 0% server lag).
 */
@Mod.EventBusSubscriber(modid = GojoJJKMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class GojoVfxRenderer {

    public static final int VFX_SPHERE = 1;
    public static final int VFX_RING = 2;
    public static final int VFX_BEAM = 3;
    public static final int VFX_LIGHTNING = 4;
    public static final int VFX_SLASH = 5;
    public static final int VFX_DOME = 6;
    public static final int VFX_WHEEL = 7;

    private static final int MAX_ACTIVE_VFX = 48;
    private static final List<ClientVfx> EFFECTS = new CopyOnWriteArrayList<>();

    public static void addEffect(int kind, double x, double y, double z,
                                 double x2, double y2, double z2,
                                 float radius, float endRadius,
                                 int colorRgb, int coreRgb, int durationTicks) {
        if (EFFECTS.size() >= MAX_ACTIVE_VFX) {
            EFFECTS.remove(0);
        }
        EFFECTS.add(new ClientVfx(kind, x, y, z, x2, y2, z2, radius, endRadius,
                colorRgb, coreRgb, Math.max(2, durationTicks)));
    }

    public static void clearAll() {
        EFFECTS.clear();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            EFFECTS.clear();
            return;
        }
        for (ClientVfx fx : EFFECTS) {
            fx.age++;
            if (fx.age >= fx.duration) {
                EFFECTS.remove(fx);
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        int flags = GojoJJKMod.ClientHudState.flags;
        boolean hasPlayerAura = (flags & (GojoJJKMod.FLAG_INFINITY | GojoJJKMod.FLAG_HONORED_ONE
                | GojoJJKMod.FLAG_WHEEL_EQUIPPED | GojoJJKMod.FLAG_SIMPLE_DOMAIN
                | GojoJJKMod.FLAG_FALLING_BLOSSOM)) != 0;
        if (EFFECTS.isEmpty() && !hasPlayerAura) {
            return;
        }

        float partialTick = event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        float time = (mc.level.getGameTime() + partialTick);

        poseStack.pushPose();
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = poseStack.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        try {
            // 1. Zero-packet persistent 3D auras around the local player
            if (hasPlayerAura) {
                Vec3 pPos = mc.player.getPosition(partialTick);
                renderPlayerAuras(buf, mat, pPos, flags, time);
            }

            // 2. Network-driven 3D Anime VFX
            for (ClientVfx fx : EFFECTS) {
                float t = Math.min(1.0F, (fx.age + partialTick) / fx.duration);
                float fade = (1.0F - t);
                switch (fx.kind) {
                    case VFX_SPHERE -> renderEnergySphere(buf, mat, fx, t, fade, time, partialTick);
                    case VFX_RING -> renderShockRing(buf, mat, fx, t, fade);
                    case VFX_BEAM -> renderBeam(buf, mat, fx, fade);
                    case VFX_LIGHTNING -> renderLightning(buf, mat, fx, fade);
                    case VFX_SLASH -> renderSlashArc(buf, mat, fx, t, fade);
                    case VFX_DOME -> renderDomainDome(buf, mat, fx, t, time);
                    case VFX_WHEEL -> renderDharmaWheel(buf, mat, fx.x, fx.y, fx.z, fx.radius, time * 0.08F, fx.colorRgb, 0.92F * fade);
                    default -> { }
                }
            }

            tess.end();
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            poseStack.popPose();
        }
    }

    private static void renderPlayerAuras(BufferBuilder buf, Matrix4f mat, Vec3 p, int flags, float time) {
        if ((flags & GojoJJKMod.FLAG_INFINITY) != 0) {
            float cy = (float) p.y + 1.0F;
            drawSphereShell(buf, mat, (float) p.x, cy, (float) p.z, 1.38F, 12, 8, 0x22D8FF, 0.07F);
            drawTiltedRing(buf, mat, (float) p.x, cy, (float) p.z, 1.48F, 0.045F, 24,
                    0.55F, time * 0.07F, 0x45EEFF, 0.58F);
            drawTiltedRing(buf, mat, (float) p.x, cy, (float) p.z, 1.56F, 0.04F, 24,
                    -0.65F, -time * 0.055F, 0xB8F8FF, 0.44F);
        }
        if ((flags & GojoJJKMod.FLAG_HONORED_ONE) != 0) {
            drawFlatRing(buf, mat, (float) p.x, (float) p.y + 2.38F, (float) p.z,
                    0.68F, 0.84F, 20, 0xFFD84D, 0.82F);
            drawFlatRing(buf, mat, (float) p.x, (float) p.y + 0.12F, (float) p.z,
                    1.2F + (float) Math.sin(time * 0.15F) * 0.15F, 1.55F, 24, 0xFFE577, 0.35F);
            // Two rising heavenly light ribbons
            for (int i = 0; i < 2; i++) {
                float a = time * 0.12F + i * (float) Math.PI;
                float rx = (float) (p.x + Math.cos(a) * 1.15);
                float rz = (float) (p.z + Math.sin(a) * 1.15);
                drawBeamSegment(buf, mat, rx, (float) p.y, rz, rx, (float) p.y + 2.4F, rz, 0.06F, i == 0 ? 0xFFD84D : 0x35EEFF, 0.55F);
            }
        }
        if ((flags & GojoJJKMod.FLAG_WHEEL_EQUIPPED) != 0) {
            renderDharmaWheel(buf, mat, p.x, p.y + 2.52, p.z, 0.88F, time * 0.07F, 0xFFD54F, 0.88F);
        }
        if ((flags & GojoJJKMod.FLAG_SIMPLE_DOMAIN) != 0) {
            float gy = (float) p.y + 0.08F;
            drawFlatRing(buf, mat, (float) p.x, gy, (float) p.z, 4.35F, 4.65F, 32, 0x3CE8FF, 0.72F);
            drawFlatRing(buf, mat, (float) p.x, gy, (float) p.z, 3.85F, 3.96F, 28, 0xB8F8FF, 0.45F);
            // Rotating inner square ritual frame
            float r = 3.1F;
            float rot = time * 0.025F;
            for (int i = 0; i < 4; i++) {
                float a0 = rot + i * (float) (Math.PI * 0.5);
                float a1 = rot + (i + 1) * (float) (Math.PI * 0.5);
                drawBeamSegment(buf, mat,
                        (float) (p.x + Math.cos(a0) * r), gy, (float) (p.z + Math.sin(a0) * r),
                        (float) (p.x + Math.cos(a1) * r), gy, (float) (p.z + Math.sin(a1) * r),
                        0.06F, 0x6EF0FF, 0.55F);
            }
        }
        if ((flags & GojoJJKMod.FLAG_FALLING_BLOSSOM) != 0) {
            for (int i = 0; i < 5; i++) {
                float a = time * 0.14F + i * (float) (Math.PI * 2.0 / 5.0);
                float px = (float) (p.x + Math.cos(a) * 1.25);
                float py = (float) (p.y + 1.0 + Math.sin(a * 2.0F + time * 0.08F) * 0.4);
                float pz = (float) (p.z + Math.sin(a) * 1.25);
                drawSphereShell(buf, mat, px, py, pz, 0.14F, 6, 4, 0xFF8AD4, 0.80F);
            }
        }
    }

    private static void renderEnergySphere(BufferBuilder buf, Matrix4f mat, ClientVfx fx,
                                           float t, float fade, float time, float partialTick) {
        // x2,y2,z2 acts as velocity per tick for moving spheres (Blue/Red/Purple orbs)
        float cx = (float) (fx.x + fx.x2 * (fx.age + partialTick));
        float cy = (float) (fx.y + fx.y2 * (fx.age + partialTick));
        float cz = (float) (fx.z + fx.z2 * (fx.age + partialTick));
        float r = fx.radius + (fx.endRadius - fx.radius) * t;
        float alpha = Math.min(1.0F, fade * 1.4F);

        drawSphereShell(buf, mat, cx, cy, cz, r, 14, 10, fx.colorRgb, 0.34F * alpha);
        drawSphereShell(buf, mat, cx, cy, cz, r * 0.58F, 10, 7, fx.coreRgb, 0.82F * alpha);

        // Two glowing tilted orbital rings (iconic anime energy convergence)
        drawTiltedRing(buf, mat, cx, cy, cz, r * 1.28F, Math.max(0.05F, r * 0.08F), 24,
                0.7F, time * 0.24F, fx.colorRgb, 0.72F * alpha);
        drawTiltedRing(buf, mat, cx, cy, cz, r * 1.38F, Math.max(0.04F, r * 0.07F), 24,
                -0.85F, -time * 0.20F, fx.coreRgb, 0.62F * alpha);
    }

    private static void renderShockRing(BufferBuilder buf, Matrix4f mat, ClientVfx fx, float t, float fade) {
        float ease = 1.0F - (1.0F - t) * (1.0F - t);
        float r = fx.radius + (fx.endRadius - fx.radius) * ease;
        float thickness = Math.max(0.18F, r * 0.14F);
        float inner = Math.max(0.02F, r - thickness);
        float alpha = fade * 0.88F;
        // Crisp outer rim
        drawFlatRing(buf, mat, (float) fx.x, (float) fx.y, (float) fx.z, inner, r, 32, fx.colorRgb, alpha);
        // Soft inner glow disc
        drawFlatRing(buf, mat, (float) fx.x, (float) fx.y, (float) fx.z, 0.02F, inner, 24, fx.coreRgb, alpha * 0.22F);
        // Secondary razor highlight rim
        drawFlatRing(buf, mat, (float) fx.x, (float) fx.y + 0.04F, (float) fx.z,
                Math.max(0.02F, r - thickness * 0.25F), r + 0.04F, 32, fx.coreRgb, alpha * 0.9F);
    }

    private static void renderBeam(BufferBuilder buf, Matrix4f mat, ClientVfx fx, float fade) {
        float alpha = Math.min(1.0F, fade * 1.35F);
        float outerR = Math.max(0.05F, fx.radius * (0.65F + 0.35F * fade));
        float innerR = outerR * 0.42F;
        drawBeamSegment(buf, mat, (float) fx.x, (float) fx.y, (float) fx.z,
                (float) fx.x2, (float) fx.y2, (float) fx.z2, outerR, fx.colorRgb, 0.52F * alpha);
        drawBeamSegment(buf, mat, (float) fx.x, (float) fx.y, (float) fx.z,
                (float) fx.x2, (float) fx.y2, (float) fx.z2, innerR, fx.coreRgb, 0.92F * alpha);
    }

    private static void renderLightning(BufferBuilder buf, Matrix4f mat, ClientVfx fx, float fade) {
        float alpha = Math.min(1.0F, fade * 1.5F);
        int branches = Math.max(2, (int) fx.endRadius);
        double seedBase = (fx.x * 13.7 + fx.z * 7.3 + fx.y * 5.1);
        for (int b = 0; b < branches; b++) {
            double ang = (Math.PI * 2.0 / branches) * b + seedBase * 0.1;
            float reach = fx.radius;
            float endX = (float) (fx.x + Math.cos(ang) * reach);
            float endY = (float) (fx.y + Math.sin(b * 1.9 + seedBase) * reach * 0.48);
            float endZ = (float) (fx.z + Math.sin(ang) * reach);
            if (b == 0 && Math.abs(fx.x2 - fx.x) + Math.abs(fx.y2 - fx.y) + Math.abs(fx.z2 - fx.z) > 0.5) {
                endX = (float) fx.x2;
                endY = (float) fx.y2;
                endZ = (float) fx.z2;
            }
            int segs = 5;
            float px = (float) fx.x, py = (float) fx.y, pz = (float) fx.z;
            for (int i = 1; i <= segs; i++) {
                float u = i / (float) segs;
                float nx = (float) fx.x + (endX - (float) fx.x) * u;
                float ny = (float) fx.y + (endY - (float) fx.y) * u;
                float nz = (float) fx.z + (endZ - (float) fx.z) * u;
                if (i < segs) {
                    float jitter = 0.55F * (1.0F - Math.abs(u - 0.5F));
                    nx += (float) Math.sin(i * 4.3 + b * 2.1 + fx.age * 0.9) * jitter;
                    ny += (float) Math.cos(i * 3.7 + b * 1.7 + fx.age * 0.7) * jitter;
                    nz += (float) Math.sin(i * 5.1 + b * 2.9 + fx.age * 0.8) * jitter;
                }
                drawBeamSegment(buf, mat, px, py, pz, nx, ny, nz, 0.14F, fx.colorRgb, 0.85F * alpha);
                drawBeamSegment(buf, mat, px, py, pz, nx, ny, nz, 0.065F, fx.coreRgb, 0.95F * alpha);
                px = nx;
                py = ny;
                pz = nz;
            }
        }
    }

    private static void renderSlashArc(BufferBuilder buf, Matrix4f mat, ClientVfx fx, float t, float fade) {
        float cx = (float) fx.x;
        float cy = (float) fx.y;
        float cz = (float) fx.z;
        float r = fx.radius + (fx.endRadius - fx.radius) * t;
        float yaw = (float) fx.x2;
        float tilt = (float) fx.y2;
        float alpha = Math.min(1.0F, fade * 1.5F);
        int segs = 14;
        float sweep = 2.4F;
        float start = -sweep * 0.5F;
        float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw);
        float cosT = (float) Math.cos(tilt), sinT = (float) Math.sin(tilt);

        for (int i = 0; i < segs; i++) {
            float u0 = i / (float) segs;
            float u1 = (i + 1) / (float) segs;
            float a0 = start + sweep * u0;
            float a1 = start + sweep * u1;
            float w0 = (float) Math.sin(u0 * Math.PI) * 0.45F;
            float w1 = (float) Math.sin(u1 * Math.PI) * 0.45F;

            float[] p0i = rotArc(a0, r - w0, cosY, sinY, cosT, sinT);
            float[] p0o = rotArc(a0, r + w0, cosY, sinY, cosT, sinT);
            float[] p1i = rotArc(a1, r - w1, cosY, sinY, cosT, sinT);
            float[] p1o = rotArc(a1, r + w1, cosY, sinY, cosT, sinT);

            putQuad(buf, mat,
                    cx + p0i[0], cy + p0i[1], cz + p0i[2],
                    cx + p0o[0], cy + p0o[1], cz + p0o[2],
                    cx + p1o[0], cy + p1o[1], cz + p1o[2],
                    cx + p1i[0], cy + p1i[1], cz + p1i[2],
                    fx.colorRgb, 0.72F * alpha);
            putQuad(buf, mat,
                    cx + p0i[0] * 0.99F, cy + p0i[1] * 0.99F, cz + p0i[2] * 0.99F,
                    cx + p0o[0] * 0.99F, cy + p0o[1] * 0.99F, cz + p0o[2] * 0.99F,
                    cx + p1o[0] * 0.99F, cy + p1o[1] * 0.99F, cz + p1o[2] * 0.99F,
                    cx + p1i[0] * 0.99F, cy + p1i[1] * 0.99F, cz + p1i[2] * 0.99F,
                    fx.coreRgb, 0.85F * alpha * (float) Math.sin((u0 + u1) * 0.5F * Math.PI));
        }
    }

    private static float[] rotArc(float a, float r, float cosY, float sinY, float cosT, float sinT) {
        float lx = (float) Math.cos(a) * r;
        float lz = (float) Math.sin(a) * r;
        float ly = lz * sinT;
        float lzt = lz * cosT;
        float rx = lx * cosY - lzt * sinY;
        float rz = lx * sinY + lzt * cosY;
        return new float[]{rx, ly, rz};
    }

    private static void renderDomainDome(BufferBuilder buf, Matrix4f mat, ClientVfx fx, float t, float time) {
        float open = Math.min(1.0F, (fx.age + 1.0F) / 14.0F);
        float close = Math.min(1.0F, (fx.duration - fx.age) / 16.0F);
        float alpha = Math.min(open, close);
        float r = fx.radius * (0.35F + 0.65F * (1.0F - (1.0F - open) * (1.0F - open)));
        float cx = (float) fx.x, cy = (float) fx.y, cz = (float) fx.z;

        // Translucent cosmic shell
        drawSphereShell(buf, mat, cx, cy, cz, r, 18, 10, fx.colorRgb, 0.14F * alpha);
        // Luminous glowing rings along latitude
        drawFlatRing(buf, mat, cx, cy + 0.12F, cz, r - 0.35F, r + 0.08F, 36, fx.coreRgb, 0.72F * alpha);
        drawFlatRing(buf, mat, cx, cy + r * 0.45F, cz, r * 0.88F - 0.14F, r * 0.88F + 0.04F, 32, fx.colorRgb, 0.45F * alpha);
        drawFlatRing(buf, mat, cx, cy + r * 0.78F, cz, r * 0.60F - 0.14F, r * 0.60F + 0.04F, 24, fx.coreRgb, 0.55F * alpha);

        // Overhead spinning Event Horizon ring
        drawTiltedRing(buf, mat, cx, cy + r * 0.68F, cz, Math.min(3.8F, r * 0.38F), 0.14F, 24,
                0.28F, time * 0.08F, fx.coreRgb, 0.80F * alpha);
        drawSphereShell(buf, mat, cx, cy + r * 0.68F, cz, Math.min(1.6F, r * 0.16F), 10, 6, fx.coreRgb, 0.35F * alpha);

        // Rotating meridian wireframe ribs
        int ribs = 6;
        for (int i = 0; i < ribs; i++) {
            float ang = time * 0.008F + i * (float) (Math.PI / ribs);
            float cosA = (float) Math.cos(ang), sinA = (float) Math.sin(ang);
            int segs = 12;
            for (int s = 0; s < segs; s++) {
                float p0 = (float) (s * Math.PI / segs);
                float p1 = (float) ((s + 1) * Math.PI / segs);
                float x0 = cx + (float) Math.cos(p0) * r * cosA;
                float y0 = cy + (float) Math.sin(p0) * r;
                float z0 = cz + (float) Math.cos(p0) * r * sinA;
                float x1 = cx + (float) Math.cos(p1) * r * cosA;
                float y1 = cy + (float) Math.sin(p1) * r;
                float z1 = cz + (float) Math.cos(p1) * r * sinA;
                drawBeamSegment(buf, mat, x0, y0, z0, x1, y1, z1, 0.055F, i % 2 == 0 ? fx.coreRgb : fx.colorRgb, 0.42F * alpha);
            }
        }
    }

    private static void renderDharmaWheel(BufferBuilder buf, Matrix4f mat, double x, double y, double z,
                                          float radius, float rot, int colorRgb, float alpha) {
        float cx = (float) x, cy = (float) y, cz = (float) z;
        drawFlatRing(buf, mat, cx, cy, cz, radius * 0.72F, radius * 0.88F, 24, colorRgb, alpha);
        drawFlatRing(buf, mat, cx, cy, cz, 0.01F, radius * 0.24F, 12, 0xFFF4B8, alpha);
        for (int i = 0; i < 8; i++) {
            float a = rot + i * (float) (Math.PI * 0.25);
            float ex = cx + (float) Math.cos(a) * radius * 1.06F;
            float ez = cz + (float) Math.sin(a) * radius * 1.06F;
            drawBeamSegment(buf, mat, cx, cy, cz, ex, cy, ez, radius * 0.055F, colorRgb, alpha);
            drawSphereShell(buf, mat, ex, cy, ez, radius * 0.13F, 6, 4, 0xFFE97A, alpha);
        }
    }

    // ========================================================================
    // Low-level Geometry Primitives (fast, zero-allocation)
    // ========================================================================

    private static void drawSphereShell(BufferBuilder buf, Matrix4f mat, float cx, float cy, float cz,
                                        float r, int slices, int stacks, int rgb, float alpha) {
        if (alpha <= 0.01F) return;
        float red = ((rgb >> 16) & 0xFF) / 255.0F;
        float grn = ((rgb >> 8) & 0xFF) / 255.0F;
        float blu = (rgb & 0xFF) / 255.0F;
        for (int st = 0; st < stacks; st++) {
            double phi0 = Math.PI * st / stacks - Math.PI * 0.5;
            double phi1 = Math.PI * (st + 1) / stacks - Math.PI * 0.5;
            float y0 = cy + (float) (Math.sin(phi0) * r);
            float y1 = cy + (float) (Math.sin(phi1) * r);
            float r0 = (float) (Math.cos(phi0) * r);
            float r1 = (float) (Math.cos(phi1) * r);
            for (int sl = 0; sl < slices; sl++) {
                double th0 = 2.0 * Math.PI * sl / slices;
                double th1 = 2.0 * Math.PI * (sl + 1) / slices;
                float c0 = (float) Math.cos(th0), s0 = (float) Math.sin(th0);
                float c1 = (float) Math.cos(th1), s1 = (float) Math.sin(th1);
                putQuadRgba(buf, mat,
                        cx + r0 * c0, y0, cz + r0 * s0,
                        cx + r0 * c1, y0, cz + r0 * s1,
                        cx + r1 * c1, y1, cz + r1 * s1,
                        cx + r1 * c0, y1, cz + r1 * s0,
                        red, grn, blu, alpha);
            }
        }
    }

    private static void drawFlatRing(BufferBuilder buf, Matrix4f mat, float cx, float cy, float cz,
                                     float rIn, float rOut, int segs, int rgb, float alpha) {
        if (alpha <= 0.01F) return;
        for (int i = 0; i < segs; i++) {
            double a0 = 2.0 * Math.PI * i / segs;
            double a1 = 2.0 * Math.PI * (i + 1) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            putQuad(buf, mat,
                    cx + c0 * rIn, cy, cz + s0 * rIn,
                    cx + c0 * rOut, cy, cz + s0 * rOut,
                    cx + c1 * rOut, cy, cz + s1 * rOut,
                    cx + c1 * rIn, cy, cz + s1 * rIn,
                    rgb, alpha);
        }
    }

    private static void drawTiltedRing(BufferBuilder buf, Matrix4f mat, float cx, float cy, float cz,
                                       float radius, float width, int segs, float tiltX, float spinY,
                                       int rgb, float alpha) {
        if (alpha <= 0.01F) return;
        float cosT = (float) Math.cos(tiltX), sinT = (float) Math.sin(tiltX);
        float cosS = (float) Math.cos(spinY), sinS = (float) Math.sin(spinY);
        float rIn = radius - width * 0.5F;
        float rOut = radius + width * 0.5F;
        for (int i = 0; i < segs; i++) {
            double a0 = 2.0 * Math.PI * i / segs;
            double a1 = 2.0 * Math.PI * (i + 1) / segs;
            float[] p0i = rotTilted(a0, rIn, cosT, sinT, cosS, sinS);
            float[] p0o = rotTilted(a0, rOut, cosT, sinT, cosS, sinS);
            float[] p1i = rotTilted(a1, rIn, cosT, sinT, cosS, sinS);
            float[] p1o = rotTilted(a1, rOut, cosT, sinT, cosS, sinS);
            putQuad(buf, mat,
                    cx + p0i[0], cy + p0i[1], cz + p0i[2],
                    cx + p0o[0], cy + p0o[1], cz + p0o[2],
                    cx + p1o[0], cy + p1o[1], cz + p1o[2],
                    cx + p1i[0], cy + p1i[1], cz + p1i[2],
                    rgb, alpha);
        }
    }

    private static float[] rotTilted(double a, float r, float cosT, float sinT, float cosS, float sinS) {
        float lx = (float) Math.cos(a) * r;
        float lz = (float) Math.sin(a) * r;
        float ty = lz * sinT;
        float tz = lz * cosT;
        return new float[]{lx * cosS - tz * sinS, ty, lx * sinS + tz * cosS};
    }

    private static void drawBeamSegment(BufferBuilder buf, Matrix4f mat,
                                        float x0, float y0, float z0,
                                        float x1, float y1, float z1,
                                        float halfW, int rgb, float alpha) {
        if (alpha <= 0.01F) return;
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.001F) return;
        float inv = 1.0F / len;
        float fx = dx * inv, fy = dy * inv, fz = dz * inv;
        // Orthonormal basis for crossed ribbon beam (visible from every angle)
        float ux = 0.0F, uy = 1.0F, uz = 0.0F;
        if (Math.abs(fy) > 0.9F) {
            ux = 1.0F;
            uy = 0.0F;
        }
        float rx = fy * uz - fz * uy;
        float ry = fz * ux - fx * uz;
        float rz = fx * uy - fy * ux;
        float rLen = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
        if (rLen < 0.001F) return;
        rx = rx / rLen * halfW;
        ry = ry / rLen * halfW;
        rz = rz / rLen * halfW;

        float bx = (fy * rz - fz * ry) / halfW * halfW;
        float by = (fz * rx - fx * rz) / halfW * halfW;
        float bz = (fx * ry - fy * rx) / halfW * halfW;

        // Crossed quad 1
        putQuad(buf, mat,
                x0 - rx, y0 - ry, z0 - rz,
                x0 + rx, y0 + ry, z0 + rz,
                x1 + rx, y1 + ry, z1 + rz,
                x1 - rx, y1 - ry, z1 - rz,
                rgb, alpha);
        // Crossed quad 2
        putQuad(buf, mat,
                x0 - bx, y0 - by, z0 - bz,
                x0 + bx, y0 + by, z0 + bz,
                x1 + bx, y1 + by, z1 + bz,
                x1 - bx, y1 - by, z1 - bz,
                rgb, alpha);
    }

    private static void putQuad(BufferBuilder buf, Matrix4f mat,
                                float x0, float y0, float z0,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                int rgb, float alpha) {
        putQuadRgba(buf, mat, x0, y0, z0, x1, y1, z1, x2, y2, z2, x3, y3, z3,
                ((rgb >> 16) & 0xFF) / 255.0F,
                ((rgb >> 8) & 0xFF) / 255.0F,
                (rgb & 0xFF) / 255.0F,
                alpha);
    }

    private static void putQuadRgba(BufferBuilder buf, Matrix4f mat,
                                    float x0, float y0, float z0,
                                    float x1, float y1, float z1,
                                    float x2, float y2, float z2,
                                    float x3, float y3, float z3,
                                    float r, float g, float b, float a) {
        buf.vertex(mat, x0, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(mat, x1, y1, z1).color(r, g, b, a).endVertex();
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a).endVertex();

        buf.vertex(mat, x0, y0, z0).color(r, g, b, a).endVertex();
        buf.vertex(mat, x2, y2, z2).color(r, g, b, a).endVertex();
        buf.vertex(mat, x3, y3, z3).color(r, g, b, a).endVertex();
    }

    private static class ClientVfx {
        final int kind;
        final double x, y, z;
        final double x2, y2, z2;
        final float radius, endRadius;
        final int colorRgb, coreRgb;
        final int duration;
        int age = 0;

        ClientVfx(int kind, double x, double y, double z,
                  double x2, double y2, double z2,
                  float radius, float endRadius,
                  int colorRgb, int coreRgb, int duration) {
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.z = z;
            this.x2 = x2;
            this.y2 = y2;
            this.z2 = z2;
            this.radius = radius;
            this.endRadius = endRadius;
            this.colorRgb = colorRgb;
            this.coreRgb = coreRgb;
            this.duration = duration;
        }
    }
}
