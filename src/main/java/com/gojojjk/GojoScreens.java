package com.gojojjk;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Custom Anime-styled interactive GUI screens (Client-only).
 * Opened via keybind [K], /gojo menu, or automatically when choosing Endless Tower Boons.
 */
public class GojoScreens {

    private static final ResourceLocation GOJO_ICONS =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/gojo_hud_icons.png");
    private static final ResourceLocation SUKUNA_ICONS =
            new ResourceLocation(GojoJJKMod.MODID, "textures/gui/sukuna_hud_icons.png");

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
    // 1. BẢNG ĐIỀU KHIỂN JJK CHÍNH (GOJO ↔ SUKUNA, CỐT TRUYỆN, THÁP, BOSS, QUEST)
    // ========================================================================

    public static class GojoMenuScreen extends Screen {
        private static final int PANEL_W = 368;
        private static final int PANEL_H = 228;
        private int tab = 0;

        private static final String[] TABS = {"Nhân Vật", "Cốt Truyện", "Tháp & Boss", "Bản Đồ", "Hồ Sơ"};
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

        public GojoMenuScreen() {
            super(Component.literal("JJK Command Menu"));
        }

        @Override
        public boolean isPauseScreen() {
            return true;
        }

        private int panelX() { return (this.width - PANEL_W) / 2; }
        private int panelY() { return (this.height - PANEL_H) / 2; }

        @Override
        public void render(GuiGraphics g, int mx, int my, float partialTick) {
            this.renderBackground(g);
            boolean sukuna = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_SUKUNA_FORM) != 0;
            int accent = sukuna ? 0xFFFF243C : 0xFF2CE8FF;
            int accentDark = sukuna ? 0xFF7A0818 : 0xFF0055AA;
            int px = panelX();
            int py = panelY();

            // Dark glass frame
            g.fill(px - 2, py - 2, px + PANEL_W + 2, py + PANEL_H + 2, 0xCC02060F);
            g.fillGradient(px, py, px + PANEL_W, py + PANEL_H, 0xEB0A1020, 0xF2050812);
            g.fillGradient(px, py, px + PANEL_W, py + 3, accent, accentDark);
            drawBrackets(g, px, py, PANEL_W, PANEL_H, accent);

            // Header
            g.blit(sukuna ? SUKUNA_ICONS : GOJO_ICONS, px + 8, py + 7, 16, 16, sukuna ? 160.0F : 0.0F, 0.0F, 32, 32, 256, 64);
            g.drawString(font, sukuna ? "§c§lJUJUTSU KAISEN • §4RYOMEN SUKUNA" : "§b§lJUJUTSU KAISEN • §fSATORU GOJO",
                    px + 28, py + 11, 0xFFFFFF, true);

            // Close button
            int closeX = px + PANEL_W - 22;
            int closeY = py + 7;
            boolean closeHov = inRect(mx, my, closeX, closeY, 15, 15);
            g.fill(closeX, closeY, closeX + 15, closeY + 15, closeHov ? 0xCCDC2626 : 0x991E293B);
            g.drawCenteredString(font, "§f×", closeX + 8, closeY + 3, 0xFFFFFF);

            // 5 Tabs
            int tabY = py + 28;
            int tabW = (PANEL_W - 20 - 12) / 5;
            for (int i = 0; i < 5; i++) {
                int tx = px + 10 + i * (tabW + 3);
                boolean active = (tab == i);
                boolean hov = inRect(mx, my, tx, tabY, tabW, 18);
                drawCard(g, tx, tabY, tabW, 18, hov, active, accent, 0xCC0D1526);
                g.drawCenteredString(font, (active ? "§f§l" : "§7") + TABS[i], tx + tabW / 2, tabY + 5, 0xFFFFFF);
            }

            int bodyY = py + 53;
            switch (tab) {
                case 0 -> renderVesselTab(g, px, bodyY, mx, my, sukuna);
                case 1 -> renderStoryTab(g, px, bodyY, mx, my, accent);
                case 2 -> renderArenaTab(g, px, bodyY, mx, my, accent);
                case 3 -> renderMapTab(g, px, bodyY, mx, my, accent);
                default -> renderStatsTab(g, px, bodyY, accent);
            }
            super.render(g, mx, my, partialTick);
        }

        private void renderVesselTab(GuiGraphics g, int px, int by, int mx, int my, boolean sukuna) {
            g.drawString(font, "§7Chọn Hóa Thân (Dùng chung 1 ô Hotbar • bấm §e[G] §7đổi 5 chiêu)", px + 12, by, 0xCBD5E1, false);
            int cardW = (PANEL_W - 30) / 2;
            int cardH = 98;
            int gx = px + 10;
            int sx = gx + cardW + 10;
            int cy = by + 14;

            // Card: Satoru Gojo
            boolean gHov = inRect(mx, my, gx, cy, cardW, cardH);
            drawCard(g, gx, cy, cardW, cardH, gHov, !sukuna, 0xFF2CE8FF, 0xDD0A1424);
            g.blit(GOJO_ICONS, gx + 8, cy + 8, 22, 22, 128.0F, 0.0F, 32, 32, 256, 64);
            g.drawString(font, "§b§lSATORU GOJO", gx + 36, cy + 10, 0xFFFFFF, true);
            g.drawString(font, !sukuna ? "§a● ĐANG SỬ DỤNG" : "§7○ Nhấn để chuyển", gx + 36, cy + 21, 0xFFFFFF, false);
            g.drawString(font, "§9• Thương (Blue) & Liên Hoàn", gx + 10, cy + 40, 0xDCE8FF, false);
            g.drawString(font, "§c• Hách (Red) & §5Tử (Purple)", gx + 10, cy + 52, 0xDCE8FF, false);
            g.drawString(font, "§b• Vô Lượng Không Xứ (3 chế độ)", gx + 10, cy + 64, 0xDCE8FF, false);
            g.drawString(font, "§7• [R] Vô Hạ Hạn • [X] Lục Nhãn", gx + 10, cy + 78, 0x94A3B8, false);

            // Card: Ryomen Sukuna
            boolean sHov = inRect(mx, my, sx, cy, cardW, cardH);
            drawCard(g, sx, cy, cardW, cardH, sHov, sukuna, 0xFFFF243C, 0xDD190910);
            g.blit(SUKUNA_ICONS, sx + 8, cy + 8, 22, 22, 128.0F, 0.0F, 32, 32, 256, 64);
            g.drawString(font, "§c§lRYOMEN SUKUNA", sx + 36, cy + 10, 0xFFFFFF, true);
            g.drawString(font, sukuna ? "§a● ĐANG SỬ DỤNG" : "§7○ Nhấn để chuyển", sx + 36, cy + 21, 0xFFFFFF, false);
            g.drawString(font, "§c• Giải (Dismantle) & Bát (Cleave)", sx + 10, cy + 40, 0xFFE2E2, false);
            g.drawString(font, "§4• Nhện Cắt & §6Hỏa Tiễn Fuga", sx + 10, cy + 52, 0xFFE2E2, false);
            g.drawString(font, "§c• Phục Ma Ngự Trù Tử (Đền 3D!)", sx + 10, cy + 64, 0xFFE2E2, false);
            g.drawString(font, "§7• [R] Chú Giáp • [X] Huyết Bộ", sx + 10, cy + 78, 0x94A3B8, false);

            // Quick config buttons row
            int qy = cy + cardH + 14;
            g.drawString(font, "§7Tùy chỉnh nhanh:", px + 12, qy - 10, 0x94A3B8, false);
            boolean noFlash = (GojoJJKMod.ClientHudState.flags & GojoJJKMod.FLAG_NO_FLASH) != 0;
            String domName = switch (GojoJJKMod.ClientHudState.domainMode) {
                case 1 -> "0.2s";
                case 2 -> "Thu Nhỏ";
                default -> "Chuẩn";
            };
            String lagName = switch (GojoJJKMod.ClientHudState.lagMode) {
                case 0 -> "POTATO";
                case 1 -> "ULTRA";
                case 2 -> "AUTO";
                default -> "HIGH";
            };
            String[] labels = {
                    "LĐ: " + domName,
                    "Chớp: " + (noFlash ? "§eTẮT" : "§aBẬT"),
                    "HUD: " + (GojoJJKMod.ClientHudState.hudPos == 1 ? "PHẢI" : "TRÁI"),
                    "Lag: " + lagName,
                    "Nhận Kit"
            };
            int bw = (PANEL_W - 20 - 16) / 5;
            for (int i = 0; i < 5; i++) {
                int bx = px + 10 + i * (bw + 4);
                boolean hov = inRect(mx, my, bx, qy, bw, 24);
                drawCard(g, bx, qy, bw, 24, hov, false, 0xFF38BDF8, 0xDD0B1222);
                g.drawCenteredString(font, "§f" + labels[i], bx + bw / 2, qy + 8, 0xFFFFFF);
            }
            g.drawCenteredString(font, "§8Mẹo: Bấm [V] hoặc Chuột Phải khi Đọ Chưởng (Beam Clash) để thắng Boss!",
                    px + PANEL_W / 2, qy + 34, 0x64748B);
        }

        private void renderStoryTab(GuiGraphics g, int px, int by, int mx, int my, int accent) {
            int cleared = GojoJJKMod.ClientHudState.storyClearedMax;
            g.drawString(font, "§7Cốt truyện JJK (Đã vượt: §a" + cleared + "/7 chương§7)", px + 12, by, 0xCBD5E1, false);
            int cols = 4;
            int cw = (PANEL_W - 20 - 12) / cols;
            int ch = 48;
            int sy = by + 14;
            for (int i = 0; i < 7; i++) {
                int r = i / cols;
                int c = i % cols;
                int x = px + 10 + c * (cw + 4);
                int y = sy + r * (ch + 6);
                boolean done = (i + 1) <= cleared;
                boolean hov = inRect(mx, my, x, y, cw, ch);
                int col = (i >= 5) ? 0xFFFF2842 : (done ? 0xFF34D399 : accent);
                drawCard(g, x, y, cw, ch, hov, done, col, 0xDD0A1222);
                g.drawString(font, "§eCh." + (i + 1), x + 6, y + 6, 0xFFE66D, false);
                g.drawString(font, done ? "§a✓" : "§7▶", x + cw - 12, y + 6, 0xFFFFFF, false);
                g.drawString(font, "§f" + STORY_TITLES[i], x + 6, y + 22, 0xFFFFFF, false);
                g.drawString(font, i == 5 ? "§c3v1 Raid" : (i == 6 ? "§4Final Boss" : "§7Nhấn chơi"), x + 6, y + 34, 0x94A3B8, false);
            }
            // Stop button in slot 8
            int sx = px + 10 + 3 * (cw + 4);
            int sy2 = sy + (ch + 6);
            boolean sHov = inRect(mx, my, sx, sy2, cw, ch);
            drawCard(g, sx, sy2, cw, ch, sHov, false, 0xFFEF4444, 0xDD1A0B10);
            g.drawCenteredString(font, "§c■ DỪNG", sx + cw / 2, sy2 + 14, 0xFFFFFF);
            g.drawCenteredString(font, "§7Sự kiện hiện tại", sx + cw / 2, sy2 + 27, 0xCBD5E1);
            g.drawCenteredString(font, "§8Mỗi chương tự dựng Màn Chắn 3D (Veil) quanh đấu trường!",
                    px + PANEL_W / 2, by + 144, 0x64748B);
        }

        private void renderArenaTab(GuiGraphics g, int px, int by, int mx, int my, int accent) {
            int mw = (PANEL_W - 20 - 8) / 3;
            int mh = 34;
            String[] mTitles = {"§6🗼 Tháp Vô Tận", "§5⚔ Shibuya Raid", "§c🔥 Shinjuku 3v1"};
            String[] mSubs = {
                    "Kỷ lục: Tầng " + GojoJJKMod.ClientHudState.endlessBestFloor,
                    "3 đợt + Rương",
                    "Sukuna+Maho+Agito"
            };
            int[] mCols = {0xFFFFD84D, 0xFFB83BFF, 0xFFFF243C};
            for (int i = 0; i < 3; i++) {
                int x = px + 10 + i * (mw + 4);
                boolean hov = inRect(mx, my, x, by, mw, mh);
                drawCard(g, x, by, mw, mh, hov, false, mCols[i], 0xDD0B1424);
                g.drawCenteredString(font, mTitles[i], x + mw / 2, by + 7, 0xFFFFFF);
                g.drawCenteredString(font, "§7" + mSubs[i], x + mw / 2, by + 20, 0xCBD5E1);
            }

            g.drawString(font, "§7Triệu hồi Boss Đặc Cấp (15 nhân vật 3D):", px + 12, by + 40, 0x94A3B8, false);
            int cols = 5;
            int bw = (PANEL_W - 20 - 16) / cols;
            int bh = 28;
            int sy = by + 52;
            for (int i = 0; i < BOSS_LIST.length; i++) {
                int r = i / cols;
                int c = i % cols;
                int x = px + 10 + c * (bw + 4);
                int y = sy + r * (bh + 4);
                boolean hov = inRect(mx, my, x, y, bw, bh);
                int col = Integer.parseUnsignedInt(BOSS_LIST[i][3].substring(2), 16);
                drawCard(g, x, y, bw, bh, hov, false, col, 0xDD09101E);
                g.drawString(font, "§f" + BOSS_LIST[i][1], x + 5, y + 5, 0xFFFFFF, false);
                g.drawString(font, "§7" + BOSS_LIST[i][2], x + 5, y + 16, 0x94A3B8, false);
            }
        }

        private void renderMapTab(GuiGraphics g, int px, int by, int mx, int my, int accent) {
            g.drawString(font, "§7Bản Đồ JJK & Tiện Ích Sinh Tồn (Giữ Shift để đào 1 block)", px + 12, by, 0xCBD5E1, false);
            String[][] maps = {
                    {"§d🏙 Ngã Tư Shibuya", "Đường phố neon & tòa nhà", "0xFFB83BFF"},
                    {"§b⛩ Trường Chú Thuật", "Võ đường, Đền & Bàn Rèn", "0xFF2CE8FF"},
                    {"§c🌋 Chiến Trường Shinjuku", "Đấu trường đổ nát 3v1", "0xFFFF243C"},
                    {"§4🩸 Miếu Phục Ma", "Hồ dung nham & Torii đỏ", "0xFFFF4D2E"},
            };
            int mw = (PANEL_W - 26) / 2;
            int mh = 36;
            int sy = by + 13;
            for (int i = 0; i < 4; i++) {
                int x = px + 10 + (i % 2) * (mw + 6);
                int y = sy + (i / 2) * (mh + 5);
                boolean hov = inRect(mx, my, x, y, mw, mh);
                int col = Integer.parseUnsignedInt(maps[i][2].substring(2), 16);
                drawCard(g, x, y, mw, mh, hov, false, col, 0xDD0B1222);
                g.drawString(font, maps[i][0], x + 8, y + 7, 0xFFFFFF, true);
                g.drawString(font, "§7" + maps[i][1], x + 8, y + 20, 0xCBD5E1, false);
            }
            int uy = sy + 2 * (mh + 5) + 4;
            int uw = (PANEL_W - 28) / 3;
            String[] uLabels = {"§a🏠 Về Nhà", "§e⛩ Miếu Kho Báu", "§6✦ Hòm Tiếp Tế"};
            int[] uCols = {0xFF34D399, 0xFFFFD84D, 0xFFFFAA22};
            for (int i = 0; i < 3; i++) {
                int x = px + 10 + i * (uw + 4);
                drawCard(g, x, uy, uw, 22, inRect(mx, my, x, uy, uw, 22), false, uCols[i], 0xDD0D1624);
                g.drawCenteredString(font, uLabels[i], x + uw / 2, uy + 7, 0xFFFFFF);
            }

            // Anti-Grind Survival QoL Row
            int qy = uy + 34;
            g.drawString(font, "§7Tiện ích Chú Thuật Sư (tự Haste • Jump • Nhìn Đêm • Chống Rơi):", px + 12, qy - 10, 0x94A3B8, false);
            int fl = GojoJJKMod.ClientHudState.flags;
            boolean veinOn = (fl & GojoJJKMod.FLAG_VEIN_OFF) == 0;
            boolean smeltOn = (fl & GojoJJKMod.FLAG_SMELT_OFF) == 0;
            boolean magOn = (fl & GojoJJKMod.FLAG_MAGNET_OFF) == 0;
            String[] qLabels = {
                    (veinOn ? "§a" : "§c") + "Đào Chuỗi",
                    (smeltOn ? "§a" : "§c") + "Tự Nung",
                    (magOn ? "§a" : "§c") + "Hút Đồ",
                    "§eGiữ Đồ",
                    "§bSửa+No"
            };
            int bw = (PANEL_W - 20 - 16) / 5;
            for (int i = 0; i < 5; i++) {
                int bx = px + 10 + i * (bw + 4);
                boolean hov = inRect(mx, my, bx, qy, bw, 24);
                drawCard(g, bx, qy, bw, 24, hov, (i == 0 && veinOn) || (i == 1 && smeltOn) || (i == 2 && magOn), 0xFF38BDF8, 0xDD0B1222);
                g.drawCenteredString(font, qLabels[i], bx + bw / 2, qy + 8, 0xFFFFFF);
            }
            g.drawCenteredString(font, "§8Đào 1 quặng/cây = gom cả mạch (+3 XP Chú Thuật/quặng • 25% rơi Mảnh Chú Lực!)",
                    px + PANEL_W / 2, qy + 32, 0x64748B);
        }

        private void renderStatsTab(GuiGraphics g, int px, int by, int accent) {
            int colW = (PANEL_W - 26) / 2;
            int lx = px + 10;
            int rx = lx + colW + 6;
            drawCard(g, lx, by, colW, 148, false, false, accent, 0xCC080E1A);
            drawCard(g, rx, by, colW, 148, false, false, 0xFFFFD84D, 0xCC080E1A);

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
                g.drawString(font, stats[i], lx + 10, by + 23 + i * 13, 0xFFFFFF, false);
            }

            g.drawString(font, "§6§lNHIỆM VỤ CUỐI GAME", rx + 8, by + 7, 0xFFFFFF, false);
            int qm = GojoJJKMod.ClientHudState.questMask;
            String[] qNames = {
                    "Thắng 1 Domain Clash",
                    "Hạ Mahoraga bằng Tử",
                    "Combo HONORED ONE",
                    "Phá đảo Shinjuku 3v1",
                    "Hạ Sukuna Heian 4 Tay"
            };
            for (int i = 0; i < 5; i++) {
                boolean done = (qm & (1 << i)) != 0;
                int qy = by + 26 + i * 22;
                g.drawString(font, (done ? "§a✓ " : "§e○ ") + "§f" + qNames[i], rx + 8, qy, 0xFFFFFF, false);
                g.drawString(font, done ? "§a   HOÀN THÀNH" : "§7   Chưa đạt", rx + 8, qy + 10, 0x94A3B8, false);
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            if (button != 0) return super.mouseClicked(mx, my, button);
            int px = panelX();
            int py = panelY();

            // Close
            if (inRect(mx, my, px + PANEL_W - 22, py + 7, 15, 15)) {
                playClick();
                this.onClose();
                return true;
            }

            // 5 Tabs
            int tabY = py + 28;
            int tabW = (PANEL_W - 20 - 12) / 5;
            for (int i = 0; i < 5; i++) {
                int tx = px + 10 + i * (tabW + 3);
                if (inRect(mx, my, tx, tabY, tabW, 18)) {
                    tab = i;
                    playClick();
                    return true;
                }
            }

            int bodyY = py + 53;
            if (tab == 0) {
                int cardW = (PANEL_W - 30) / 2;
                int cy = bodyY + 14;
                if (inRect(mx, my, px + 10, cy, cardW, 98)) {
                    sendMenu(GojoJJKMod.MENU_SWITCH_FORM, 0, "");
                    playChime(1.3F);
                    return true;
                }
                if (inRect(mx, my, px + 20 + cardW, cy, cardW, 98)) {
                    sendMenu(GojoJJKMod.MENU_SWITCH_FORM, 1, "");
                    playChime(0.65F);
                    return true;
                }
                int qy = cy + 112;
                int bw = (PANEL_W - 20 - 16) / 5;
                int[] acts = {
                        GojoJJKMod.MENU_CYCLE_DOMAIN_MODE,
                        GojoJJKMod.MENU_TOGGLE_FLASH,
                        GojoJJKMod.MENU_TOGGLE_HUD_POS,
                        GojoJJKMod.MENU_CYCLE_LAG_MODE,
                        GojoJJKMod.MENU_GIVE_KIT
                };
                for (int i = 0; i < 5; i++) {
                    int bx = px + 10 + i * (bw + 4);
                    if (inRect(mx, my, bx, qy, bw, 24)) {
                        sendMenu(acts[i], 0, "");
                        playClick();
                        return true;
                    }
                }
            } else if (tab == 1) {
                int cols = 4;
                int cw = (PANEL_W - 20 - 12) / cols;
                int ch = 48;
                int sy = bodyY + 14;
                for (int i = 0; i < 7; i++) {
                    int x = px + 10 + (i % cols) * (cw + 4);
                    int y = sy + (i / cols) * (ch + 6);
                    if (inRect(mx, my, x, y, cw, ch)) {
                        sendMenu(GojoJJKMod.MENU_START_STORY, i + 1, "");
                        playChime(1.1F);
                        this.onClose();
                        return true;
                    }
                }
                if (inRect(mx, my, px + 10 + 3 * (cw + 4), sy + (ch + 6), cw, ch)) {
                    sendMenu(GojoJJKMod.MENU_STOP_CHALLENGE, 0, "");
                    playClick();
                    this.onClose();
                    return true;
                }
            } else if (tab == 2) {
                int mw = (PANEL_W - 20 - 8) / 3;
                int[] modeActs = {GojoJJKMod.MENU_START_ENDLESS, GojoJJKMod.MENU_START_SHIBUYA, GojoJJKMod.MENU_START_SHINJUKU};
                for (int i = 0; i < 3; i++) {
                    int x = px + 10 + i * (mw + 4);
                    if (inRect(mx, my, x, bodyY, mw, 34)) {
                        sendMenu(modeActs[i], 0, "");
                        playChime(0.95F);
                        this.onClose();
                        return true;
                    }
                }
                int cols = 5;
                int bw = (PANEL_W - 20 - 16) / cols;
                int bh = 28;
                int sy = bodyY + 52;
                for (int i = 0; i < BOSS_LIST.length; i++) {
                    int x = px + 10 + (i % cols) * (bw + 4);
                    int y = sy + (i / cols) * (bh + 4);
                    if (inRect(mx, my, x, y, bw, bh)) {
                        sendMenu(GojoJJKMod.MENU_SUMMON_BOSS, 0, BOSS_LIST[i][0]);
                        playChime(0.8F);
                        this.onClose();
                        return true;
                    }
                }
            } else if (tab == 3) {
                int mw = (PANEL_W - 26) / 2;
                int mh = 36;
                int sy = bodyY + 13;
                for (int i = 0; i < 4; i++) {
                    int x = px + 10 + (i % 2) * (mw + 6);
                    int y = sy + (i / 2) * (mh + 5);
                    if (inRect(mx, my, x, y, mw, mh)) {
                        sendMenu(GojoJJKMod.MENU_WARP_MAP, i + 1, "");
                        playChime(1.15F);
                        this.onClose();
                        return true;
                    }
                }
                int uy = sy + 2 * (mh + 5) + 4;
                int uw = (PANEL_W - 28) / 3;
                int[] uActs = {GojoJJKMod.MENU_RETURN_HOME, GojoJJKMod.MENU_SPAWN_SHRINE_HERE, GojoJJKMod.MENU_SPAWN_SUPPLY_DROP};
                for (int i = 0; i < 3; i++) {
                    int x = px + 10 + i * (uw + 4);
                    if (inRect(mx, my, x, uy, uw, 22)) {
                        sendMenu(uActs[i], 0, "");
                        playClick();
                        this.onClose();
                        return true;
                    }
                }
                int qy = uy + 34;
                int bw = (PANEL_W - 20 - 16) / 5;
                int[] qActs = {
                        GojoJJKMod.MENU_TOGGLE_VEIN,
                        GojoJJKMod.MENU_TOGGLE_AUTOSMELT,
                        GojoJJKMod.MENU_TOGGLE_MAGNET,
                        GojoJJKMod.MENU_TOGGLE_KEEPINV,
                        GojoJJKMod.MENU_REPAIR_HELD
                };
                for (int i = 0; i < 5; i++) {
                    int bx = px + 10 + i * (bw + 4);
                    if (inRect(mx, my, bx, qy, bw, 24)) {
                        sendMenu(qActs[i], 0, "");
                        playClick();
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
        private final int unusedArg;
        private static final int CARD_W = 108;
        private static final int CARD_H = 148;
        private static final int GAP = 12;

        public GojoBoonScreen(int floor, int arg2) {
            super(Component.literal("Endless Boon Selection"));
            this.floor = floor;
            this.unusedArg = arg2;
        }

        @Override
        public boolean isPauseScreen() {
            return true;
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float partialTick) {
            this.renderBackground(g);
            int totalW = CARD_W * 3 + GAP * 2;
            int sx = (this.width - totalW) / 2;
            int sy = (this.height - CARD_H) / 2 + 8;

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
                int lift = hov ? -5 : 0;
                int cy = sy + lift;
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
            int sx = (this.width - totalW) / 2;
            int sy = (this.height - CARD_H) / 2 + 8;
            for (int i = 0; i < 3; i++) {
                int cx = sx + i * (CARD_W + GAP);
                if (inRect(mx, my, cx, sy - 6, CARD_W, CARD_H + 6)) {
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
