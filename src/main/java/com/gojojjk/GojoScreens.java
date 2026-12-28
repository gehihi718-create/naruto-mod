package com.gojojjk;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/**
 * Custom HD Anime-styled interactive GUI screens (Client-only).
 * Opened/closed via keybind [M] or /gojo menu, plus auto-open 3-Card Endless Boons.
 */
public class GojoScreens {

    private static final ResourceLocation LOGO_TEX =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/gojo_logo.png");
    private static final ResourceLocation GOJO_ICONS =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/gojo_hud_icons.png");
    private static final ResourceLocation SUKUNA_ICONS =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/sukuna_hud_icons.png");
    private static final ResourceLocation CUTIN_GOJO =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/cutin_gojo_eyes.png");
    private static final ResourceLocation CUTIN_SUKUNA =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/cutin_sukuna.png");
    private static final ResourceLocation CUTIN_YUTA =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/cutin_yuta.png");
    private static final ResourceLocation CUTIN_TOJI =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/cutin_toji.png");
    private static final ResourceLocation[] MAP_PREVIEWS = {
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_1.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_2.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_3.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_4.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_5.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_6.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_7.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_8.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_9.png"),
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/maps/map_10.png"),
    };

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private static void playChime(float pitch) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, pitch));
    }

    private static void sendMenu(int action, int arg, String str) {
        GojoJJKMod.NETWORK.sendToServer(new GojoJJKMod.GojoMenuActionPacket(action, arg, str));
    }

    private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static void drawBrackets(GuiGraphics g, int x, int y, int w, int h, int color) {
        int len = 8;
        g.fill(x - 1, y - 1, x - 1 + len, y, color);
        g.fill(x - 1, y - 1, x, y - 1 + len, color);
        g.fill(x + w + 1 - len, y - 1, x + w + 1, y, color);
        g.fill(x + w, y - 1, x + w + 1, y - 1 + len, color);
        g.fill(x - 1, y + h, x - 1 + len, y + h + 1, color);
        g.fill(x - 1, y + h + 1 - len, x, y + h + 1, color);
        g.fill(x + w + 1 - len, y + h, x + w + 1, y + h + 1, color);
        g.fill(x + w, y + h + 1 - len, x + w + 1, y + h + 1, color);
    }

    private static void drawCard(GuiGraphics g, int x, int y, int w, int h,
                                 boolean hovered, boolean active, int accent, int bgBase) {
        int border = active ? accent : (hovered ? (accent | 0xFF000000) : 0x88334155);
        int bg = active ? 0xE6142038 : (hovered ? 0xE6131B2E : bgBase);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
        g.fill(x, y, x + w, y + h, bg);
        if (active || hovered) {
            g.fill(x, y, x + w, y + 2, accent);
        }
    }

    // ========================================================================
    // 1. BẢNG ĐIỀU KHIỂN JJK v12.0 (M) — STUDIO ANIME REMASTER
    // ========================================================================

    public static class GojoMenuScreen extends Screen {
        private static final int PANEL_W = 396;
        private static final int PANEL_H = 242;
        private int tab = 0;

        private static final String[] TABS = {"Nhân Vật", "Cốt Truyện", "Đấu Trùm", "Bản Đồ", "Rèn & QoL", "Hồ Sơ"};
        private static final String[] STORY_TITLES = {
                "Thai Nguyền", "Sát Thủ Toji", "Rừng Đêm", "Biến Cố Shibuya",
                "Tử Diệt Hồi Du", "Shinjuku 3v1", "Vua Lời Nguyền"
        };
        private static final String[][] BOSS_LIST = {
                {"jogo", "Jogo", "280 HP", "0xFFFF7A1F"},
                {"hanami", "Hanami", "320 HP", "0xFF34D399"},
                {"mahito", "Mahito", "300 HP", "0xFFB566FF"},
                {"toji", "Toji", "360 HP", "0xFFCBD5E1"},
                {"uraume", "Uraume", "340 HP", "0xFF67E8F9"},
                {"choso", "Choso", "360 HP", "0xFFEF4444"},
                {"naoya", "Naoya", "380 HP", "0xFFE2E8F0"},
                {"kashimo", "Kashimo", "400 HP", "0xFF38BDF8"},
                {"kenjaku", "Kenjaku", "420 HP", "0xFFA855F7"},
                {"agito", "Agito", "360 HP", "0xFF4ADE80"},
                {"yuta", "Yuta", "460 HP", "0xFFF472B6"},
                {"maki", "Maki", "420 HP", "0xFF22C55E"},
                {"mahoraga", "Mahoraga", "480 HP", "0xFFFFD84D"},
                {"sukuna", "Sukuna", "550 HP", "0xFFFF2842"},
                {"heian", "Heian 4 Tay", "750 HP", "0xFFFF0F2F"},
        };
        private static final String[][] MAP_LIST = {
                {"§dShibuya", "0xFFB83BFF"},
                {"§bTrường JJK", "0xFF2CE8FF"},
                {"§cShinjuku", "0xFFFF243C"},
                {"§4Miếu Phục Ma", "0xFFFF4D2E"},
                {"§bBiển Dagon", "0xFF38BDF8"},
                {"§fĐỉnh Băng", "0xFF93E8FF"},
                {"§5Vô Lượng Cầu", "0xFFA855F7"},
                {"§6Sendai", "0xFFFFAA22"},
                {"§3Lăng Tinh", "0xFF38E8FF"},
                {"§bĐỉnh Shinjuku", "0xFF60A5FA"},
        };
        private static final String[][] FORGE_LIST = {
                {"Du Vân", "4 Mảnh", "0xFFFF2842"},
                {"Thích Hồn Đao", "5 Mảnh", "0xFFC084FC"},
                {"Long Cốt", "5 Mảnh", "0xFFFFAA22"},
                {"Thần Vũ Giải", "6 Mảnh", "0xFF38E8FF"},
                {"Kiếm Pháp Quan", "6 Mảnh", "0xFFFFD84D"},
                {"Thiên Nghịch Mâu", "6 Mảnh", "0xFF67E8F9"},
                {"Bộ Giáp Gojo (4)", "10 Mảnh", "0xFF2CE8FF"},
                {"Bộ Sukuna (4)", "10 Mảnh", "0xFFFF243C"},
                {"Nhẫn Rika", "6 Mảnh", "0xFFFF66B8"},
                {"Thánh Thủy (2)", "2 Mảnh", "0xFF38BDF8"},
        };

        private static final String[][] ALLY_LIST = {
                {"gojo", "Gojo", "0xFF2CE8FF"},
                {"yuta", "Yuta", "0xFFFF66B8"},
                {"maki", "Maki", "0xFF22C55E"},
                {"mahoraga", "Maho", "0xFFFFD84D"},
                {"toji", "Toji", "0xFF34D399"},
        };

        private static final String[][] SKILL_TREE_LIST = {
                {"CE +80", "2 Mảnh", "0xFF2CE8FF"},
                {"DMG +12%", "2 Mảnh", "0xFFFF243C"},
                {"Hồi -10%", "2 Mảnh", "0xFFD8B4FE"},
                {"Máu +4", "2 Mảnh", "0xFF34D399"},
        };

        public GojoMenuScreen() {
            super(Component.literal("JJK Command Menu v12.0"));
        }

        @Override public boolean isPauseScreen() { return true; }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == GLFW.GLFW_KEY_M) {
                this.onClose();
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        private int panelX() { return (this.width - PANEL_W) / 2; }
        private int panelY() { return (this.height - PANEL_H) / 2; }

        @Override
        public void render(GuiGraphics g, int mx, int my, float partialTick) {
            this.renderBackground(g);
            boolean sukuna = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_SUKUNA_FORM) != 0;
            boolean yuta = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_YUTA_FORM) != 0;
            boolean toji = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_TOJI_FORM) != 0;
            int accent = toji ? 0xFF34D399 : (yuta ? 0xFFFF66B8 : (sukuna ? 0xFFFF243C : 0xFF2CE8FF));
            int accentDark = toji ? 0xFF065F46 : (yuta ? 0xFF8C4A08 : (sukuna ? 0xFF7A0818 : 0xFF0055AA));
            int px = panelX(), py = panelY();

            g.fill(px - 2, py - 2, px + PANEL_W + 2, py + PANEL_H + 2, 0xCC02060F);
            g.fillGradient(px, py, px + PANEL_W, py + PANEL_H, 0xEC091020, 0xF4040711);
            g.fillGradient(px, py, px + PANEL_W, py + 3, accent, accentDark);
            drawBrackets(g, px, py, PANEL_W, PANEL_H, accent);

            // Header with HD Logo
            g.blit(LOGO_TEX, px + 8, py + 6, 18, 18, 0.0F, 0.0F, 512, 512, 512, 512);
            String title = toji ? "§a§lJJK v12.0 • §fTOJI FUSHIGURO"
                    : (yuta ? "§d§lJJK v12.0 • §eYUTA & RIKA"
                    : (sukuna ? "§c§lJJK v12.0 • §4RYOMEN SUKUNA" : "§b§lJJK v12.0 • §fSATORU GOJO"));
            g.drawString(font, title, px + 30, py + 11, 0xFFFFFF, true);
            g.drawString(font, "§8[M] Đóng", px + PANEL_W - 68, py + 11, 0x94A3B8, false);

            int closeX = px + PANEL_W - 22, closeY = py + 7;
            g.fill(closeX, closeY, closeX + 15, closeY + 15,
                    inRect(mx, my, closeX, closeY, 15, 15) ? 0xCCDC2626 : 0x991E293B);
            g.drawCenteredString(font, "§f×", closeX + 8, closeY + 3, 0xFFFFFF);

            // 6 Tabs
            int tabY = py + 28;
            int tabW = (PANEL_W - 20 - 15) / 6;
            for (int i = 0; i < 6; i++) {
                int tx = px + 10 + i * (tabW + 3);
                boolean active = (tab == i);
                drawCard(g, tx, tabY, tabW, 18, inRect(mx, my, tx, tabY, tabW, 18), active, accent, 0xCC0D1526);
                g.drawCenteredString(font, (active ? "§f§l" : "§7") + TABS[i], tx + tabW / 2, tabY + 5, 0xFFFFFF);
            }

            int bodyY = py + 53;
            switch (tab) {
                case 0 -> renderVesselTab(g, px, bodyY, mx, my, sukuna);
                case 1 -> renderStoryTab(g, px, bodyY, mx, my, accent);
                case 2 -> renderArenaTab(g, px, bodyY, mx, my);
                case 3 -> renderMapTab(g, px, bodyY, mx, my);
                case 4 -> renderForgeQolTab(g, px, bodyY, mx, my);
                default -> renderStatsTab(g, px, bodyY, accent);
            }
            super.render(g, mx, my, partialTick);
        }

        private void renderVesselTab(GuiGraphics g, int px, int by, int mx, int my, boolean sukuna) {
            boolean yuta = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_YUTA_FORM) != 0;
            boolean toji = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_TOJI_FORM) != 0;
            boolean gojo = !sukuna && !yuta && !toji;
            g.drawString(font, "§7Chọn 1 trong §e4 Nhân Vật §7(chung 1 ô Hotbar • §e[G] §7đổi 5 chiêu)", px + 12, by, 0xCBD5E1, false);
            int cardW = (PANEL_W - 29) / 4, cardH = 114;
            int cy = by + 14;
            String[] names = {"§b§lGOJO", "§c§lSUKUNA", "§d§lYUTA", "§a§lTOJI"};
            String[] line1 = {"§9Thương • Hách", "§cGiải • Web", "§dNgôn • Rika", "§aMâu • Xích"};
            String[] line2 = {"§5Tử • Vô Xứ", "§4Fuga • Đền", "§eBeam • LĐ", "§2Du Vân • Phá"};
            String[] line3 = {"§7[R] Vô Hạn", "§7[R] Chú Giáp", "§7[R] Rika", "§7Miễn Burnout"};
            int[] cols = {0xFF2CE8FF, 0xFFFF243C, 0xFFFF66B8, 0xFF34D399};
            int[] bgs = {0xDD0A1424, 0xDD190910, 0xDD1B0C18, 0xDD081A14};
            ResourceLocation[] banners = {CUTIN_GOJO, CUTIN_SUKUNA, CUTIN_YUTA, CUTIN_TOJI};
            boolean[] activeArr = {gojo, sukuna, yuta, toji};
            for (int i = 0; i < 4; i++) {
                int cx = px + 10 + i * (cardW + 3);
                drawCard(g, cx, cy, cardW, cardH, inRect(mx, my, cx, cy, cardW, cardH), activeArr[i], cols[i], bgs[i]);
                g.blit(banners[i], cx + 3, cy + 3, cardW - 6, 26, 0.0F, 0.0F, 512, 128, 512, 128);
                g.drawString(font, names[i], cx + 5, cy + 34, 0xFFFFFF, true);
                g.drawString(font, activeArr[i] ? "§a● DÙNG" : "§7○ Chọn", cx + 5, cy + 46, 0xFFFFFF, false);
                g.drawString(font, line1[i], cx + 5, cy + 62, 0xE2E8F0, false);
                g.drawString(font, line2[i], cx + 5, cy + 75, 0xE2E8F0, false);
                g.drawString(font, line3[i], cx + 5, cy + 92, 0x94A3B8, false);
            }

            // Bottom quick settings
            int qy = cy + cardH + 14;
            boolean noFlash = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_NO_FLASH) != 0;
            String domName = switch (GojoJJKMod.ClientHudState.domainMode) { case 1 -> "0.2s"; case 2 -> "Thu Nhỏ"; default -> "Chuẩn"; };
            String lagName = switch (GojoJJKMod.ClientHudState.lagMode) { case 0 -> "POTATO"; case 1 -> "ULTRA"; case 2 -> "AUTO"; default -> "HIGH"; };
            String[] labels = {"LĐ: " + domName, "Chớp: " + (noFlash ? "§eTẮT" : "§aBẬT"),
                    "HUD: " + (GojoJJKMod.ClientHudState.hudPos == 1 ? "PHẢI" : "TRÁI"), "Lag: " + lagName, "Nhận Kit"};
            int bw = (PANEL_W - 20 - 16) / 5;
            for (int i = 0; i < 5; i++) {
                int bx = px + 10 + i * (bw + 4);
                drawCard(g, bx, qy, bw, 24, inRect(mx, my, bx, qy, bw, 24), false, 0xFF38BDF8, 0xDD0B1222);
                g.drawCenteredString(font, "§f" + labels[i], bx + bw / 2, qy + 8, 0xFFFFFF);
            }
        }

        private void renderStoryTab(GuiGraphics g, int px, int by, int mx, int my, int accent) {
            int cleared = GojoJJKMod.ClientHudState.storyClearedMax;
            g.drawString(font, "§7Cốt truyện JJK (Đã vượt: §a" + cleared + "/7 chương§7)", px + 12, by, 0xCBD5E1, false);
            int cols = 4, cw = (PANEL_W - 20 - 12) / cols, ch = 52, sy = by + 16;
            for (int i = 0; i < 7; i++) {
                int x = px + 10 + (i % cols) * (cw + 4), y = sy + (i / cols) * (ch + 6);
                boolean done = (i + 1) <= cleared;
                int col = (i >= 5) ? 0xFFFF2842 : (done ? 0xFF34D399 : accent);
                drawCard(g, x, y, cw, ch, inRect(mx, my, x, y, cw, ch), done, col, 0xDD0A1222);
                g.drawString(font, "§eCh." + (i + 1), x + 6, y + 7, 0xFFE66D, false);
                g.drawString(font, done ? "§a✓" : "§7▶", x + cw - 12, y + 7, 0xFFFFFF, false);
                g.drawString(font, "§f" + STORY_TITLES[i], x + 6, y + 23, 0xFFFFFF, false);
                g.drawString(font, i == 5 ? "§c3v1 Raid" : (i == 6 ? "§4Final Boss" : "§7Nhấn chơi"), x + 6, y + 36, 0x94A3B8, false);
            }
            int sx = px + 10 + 3 * (cw + 4), sy2 = sy + (ch + 6);
            drawCard(g, sx, sy2, cw, ch, inRect(mx, my, sx, sy2, cw, ch), false, 0xFFEF4444, 0xDD1A0B10);
            g.drawCenteredString(font, "§c■ DỪNG", sx + cw / 2, sy2 + 16, 0xFFFFFF);
            g.drawCenteredString(font, "§7Sự kiện", sx + cw / 2, sy2 + 30, 0xCBD5E1);
        }

        private void renderArenaTab(GuiGraphics g, int px, int by, int mx, int my) {
            int mw = (PANEL_W - 20 - 9) / 4, mh = 34;
            String[] mTitles = {"§b⚡ Đấu Nhanh", "§6🗼 Tháp Vô Tận", "§5⚔ Shibuya", "§c🔥 Shinjuku"};
            String[] mSubs = {"1-Click Map+Boss", "Kỷ lục: T" + GojoJJKMod.ClientHudState.endlessBestFloor, "3 đợt + Rương", "3v1 Raid"};
            int[] mCols = {0xFF2CE8FF, 0xFFFFD84D, 0xFFB83BFF, 0xFFFF243C};
            for (int i = 0; i < 4; i++) {
                int x = px + 10 + i * (mw + 3);
                drawCard(g, x, by, mw, mh, inRect(mx, my, x, by, mw, mh), false, mCols[i], 0xDD0B1424);
                g.drawCenteredString(font, mTitles[i], x + mw / 2, by + 7, 0xFFFFFF);
                g.drawCenteredString(font, "§7" + mSubs[i], x + mw / 2, by + 20, 0xCBD5E1);
            }
            g.drawString(font, "§7Triệu hồi 15 Nhân Vật / Boss HD 128x128:", px + 12, by + 42, 0x94A3B8, false);
            int cols = 5, bw = (PANEL_W - 20 - 16) / cols, bh = 25, sy = by + 51;
            for (int i = 0; i < BOSS_LIST.length; i++) {
                int x = px + 10 + (i % cols) * (bw + 4), y = sy + (i / cols) * (bh + 4);
                int col = Integer.parseUnsignedInt(BOSS_LIST[i][3].substring(2), 16);
                drawCard(g, x, y, bw, bh, inRect(mx, my, x, y, bw, bh), false, col, 0xDD09101E);
                g.drawString(font, "§f" + BOSS_LIST[i][1], x + 5, y + 4, 0xFFFFFF, false);
                g.drawString(font, "§7" + BOSS_LIST[i][2], x + 5, y + 14, 0x94A3B8, false);
            }
            int ay = sy + 3 * (bh + 4) + 12;
            g.drawString(font, "§aĐồng Minh Solo §7(80 CE • tối đa 2 AI đi theo hỗ trợ):", px + 12, ay - 10, 0x94A3B8, false);
            int aw = (PANEL_W - 20 - 12) / 5;
            for (int i = 0; i < ALLY_LIST.length; i++) {
                int ax = px + 10 + i * (aw + 3);
                int col = Integer.parseUnsignedInt(ALLY_LIST[i][2].substring(2), 16);
                drawCard(g, ax, ay, aw, 24, inRect(mx, my, ax, ay, aw, 24), false, col, 0xDD0B1C1F);
                g.drawCenteredString(font, "§a+ " + ALLY_LIST[i][1], ax + aw / 2, ay + 8, 0xFFFFFF);
            }
        }

        private void renderMapTab(GuiGraphics g, int px, int by, int mx, int my) {
            g.drawString(font, "§7Chọn 1 trong §e10 Bản Đồ JJK §7(tự lưu vị trí nhà Sinh Tồn!)", px + 12, by, 0xCBD5E1, false);
            int cols = 5, cw = (PANEL_W - 20 - 12) / cols, ch = 58, sy = by + 13;
            for (int i = 0; i < 10; i++) {
                int x = px + 10 + (i % cols) * (cw + 3), y = sy + (i / cols) * (ch + 6);
                int col = Integer.parseUnsignedInt(MAP_LIST[i][1].substring(2), 16);
                boolean hov = inRect(mx, my, x, y, cw, ch);
                drawCard(g, x, y, cw, ch, hov, hov, col, 0xDD0B1222);
                g.blit(MAP_PREVIEWS[i], x + 2, y + 2, cw - 4, ch - 18, 0.0F, 0.0F, 256, 128, 256, 128);
                g.fill(x + 2, y + ch - 16, x + cw - 2, y + ch - 2, 0xEE080D1A);
                g.drawCenteredString(font, MAP_LIST[i][0], x + cw / 2, y + ch - 13, 0xFFFFFF);
            }
            int uy = sy + 2 * (ch + 6) + 8;
            int uw = (PANEL_W - 28) / 3;
            String[] uLabels = {"§a🏠 Về Nhà Sinh Tồn", "§e⛩ Miếu Kho Báu", "§6✦ Gọi Hòm Tiếp Tế"};
            int[] uCols = {0xFF34D399, 0xFFFFD84D, 0xFFFFAA22};
            for (int i = 0; i < 3; i++) {
                int x = px + 10 + i * (uw + 4);
                drawCard(g, x, uy, uw, 26, inRect(mx, my, x, uy, uw, 26), false, uCols[i], 0xDD0D1624);
                g.drawCenteredString(font, uLabels[i], x + uw / 2, uy + 9, 0xFFFFFF);
            }
        }

        private void renderForgeQolTab(GuiGraphics g, int px, int by, int mx, int my) {
            // Top row: 4-Branch Permanent Skill Tree
            g.drawString(font, "§eCây Kỹ Năng Vĩnh Viễn §7(tối đa Lv 5/nhánh • lưu chết/hồi sinh):", px + 12, by, 0xCBD5E1, false);
            int upgMask = GojoJJKMod.ClientHudState.upgradeMask;
            int sw = (PANEL_W - 20 - 12) / 4, sy0 = by + 11;
            for (int i = 0; i < 4; i++) {
                int lv = (upgMask >> (i * 4)) & 0xF;
                int sx = px + 10 + i * (sw + 4);
                int col = Integer.parseUnsignedInt(SKILL_TREE_LIST[i][2].substring(2), 16);
                drawCard(g, sx, sy0, sw, 26, inRect(mx, my, sx, sy0, sw, 26), lv >= 5, col, 0xDD0A1322);
                g.drawString(font, "§f" + SKILL_TREE_LIST[i][0], sx + 5, sy0 + 4, 0xFFFFFF, false);
                g.drawString(font, lv >= 5 ? "§aMAX" : "§eLv" + lv + "/5 §d(" + (2 + lv * 2) + "M)", sx + 5, sy0 + 15, 0xD8B4FE, false);
            }

            // Middle: 1-Click Forge (9 items including Nhẫn Rika)
            int fy = sy0 + 38;
            g.drawString(font, "§7Rèn Nhanh 1-Click bằng §dMảnh Chú Lực §7(miễn phí Creative):", px + 12, fy - 10, 0x94A3B8, false);
            int cols = 5, cw = (PANEL_W - 20 - 16) / cols, ch = 26;
            for (int i = 0; i < FORGE_LIST.length; i++) {
                int x = px + 10 + (i % cols) * (cw + 4), y = fy + (i / cols) * (ch + 4);
                int col = Integer.parseUnsignedInt(FORGE_LIST[i][2].substring(2), 16);
                drawCard(g, x, y, cw, ch, inRect(mx, my, x, y, cw, ch), false, col, 0xDD0A1322);
                g.drawString(font, "§f" + FORGE_LIST[i][0], x + 4, y + 4, 0xFFFFFF, false);
                g.drawString(font, "§d" + FORGE_LIST[i][1], x + 4, y + 14, 0xD8B4FE, false);
            }

            // Bottom: Anti-grind QoL toggles & 2 Waypoints
            int qy = fy + 2 * (ch + 4) + 12;
            g.drawString(font, "§7Sinh Tồn QoL (2x Quặng C4+ • Haste • Nhìn Đêm):", px + 12, qy - 10, 0x94A3B8, false);
            int fl = GojoJJKMod.ClientHudState.flags;
            boolean veinOn = (fl & GojoJJKMod.FLAG_VEIN_OFF) == 0;
            boolean smeltOn = (fl & GojoJJKMod.FLAG_SMELT_OFF) == 0;
            boolean magOn = (fl & GojoJJKMod.FLAG_MAGNET_OFF) == 0;
            String[] qLabels = {
                    (veinOn ? "§a" : "§c") + "Đào",
                    (smeltOn ? "§a" : "§c") + "Nung",
                    (magOn ? "§a" : "§c") + "Hút",
                    "§eGiữ Đồ",
                    "§bSửa+No",
                    "§e☀ Sáng",
                    "§b👁 Quặng"
            };
            int bw = (PANEL_W - 20 - 18) / 7;
            for (int i = 0; i < 7; i++) {
                int bx = px + 10 + i * (bw + 3);
                boolean active = (i == 0 && veinOn) || (i == 1 && smeltOn) || (i == 2 && magOn);
                drawCard(g, bx, qy, bw, 22, inRect(mx, my, bx, qy, bw, 22), active, 0xFF38BDF8, 0xDD0B1222);
                g.drawCenteredString(font, qLabels[i], bx + bw / 2, qy + 7, 0xFFFFFF);
            }

            int wy = qy + 28;
            int ww = (PANEL_W - 20 - 9) / 4;
            String[] wLabels = {"§aLưu Điểm 1", "§bVề Điểm 1", "§aLưu Điểm 2", "§bVề Điểm 2"};
            for (int i = 0; i < 4; i++) {
                int wx = px + 10 + i * (ww + 3);
                drawCard(g, wx, wy, ww, 22, inRect(mx, my, wx, wy, ww, 22), false, i % 2 == 0 ? 0xFF34D399 : 0xFF38BDF8, 0xDD091522);
                g.drawCenteredString(font, wLabels[i], wx + ww / 2, wy + 7, 0xFFFFFF);
            }
        }

        private void renderStatsTab(GuiGraphics g, int px, int by, int accent) {
            int colW = (PANEL_W - 26) / 2, lx = px + 10, rx = lx + colW + 6;
            drawCard(g, lx, by, colW, 156, false, false, accent, 0xCC080E1A);
            drawCard(g, rx, by, colW, 156, false, false, 0xFFFFD84D, 0xCC080E1A);

            g.drawString(font, "§b§lTHỐNG KÊ CHÚ THUẬT", lx + 8, by + 7, 0xFFFFFF, false);
            String[] stats = {
                    "§7Cấp bậc: §eCấp " + GojoJJKMod.ClientHudState.grade,
                    "§7Chú Lực: §b" + GojoJJKMod.ClientHudState.ce + "/" + GojoJJKMod.ClientHudState.maxCe,
                    "§7Ngón tay Sukuna: §4" + GojoJJKMod.ClientHudState.fingersEaten + "/20",
                    "§7Boss đã diệt: §c" + GojoJJKMod.ClientHudState.statBosses,
                    "§7Hắc Thiểm: §4" + GojoJJKMod.ClientHudState.statBlackFlashes,
                    "§7Phản Đòn Parry: §d" + GojoJJKMod.ClientHudState.statParries,
                    "§7Thắng Clash: §b" + GojoJJKMod.ClientHudState.statClashWins,
                    "§7Combo cao nhất: §e" + GojoJJKMod.ClientHudState.statMaxCombo,
                    "§7Tháp Vô Tận: §6Tầng " + GojoJJKMod.ClientHudState.endlessBestFloor
            };
            for (int i = 0; i < stats.length; i++) {
                g.drawString(font, stats[i], lx + 10, by + 25 + i * 13, 0xFFFFFF, false);
            }

            g.drawString(font, "§6§lNHIỆM VỤ CUỐI GAME", rx + 8, by + 7, 0xFFFFFF, false);
            int qm = GojoJJKMod.ClientHudState.questMask;
            String[] qNames = {"Thắng 1 Domain Clash", "Hạ Mahoraga bằng Tử", "Combo HONORED ONE", "Phá đảo Shinjuku 3v1", "Hạ Sukuna Heian 4 Tay"};
            for (int i = 0; i < 5; i++) {
                boolean done = (qm & (1 << i)) != 0;
                int qy = by + 26 + i * 24;
                g.drawString(font, (done ? "§a✓ " : "§e○ ") + "§f" + qNames[i], rx + 8, qy, 0xFFFFFF, false);
                g.drawString(font, done ? "§a   HOÀN THÀNH" : "§7   Chưa đạt", rx + 8, qy + 10, 0x94A3B8, false);
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) return super.mouseClicked(mx, my, button);
            int px = panelX(), py = panelY();

            if (inRect(mx, my, px + PANEL_W - 22, py + 7, 15, 15)) {
                playClick();
                this.onClose();
                return true;
            }
            int tabY = py + 28, tabW = (PANEL_W - 20 - 15) / 6;
            for (int i = 0; i < 6; i++) {
                if (inRect(mx, my, px + 10 + i * (tabW + 3), tabY, tabW, 18)) {
                    tab = i;
                    playClick();
                    return true;
                }
            }
            int by = py + 53;
            if (tab == 0) {
                int cardW = (PANEL_W - 29) / 4, cy = by + 14;
                for (int i = 0; i < 4; i++) {
                    if (inRect(mx, my, px + 10 + i * (cardW + 3), cy, cardW, 114)) {
                        sendMenu(GojoJJKMod.MENU_SWITCH_FORM, i, "");
                        playChime(i == 3 ? 0.9F : (i == 2 ? 1.55F : (i == 1 ? 0.65F : 1.3F)));
                        return true;
                    }
                }
                int qy = cy + 128, bw = (PANEL_W - 20 - 16) / 5;
                int[] acts = {GojoJJKMod.MENU_CYCLE_DOMAIN_MODE, GojoJJKMod.MENU_TOGGLE_FLASH, GojoJJKMod.MENU_TOGGLE_HUD_POS,
                        GojoJJKMod.MENU_CYCLE_LAG_MODE, GojoJJKMod.MENU_GIVE_KIT};
                for (int i = 0; i < 5; i++) {
                    if (inRect(mx, my, px + 10 + i * (bw + 4), qy, bw, 24)) { sendMenu(acts[i], 0, ""); playClick(); return true; }
                }
            } else if (tab == 1) {
                int cols = 4, cw = (PANEL_W - 20 - 12) / cols, ch = 52, sy = by + 16;
                for (int i = 0; i < 7; i++) {
                    if (inRect(mx, my, px + 10 + (i % cols) * (cw + 4), sy + (i / cols) * (ch + 6), cw, ch)) {
                        sendMenu(GojoJJKMod.MENU_START_STORY, i + 1, ""); playChime(1.1F); this.onClose(); return true;
                    }
                }
                if (inRect(mx, my, px + 10 + 3 * (cw + 4), sy + (ch + 6), cw, ch)) {
                    sendMenu(GojoJJKMod.MENU_STOP_CHALLENGE, 0, ""); playClick(); this.onClose(); return true;
                }
            } else if (tab == 2) {
                int mw = (PANEL_W - 20 - 9) / 4;
                int[] mActs = {GojoJJKMod.MENU_QUICK_DUEL, GojoJJKMod.MENU_START_ENDLESS, GojoJJKMod.MENU_START_SHIBUYA, GojoJJKMod.MENU_START_SHINJUKU};
                for (int i = 0; i < 4; i++) {
                    if (inRect(mx, my, px + 10 + i * (mw + 3), by, mw, 34)) { sendMenu(mActs[i], 0, ""); playChime(i == 0 ? 1.35F : 0.95F); this.onClose(); return true; }
                }
                int cols = 5, bw = (PANEL_W - 20 - 16) / cols, bh = 25, sy = by + 51;
                for (int i = 0; i < BOSS_LIST.length; i++) {
                    if (inRect(mx, my, px + 10 + (i % cols) * (bw + 4), sy + (i / cols) * (bh + 4), bw, bh)) {
                        sendMenu(GojoJJKMod.MENU_SUMMON_BOSS, 0, BOSS_LIST[i][0]); playChime(0.8F); this.onClose(); return true;
                    }
                }
                int ay = sy + 3 * (bh + 4) + 12, aw = (PANEL_W - 20 - 12) / 5;
                for (int i = 0; i < ALLY_LIST.length; i++) {
                    if (inRect(mx, my, px + 10 + i * (aw + 3), ay, aw, 24)) {
                        sendMenu(GojoJJKMod.MENU_SUMMON_ALLY, 0, ALLY_LIST[i][0]); playChime(1.35F); this.onClose(); return true;
                    }
                }
            } else if (tab == 3) {
                int cols = 5, cw = (PANEL_W - 20 - 12) / cols, ch = 58, sy = by + 13;
                for (int i = 0; i < 10; i++) {
                    if (inRect(mx, my, px + 10 + (i % cols) * (cw + 3), sy + (i / cols) * (ch + 6), cw, ch)) {
                        sendMenu(GojoJJKMod.MENU_WARP_MAP, i + 1, ""); playChime(1.2F); this.onClose(); return true;
                    }
                }
                int uy = sy + 2 * (ch + 6) + 8, uw = (PANEL_W - 28) / 3;
                int[] uActs = {GojoJJKMod.MENU_RETURN_HOME, GojoJJKMod.MENU_SPAWN_SHRINE_HERE, GojoJJKMod.MENU_SPAWN_SUPPLY_DROP};
                for (int i = 0; i < 3; i++) {
                    if (inRect(mx, my, px + 10 + i * (uw + 4), uy, uw, 26)) { sendMenu(uActs[i], 0, ""); playClick(); this.onClose(); return true; }
                }
            } else if (tab == 4) {
                int sw = (PANEL_W - 20 - 12) / 4, sy0 = by + 11;
                for (int i = 0; i < 4; i++) {
                    if (inRect(mx, my, px + 10 + i * (sw + 4), sy0, sw, 26)) {
                        sendMenu(GojoJJKMod.MENU_UPGRADE_TREE, i, ""); playChime(1.35F); return true;
                    }
                }
                int fy = sy0 + 38, cols = 5, cw = (PANEL_W - 20 - 16) / cols, ch = 26;
                for (int i = 0; i < FORGE_LIST.length; i++) {
                    if (inRect(mx, my, px + 10 + (i % cols) * (cw + 4), fy + (i / cols) * (ch + 4), cw, ch)) {
                        sendMenu(GojoJJKMod.MENU_QUICK_FORGE, i, ""); playChime(1.1F); return true;
                    }
                }
                int qy = fy + 2 * (ch + 4) + 12, bw = (PANEL_W - 20 - 18) / 7;
                int[] qActs = {GojoJJKMod.MENU_TOGGLE_VEIN, GojoJJKMod.MENU_TOGGLE_AUTOSMELT, GojoJJKMod.MENU_TOGGLE_MAGNET,
                        GojoJJKMod.MENU_TOGGLE_KEEPINV, GojoJJKMod.MENU_REPAIR_HELD, GojoJJKMod.MENU_DAY_WEATHER, GojoJJKMod.MENU_SCAN_ORES};
                for (int i = 0; i < 7; i++) {
                    if (inRect(mx, my, px + 10 + i * (bw + 3), qy, bw, 22)) {
                        sendMenu(qActs[i], 0, ""); playClick();
                        if (i >= 5) this.onClose();
                        return true;
                    }
                }
                int wy = qy + 28, ww = (PANEL_W - 20 - 9) / 4;
                for (int i = 0; i < 4; i++) {
                    if (inRect(mx, my, px + 10 + i * (ww + 3), wy, ww, 22)) {
                        sendMenu(i % 2 == 0 ? GojoJJKMod.MENU_WAYPOINT_SAVE : GojoJJKMod.MENU_WAYPOINT_WARP, (i / 2) + 1, "");
                        playChime(i % 2 == 0 ? 1.0F : 1.3F);
                        if (i % 2 == 1) this.onClose();
                        return true;
                    }
                }
            }
            return super.mouseClicked(mx, my, button);
        }
    }

    // ========================================================================
    // 2. MÀN HÌNH CHỌN 3 THẺ BUFF ROGUELIKE (THÁP VÔ TẬN)
    // ========================================================================

    public static class GojoBoonScreen extends Screen {
        private final int floor;
        private static final int CARD_W = 108, CARD_H = 148, GAP = 12;

        public GojoBoonScreen(int floor, int arg2) {
            super(Component.literal("Endless Boon Selection"));
            this.floor = floor;
        }

        @Override public boolean isPauseScreen() { return true; }

        @Override
        public void render(GuiGraphics g, int mx, int my, float partialTick) {
            this.renderBackground(g);
            int totalW = CARD_W * 3 + GAP * 2;
            int sx = (this.width - totalW) / 2, sy = (this.height - CARD_H) / 2 + 8;

            g.drawCenteredString(font, "§6§l✦ VƯỢT QUA TẦNG " + floor + " — CHỌN 1 BUFF SỨC MẠNH ✦",
                    this.width / 2, sy - 24, 0xFFFFE66D);
            g.drawCenteredString(font, "§7Nhấp vào thẻ để tiến lên Tầng " + (floor + 1),
                    this.width / 2, sy - 12, 0xCBD5E1);

            String[] titles = {"HẮC THIỂM", "DÒNG CHẢY", "PHÁ GIÁP"};
            String[] subs = {"CUỒNG BẠO", "VÔ HẠN", "CỰC HẠN"};
            String[][] bullets = {
                    {"§c+12% Hắc Thiểm", "§c+18% Sát thương", "§7Cộng dồn vô hạn"},
                    {"§b+35% Hồi Chú Lực", "§b-15% Hồi chiêu", "§aHồi đầy CE ngay"},
                    {"§6+35% Stagger Boss", "§aHồi 100% Máu ngay", "§7Phá giáp siêu tốc"}
            };
            int[] accents = {0xFFFF2842, 0xFF2CE8FF, 0xFFFFD84D};
            float[] iconUs = {160.0F, 0.0F, 128.0F};

            for (int i = 0; i < 3; i++) {
                int cx = sx + i * (CARD_W + GAP);
                boolean hov = inRect(mx, my, cx, sy, CARD_W, CARD_H);
                int cy = sy + (hov ? -5 : 0);
                drawCard(g, cx, cy, CARD_W, CARD_H, hov, hov, accents[i], 0xEE090F1D);
                drawBrackets(g, cx, cy, CARD_W, CARD_H, accents[i]);

                g.blit(GOJO_ICONS, cx + CARD_W / 2 - 16, cy + 16, 32, 32, iconUs[i], 0.0F, 32, 32, 256, 64);
                g.drawCenteredString(font, "§f§l" + titles[i], cx + CARD_W / 2, cy + 58, 0xFFFFFF);
                g.drawCenteredString(font, subs[i], cx + CARD_W / 2, cy + 69, accents[i]);
                g.fill(cx + 12, cy + 82, cx + CARD_W - 12, cy + 83, accents[i]);
                for (int b = 0; b < 3; b++) {
                    g.drawCenteredString(font, bullets[i][b], cx + CARD_W / 2, cy + 92 + b * 12, 0xE2E8F0);
                }
                int btnY = cy + CARD_H - 20;
                g.fill(cx + 10, btnY, cx + CARD_W - 10, btnY + 14, hov ? accents[i] : 0x66334155);
                g.drawCenteredString(font, hov ? "§0§lCHỌN" : "§fCHỌN", cx + CARD_W / 2, btnY + 3, 0xFFFFFF);
            }
            super.render(g, mx, my, partialTick);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) return super.mouseClicked(mx, my, button);
            int totalW = CARD_W * 3 + GAP * 2;
            int sx = (this.width - totalW) / 2, sy = (this.height - CARD_H) / 2 + 8;
            for (int i = 0; i < 3; i++) {
                if (inRect(mx, my, sx + i * (CARD_W + GAP), sy - 6, CARD_W, CARD_H + 6)) {
                    sendMenu(GojoJJKMod.MENU_CHOOSE_BOON, i + 1, "");
                    playChime(1.25F);
                    this.onClose();
                    return true;
                }
            }
            return super.mouseClicked(mx, my, button);
        }
    }
}
