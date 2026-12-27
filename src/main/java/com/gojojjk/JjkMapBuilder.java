package com.gojojjk;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/**
 * JJK playable battle maps (4 themed arenas) + survival Overworld Cursed Shrines.
 */
public class JjkMapBuilder {

    public static final int MAP_SHIBUYA = 1;
    public static final int MAP_JUJUTSU_HIGH = 2;
    public static final int MAP_SHINJUKU = 3;
    public static final int MAP_SHRINE = 4;
    public static final int MAP_DAGON_BEACH = 5;
    public static final int MAP_ICE_PEAK = 6;
    public static final int MAP_VOID_SANCTUARY = 7;
    public static final int MAP_SENDAI_COLONY = 8;
    public static final int MAP_TOMB_STAR = 9;
    public static final int MAP_SHINJUKU_SKY = 10;

    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final Random RNG = new Random();

    private static void set(ServerLevel lvl, int x, int y, int z, BlockState st) {
        lvl.setBlock(new BlockPos(x, y, z), st, FLAGS);
    }

    public static void warpToMap(ServerPlayer player, int mapId) {
        int id = Math.max(1, Math.min(10, mapId));
        CompoundTag data = GojoJJKMod.getSurvivalData(player);
        // Save player's real survival home if they aren't already inside an arena zone
        if (player.getX() < 2200 || player.getY() < 110) {
            data.putDouble("jjk_home_x", player.getX());
            data.putDouble("jjk_home_y", player.getY());
            data.putDouble("jjk_home_z", player.getZ());
            data.putBoolean("jjk_has_home", true);
        }

        ServerLevel overworld = player.server.overworld();
        BlockPos origin = new BlockPos(2400 + id * 320, 120, 2400);
        int ox = origin.getX(), oy = origin.getY(), oz = origin.getZ();

        // Build map arena on-demand if floor marker isn't present yet
        if (overworld.getBlockState(origin.below(2)).isAir()) {
            buildArenaBase(overworld, ox, oy, oz, id);
        }

        player.teleportTo(overworld, ox + 0.5, oy + 1.2, oz + 12.5, 180.0F, 0.0F);
        player.fallDistance = 0.0F;
        overworld.playSound(null, ox + 0.5, oy + 1.0, oz + 12.5,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.15F);

        String title = switch (id) {
            case MAP_SHIBUYA -> "§d§l🏙 NGÃ TƯ SHIBUYA";
            case MAP_JUJUTSU_HIGH -> "§b§l⛩ TRƯỜNG CHÚ THUẬT TOKYO";
            case MAP_SHINJUKU -> "§c§l🌋 CHIẾN TRƯỜNG SHINJUKU";
            case MAP_SHRINE -> "§4§l🩸 MIẾU PHỤC MA";
            case MAP_DAGON_BEACH -> "§b§l🏝 BÃI BIỂN DAGON";
            case MAP_ICE_PEAK -> "§3§l❄ ĐỈNH BĂNG URAUME";
            case MAP_VOID_SANCTUARY -> "§5§l🌌 VÔ LƯỢNG TINH CẦU";
            case MAP_SENDAI_COLONY -> "§6§l🌇 TỬ DIỆT SENDAI";
            case MAP_TOMB_STAR -> "§3§l🏛 LĂNG MỘ TINH CUNG";
            default -> "§b§l🏙 ĐỈNH THÁP SHINJUKU";
        };
        String sub = "§7Dùng §e[M] → Bản Đồ → Về Nhà §7để quay lại sinh tồn bất cứ lúc nào!";
        GojoJJKMod.sendTitle(player, title, sub, 6, 52, 12);
        GojoJJKMod.sendVfx(overworld, GojoVfxRenderer.VFX_VEIL, new Vec3(ox + 0.5, oy, oz + 0.5), Vec3.ZERO,
                25.0F, 25.0F, id == MAP_SHRINE ? 0x3D0812 : 0x1B0D36,
                id == MAP_SHRINE ? 0xFF2842 : (id == MAP_JUJUTSU_HIGH ? 0x2CE8FF : 0xA83BFF), 220);
    }

    public static void returnHome(ServerPlayer player) {
        CompoundTag data = GojoJJKMod.getSurvivalData(player);
        ServerLevel overworld = player.server.overworld();
        if (data.getBoolean("jjk_has_home")) {
            double hx = data.getDouble("jjk_home_x");
            double hy = data.getDouble("jjk_home_y");
            double hz = data.getDouble("jjk_home_z");
            player.teleportTo(overworld, hx, hy + 0.3, hz, player.getYRot(), player.getXRot());
            player.fallDistance = 0.0F;
            player.sendSystemMessage(Component.literal("§a[Bản Đồ] Đã quay về vị trí Sinh Tồn ban đầu!"));
        } else {
            BlockPos sp = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, sp.getX() + 0.5, sp.getY() + 1.0, sp.getZ() + 0.5, 0.0F, 0.0F);
            player.sendSystemMessage(Component.literal("§a[Bản Đồ] Đã quay về điểm Spawn chính!"));
        }
        overworld.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.2F);
    }

    private static void buildArenaBase(ServerLevel lvl, int ox, int oy, int oz, int mapId) {
        int r = 22;
        // Clear air & lay solid base
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                set(lvl, ox + dx, oy - 2, oz + dz, Blocks.OBSIDIAN.defaultBlockState());
                set(lvl, ox + dx, oy - 1, oz + dz, Blocks.STONE.defaultBlockState());
                for (int dy = 0; dy <= 14; dy++) {
                    set(lvl, ox + dx, oy + dy, oz + dz, Blocks.AIR.defaultBlockState());
                }
            }
        }
        switch (mapId) {
            case MAP_SHIBUYA -> buildShibuya(lvl, ox, oy, oz, r);
            case MAP_JUJUTSU_HIGH -> buildJujutsuHigh(lvl, ox, oy, oz, r);
            case MAP_SHINJUKU -> buildShinjuku(lvl, ox, oy, oz, r);
            case MAP_SHRINE -> buildMalevolentShrine(lvl, ox, oy, oz, r);
            case MAP_DAGON_BEACH -> buildDagonBeach(lvl, ox, oy, oz, r);
            case MAP_ICE_PEAK -> buildIcePeak(lvl, ox, oy, oz, r);
            case MAP_VOID_SANCTUARY -> buildVoidSanctuary(lvl, ox, oy, oz, r);
            case MAP_SENDAI_COLONY -> buildSendaiColony(lvl, ox, oy, oz, r);
            case MAP_TOMB_STAR -> buildTombStar(lvl, ox, oy, oz, r);
            default -> buildShinjukuSky(lvl, ox, oy, oz, r);
        }
    }

    private static void buildShibuya(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState asphalt = Blocks.GRAY_CONCRETE.defaultBlockState();
        BlockState sidewalk = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState stripe = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState glass = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
        BlockState frame = Blocks.BLACK_CONCRETE.defaultBlockState();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean road = Math.abs(dx) <= 6 || Math.abs(dz) <= 6;
                BlockState floor = road ? asphalt : sidewalk;
                if (road && ((Math.abs(dz) >= 5 && Math.abs(dz) <= 8 && Math.abs(dx) % 2 == 0)
                        || (Math.abs(dx) >= 5 && Math.abs(dx) <= 8 && Math.abs(dz) % 2 == 0))) {
                    floor = stripe;
                }
                set(lvl, ox + dx, oy - 1, oz + dz, floor);
            }
        }
        // 4 neon corner skyscrapers
        int[][] corners = {{-16, -16}, {10, -16}, {-16, 10}, {10, 10}};
        for (int[] c : corners) {
            int sx = ox + c[0], sz = oz + c[1];
            for (int dx = 0; dx < 7; dx++) {
                for (int dz = 0; dz < 7; dz++) {
                    for (int dy = 0; dy < 12; dy++) {
                        boolean wall = dx == 0 || dx == 6 || dz == 0 || dz == 6 || dy == 11;
                        if (wall) {
                            BlockState b = (dy % 3 == 1 && (dx + dz) % 2 == 0) ? glass : frame;
                            if (dy == 11 && (dx == 3 || dz == 3)) b = Blocks.SEA_LANTERN.defaultBlockState();
                            set(lvl, sx + dx, oy + dy, sz + dz, b);
                        }
                    }
                }
            }
        }
        // Streetlamps
        for (int[] lp : new int[][]{{-8, -8}, {8, -8}, {-8, 8}, {8, 8}}) {
            for (int dy = 0; dy < 4; dy++) set(lvl, ox + lp[0], oy + dy, oz + lp[1], Blocks.IRON_BARS.defaultBlockState());
            set(lvl, ox + lp[0], oy + 4, oz + lp[1], Blocks.SHROOMLIGHT.defaultBlockState());
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 16), 6, true);
    }

    private static void buildJujutsuHigh(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState path = Blocks.COBBLESTONE.defaultBlockState();
        BlockState red = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState wood = Blocks.DARK_OAK_PLANKS.defaultBlockState();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean p = Math.abs(dx) <= 2 || (dz <= -8 && dz >= -18 && Math.abs(dx) <= 9);
                set(lvl, ox + dx, oy - 1, oz + dz, p ? path : grass);
            }
        }
        // Grand crimson Torii Gate at entrance (z = +5)
        buildToriiGate(lvl, ox, oy, oz + 5, 4, 7, red);
        // Dojo hall at north (z = -12)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -17; dz <= -9; dz++) {
                set(lvl, ox + dx, oy - 1, oz + dz, wood);
                boolean wall = Math.abs(dx) == 6 || dz == -17 || dz == -9;
                if (wall && !(dz == -9 && Math.abs(dx) <= 1)) {
                    for (int dy = 0; dy < 5; dy++) {
                        set(lvl, ox + dx, oy + dy, oz + dz, dy == 2 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.DARK_OAK_LOG.defaultBlockState());
                    }
                }
                set(lvl, ox + dx, oy + 5, oz + dz, Blocks.DARK_OAK_SLAB.defaultBlockState());
            }
        }
        set(lvl, ox - 3, oy, oz - 15, Blocks.CRAFTING_TABLE.defaultBlockState());
        set(lvl, ox + 3, oy, oz - 15, Blocks.ANVIL.defaultBlockState());
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 15), 8, false);

        // Sakura trees along courtyard
        for (int[] tp : new int[][]{{-11, 2}, {11, 2}, {-11, -6}, {11, -6}}) {
            for (int dy = 0; dy < 4; dy++) set(lvl, ox + tp[0], oy + dy, oz + tp[1], Blocks.CHERRY_LOG.defaultBlockState());
            for (int lx = -2; lx <= 2; lx++) {
                for (int lz = -2; lz <= 2; lz++) {
                    if (Math.abs(lx) + Math.abs(lz) <= 3) {
                        set(lvl, ox + tp[0] + lx, oy + 4, oz + tp[1] + lz, Blocks.CHERRY_LEAVES.defaultBlockState());
                        if (Math.abs(lx) <= 1 && Math.abs(lz) <= 1) {
                            set(lvl, ox + tp[0] + lx, oy + 5, oz + tp[1] + lz, Blocks.CHERRY_LEAVES.defaultBlockState());
                        }
                    }
                }
            }
            set(lvl, ox + tp[0], oy, oz + tp[1] + 2, Blocks.LANTERN.defaultBlockState());
        }
    }

    private static void buildShinjuku(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState deep = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState basalt = Blocks.BASALT.defaultBlockState();
        BlockState magma = Blocks.MAGMA_BLOCK.defaultBlockState();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                int d2 = dx * dx + dz * dz;
                BlockState f = (d2 < 20) ? magma : ((dx + dz) % 3 == 0 ? basalt : deep);
                set(lvl, ox + dx, oy - 1, oz + dz, f);
            }
        }
        // Ruined skyscraper pillars around perimeter
        int[][] ruins = {{-15, -15}, {12, -14}, {-14, 12}, {13, 12}};
        for (int[] rp : ruins) {
            int h = 6 + Math.abs(rp[0] % 5);
            for (int dx = 0; dx < 5; dx++) {
                for (int dz = 0; dz < 5; dz++) {
                    if (dx == 0 || dx == 4 || dz == 0 || dz == 4) {
                        for (int dy = 0; dy < h; dy++) {
                            if (RNG.nextFloat() > 0.22F) {
                                set(lvl, ox + rp[0] + dx, oy + dy, oz + rp[1] + dz,
                                        dy % 2 == 0 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 16), 8, true);
    }

    private static void buildMalevolentShrine(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState black = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        BlockState red = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState lava = Blocks.LAVA.defaultBlockState();

        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > r - 2) {
                    set(lvl, ox + dx, oy - 1, oz + dz, lava);
                } else if (dist > r - 5) {
                    set(lvl, ox + dx, oy - 1, oz + dz, red);
                } else {
                    set(lvl, ox + dx, oy - 1, oz + dz, (dx == 0 || dz == 0) ? red : black);
                }
            }
        }
        // Central grand crimson Torii altar
        buildToriiGate(lvl, ox, oy, oz - 4, 5, 9, Blocks.RED_NETHER_BRICKS.defaultBlockState());
        for (int[] sp : new int[][]{{-6, -6}, {6, -6}, {-6, 6}, {6, 6}}) {
            set(lvl, ox + sp[0], oy, oz + sp[1], Blocks.SOUL_SAND.defaultBlockState());
            set(lvl, ox + sp[0], oy + 1, oz + sp[1], Blocks.SOUL_FIRE.defaultBlockState());
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 10), 10, true);
    }

    private static void buildDagonBeach(ServerLevel lvl, int ox, int oy, int oz, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > r - 4) set(lvl, ox + dx, oy - 1, oz + dz, Blocks.WATER.defaultBlockState());
                else if (dist > r - 7) set(lvl, ox + dx, oy - 1, oz + dz, Blocks.SMOOTH_SANDSTONE.defaultBlockState());
                else set(lvl, ox + dx, oy - 1, oz + dz, Blocks.SAND.defaultBlockState());
            }
        }
        // Palm trees & glowing coral pavilion
        for (int[] tp : new int[][]{{-10, -8}, {10, -8}, {-10, 7}, {10, 7}}) {
            for (int dy = 0; dy < 5; dy++) set(lvl, ox + tp[0], oy + dy, oz + tp[1], Blocks.JUNGLE_LOG.defaultBlockState());
            for (int lx = -2; lx <= 2; lx++) {
                set(lvl, ox + tp[0] + lx, oy + 5, oz + tp[1], Blocks.JUNGLE_LEAVES.defaultBlockState());
                set(lvl, ox + tp[0], oy + 5, oz + tp[1] + lx, Blocks.JUNGLE_LEAVES.defaultBlockState());
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -12; dz <= -8; dz++) {
                set(lvl, ox + dx, oy - 1, oz + dz, Blocks.OAK_PLANKS.defaultBlockState());
                if (Math.abs(dx) == 3 && (dz == -12 || dz == -8)) {
                    for (int dy = 0; dy < 4; dy++) set(lvl, ox + dx, oy + dy, oz + dz, Blocks.OAK_FENCE.defaultBlockState());
                }
                set(lvl, ox + dx, oy + 4, oz + dz, Blocks.LIGHT_BLUE_WOOL.defaultBlockState());
            }
        }
        set(lvl, ox, oy + 3, oz - 10, Blocks.SEA_LANTERN.defaultBlockState());
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 10), 8, true);
    }

    private static void buildIcePeak(ServerLevel lvl, int ox, int oy, int oz, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                set(lvl, ox + dx, oy - 1, oz + dz, (dx * dx + dz * dz < 140)
                        ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState());
            }
        }
        // Towering blue-ice crystal spires
        for (int[] sp : new int[][]{{-12, -12, 9}, {12, -12, 10}, {-13, 10, 7}, {13, 10, 8}, {0, -15, 11}}) {
            for (int dy = 0; dy < sp[2]; dy++) {
                int w = dy < sp[2] / 2 ? 1 : 0;
                for (int px = -w; px <= w; px++) {
                    for (int pz = -w; pz <= w; pz++) {
                        set(lvl, ox + sp[0] + px, oy + dy, oz + sp[1] + pz,
                                dy == 2 && px == 0 && pz == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState());
                    }
                }
            }
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 11), 8, true);
    }

    private static void buildVoidSanctuary(ServerLevel lvl, int ox, int oy, int oz, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= 11 || Math.abs(dx) <= 2 || Math.abs(dz) <= 2) {
                    BlockState b = (dist <= 2) ? Blocks.SEA_LANTERN.defaultBlockState()
                            : ((dx + dz) % 4 == 0 ? Blocks.AMETHYST_BLOCK.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState());
                    set(lvl, ox + dx, oy - 1, oz + dz, b);
                } else {
                    set(lvl, ox + dx, oy - 1, oz + dz, Blocks.BLACK_CONCRETE.defaultBlockState());
                }
            }
        }
        for (int[] pp : new int[][]{{-16, -16}, {16, -16}, {-16, 16}, {16, 16}}) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    set(lvl, ox + pp[0] + dx, oy - 1, oz + pp[1] + dz, Blocks.AMETHYST_BLOCK.defaultBlockState());
                }
            }
            for (int dy = 0; dy < 5; dy++) set(lvl, ox + pp[0], oy + dy, oz + pp[1], Blocks.END_ROD.defaultBlockState());
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 8), 10, true);
    }

    private static void buildSendaiColony(ServerLevel lvl, int ox, int oy, int oz, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean bridge = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
                set(lvl, ox + dx, oy - 1, oz + dz, bridge ? Blocks.CYAN_TERRACOTTA.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
            }
        }
        // Jump pads + 4 corner elevated battle rooftops
        for (int[] jp : new int[][]{{-6, 0}, {6, 0}, {0, -6}, {0, 6}}) {
            set(lvl, ox + jp[0], oy - 1, oz + jp[1], Blocks.SLIME_BLOCK.defaultBlockState());
        }
        for (int[] rt : new int[][]{{-14, -14}, {9, -14}, {-14, 9}, {9, 9}}) {
            for (int dx = 0; dx < 6; dx++) {
                for (int dz = 0; dz < 6; dz++) {
                    set(lvl, ox + rt[0] + dx, oy + 4, oz + rt[1] + dz, Blocks.STONE_BRICKS.defaultBlockState());
                    if (dx == 0 || dx == 5 || dz == 0 || dz == 5) {
                        set(lvl, ox + rt[0] + dx, oy + 5, oz + rt[1] + dz, Blocks.IRON_BARS.defaultBlockState());
                    }
                }
            }
            set(lvl, ox + rt[0] + 2, oy + 5, oz + rt[1] + 2, Blocks.SHROOMLIGHT.defaultBlockState());
        }
        placeLootChest(lvl, new BlockPos(ox - 12, oy + 5, oz - 12), 7, true);
        placeLootChest(lvl, new BlockPos(ox + 12, oy + 5, oz + 12), 7, true);
    }

    private static void buildTombStar(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState tile = Blocks.DEEPSLATE_TILES.defaultBlockState();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean canal = (Math.abs(dx) == 5 || Math.abs(dz) == 5) && Math.abs(dx) <= 16 && Math.abs(dz) <= 16;
                if (canal) {
                    set(lvl, ox + dx, oy - 2, oz + dz, Blocks.SEA_LANTERN.defaultBlockState());
                    set(lvl, ox + dx, oy - 1, oz + dz, Blocks.WATER.defaultBlockState());
                } else {
                    set(lvl, ox + dx, oy - 1, oz + dz, ((dx + dz) % 2 == 0) ? mossy : tile);
                }
            }
        }
        // 8 mossy sanctuary pillars with soul lanterns
        int[][] pillars = {{-12, -12}, {-12, 0}, {-12, 12}, {0, -12}, {0, 12}, {12, -12}, {12, 0}, {12, 12}};
        for (int[] pp : pillars) {
            for (int dy = 0; dy < 7; dy++) {
                set(lvl, ox + pp[0], oy + dy, oz + pp[1], dy == 6 ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : mossy);
            }
            set(lvl, ox + pp[0], oy + 7, oz + pp[1], Blocks.SOUL_LANTERN.defaultBlockState());
        }
        // Elevated central ritual altar
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(lvl, ox + dx, oy, oz + dz, (dx == 0 && dz == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : tile);
            }
        }
        placeLootChest(lvl, new BlockPos(ox, oy + 1, oz), 10, true);
    }

    private static void buildShinjukuSky(ServerLevel lvl, int ox, int oy, int oz, int r) {
        BlockState deck = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState pad = Blocks.BLACK_CONCRETE.defaultBlockState();
        BlockState mark = Blocks.YELLOW_CONCRETE.defaultBlockState();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                boolean rim = Math.abs(dx) == r || Math.abs(dz) == r;
                if (rim) {
                    set(lvl, ox + dx, oy - 1, oz + dz, deck);
                    set(lvl, ox + dx, oy, oz + dz, Blocks.IRON_BARS.defaultBlockState());
                    continue;
                }
                double d = Math.sqrt(dx * dx + dz * dz);
                boolean hBar = ((Math.abs(dx) == 3 && Math.abs(dz) <= 4) || (dz == 0 && Math.abs(dx) <= 3));
                boolean circle = d >= 7.0 && d <= 8.2;
                set(lvl, ox + dx, oy - 1, oz + dz, (hBar || circle) ? mark : (d < 8.5 ? pad : deck));
            }
        }
        // 4 neon beacon corner towers (Cyan left, Crimson right)
        int[][] towers = {{-18, -18}, {18, -18}, {-18, 18}, {18, 18}};
        for (int i = 0; i < towers.length; i++) {
            int tx = ox + towers[i][0], tz = oz + towers[i][1];
            BlockState glass = (i % 2 == 0) ? Blocks.CYAN_STAINED_GLASS.defaultBlockState() : Blocks.RED_STAINED_GLASS.defaultBlockState();
            for (int dy = 0; dy < 9; dy++) {
                set(lvl, tx, oy + dy, tz, dy % 2 == 0 ? glass : Blocks.BLACK_CONCRETE.defaultBlockState());
            }
            set(lvl, tx, oy + 9, tz, Blocks.SEA_LANTERN.defaultBlockState());
        }
        placeLootChest(lvl, new BlockPos(ox, oy, oz - 15), 10, true);
    }

    private static void buildToriiGate(ServerLevel lvl, int ox, int oy, int oz, int halfW, int h, BlockState mat) {
        for (int dy = 0; dy < h; dy++) {
            set(lvl, ox - halfW, oy + dy, oz, mat);
            set(lvl, ox + halfW, oy + dy, oz, mat);
        }
        for (int dx = -halfW - 2; dx <= halfW + 2; dx++) {
            set(lvl, ox + dx, oy + h, oz, mat);
            if (Math.abs(dx) <= halfW + 1) {
                set(lvl, ox + dx, oy + h - 2, oz, mat);
            }
        }
        set(lvl, ox, oy + h - 1, oz, Blocks.GOLD_BLOCK.defaultBlockState());
    }

    private static void placeLootChest(ServerLevel lvl, BlockPos pos, int shards, boolean fingerChance) {
        lvl.setBlock(pos, Blocks.CHEST.defaultBlockState(), FLAGS);
        BlockEntity be = lvl.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(GojoJJKMod.REG_CURSED_SHARD.get(), shards));
            chest.setItem(1, new ItemStack(Items.GOLDEN_APPLE, 2));
            chest.setItem(2, new ItemStack(Items.DIAMOND, 3));
            if (fingerChance && RNG.nextFloat() < 0.65F) {
                chest.setItem(3, new ItemStack(GojoJJKMod.REG_SUKUNA_FINGER.get(), 1));
            }
        }
    }

    public static void spawnSurvivalCursedShrine(ServerLevel level, ServerPlayer player, boolean forced) {
        Vec3 look = player.getLookAngle().normalize();
        double dist = forced ? 14.0 : 32.0;
        int sx = (int) Math.floor(player.getX() + look.x * dist);
        int sz = (int) Math.floor(player.getZ() + look.z * dist);
        int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (sy < level.getMinBuildHeight() + 5) return;

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                set(level, sx + dx, sy - 1, sz + dz, (dx + dz) % 2 == 0
                        ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                        : Blocks.CRACKED_STONE_BRICKS.defaultBlockState());
                for (int dy = 0; dy <= 5; dy++) set(level, sx + dx, sy + dy, sz + dz, Blocks.AIR.defaultBlockState());
            }
        }
        buildToriiGate(level, sx, sy, sz - 2, 2, 4, Blocks.RED_CONCRETE.defaultBlockState());
        placeLootChest(level, new BlockPos(sx, sy, sz), 5 + RNG.nextInt(4), true);
        set(level, sx - 3, sy, sz + 3, Blocks.LANTERN.defaultBlockState());
        set(level, sx + 3, sy, sz + 3, Blocks.LANTERN.defaultBlockState());

        GojoJJKMod.spawnCurse(level, player, GojoJJKMod.CurseType.BLOOD_CURSE, false);
        GojoJJKMod.spawnCurse(level, player, GojoJJKMod.CurseType.FINGER_BEARER, false);
        player.sendSystemMessage(Component.literal(String.format(
                "§d§l⛩ [Miếu Chú Thuật] §fMột Miếu Kho Báu vừa hiện ra gần §e(%d, %d, %d)§f!", sx, sy, sz)));
        GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_RING, new Vec3(sx + 0.5, sy + 0.3, sz + 0.5),
                Vec3.ZERO, 1.0F, 9.0F, 0xFF2842, 0xFFE66D, 24);
    }

    public static void tickNaturalLandmarks(ServerPlayer player) {
        ServerLevel lvl = player.serverLevel();
        if (lvl != player.server.overworld() || player.getY() >= 110 || player.getX() >= 2200) {
            return;
        }
        CompoundTag data = GojoJJKMod.getSurvivalData(player);
        double lx = data.getDouble("jjk_last_shrine_x");
        double lz = data.getDouble("jjk_last_shrine_z");
        double distSq = (player.getX() - lx) * (player.getX() - lx) + (player.getZ() - lz) * (player.getZ() - lz);
        if (!data.contains("jjk_last_shrine_x") || distSq > 240.0 * 240.0) {
            data.putDouble("jjk_last_shrine_x", player.getX());
            data.putDouble("jjk_last_shrine_z", player.getZ());
            spawnSurvivalCursedShrine(lvl, player, false);
        }
    }
}
