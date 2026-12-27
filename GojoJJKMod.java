package com.gojojjk;

/*
 * ============================================================================
 * JUJUTSU KAISEN: SATORU GOJO MOD v3.0 - MINECRAFT FORGE 1.20.1
 * (CUSTOM ANIME HUD UI + ZERO MISSING TEXTURES + POTATO-PC LAG FIX ENGINE)
 * ============================================================================
 * NÂNG CẤP NỔI BẬT TRONG BẢN v3.0:
 * 1. THANH UI GOJO ĐỘC QUYỀN (CLIENT-SIDE HUD - 0% LỖI TÍM ĐEN):
 *    - Vẽ bằng đồ họa vector & gradient trực tiếp (không cần file .png).
 *    - Hiển thị Thanh Chú Lực chuyển sắc mượt, Thanh Hồi Chiêu chiêu đang cầm,
 *      Thanh XP Thức Tỉnh Cấp Bậc, Huy Hiệu Trạng Thái phát sáng (Vô Hạ Hạn,
 *      Lục Nhãn, Hắc Thiểm 120%, Giản Dị LĐ, Vô Lượng Không Xứ) & FPS/TPS.
 *    - Hiệu ứng Viền & Chớp Màn Hình Anime (Hắc Thiểm Đỏ-Đen, Hư Thức Tử Tím,
 *      Vô Hạ Hạn Xanh Băng, Lãnh Địa Vũ Trụ) siêu "WOW" nhưng TỐN 0% FPS!
 * 2. BỘ FIX LAG THẾ HỆ 2 (CHO MÁY YẾU):
 *    - Lãnh Địa Vô Lượng Không Xứ dựng & khôi phục theo từng lớp sóng mượt mà
 *      (vừa đẹp như anime vừa XÓA SẠCH giật khung hình khi bật Lãnh Địa!).
 *    - Hỗ trợ chế độ "/gojo lagfix potato" (siêu mượt máy yếu) và "ultra", "auto", "high".
 *    - Cắt hạt ở xa (> 34 block), giới hạn ngân sách hạt theo tick, tự dọn mũi tên
 *      & đồ rác cũ, gộp ngọc XP mà KHÔNG làm mất đồ quý của người chơi.
 * 3. 10 KỸ NĂNG GOJO + 4 BOSS ĐẶC CẤP (SUKUNA, JOGO, HANAMI, MAHITO):
 *    - 100% vật phẩm, khối và quái thật của Minecraft -> 0% ô vuông tím-đen!
 *
 * CÁCH BIÊN DỊCH NHANH:
 * 1. Dán đè toàn bộ tệp này vào: src/main/java/com/gojojjk/GojoJJKMod.java
 * 2. Kiểm tra gradle.properties: mod_id=gojojjk và mod_group_id=com.gojojjk
 * 3. Chạy: gradlew.bat build -> lấy file .jar mới trong build/libs/
 * ============================================================================
 */

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Lớp chính điều phối toàn bộ mod Satoru Gojo v3.0, Hệ thống UI Anime & Bộ Fix Lag.
 */
@Mod(GojoJJKMod.MODID)
public class GojoJJKMod {

    public static final String MODID = "gojojjk";

    // Kênh mạng nhẹ đồng bộ UI Gojo từ Server -> Client (chỉ ~42 byte/gói, siêu mượt)
    private static final String PROTOCOL_VERSION = "3";
    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "hud_sync"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    // Khóa NBT định danh vật phẩm Gojo (dùng 100% vật phẩm thật -> KHÔNG BAO GIỜ bị ô tím-đen)
    private static final String NBT_SKILL_KEY = "gojo_skill_id";
    private static final String NBT_PLAYER_ROOT = "gojo_jjk_survival_data";
    private static final String NBT_XP = "cursed_xp";
    private static final String NBT_GRADE = "sorcerer_grade";
    private static final String NBT_STARTER_GIVEN = "starter_given";
    private static final String NBT_CURSE_TYPE = "jjk_curse_type";

    // Định danh toàn bộ 10 kỹ năng & trang bị của Satoru Gojo
    private static final String SKILL_INFINITY = "infinity";
    private static final String SKILL_SIX_EYES = "six_eyes";
    private static final String SKILL_BLUE = "lapse_blue";
    private static final String SKILL_RED = "reversal_red";
    private static final String SKILL_PURPLE = "hollow_purple";
    private static final String SKILL_BARRAGE = "blue_barrage";
    private static final String SKILL_SIMPLE_DOMAIN = "simple_domain";
    private static final String SKILL_RCT = "reverse_cursed_technique";
    private static final String SKILL_DOMAIN = "unlimited_void";
    private static final String ITEM_BLINDFOLD = "gojo_blindfold";

    // Cờ bitmask đồng bộ trạng thái lên UI
    private static final int FLAG_INFINITY = 1;
    private static final int FLAG_SIX_EYES = 1 << 1;
    private static final int FLAG_ZONE = 1 << 2;
    private static final int FLAG_SIMPLE_DOMAIN = 1 << 3;
    private static final int FLAG_DOMAIN = 1 << 4;
    private static final int FLAG_HOLDING_SKILL = 1 << 5;
    private static final int FLAG_HUD_HIDDEN = 1 << 6;

    // Mã hiệu ứng chớp màn hình điện ảnh (Client 2D - 0% lag)
    private static final int FLASH_NONE = 0;
    private static final int FLASH_BLACK_FLASH = 1;
    private static final int FLASH_PURPLE = 2;
    private static final int FLASH_DOMAIN = 3;
    private static final int FLASH_RCT = 4;
    private static final int FLASH_INFINITY = 5;
    private static final int FLASH_RED = 6;
    private static final int FLASH_BLUE = 7;

    // Cấu hình Chú Lực (Cursed Energy)
    private static final int MAX_CE = 250;
    private static final int PASSIVE_CE_REGEN = 4;
    private static final int FOCUS_CE_REGEN = 12;

    // Mốc XP Thức Tỉnh Sinh Tồn
    private static final int[] GRADE_XP_THRESHOLDS = {0, 0, 50, 130, 240, 400, 600};

    // Bảng màu hạt chuyển sắc chuẩn Anime JJK
    private static final DustColorTransitionOptions PARTICLE_INFINITY =
            new DustColorTransitionOptions(new Vector3f(0.15F, 0.88F, 1.0F), new Vector3f(0.95F, 0.99F, 1.0F), 1.15F);
    private static final DustColorTransitionOptions PARTICLE_BLUE =
            new DustColorTransitionOptions(new Vector3f(0.05F, 0.35F, 1.0F), new Vector3f(0.48F, 0.95F, 1.0F), 1.7F);
    private static final DustColorTransitionOptions PARTICLE_RED =
            new DustColorTransitionOptions(new Vector3f(1.0F, 0.08F, 0.14F), new Vector3f(1.0F, 0.62F, 0.18F), 1.7F);
    private static final DustColorTransitionOptions PARTICLE_PURPLE =
            new DustColorTransitionOptions(new Vector3f(0.62F, 0.06F, 1.0F), new Vector3f(0.96F, 0.68F, 1.0F), 2.1F);
    private static final DustColorTransitionOptions PARTICLE_BLACK_FLASH_CORE =
            new DustColorTransitionOptions(new Vector3f(0.02F, 0.01F, 0.04F), new Vector3f(0.95F, 0.04F, 0.12F), 1.85F);
    private static final DustParticleOptions PARTICLE_BLACK_FLASH_RED =
            new DustParticleOptions(new Vector3f(0.98F, 0.05F, 0.12F), 1.5F);
    private static final DustColorTransitionOptions PARTICLE_RCT =
            new DustColorTransitionOptions(new Vector3f(0.55F, 1.0F, 0.88F), new Vector3f(1.0F, 1.0F, 1.0F), 1.3F);
    private static final DustColorTransitionOptions PARTICLE_VOID_WHITE =
            new DustColorTransitionOptions(new Vector3f(0.88F, 0.96F, 1.0F), new Vector3f(0.35F, 0.65F, 1.0F), 1.45F);
    private static final DustColorTransitionOptions PARTICLE_SIMPLE_DOMAIN =
            new DustColorTransitionOptions(new Vector3f(0.25F, 0.78F, 1.0F), new Vector3f(0.95F, 1.0F, 1.0F), 1.2F);
    private static final DustColorTransitionOptions PARTICLE_SUKUNA =
            new DustColorTransitionOptions(new Vector3f(0.95F, 0.06F, 0.08F), new Vector3f(0.12F, 0.02F, 0.05F), 1.45F);

    // Tab sáng tạo chứa toàn bộ đồ Gojo (100% texture thật của Minecraft)
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> GOJO_TAB = CREATIVE_TABS.register("gojo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("JJK: Satoru Gojo"))
                    .icon(() -> createGojoItem(SKILL_PURPLE))
                    .displayItems((params, output) -> {
                        output.accept(createGojoBlindfold());
                        output.accept(createGojoItem(SKILL_INFINITY));
                        output.accept(createGojoItem(SKILL_SIX_EYES));
                        output.accept(createGojoItem(SKILL_BLUE));
                        output.accept(createGojoItem(SKILL_RED));
                        output.accept(createGojoItem(SKILL_PURPLE));
                        output.accept(createGojoItem(SKILL_BARRAGE));
                        output.accept(createGojoItem(SKILL_SIMPLE_DOMAIN));
                        output.accept(createGojoItem(SKILL_RCT));
                        output.accept(createGojoItem(SKILL_DOMAIN));
                    })
                    .build());

    // Trạng thái người chơi (An toàn đa luồng)
    private static final Map<UUID, Integer> PLAYER_CE = new ConcurrentHashMap<>();
    private static final Set<UUID> INFINITY_ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> HUD_HIDDEN_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> SIMPLE_DOMAIN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RCT_AUTO_REVIVE_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> ZONE_UNTIL_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Long>> SKILL_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Integer>> SKILL_COOLDOWN_TOTALS = new ConcurrentHashMap<>();

    // Danh sách cầu năng lượng, sóng xung kích 3D, chuỗi combo và Lãnh Địa
    private static final List<EnergyOrb> ACTIVE_ORBS = new CopyOnWriteArrayList<>();
    private static final List<ShockwaveRing> ACTIVE_SHOCKWAVES = new CopyOnWriteArrayList<>();
    private static final List<BarrageTask> ACTIVE_BARRAGES = new CopyOnWriteArrayList<>();
    private static final Map<UUID, DomainInstance> ACTIVE_DOMAINS = new ConcurrentHashMap<>();
    private static final List<DomainRestoreJob> RESTORING_DOMAINS = new CopyOnWriteArrayList<>();

    // Quản lý Quái Chú Linh & Boss Đặc Cấp
    private static final Map<UUID, BossTracker> ACTIVE_CURSES = new ConcurrentHashMap<>();
    private static volatile boolean NATURAL_CURSE_SPAWN = true;
    private static volatile boolean HOLLOW_PURPLE_GRIEF = false;

    // Bộ tối ưu Fix Lag Thế Hệ 2
    private static final LagFixEngine LAG_FIX = new LagFixEngine();
    private static final Random RANDOM = new Random();

    /**
     * Khởi tạo Mod, đăng ký Tab sáng tạo, gói tin đồng bộ UI và lắng nghe sự kiện Minecraft.
     */
    public GojoJJKMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CREATIVE_TABS.register(modBus);
        NETWORK.registerMessage(0, GojoHudSyncPacket.class,
                GojoHudSyncPacket::encode, GojoHudSyncPacket::decode, GojoHudSyncPacket::handle);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // ========================================================================
    // TẠO VẬT PHẨM GOJO BẰNG VẬT PHẨM THẬT CỦA MINECRAFT (0% KHỐI LỖI)
    // ========================================================================

    public static ItemStack createGojoBlindfold() {
        ItemStack stack = new ItemStack(Items.LEATHER_HELMET);
        stack.setHoverName(Component.literal("§0§l🕶 §b§lBịt Mắt Satoru Gojo"));

        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_SKILL_KEY, ITEM_BLINDFOLD);
        tag.putBoolean("Unbreakable", true);
        tag.putInt("HideFlags", 4 | 64);

        CompoundTag display = stack.getOrCreateTagElement("display");
        display.putInt("color", 0x11131A);

        stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
        stack.enchant(Enchantments.RESPIRATION, 3);

        setLore(stack,
                "§bTrang bị Đặc Cấp - Lục Nhãn (Six Eyes)",
                "§7Đội lên đầu để giảm §a50% Chú Lực tiêu hao§7,",
                "§7hồi Chú Lực gấp đôi và kích hoạt Nhìn Đêm.",
                "§8[Sinh tồn: 4 Len Đen + Shift Chuột phải Bàn Chế Tạo]"
        );
        return stack;
    }

    public static ItemStack createGojoItem(String skillId) {
        ItemStack stack;
        switch (skillId) {
            case SKILL_INFINITY -> {
                stack = new ItemStack(Items.ECHO_SHARD);
                stack.setHoverName(Component.literal("§b§l✦ Vô Hạ Hạn (Infinity)"));
                setLore(stack,
                        "§bThuật Thức Vô Hạn - Bất Khả Xâm Phạm & Bay Lơ Lửng",
                        "§7Chuột phải: Bật/Tắt vòng kết giới 3D + mở §bBay Lơ Lửng§7!",
                        "§7Giữ §eShift§7 áp sát quái: §bÉp Nát Vô Hạ Hạn§7!",
                        "§7Đóng băng mũi tên & cầu lửa giữa không trung!",
                        "§3Tiêu hao: 2 CE/s (1 nếu đội Bịt Mắt)",
                        "§8[Sinh tồn: 2 Kim Cương + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_SIX_EYES -> {
                stack = new ItemStack(Items.PRISMARINE_CRYSTALS);
                stack.setHoverName(Component.literal("§3§l👁 Lục Nhãn & Tốc Biến (Six Eyes)"));
                setLore(stack,
                        "§3Đôi Mắt Của Kẻ Mạnh Nhất",
                        "§7Chuột phải: Dịch chuyển không gian 24 block kèm vệt sáng 3D.",
                        "§7Shift + Chuột phải: Radar phát sáng toàn bộ Chú Linh (40 block).",
                        "§3Tiêu hao: 18 CE | Hồi chiêu: 1.4s",
                        "§8[Sinh tồn: 1 Ngọc Ender + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_BLUE -> {
                stack = new ItemStack(Items.HEART_OF_THE_SEA);
                stack.setHoverName(Component.literal("§9§l🌀 Thuật Thức Thuận Chuyển: Thương (Blue)"));
                setLore(stack,
                        "§9Lực Hút Không Gian & Lốc Xoáy Cực Đại",
                        "§7Chuột phải: Quả cầu Xanh hút & nghiền nát quái vật!",
                        "§7Shift + Chuột phải: §bThương Cực Đại (Max Blue) §7- Lốc xoáy nhấc bổng kẻ địch!",
                        "§3Tiêu hao: 35 / 60 CE | Hồi chiêu: 3.8s",
                        "§8[Sinh tồn: 8 Ngọc Lưu Ly + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_RED -> {
                stack = new ItemStack(Items.MAGMA_CREAM);
                stack.setHoverName(Component.literal("§c§l💥 Thuật Thức Nghịch Chuyển: Hách (Red)"));
                setLore(stack,
                        "§cLực Đẩy Nổ Bùng Phát & Truy Đuổi",
                        "§7Chuột phải: Sóng chấn động Đỏ thổi bay mọi kẻ địch phía trước!",
                        "§7Shift + Chuột phải: §cHách Truy Đuổi §7- Tự bay vòng tìm Boss rồi nổ!",
                        "§3Tiêu hao: 45 / 55 CE | Hồi chiêu: 4.5s",
                        "§8[Sinh tồn: 8 Đá Đỏ + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_PURPLE -> {
                stack = new ItemStack(Items.AMETHYST_SHARD);
                stack.setHoverName(Component.literal("§5§l🟣 Hư Thức: Tử (Hollow Purple 200%)"));
                setLore(stack,
                        "§dHợp Nhất Thương (Xanh) & Hách (Đỏ)",
                        "§7Chuột phải: §5Tử 200% §7- Xoắn ốc kép 3D xuyên phá (55 sát thương)!",
                        "§7Shift + Chuột phải: §dTử Hạt Nhân 360° §7- Đại vụ nổ Tím trên không!",
                        "§3Tiêu hao: 95 / 135 CE | Hồi chiêu: 9.5s",
                        "§8[Sinh tồn: 4 Mảnh Thạch Anh Tím + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_BARRAGE -> {
                stack = new ItemStack(Items.LIGHTNING_ROD);
                stack.setHoverName(Component.literal("§4§l⚡ Liên Hoàn Thương & Hắc Thiểm"));
                setLore(stack,
                        "§cCận Chiến Đỉnh Cao Của Satoru Gojo",
                        "§7Chuột phải: Tốc biến 3 nhịp sau lưng kẻ địch + kết liễu §4Hắc Thiểm§7!",
                        "§7Shift + Chuột phải: §bThương Bộc Phá Diện Rộng §7- Đập xuống quét sạch bầy quái!",
                        "§3Tiêu hao: 45 CE | Hồi chiêu: 6s",
                        "§8[Sinh tồn: 4 Que Quỷ Lửa hoặc 4 Đồng + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_SIMPLE_DOMAIN -> {
                stack = new ItemStack(Items.GLOWSTONE_DUST);
                stack.setHoverName(Component.literal("§b§l🛡 Giản Dị Lãnh Địa (Simple Domain)"));
                setLore(stack,
                        "§bTân Âm Lưu - Kết Giới Phản Đòn Tự Động",
                        "§7Chuột phải: Vẽ vòng bùa chú dưới chân 8 giây.",
                        "§7Tự động §bPhản Trảm§7 mọi Chú Linh bước vào vòng & giảm sát thương!",
                        "§3Tiêu hao: 35 CE | Hồi chiêu: 12s",
                        "§8[Sinh tồn: 4 Bụi Đá Sáng + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_RCT -> {
                stack = new ItemStack(Items.GHAST_TEAR);
                stack.setHoverName(Component.literal("§f§l✨ Phản Chuyển Thuật Thức (RCT)"));
                setLore(stack,
                        "§fNăng Lượng Dương - Tái Tạo Siêu Tốc",
                        "§7Chuột phải: Hồi 14 máu ngay lập tức & xóa mọi độc/Wither.",
                        "§eNội tại: Mang trong túi sẽ TỰ CỨU SỐNG bạn khi máu về 0!",
                        "§3Tiêu hao: 40 CE | Hồi chiêu: 5.5s",
                        "§8[Sinh tồn: 4 Thỏi Vàng + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            case SKILL_DOMAIN -> {
                stack = new ItemStack(Items.NETHER_STAR);
                stack.setHoverName(Component.literal("§d§l🌌 Lãnh Địa: Vô Lượng Không Xứ"));
                setLore(stack,
                        "§5Domain Expansion: Unlimited Void",
                        "§7Chuột phải: Dựng vòm vũ trụ theo sóng (0% giật lag!) trong 12 giây!",
                        "§7Đóng băng hoàn toàn mọi Chú Linh/Boss & hoàn nguyên 100% địa hình!",
                        "§3Tiêu hao: 140 CE | Hồi chiêu: 25s",
                        "§8[Sinh tồn: 2 Mắt Ender + Shift Chuột phải Bàn Chế Tạo]"
                );
            }
            default -> {
                return ItemStack.EMPTY;
            }
        }

        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_SKILL_KEY, skillId);
        addVisualGlint(stack);
        return stack;
    }

    private static void addVisualGlint(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag fakeEnch = new ListTag();
        fakeEnch.add(new CompoundTag());
        tag.put("Enchantments", fakeEnch);
        tag.putInt("HideFlags", tag.getInt("HideFlags") | 1);
    }

    private static void setLore(ItemStack stack, String... lines) {
        CompoundTag display = stack.getOrCreateTagElement("display");
        ListTag lore = new ListTag();
        for (String line : lines) {
            lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(line))));
        }
        display.put("Lore", lore);
    }

    private static String getSkillId(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return "";
        }
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getString(NBT_SKILL_KEY) : "";
    }

    private static String getSkillShortName(String skillId) {
        return switch (skillId) {
            case SKILL_INFINITY -> "Vô Hạ Hạn";
            case SKILL_SIX_EYES -> "Lục Nhãn";
            case SKILL_BLUE -> "Thương (Blue)";
            case SKILL_RED -> "Hách (Red)";
            case SKILL_PURPLE -> "Hư Thức: Tử";
            case SKILL_BARRAGE -> "Liên Hoàn Hắc Thiểm";
            case SKILL_SIMPLE_DOMAIN -> "Giản Dị Lãnh Địa";
            case SKILL_RCT -> "Phản Chuyển (RCT)";
            case SKILL_DOMAIN -> "Vô Lượng Không Xứ";
            default -> "";
        };
    }

    private static boolean isWearingBlindfold(Player player) {
        return ITEM_BLINDFOLD.equals(getSkillId(player.getItemBySlot(EquipmentSlot.HEAD)));
    }

    private static boolean hasSkillInInventory(Player player, String skillId) {
        for (ItemStack stack : player.getInventory().items) {
            if (skillId.equals(getSkillId(stack))) {
                return true;
            }
        }
        return skillId.equals(getSkillId(player.getOffhandItem()));
    }

    // ========================================================================
    // QUẢN LÝ CHÚ LỰC, HỒI CHIÊU, TIẾN TRÌNH & ĐỒNG BỘ UI CLIENT
    // ========================================================================

    private static int getCE(Player player) {
        return PLAYER_CE.computeIfAbsent(player.getUUID(), id -> MAX_CE);
    }

    private static void setCE(Player player, int amount) {
        PLAYER_CE.put(player.getUUID(), Math.max(0, Math.min(MAX_CE, amount)));
    }

    private static int getEffectiveCost(Player player, int baseCost) {
        if (player.isCreative()) {
            return 0;
        }
        DomainInstance domain = ACTIVE_DOMAINS.get(player.getUUID());
        if (domain != null && player.blockPosition().distSqr(domain.center) <= 144) {
            return 0;
        }
        return isWearingBlindfold(player) ? Math.max(1, baseCost / 2) : baseCost;
    }

    private static boolean consumeCE(ServerPlayer player, int baseCost, String skillName) {
        int cost = getEffectiveCost(player, baseCost);
        int current = getCE(player);
        if (current < cost) {
            player.displayClientMessage(
                    Component.literal("§c[!] Không đủ Chú Lực dùng " + skillName + " (Cần " + cost + ", Có " + current + ")"),
                    true
            );
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.7F, 1.1F);
            return false;
        }
        setCE(player, current - cost);
        syncHudToClient(player, FLASH_NONE, 0);
        return true;
    }

    private static boolean checkCooldown(ServerPlayer player, String skillId, int cooldownTicks) {
        if (player.isCreative()) {
            return true;
        }
        long now = player.serverLevel().getGameTime();
        Map<String, Long> map = SKILL_COOLDOWNS.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>());
        long readyAt = map.getOrDefault(skillId, 0L);
        if (now < readyAt) {
            double sec = (readyAt - now) / 20.0;
            player.displayClientMessage(Component.literal(String.format("§e⏳ Chiêu đang hồi (còn %.1fs)...", sec)), true);
            return false;
        }
        map.put(skillId, now + cooldownTicks);
        SKILL_COOLDOWN_TOTALS.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).put(skillId, cooldownTicks);
        return true;
    }

    private static CompoundTag getSurvivalData(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(NBT_PLAYER_ROOT)) {
            persistent.put(NBT_PLAYER_ROOT, new CompoundTag());
        }
        return persistent.getCompound(NBT_PLAYER_ROOT);
    }

    private static int getSorcererGrade(Player player) {
        return Math.max(1, getSurvivalData(player).getInt(NBT_GRADE));
    }

    private static String getGradeTitle(int grade) {
        return switch (grade) {
            case 1 -> "Cấp 4";
            case 2 -> "Cấp 3";
            case 3 -> "Cấp 2";
            case 4 -> "Cấp 1";
            case 5 -> "Bán Đặc Cấp";
            default -> "ĐẶC CẤP";
        };
    }

    private static String getColoredGradeTitle(int grade) {
        return switch (grade) {
            case 1 -> "§fCấp 4";
            case 2 -> "§aCấp 3";
            case 3 -> "§bCấp 2";
            case 4 -> "§9Cấp 1";
            case 5 -> "§dBán Đặc Cấp";
            default -> "§6§lĐặc Cấp (Satoru Gojo)";
        };
    }

    private static void sendTitle(ServerPlayer player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(subtitle)));
    }

    private static void setInfinityFlight(ServerPlayer player, boolean enabled) {
        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = enabled;
            if (!enabled) {
                player.getAbilities().flying = false;
            }
            player.onUpdateAbilities();
        }
    }

    /**
     * Gửi gói đồng bộ trạng thái siêu nhẹ lên Thanh UI Custom trên máy khách.
     */
    private static void syncHudToClient(ServerPlayer player, int flashType, int flashTicks) {
        try {
            UUID uuid = player.getUUID();
            long now = player.serverLevel().getGameTime();
            CompoundTag data = getSurvivalData(player);
            int grade = Math.max(1, data.getInt(NBT_GRADE));
            int xp = data.getInt(NBT_XP);
            int nextXp = (grade < 6) ? GRADE_XP_THRESHOLDS[grade + 1] : 600;

            String heldId = getSkillId(player.getMainHandItem());
            if (heldId.isEmpty() || ITEM_BLINDFOLD.equals(heldId)) {
                heldId = getSkillId(player.getOffhandItem());
            }

            int flags = 0;
            if (INFINITY_ACTIVE.contains(uuid)) flags |= FLAG_INFINITY;
            if (isWearingBlindfold(player)) flags |= FLAG_SIX_EYES;
            Long zoneUntil = ZONE_UNTIL_TICK.get(uuid);
            if (zoneUntil != null && now < zoneUntil) flags |= FLAG_ZONE;
            Long sdUntil = SIMPLE_DOMAIN_UNTIL.get(uuid);
            if (sdUntil != null && now < sdUntil) flags |= FLAG_SIMPLE_DOMAIN;
            if (ACTIVE_DOMAINS.containsKey(uuid)) flags |= FLAG_DOMAIN;
            if (!heldId.isEmpty() && !ITEM_BLINDFOLD.equals(heldId)) flags |= FLAG_HOLDING_SKILL;
            if (HUD_HIDDEN_PLAYERS.contains(uuid)) flags |= FLAG_HUD_HIDDEN;

            float cdRatio = 0.0F;
            float cdSeconds = 0.0F;
            if (!heldId.isEmpty()) {
                Map<String, Long> cdMap = SKILL_COOLDOWNS.get(uuid);
                if (cdMap != null) {
                    long readyAt = cdMap.getOrDefault(heldId, 0L);
                    if (readyAt > now) {
                        int total = Math.max(1, SKILL_COOLDOWN_TOTALS
                                .getOrDefault(uuid, Map.of()).getOrDefault(heldId, 40));
                        long remain = readyAt - now;
                        cdRatio = Math.min(1.0F, remain / (float) total);
                        cdSeconds = remain / 20.0F;
                    }
                }
            }

            GojoHudSyncPacket packet = new GojoHudSyncPacket(
                    getCE(player), MAX_CE, xp, nextXp, grade, flags,
                    getSkillShortName(heldId), cdRatio, cdSeconds,
                    (float) LAG_FIX.getEstimatedTps(), LAG_FIX.mode.ordinal(),
                    flashType, flashTicks
            );
            NETWORK.send(PacketDistributor.PLAYER.with(() -> player), packet);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi syncHudToClient: " + e.getMessage());
        }
    }

    private static void giveIfMissing(ServerPlayer player, ItemStack item, String skillId) {
        if (ITEM_BLINDFOLD.equals(skillId) && isWearingBlindfold(player)) {
            return;
        }
        if (!hasSkillInInventory(player, skillId)) {
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
        }
    }

    // ========================================================================
    // SỰ KIỆN ĐĂNG NHẬP, HỒI SINH & THỨC TỈNH SINH TỒN
    // ========================================================================

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            CompoundTag data = getSurvivalData(player);
            if (!data.getBoolean(NBT_STARTER_GIVEN)) {
                data.putBoolean(NBT_STARTER_GIVEN, true);
                data.putInt(NBT_GRADE, 1);
                giveIfMissing(player, createGojoItem(SKILL_INFINITY), SKILL_INFINITY);
                giveIfMissing(player, createGojoItem(SKILL_SIX_EYES), SKILL_SIX_EYES);
                giveIfMissing(player, createGojoItem(SKILL_BARRAGE), SKILL_BARRAGE);

                sendTitle(player, "§b§lSATORU GOJO", "§fVô Hạ Hạn & Thanh UI Chú Thuật Đã Kích Hoạt", 10, 50, 15);
                player.sendSystemMessage(Component.literal("§b§l[JJK Gojo v3.0] §fĐã mở khóa §bUI Gojo Anime§f + §bFix Lag Máy Yếu§f!"));
                player.sendSystemMessage(Component.literal("§7▸ Gõ §e/gojo kit §7(nhận full 10 chiêu) | §e/gojo boss sukuna §7(solo Boss)"));
                player.sendSystemMessage(Component.literal("§7▸ Máy yếu? Gõ §a/gojo lagfix potato §7để tăng FPS tối đa mà vẫn siêu đẹp!"));
            } else if (!hasSkillInInventory(player, SKILL_INFINITY)) {
                giveIfMissing(player, createGojoItem(SKILL_INFINITY), SKILL_INFINITY);
            }
            setCE(player, MAX_CE);
            syncHudToClient(player, FLASH_INFINITY, 14);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onPlayerLogin: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        try {
            CompoundTag oldData = event.getOriginal().getPersistentData();
            if (oldData.contains(NBT_PLAYER_ROOT)) {
                event.getEntity().getPersistentData().put(NBT_PLAYER_ROOT, oldData.getCompound(NBT_PLAYER_ROOT).copy());
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onPlayerClone: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        if (event.getEntity() instanceof ServerPlayer sp && INFINITY_ACTIVE.contains(uuid)) {
            setInfinityFlight(sp, false);
        }
        PLAYER_CE.remove(uuid);
        INFINITY_ACTIVE.remove(uuid);
        HUD_HIDDEN_PLAYERS.remove(uuid);
        SIMPLE_DOMAIN_UNTIL.remove(uuid);
        ZONE_UNTIL_TICK.remove(uuid);
        SKILL_COOLDOWNS.remove(uuid);
        SKILL_COOLDOWN_TOTALS.remove(uuid);
        closeDomainInstant(uuid);
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        for (UUID owner : new ArrayList<>(ACTIVE_DOMAINS.keySet())) {
            closeDomainInstant(owner);
        }
        for (DomainRestoreJob job : RESTORING_DOMAINS) {
            job.restoreAllNow();
        }
        RESTORING_DOMAINS.clear();
        for (BossTracker tracker : ACTIVE_CURSES.values()) {
            if (tracker.bossBar != null) {
                tracker.bossBar.removeAllPlayers();
            }
        }
        ACTIVE_CURSES.clear();
        ACTIVE_ORBS.clear();
        ACTIVE_SHOCKWAVES.clear();
        ACTIVE_BARRAGES.clear();
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        try {
            // 1. Tự kích hoạt Phản Chuyển Thuật Thức cứu mạng
            if (event.getEntity() instanceof ServerPlayer dyingPlayer) {
                long now = dyingPlayer.serverLevel().getGameTime();
                long cd = RCT_AUTO_REVIVE_COOLDOWN.getOrDefault(dyingPlayer.getUUID(), 0L);
                boolean hasRct = hasSkillInInventory(dyingPlayer, SKILL_RCT) || getSorcererGrade(dyingPlayer) >= 3;

                if (hasRct && now >= cd && getCE(dyingPlayer) >= 60) {
                    event.setCanceled(true);
                    setCE(dyingPlayer, getCE(dyingPlayer) - 60);
                    RCT_AUTO_REVIVE_COOLDOWN.put(dyingPlayer.getUUID(), now + 1200L);

                    dyingPlayer.setHealth(Math.max(12.0F, dyingPlayer.getMaxHealth() * 0.75F));
                    dyingPlayer.removeAllEffects();
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 3));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 220, 2));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));

                    ServerLevel level = dyingPlayer.serverLevel();
                    spawnShockwave(level, dyingPlayer.position().add(0, 1.0, 0), PARTICLE_RCT, 0.8, 5.2, 8);
                    spawnParticleSafe(level, ParticleTypes.TOTEM_OF_UNDYING, dyingPlayer.getX(), dyingPlayer.getY() + 1.0, dyingPlayer.getZ(), 18, 0.5, 0.8, 0.5, 0.2);
                    level.playSound(null, dyingPlayer.getX(), dyingPlayer.getY(), dyingPlayer.getZ(),
                            SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.1F);

                    syncHudToClient(dyingPlayer, FLASH_RCT, 24);
                    sendTitle(dyingPlayer, "§f§l✦ PHẢN CHUYỂN THUẬT THỨC ✦", "§b\"Thiên thượng thiên hạ, duy ngã độc tôn!\"", 5, 45, 15);
                    return;
                }
            }

            // 2. Xử lý khi Chú Linh / Boss Đặc Cấp bị tiêu diệt
            LivingEntity dead = event.getEntity();
            BossTracker tracker = ACTIVE_CURSES.remove(dead.getUUID());
            if (tracker != null) {
                if (tracker.bossBar != null) {
                    tracker.bossBar.removeAllPlayers();
                }
                if (dead.level() instanceof ServerLevel sl) {
                    spawnShockwave(sl, dead.position().add(0, 1.0, 0), tracker.type.auraParticle, 0.6, 4.8, 8);
                    spawnParticleSafe(sl, ParticleTypes.FLASH, dead.getX(), dead.getY() + 1.0, dead.getZ(), 1, 0, 0, 0, 0);
                    dropCurseLoot(sl, dead, tracker.type);
                }
                if (event.getSource().getEntity() instanceof ServerPlayer killer) {
                    addSurvivalMasteryXp(killer, tracker.type.xpReward);
                    if (tracker.type.isBoss) {
                        sendTitle(killer, "§6§l✦ THANH TẨY ĐẶC CẤP ✦", "§eĐã tiêu diệt " + tracker.type.displayName + " §a(+" + tracker.type.xpReward + " XP)", 5, 45, 15);
                    }
                }
                return;
            }

            // 3. Thưởng XP Chú Thuật khi đánh quái sinh tồn thường
            if (event.getSource().getEntity() instanceof ServerPlayer killer && dead instanceof Monster monster) {
                int xpGain = monster.getMaxHealth() >= 50.0F ? 45 : 14;
                addSurvivalMasteryXp(killer, xpGain);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingDeath: " + e.getMessage());
        }
    }

    private static void addSurvivalMasteryXp(ServerPlayer player, int amount) {
        CompoundTag data = getSurvivalData(player);
        int newXp = data.getInt(NBT_XP) + amount;
        int grade = Math.max(1, data.getInt(NBT_GRADE));
        data.putInt(NBT_XP, newXp);

        int newGrade = grade;
        if (newXp >= 50 && newGrade < 2) {
            newGrade = 2;
            giveIfMissing(player, createGojoItem(SKILL_BLUE), SKILL_BLUE);
            giveIfMissing(player, createGojoBlindfold(), ITEM_BLINDFOLD);
            announceAwakening(player, newGrade, "§9Thương (Blue) §fvà §bBịt Mắt Gojo");
        }
        if (newXp >= 130 && newGrade < 3) {
            newGrade = 3;
            giveIfMissing(player, createGojoItem(SKILL_RCT), SKILL_RCT);
            giveIfMissing(player, createGojoItem(SKILL_SIMPLE_DOMAIN), SKILL_SIMPLE_DOMAIN);
            announceAwakening(player, newGrade, "§fPhản Chuyển (RCT) §fvà §bGiản Dị Lãnh Địa");
        }
        if (newXp >= 240 && newGrade < 4) {
            newGrade = 4;
            giveIfMissing(player, createGojoItem(SKILL_RED), SKILL_RED);
            announceAwakening(player, newGrade, "§cHách (Red)");
        }
        if (newXp >= 400 && newGrade < 5) {
            newGrade = 5;
            giveIfMissing(player, createGojoItem(SKILL_PURPLE), SKILL_PURPLE);
            announceAwakening(player, newGrade, "§5Hư Thức: Tử 200% (Hollow Purple)");
        }
        if (newXp >= 600 && newGrade < 6) {
            newGrade = 6;
            giveIfMissing(player, createGojoItem(SKILL_DOMAIN), SKILL_DOMAIN);
            announceAwakening(player, newGrade, "§dLãnh Địa: Vô Lượng Không Xứ");
        }

        if (newGrade != grade) {
            data.putInt(NBT_GRADE, newGrade);
        }
        syncHudToClient(player, FLASH_NONE, 0);
    }

    private static void announceAwakening(ServerPlayer player, int grade, String rewardText) {
        sendTitle(player, "§6§l✦ THỨC TỈNH CHÚ THUẬT ✦", getColoredGradeTitle(grade) + " §7▸ " + rewardText, 8, 50, 15);
        player.sendSystemMessage(Component.literal("§6§l✦ THỨC TỈNH! §fCấp bậc: " + getColoredGradeTitle(grade) + " §7| Lĩnh ngộ: " + rewardText));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9F, 1.1F);
        spawnShockwave(player.serverLevel(), player.position().add(0, 1.0, 0), PARTICLE_INFINITY, 0.5, 4.2, 8);
        syncHudToClient(player, FLASH_INFINITY, 18);
    }

    // ========================================================================
    // CHẾ TẠO SINH TỒN TRÊN BÀN CHẾ TẠO (SHIFT + CHUỘT PHẢI)
    // ========================================================================

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isShiftKeyDown()) {
            return;
        }

        try {
            BlockState clicked = event.getLevel().getBlockState(event.getPos());
            if (!clicked.is(Blocks.CRAFTING_TABLE)) {
                return;
            }
            ItemStack held = player.getMainHandItem();
            if (held.isEmpty() || !getSkillId(held).isEmpty()) {
                return;
            }

            ItemStack forged = ItemStack.EMPTY;
            int costCount = 0;

            if (held.is(Items.DIAMOND) && held.getCount() >= 2) {
                forged = createGojoItem(SKILL_INFINITY);
                costCount = 2;
            } else if (held.is(Items.ENDER_PEARL) && held.getCount() >= 1) {
                forged = createGojoItem(SKILL_SIX_EYES);
                costCount = 1;
            } else if (held.is(Items.LAPIS_LAZULI) && held.getCount() >= 8) {
                forged = createGojoItem(SKILL_BLUE);
                costCount = 8;
            } else if (held.is(Items.REDSTONE) && held.getCount() >= 8) {
                forged = createGojoItem(SKILL_RED);
                costCount = 8;
            } else if (held.is(Items.AMETHYST_SHARD) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_PURPLE);
                costCount = 4;
            } else if ((held.is(Items.BLAZE_ROD) || held.is(Items.COPPER_INGOT)) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_BARRAGE);
                costCount = 4;
            } else if (held.is(Items.GLOWSTONE_DUST) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_SIMPLE_DOMAIN);
                costCount = 4;
            } else if (held.is(Items.GOLD_INGOT) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_RCT);
                costCount = 4;
            } else if (held.is(Items.ENDER_EYE) && held.getCount() >= 2) {
                forged = createGojoItem(SKILL_DOMAIN);
                costCount = 2;
            } else if (held.is(Items.BLACK_WOOL) && held.getCount() >= 4) {
                forged = createGojoBlindfold();
                costCount = 4;
            }

            if (!forged.isEmpty()) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);

                if (!player.isCreative()) {
                    held.shrink(costCount);
                }
                if (!player.getInventory().add(forged)) {
                    player.drop(forged, false);
                }

                ServerLevel level = player.serverLevel();
                BlockPos pos = event.getPos();
                spawnParticleSafe(level, PARTICLE_INFINITY, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.35, 0.35, 0.35, 0.05);
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.2F);
                player.sendSystemMessage(Component.literal("§b[Rèn Chú Thuật] §aĐã chế tạo thành công: ").append(forged.getHoverName()));
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onRightClickBlock: " + e.getMessage());
        }
    }

    // ========================================================================
    // KÍCH HOẠT 9 THUẬT THỨC CỦA SATORU GOJO (CHUỘT PHẢI)
    // ========================================================================

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        String skillId = getSkillId(stack);
        if (skillId.isEmpty() || ITEM_BLINDFOLD.equals(skillId)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        try {
            switch (skillId) {
                case SKILL_INFINITY -> toggleInfinity(player);
                case SKILL_SIX_EYES -> useSixEyes(player);
                case SKILL_BLUE -> castLapseBlue(player);
                case SKILL_RED -> castReversalRed(player);
                case SKILL_PURPLE -> castHollowPurple(player);
                case SKILL_BARRAGE -> castBlueBarrage(player);
                case SKILL_SIMPLE_DOMAIN -> castSimpleDomain(player);
                case SKILL_RCT -> castReverseCursedTechnique(player);
                case SKILL_DOMAIN -> castUnlimitedVoid(player);
                default -> { }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi khi thi triển " + skillId + ": " + e.getMessage());
        }
    }

    /**
     * 1. VÔ HẠ HẠN (INFINITY): Vòng kết giới 3D, viền màn hình xanh băng, bay lơ lửng & Ép Nát quái!
     */
    private static void toggleInfinity(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_INFINITY, 14)) {
            return;
        }
        UUID uuid = player.getUUID();
        if (INFINITY_ACTIVE.contains(uuid)) {
            INFINITY_ACTIVE.remove(uuid);
            setInfinityFlight(player, false);
            player.sendSystemMessage(Component.literal("§7[Vô Hạ Hạn] Đã tắt kết giới không gian."));
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.4F);
            syncHudToClient(player, FLASH_NONE, 0);
        } else {
            if (!consumeCE(player, 10, "Vô Hạ Hạn")) {
                return;
            }
            INFINITY_ACTIVE.add(uuid);
            setInfinityFlight(player, true);
            sendTitle(player, "§b§l✦ VÔ HẠ HẠN ✦", "§fBất Khả Xâm Phạm • Đúp Space Bay Lơ Lửng • Shift Ép Nát", 4, 34, 10);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, 1.6F);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.4F);
            spawnShockwave(player.serverLevel(), player.position().add(0, 1.0, 0), PARTICLE_INFINITY, 0.6, 4.0, 7);
            syncHudToClient(player, FLASH_INFINITY, 16);
        }
    }

    /**
     * 2. LỤC NHÃN & TỐC BIẾN (SIX EYES): Dịch chuyển không gian hoặc Radar quét Chú Linh 40 block.
     */
    private static void useSixEyes(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            if (!checkCooldown(player, SKILL_SIX_EYES, 50) || !consumeCE(player, 15, "Quét Lục Nhãn")) {
                return;
            }
            AABB area = player.getBoundingBox().inflate(40.0);
            List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
            for (LivingEntity mob : mobs) {
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 180, 0, false, false));
            }
            spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_INFINITY, 1.0, 10.0, 10);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1F, 1.45F);
            player.sendSystemMessage(Component.literal("§3👁 Lục Nhãn phát hiện §b" + mobs.size() + " §3mục tiêu trong 40 block!"));
            syncHudToClient(player, FLASH_INFINITY, 12);
            return;
        }

        if (!checkCooldown(player, SKILL_SIX_EYES, 26) || !consumeCE(player, 18, "Tốc Biến")) {
            return;
        }
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = start.add(look.scale(24.0));

        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 dest = (hit.getType() == HitResult.Type.BLOCK)
                ? hit.getLocation().subtract(look.scale(1.1))
                : end;

        drawParticleBeam(level, PARTICLE_INFINITY, player.position().add(0, 1.0, 0), dest.add(0, 1.0, 0), 10);
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        spawnShockwave(level, dest.add(0, 0.8, 0), PARTICLE_INFINITY, 0.4, 2.4, 5);
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.6F);
        syncHudToClient(player, FLASH_INFINITY, 8);
    }

    /**
     * 3. THƯƠNG (LAPSE BLUE) & THƯƠNG CỰC ĐẠI (MAX BLUE khi giữ Shift).
     */
    private static void castLapseBlue(ServerPlayer player) {
        boolean isMax = player.isShiftKeyDown();
        int cost = isMax ? 60 : 35;
        int cd = isMax ? 115 : 72;
        String name = isMax ? "Thương Cực Đại (Max Blue)" : "Thương (Blue)";

        if (!checkCooldown(player, SKILL_BLUE, cd) || !consumeCE(player, cost, name)) {
            return;
        }
        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(2.2));
        EnergyOrb.Type orbType = isMax ? EnergyOrb.Type.MAX_BLUE : EnergyOrb.Type.BLUE;
        ACTIVE_ORBS.add(new EnergyOrb(orbType, player.serverLevel(), player.getUUID(), spawnPos, look.scale(isMax ? 0.55 : 0.72), isMax ? 80 : 60));

        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.15F, isMax ? 0.85F : 1.4F);
        syncHudToClient(player, FLASH_BLUE, isMax ? 16 : 10);
        if (isMax) {
            sendTitle(player, "§9§l🌀 THƯƠNG: CỰC ĐẠI ✦", "§bMaximum Output: Lapse Blue", 4, 28, 8);
        } else {
            player.sendSystemMessage(Component.literal("§9§l🌀 THUẬT THỨC THUẬN CHUYỂN: THƯƠNG (BLUE)!"));
        }
    }

    /**
     * 4. HÁCH (REVERSAL RED) & HÁCH TRUY ĐUỔI VÒNG LƯNG (khi giữ Shift).
     */
    private static void castReversalRed(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            if (!checkCooldown(player, SKILL_RED, 105) || !consumeCE(player, 55, "Hách Truy Đuổi")) {
                return;
            }
            Vec3 look = player.getLookAngle().normalize();
            Vec3 spawnPos = player.getEyePosition().add(look.scale(1.8));
            ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.RED_HOMING, level, player.getUUID(), spawnPos, look.scale(1.18), 52));
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.0F, 1.35F);
            syncHudToClient(player, FLASH_RED, 12);
            player.sendSystemMessage(Component.literal("§c§l💥 HÁCH TRUY ĐUỔI! §7(Đang vòng ra sau lưng kẻ địch...)"));
            return;
        }

        if (!checkCooldown(player, SKILL_RED, 88) || !consumeCE(player, 45, "Hách (Red)")) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        for (double d = 1.6; d <= 16.0; d += 1.8) {
            Vec3 p = eye.add(look.scale(d));
            spawnParticleSafe(level, PARTICLE_RED, p.x, p.y, p.z, 4, 0.3, 0.3, 0.3, 0.04);
            if (((int) d) % 5 == 0) {
                spawnParticleSafe(level, ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
        }
        spawnParticleSafe(level, ParticleTypes.FLASH, eye.x + look.x * 2.5, eye.y + look.y * 2.5, eye.z + look.z * 2.5, 1, 0, 0, 0, 0);
        spawnShockwave(level, eye.add(look.scale(4.5)), PARTICLE_RED, 0.8, 6.2, 8);

        Vec3 center = eye.add(look.scale(8.0));
        AABB box = new AABB(center.x - 7.5, center.y - 4.0, center.z - 7.5,
                center.x + 7.5, center.y + 4.0, center.z + 7.5);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            Vec3 toTarget = target.getEyePosition().subtract(eye);
            if (toTarget.length() <= 17.0 && look.dot(toTarget.normalize()) > 0.60) {
                target.hurt(level.damageSources().magic(), 28.0F);
                target.setDeltaMovement(look.x * 3.1, 1.0, look.z * 3.1);
                target.hurtMarked = true;
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.8F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.7F, 1.35F);
        syncHudToClient(player, FLASH_RED, 16);
        player.sendSystemMessage(Component.literal("§c§l💥 THUẬT THỨC NGHỊCH CHUYỂN: HÁCH (RED)!"));
    }

    /**
     * 5. HƯ THỨC: TỬ 200% (Chuột phải) & TỬ HẠT NHÂN 360° (Shift + Chuột phải).
     */
    private static void castHollowPurple(ServerPlayer player) {
        boolean isNuke = player.isShiftKeyDown();
        int cost = isNuke ? 135 : 95;
        int cd = isNuke ? 260 : 185;

        if (!checkCooldown(player, SKILL_PURPLE, cd) || !consumeCE(player, cost, isNuke ? "Tử Hạt Nhân" : "Hư Thức: Tử")) {
            return;
        }
        Vec3 look = player.getLookAngle().normalize();
        if (isNuke) {
            Vec3 skyTarget = player.position().add(look.x * 5.0, 5.5, look.z * 5.0);
            ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.PURPLE_NUKE, player.serverLevel(), player.getUUID(), skyTarget, Vec3.ZERO, 40));
            sendTitle(player, "§5§l🟣 HƯ THỨC: TỬ KHÔNG GIỚI HẠN 🟣", "§dUnlimited Hollow Purple Nuke", 5, 38, 12);
        } else {
            Vec3 spawnPos = player.getEyePosition().add(look.scale(2.8));
            ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.PURPLE, player.serverLevel(), player.getUUID(), spawnPos, look.scale(1.28), 54));
            sendTitle(player, "§5§l🟣 HƯ THỨC: TỬ 200% 🟣", "§9Thương §f+ §cHách §f= §5Hủy Diệt", 4, 30, 10);
        }

        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.3F, 1.05F);
        syncHudToClient(player, FLASH_PURPLE, 20);
    }

    /**
     * 6. LIÊN HOÀN QUYỀN THƯƠNG & HẮC THIỂM (Chuột phải) | THƯƠNG BỘC PHÁ DIỆN RỘNG (Shift + Chuột phải).
     */
    private static void castBlueBarrage(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            // Chiêu mới: Thương Bộc Phá Diện Rộng (AoE Blue Slam + Hắc Thiểm!)
            if (!checkCooldown(player, SKILL_BARRAGE, 115) || !consumeCE(player, 48, "Thương Bộc Phá")) {
                return;
            }
            AABB area = player.getBoundingBox().inflate(7.5);
            List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
            spawnShockwave(level, player.position().add(0, 0.3, 0), PARTICLE_BLUE, 0.8, 7.5, 9);
            spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_BLACK_FLASH_CORE, 0.5, 5.5, 7);
            spawnParticleSafe(level, ParticleTypes.FLASH, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);

            for (LivingEntity foe : foes) {
                foe.hurt(level.damageSources().magic(), 22.0F);
                Vec3 out = foe.position().subtract(player.position());
                Vec3 dir = out.lengthSqr() > 0.001 ? out.normalize() : new Vec3(0, 1, 0);
                foe.setDeltaMovement(dir.x * 1.9, 0.95, dir.z * 1.9);
                foe.hurtMarked = true;
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.15F, 0.75F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.1F);
            syncHudToClient(player, FLASH_BLACK_FLASH, 16);
            sendTitle(player, "§9§l⚡ THƯƠNG BỘC PHÁ ⚡", "§cQuét Sạch " + foes.size() + " Kẻ Địch Xung Quanh!", 3, 24, 8);
            return;
        }

        if (!checkCooldown(player, SKILL_BARRAGE, 115) || !consumeCE(player, 45, "Liên Hoàn Hắc Thiểm")) {
            return;
        }
        LivingEntity target = findTargetInSight(level, player, 18.0);
        if (target == null) {
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(12.0), e -> e != player && e.isAlive());
            if (!nearby.isEmpty()) {
                target = nearby.get(0);
            }
        }
        if (target == null) {
            player.displayClientMessage(Component.literal("§e[Liên Hoàn Thương] Không tìm thấy kẻ địch trong tầm 18 block!"), true);
            setCE(player, getCE(player) + getEffectiveCost(player, 45));
            return;
        }

        ACTIVE_BARRAGES.add(new BarrageTask(level, player.getUUID(), target.getUUID()));
        player.sendSystemMessage(Component.literal("§b⚡ LIÊN HOÀN QUYỀN THƯƠNG! §7(Đang khóa mục tiêu tung §4Hắc Thiểm§7...)"));
    }

    /**
     * 7. GIẢN DỊ LÃNH ĐỊA (SIMPLE DOMAIN): Vòng bùa chú tự phản trảm mọi Chú Linh bước vào.
     */
    private static void castSimpleDomain(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_SIMPLE_DOMAIN, 220) || !consumeCE(player, 35, "Giản Dị Lãnh Địa")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        SIMPLE_DOMAIN_UNTIL.put(player.getUUID(), level.getGameTime() + 160L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
        spawnShockwave(level, player.position().add(0, 0.2, 0), PARTICLE_SIMPLE_DOMAIN, 0.5, 4.5, 7);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1F, 1.1F);
        syncHudToClient(player, FLASH_INFINITY, 14);
        sendTitle(player, "§b§l🛡 GIẢN DỊ LÃNH ĐỊA 🛡", "§fTự Động Phản Trảm Mọi Kẻ Địch Bước Vào Vòng", 4, 28, 8);
    }

    /**
     * 8. PHẢN CHUYỂN THUẬT THỨC (RCT): Hồi máu siêu tốc & xóa sạch độc/Wither.
     */
    private static void castReverseCursedTechnique(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_RCT, 105) || !consumeCE(player, 40, "Phản Chuyển Thuật Thức")) {
            return;
        }
        player.heal(14.0F);
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 90, 2));

        ServerLevel level = player.serverLevel();
        drawHorizontalRing(level, PARTICLE_RCT, player.position().add(0, 0.3, 0), 1.4, 12);
        spawnParticleSafe(level, ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.4, 0.7, 0.4, 0.15);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.6F);
        syncHudToClient(player, FLASH_RCT, 16);
        player.sendSystemMessage(Component.literal("§f§l✨ PHẢN CHUYỂN THUẬT THỨC! §a(+14 Máu & Thanh tẩy hiệu ứng xấu)"));
    }

    /**
     * 9. LÃNH ĐỊA TRIỂN KHAI: VÔ LƯỢNG KHÔNG XỨ (Dựng theo từng lớp sóng mượt mà -> 0% GIẬT LAG!).
     */
    private static void castUnlimitedVoid(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (ACTIVE_DOMAINS.containsKey(uuid)) {
            closeDomainSmooth(uuid);
            player.sendSystemMessage(Component.literal("§d[Lãnh Địa] §7Bạn đã thu hồi Vô Lượng Không Xứ."));
            syncHudToClient(player, FLASH_NONE, 0);
            return;
        }
        if (!checkCooldown(player, SKILL_DOMAIN, 480) || !consumeCE(player, 140, "Vô Lượng Không Xứ")) {
            return;
        }

        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        // Bán kính tự điều chỉnh nhẹ theo chế độ Fix Lag để máy yếu vẫn mượt 60 FPS!
        int radius = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 9 : 11;
        Queue<BlockPos> buildQueue = new ArrayDeque<>();

        // Sắp xếp theo chiều cao dy từ dưới lên trên -> tạo hoạt ảnh vòm vũ trụ DÂNG LÊN siêu "WOW"!
        for (int dy = -2; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    boolean isShell = dist >= radius - 1.15 && dist <= radius + 0.35;
                    boolean isFloorRim = (dy == -1 && dist <= radius);
                    if (!isShell && !isFloorRim) {
                        continue;
                    }
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (pos.getY() <= level.getMinBuildHeight() + 2 || pos.getY() >= level.getMaxBuildHeight() - 2) {
                        continue;
                    }
                    buildQueue.add(pos.immutable());
                }
            }
        }

        long expireTick = level.getGameTime() + 240L;
        ACTIVE_DOMAINS.put(uuid, new DomainInstance(level, uuid, center, radius, expireTick, buildQueue));

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 2));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false));

        spawnShockwave(level, Vec3.atCenterOf(center).add(0, 1.0, 0), PARTICLE_VOID_WHITE, 1.0, radius - 1.0, 10);
        level.playSound(null, center, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.25F, 0.72F);
        level.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.1F, 0.65F);
        syncHudToClient(player, FLASH_DOMAIN, 28);
        sendTitle(player, "§d§l🌌 LÃNH ĐỊA TRIỂN KHAI 🌌", "§fVô Lượng Không Xứ (Unlimited Void)", 6, 48, 15);
    }

    /**
     * Thu hồi Lãnh Địa theo từng đợt nhẹ nhàng để KHÔNG gây tụt FPS khi đóng vòm.
     */
    private static void closeDomainSmooth(UUID ownerId) {
        DomainInstance domain = ACTIVE_DOMAINS.remove(ownerId);
        if (domain == null) {
            return;
        }
        domain.level.playSound(null, domain.center, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.65F);
        RESTORING_DOMAINS.add(new DomainRestoreJob(domain.level, domain.savedBlocks));
    }

    /**
     * Thu hồi Lãnh Địa lập tức (dùng khi thoát game / tắt server để bảo toàn địa hình 100%).
     */
    private static void closeDomainInstant(UUID ownerId) {
        DomainInstance domain = ACTIVE_DOMAINS.remove(ownerId);
        if (domain == null) {
            return;
        }
        try {
            for (Map.Entry<BlockPos, BlockState> entry : domain.savedBlocks.entrySet()) {
                domain.level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_CLIENTS);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi khôi phục Lãnh Địa: " + e.getMessage());
        }
    }

    // ========================================================================
    // VÔ HẠ HẠN CHẶN SÁT THƯƠNG & HẮC THIỂM (BLACK FLASH) CẬN CHIẾN
    // ========================================================================

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!INFINITY_ACTIVE.contains(player.getUUID())) {
            return;
        }

        try {
            String msgId = event.getSource().getMsgId();
            if ("outOfWorld".equals(msgId) || "genericKill".equals(msgId)) {
                return;
            }

            int blockCost = getEffectiveCost(player, 4);
            if (getCE(player) >= blockCost) {
                event.setCanceled(true);
                setCE(player, getCE(player) - blockCost);

                Entity attacker = event.getSource().getDirectEntity();
                if (attacker != null && attacker != player) {
                    Vec3 push = attacker.position().subtract(player.position()).normalize();
                    attacker.setDeltaMovement(push.x * 1.15, 0.35, push.z * 1.15);
                    attacker.hurtMarked = true;
                }
                spawnParticleSafe(player.serverLevel(), PARTICLE_INFINITY,
                        player.getX(), player.getY() + 1.0, player.getZ(), 5, 0.45, 0.6, 0.45, 0.02);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingAttack: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        if (event.getSource().getDirectEntity() != attacker || event.getEntity() == attacker) {
            return;
        }

        try {
            boolean isCritJump = attacker.fallDistance > 0.1F && !attacker.onGround();
            double chance = isCritJump ? 0.34 : 0.13;
            Long zoneUntil = ZONE_UNTIL_TICK.get(attacker.getUUID());
            if (zoneUntil != null && attacker.serverLevel().getGameTime() < zoneUntil) {
                chance += 0.15;
            }

            if (RANDOM.nextDouble() < chance) {
                LivingEntity target = event.getEntity();
                event.setAmount(event.getAmount() * 2.5F + 8.0F);
                triggerBlackFlashVisuals(attacker, target);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingHurt: " + e.getMessage());
        }
    }

    private static void triggerBlackFlashVisuals(ServerPlayer attacker, LivingEntity target) {
        setCE(attacker, getCE(attacker) + 40);
        ZONE_UNTIL_TICK.put(attacker.getUUID(), attacker.serverLevel().getGameTime() + 300L);
        attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 1));
        attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 220, 1));

        ServerLevel level = attacker.serverLevel();
        Vec3 hitCenter = target.position().add(0, target.getBbHeight() * 0.55, 0);

        int bolts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 2 : 4;
        for (int i = 0; i < bolts; i++) {
            double ang = (Math.PI * 2.0 / bolts) * i + RANDOM.nextDouble() * 0.8;
            Vec3 end = hitCenter.add(Math.cos(ang) * 3.2, (RANDOM.nextDouble() - 0.3) * 2.4, Math.sin(ang) * 3.2);
            drawJaggedLightning(level, PARTICLE_BLACK_FLASH_CORE, PARTICLE_BLACK_FLASH_RED, hitCenter, end, 5);
        }
        spawnParticleSafe(level, ParticleTypes.FLASH, hitCenter.x, hitCenter.y, hitCenter.z, 1, 0, 0, 0, 0);
        spawnShockwave(level, hitCenter, PARTICLE_BLACK_FLASH_CORE, 0.5, 4.0, 7);
        level.playSound(null, hitCenter.x, hitCenter.y, hitCenter.z,
                SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.25F, 0.65F);

        // Chớp màn hình Đỏ-Đen chuẩn anime (0% lag GPU!)
        syncHudToClient(attacker, FLASH_BLACK_FLASH, 18);
        sendTitle(attacker, "§4§l⚡ HẮC THIỂM ⚡", "§cKOKUSEN! • §fNhập Tâm 120% & +40 Chú Lực", 2, 22, 8);
    }

    // ========================================================================
    // VÒNG LẶP PLAYER TICK & SERVER TICK (SIÊU TỐI ƯU CHỐNG LAG)
    // ========================================================================

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }

        try {
            ServerLevel level = player.serverLevel();
            long time = level.getGameTime();
            UUID uuid = player.getUUID();
            boolean wearingBlindfold = isWearingBlindfold(player);
            boolean holdingGojo = !getSkillId(player.getMainHandItem()).isEmpty() || !getSkillId(player.getOffhandItem()).isEmpty();

            if (wearingBlindfold && time % 40 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false));
            }

            // Hồi phục Chú Lực
            if (player.isShiftKeyDown() && holdingGojo && getCE(player) < MAX_CE) {
                if (time % 6 == 0) {
                    int gain = wearingBlindfold ? FOCUS_CE_REGEN + 5 : FOCUS_CE_REGEN;
                    setCE(player, getCE(player) + gain);
                    drawHorizontalRing(level, PARTICLE_INFINITY, player.position().add(0, 0.15, 0), 1.05, 8);
                }
            } else if (time % 20 == 0 && getCE(player) < MAX_CE) {
                int regen = wearingBlindfold ? PASSIVE_CE_REGEN * 2 : PASSIVE_CE_REGEN;
                setCE(player, getCE(player) + regen);
            }

            // Duy trì kết giới VÔ HẠ HẠN (nhẹ nhàng, không quét quá dày)
            if (INFINITY_ACTIVE.contains(uuid)) {
                setInfinityFlight(player, true);
                if (time % 20 == 0) {
                    int drain = getEffectiveCost(player, 2);
                    if (getCE(player) < drain) {
                        INFINITY_ACTIVE.remove(uuid);
                        setInfinityFlight(player, false);
                        player.sendSystemMessage(Component.literal("§c[Vô Hạ Hạn] Tự tắt do hết Chú Lực!"));
                    } else {
                        setCE(player, getCE(player) - drain);
                    }
                }

                // Vòng năng lượng 3D gọn nhẹ (chỉ 4 hạt mỗi 4 tick -> nhìn siêu mượt mà 0% lag)
                int ringPeriod = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 6 : 4;
                if (time % ringPeriod == 0) {
                    double baseAngle = time * 0.24;
                    Vec3 c = player.position().add(0, 1.05, 0);
                    int pts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 3 : 4;
                    for (int i = 0; i < pts; i++) {
                        double a = baseAngle + (Math.PI * 2.0 / pts) * i;
                        double rx = Math.cos(a) * 1.3;
                        double rz = Math.sin(a) * 1.3;
                        double ry = Math.sin(a) * 0.5;
                        spawnParticleSafe(level, PARTICLE_INFINITY, c.x + rx, c.y + ry, c.z + rz, 1, 0, 0, 0, 0);
                    }
                }

                // Đóng băng đạn & Ép Nát quái mỗi 3 tick
                if (time % 3 == 0) {
                    boolean crushing = player.isShiftKeyDown();
                    AABB barrier = player.getBoundingBox().inflate(crushing ? 4.3 : 3.7);
                    for (Entity entity : level.getEntities(player, barrier)) {
                        if (entity instanceof Projectile proj && proj.getOwner() != player) {
                            proj.setDeltaMovement(Vec3.ZERO);
                            proj.setNoGravity(true);
                            proj.hurtMarked = true;
                            if (proj.tickCount > 60) {
                                proj.discard();
                            }
                        } else if (entity instanceof LivingEntity target && target != player && target.isAlive()) {
                            if (target instanceof Monster || ACTIVE_CURSES.containsKey(target.getUUID())) {
                                Vec3 push = target.position().subtract(player.position());
                                if (push.lengthSqr() > 0.001) {
                                    Vec3 dir = push.normalize();
                                    double force = crushing ? 1.05 : 0.58;
                                    target.setDeltaMovement(dir.x * force, crushing ? 0.22 : 0.12, dir.z * force);
                                    target.hurtMarked = true;
                                    if (crushing && time % 12 == 0) {
                                        target.hurt(level.damageSources().magic(), 5.0F);
                                        spawnParticleSafe(level, ParticleTypes.SONIC_BOOM, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0, 0, 0, 0);
                                        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                                                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.45F, 1.4F);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Duy trì Giản Dị Lãnh Địa
            Long sdUntil = SIMPLE_DOMAIN_UNTIL.get(uuid);
            if (sdUntil != null) {
                if (time >= sdUntil) {
                    SIMPLE_DOMAIN_UNTIL.remove(uuid);
                } else {
                    if (time % 5 == 0) {
                        drawHorizontalRing(level, PARTICLE_SIMPLE_DOMAIN, player.position().add(0, 0.15, 0), 4.4, 16);
                    }
                    if (time % 10 == 0) {
                        AABB sdArea = player.getBoundingBox().inflate(4.4);
                        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, sdArea,
                                e -> e != player && e.isAlive() && (e instanceof Monster || ACTIVE_CURSES.containsKey(e.getUUID())))) {
                            foe.hurt(level.damageSources().playerAttack(player), 7.5F);
                            Vec3 away = foe.position().subtract(player.position()).normalize();
                            foe.setDeltaMovement(away.x * 0.9, 0.35, away.z * 0.9);
                            foe.hurtMarked = true;
                            spawnParticleSafe(level, ParticleTypes.SWEEP_ATTACK, foe.getX(), foe.getY() + 1.0, foe.getZ(), 1, 0, 0, 0, 0);
                            level.playSound(null, foe.getX(), foe.getY(), foe.getZ(),
                                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 1.4F);
                        }
                    }
                }
            }

            // Đồng bộ Thanh UI Gojo mỗi 5 tick (4 lần/giây -> mượt như bơ, siêu nhẹ mạng)
            if (time % 5 == 0) {
                syncHudToClient(player, FLASH_NONE, 0);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onPlayerTick: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        try {
            MinecraftServer server = event.getServer();
            LAG_FIX.onTick(server);
            tickEnergyOrbs(server);
            tickShockwaves();
            tickBarrages(server);
            tickDomains(server);
            tickDomainRestores();
            tickCursedSpiritsAndSpawning(server);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onServerTick: " + e.getMessage());
        }
    }

    private static void tickEnergyOrbs(MinecraftServer server) {
        if (ACTIVE_ORBS.isEmpty()) {
            return;
        }
        for (EnergyOrb orb : ACTIVE_ORBS) {
            orb.age++;
            if (orb.age > orb.maxAge) {
                if (orb.type == EnergyOrb.Type.BLUE || orb.type == EnergyOrb.Type.MAX_BLUE) {
                    spawnShockwave(orb.level, orb.pos, PARTICLE_BLUE, 0.8, orb.type == EnergyOrb.Type.MAX_BLUE ? 7.0 : 4.2, 8);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.2F);
                }
                ACTIVE_ORBS.remove(orb);
                continue;
            }

            Player owner = server.getPlayerList().getPlayer(orb.ownerId);

            if (orb.type == EnergyOrb.Type.BLUE || orb.type == EnergyOrb.Type.MAX_BLUE) {
                boolean isMax = (orb.type == EnergyOrb.Type.MAX_BLUE);
                BlockPos nextPos = BlockPos.containing(orb.pos.add(orb.velocity));
                if (orb.level.getBlockState(nextPos).isAir() && orb.age < 18) {
                    orb.pos = orb.pos.add(orb.velocity);
                }

                if (orb.age % 2 == 0) {
                    double rad = isMax ? 2.2 : 1.2;
                    double ang = orb.age * 0.55;
                    int arms = isMax ? 4 : 3;
                    for (int i = 0; i < arms; i++) {
                        double a = ang + i * (Math.PI * 2.0 / arms);
                        spawnParticleSafe(orb.level, PARTICLE_BLUE,
                                orb.pos.x + Math.cos(a) * rad, orb.pos.y + Math.sin(a * 2) * 0.7, orb.pos.z + Math.sin(a) * rad,
                                1, 0, 0, 0, 0);
                    }
                    spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x, orb.pos.y, orb.pos.z, isMax ? 5 : 3, 0.4, 0.4, 0.4, 0.03);
                }

                if (orb.age % 2 == 0) {
                    double pullRadius = isMax ? 10.0 : 7.2;
                    AABB pullArea = new AABB(orb.pos.x - pullRadius, orb.pos.y - 5.5, orb.pos.z - pullRadius,
                            orb.pos.x + pullRadius, orb.pos.y + 5.5, orb.pos.z + pullRadius);
                    for (LivingEntity target : orb.level.getEntitiesOfClass(LivingEntity.class, pullArea, e -> e != owner && e.isAlive())) {
                        Vec3 pull = orb.pos.subtract(target.position());
                        double dist = pull.length();
                        if (dist > 0.4) {
                            Vec3 dir = pull.normalize();
                            Vec3 swirl = isMax ? new Vec3(-dir.z * 0.35, 0.22, dir.x * 0.35) : new Vec3(0, 0.12, 0);
                            target.setDeltaMovement(dir.scale(isMax ? 0.72 : 0.56).add(swirl));
                            target.hurtMarked = true;
                        }
                        if (orb.age % 8 == 0 && dist <= (isMax ? 4.8 : 3.5)) {
                            target.hurt(orb.level.damageSources().magic(), isMax ? 8.5F : 5.5F);
                        }
                    }
                }
            } else if (orb.type == EnergyOrb.Type.RED_HOMING) {
                LivingEntity homingTarget = null;
                double bestD = 22.0;
                AABB search = new AABB(orb.pos.x - 15, orb.pos.y - 9, orb.pos.z - 15, orb.pos.x + 15, orb.pos.y + 9, orb.pos.z + 15);
                for (LivingEntity e : orb.level.getEntitiesOfClass(LivingEntity.class, search, ent -> ent != owner && ent.isAlive())) {
                    double d = e.position().distanceTo(orb.pos);
                    if (d < bestD) {
                        bestD = d;
                        homingTarget = e;
                    }
                }
                if (homingTarget != null && orb.age > 5) {
                    Vec3 desired = homingTarget.getEyePosition().subtract(orb.pos).normalize().scale(1.25);
                    orb.velocity = orb.velocity.scale(0.65).add(desired.scale(0.35));
                }
                orb.pos = orb.pos.add(orb.velocity);
                spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x, orb.pos.y, orb.pos.z, 5, 0.22, 0.22, 0.22, 0.03);

                boolean hit = (homingTarget != null && homingTarget.getEyePosition().distanceTo(orb.pos) < 2.2)
                        || !orb.level.getBlockState(BlockPos.containing(orb.pos)).isAir();
                if (hit || orb.age >= orb.maxAge - 1) {
                    spawnParticleSafe(orb.level, ParticleTypes.FLASH, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    spawnParticleSafe(orb.level, ParticleTypes.SONIC_BOOM, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    spawnShockwave(orb.level, orb.pos, PARTICLE_RED, 0.6, 5.8, 8);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.9F);
                    AABB blast = new AABB(orb.pos.x - 5.5, orb.pos.y - 4.0, orb.pos.z - 5.5, orb.pos.x + 5.5, orb.pos.y + 4.0, orb.pos.z + 5.5);
                    for (LivingEntity victim : orb.level.getEntitiesOfClass(LivingEntity.class, blast, ent -> ent != owner && ent.isAlive())) {
                        victim.hurt(orb.level.damageSources().magic(), 32.0F);
                        Vec3 push = victim.position().subtract(orb.pos).normalize();
                        victim.setDeltaMovement(push.x * 2.4, 0.9, push.z * 2.4);
                        victim.hurtMarked = true;
                    }
                    ACTIVE_ORBS.remove(orb);
                }
            } else if (orb.type == EnergyOrb.Type.PURPLE) {
                if (orb.age <= 16) {
                    if (owner != null) {
                        Vec3 look = owner.getLookAngle().normalize();
                        orb.pos = owner.getEyePosition().add(look.scale(3.0));
                        orb.velocity = look.scale(1.38);
                    }
                    double angle = orb.age * 0.78;
                    double r = Math.max(0.1, (16 - orb.age) * 0.14);
                    spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x + Math.cos(angle) * r, orb.pos.y, orb.pos.z + Math.sin(angle) * r, 3, 0.15, 0.15, 0.15, 0.02);
                    spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x - Math.cos(angle) * r, orb.pos.y, orb.pos.z - Math.sin(angle) * r, 3, 0.15, 0.15, 0.15, 0.02);
                    if (orb.age == 16) {
                        spawnParticleSafe(orb.level, ParticleTypes.FLASH, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                        spawnShockwave(orb.level, orb.pos, PARTICLE_PURPLE, 0.6, 5.2, 8);
                        orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 0.85F);
                    }
                } else {
                    orb.pos = orb.pos.add(orb.velocity);
                    double helixAngle = orb.age * 0.9;
                    Vec3 dir = orb.velocity.normalize();
                    Vec3 side = dir.cross(new Vec3(0, 1, 0));
                    if (side.lengthSqr() < 0.001) side = new Vec3(1, 0, 0);
                    side = side.normalize();
                    Vec3 up = side.cross(dir).normalize();
                    Vec3 offset = side.scale(Math.cos(helixAngle) * 1.8).add(up.scale(Math.sin(helixAngle) * 1.8));

                    spawnParticleSafe(orb.level, PARTICLE_PURPLE, orb.pos.x, orb.pos.y, orb.pos.z, 8, 0.8, 0.8, 0.8, 0.04);
                    spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x + offset.x, orb.pos.y + offset.y, orb.pos.z + offset.z, 2, 0.1, 0.1, 0.1, 0.02);
                    spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x - offset.x, orb.pos.y - offset.y, orb.pos.z - offset.z, 2, 0.1, 0.1, 0.1, 0.02);
                    if (orb.age % 5 == 0) {
                        spawnParticleSafe(orb.level, ParticleTypes.SONIC_BOOM, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    }

                    AABB hitArea = new AABB(orb.pos.x - 4.0, orb.pos.y - 4.0, orb.pos.z - 4.0,
                            orb.pos.x + 4.0, orb.pos.y + 4.0, orb.pos.z + 4.0);
                    for (LivingEntity target : orb.level.getEntitiesOfClass(LivingEntity.class, hitArea, e -> e != owner && e.isAlive())) {
                        target.hurt(orb.level.damageSources().magic(), 55.0F);
                        target.setDeltaMovement(orb.velocity.x * 1.6, 0.7, orb.velocity.z * 1.6);
                        target.hurtMarked = true;
                    }

                    if (HOLLOW_PURPLE_GRIEF) {
                        carveHollowTunnel(orb.level, BlockPos.containing(orb.pos), 2);
                    }
                }
            } else if (orb.type == EnergyOrb.Type.PURPLE_NUKE) {
                if (orb.age < 24) {
                    if (orb.age % 2 == 0) {
                        double gap = (1.0 - orb.age / 24.0) * 6.5;
                        spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x - gap, orb.pos.y, orb.pos.z, 5, 0.35, 0.35, 0.35, 0.03);
                        spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x + gap, orb.pos.y, orb.pos.z, 5, 0.35, 0.35, 0.35, 0.03);
                    }
                } else if (orb.age == 24) {
                    spawnParticleSafe(orb.level, ParticleTypes.FLASH, orb.pos.x, orb.pos.y, orb.pos.z, 2, 0.8, 0.8, 0.8, 0);
                    spawnParticleSafe(orb.level, ParticleTypes.SONIC_BOOM, orb.pos.x, orb.pos.y, orb.pos.z, 3, 1.8, 1.8, 1.8, 0);
                    spawnShockwave(orb.level, orb.pos, PARTICLE_PURPLE, 1.2, 13.0, 12);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 0.6F);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0F, 0.55F);

                    if (owner instanceof ServerPlayer sp) {
                        syncHudToClient(sp, FLASH_PURPLE, 26);
                    }

                    AABB nukeBox = new AABB(orb.pos.x - 14.0, orb.pos.y - 10.0, orb.pos.z - 14.0,
                            orb.pos.x + 14.0, orb.pos.y + 10.0, orb.pos.z + 14.0);
                    for (LivingEntity victim : orb.level.getEntitiesOfClass(LivingEntity.class, nukeBox, e -> e != owner && e.isAlive())) {
                        victim.hurt(orb.level.damageSources().magic(), 65.0F);
                        Vec3 push = victim.position().subtract(orb.pos).normalize();
                        victim.setDeltaMovement(push.x * 2.8, 1.2, push.z * 2.8);
                        victim.hurtMarked = true;
                    }
                    if (HOLLOW_PURPLE_GRIEF) {
                        carveHollowTunnel(orb.level, BlockPos.containing(orb.pos), 4);
                    }
                } else if (orb.age % 3 == 0) {
                    spawnParticleSafe(orb.level, PARTICLE_PURPLE, orb.pos.x, orb.pos.y, orb.pos.z, 6, 3.2, 2.4, 3.2, 0.06);
                }
            }
        }
    }

    private static void carveHollowTunnel(ServerLevel level, BlockPos c, int r) {
        int r2 = r * r + 1;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= r2) {
                        BlockPos p = c.offset(dx, dy, dz);
                        BlockState st = level.getBlockState(p);
                        if (!st.isAir() && !st.is(Blocks.BEDROCK) && level.getBlockEntity(p) == null) {
                            level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    private static void tickShockwaves() {
        if (ACTIVE_SHOCKWAVES.isEmpty()) {
            return;
        }
        for (ShockwaveRing ring : ACTIVE_SHOCKWAVES) {
            ring.age++;
            if (ring.age > ring.duration) {
                ACTIVE_SHOCKWAVES.remove(ring);
                continue;
            }
            double t = ring.age / (double) ring.duration;
            double currentRadius = ring.startRadius + (ring.endRadius - ring.startRadius) * t;
            int points = Math.max(8, Math.min(20, (int) (currentRadius * 2.4)));
            drawHorizontalRing(ring.level, ring.particle, ring.center, currentRadius, points);
        }
    }

    private static void tickBarrages(MinecraftServer server) {
        if (ACTIVE_BARRAGES.isEmpty()) {
            return;
        }
        for (BarrageTask task : ACTIVE_BARRAGES) {
            task.ticks++;
            if (task.ticks % 5 != 0) {
                continue;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(task.playerId);
            Entity rawTarget = task.level.getEntity(task.targetId);
            if (player == null || !(rawTarget instanceof LivingEntity target) || !target.isAlive()) {
                ACTIVE_BARRAGES.remove(task);
                continue;
            }

            task.step++;
            double ang = task.step * 2.1;
            Vec3 oldPos = player.position().add(0, 1.0, 0);
            Vec3 newPos = target.position().add(Math.cos(ang) * 1.9, 0.2, Math.sin(ang) * 1.9);
            drawParticleBeam(task.level, PARTICLE_BLUE, oldPos, newPos.add(0, 1.0, 0), 8);
            player.teleportTo(newPos.x, newPos.y, newPos.z);
            player.fallDistance = 0.0F;

            if (task.step < 4) {
                target.hurt(task.level.damageSources().playerAttack(player), 10.0F);
                target.setDeltaMovement(0, 0.28, 0);
                target.hurtMarked = true;
                spawnParticleSafe(task.level, PARTICLE_BLUE, target.getX(), target.getY() + 1.0, target.getZ(), 6, 0.4, 0.5, 0.4, 0.06);
                task.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.35F);
            } else {
                target.hurt(task.level.damageSources().magic(), 26.0F);
                Vec3 knock = target.position().subtract(player.position()).normalize();
                target.setDeltaMovement(knock.x * 2.4, 0.85, knock.z * 2.4);
                target.hurtMarked = true;
                triggerBlackFlashVisuals(player, target);
                ACTIVE_BARRAGES.remove(task);
            }
        }
    }

    /**
     * Dựng Lãnh Địa theo từng lớp sóng mượt (batch 180 khối/tick -> KHÔNG GIẬT LAG!)
     * và duy trì hiệu ứng Hố Đen Vũ Trụ + đóng băng mọi kẻ địch bên trong.
     */
    private static void tickDomains(MinecraftServer server) {
        if (ACTIVE_DOMAINS.isEmpty()) {
            return;
        }
        for (UUID ownerId : new ArrayList<>(ACTIVE_DOMAINS.keySet())) {
            DomainInstance domain = ACTIVE_DOMAINS.get(ownerId);
            if (domain == null) {
                continue;
            }
            long time = domain.level.getGameTime();
            if (time >= domain.expireTick) {
                closeDomainSmooth(ownerId);
                ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
                if (owner != null) {
                    owner.sendSystemMessage(Component.literal("§d[Lãnh Địa] §7Vô Lượng Không Xứ kết thúc, địa hình đang khôi phục nguyên vẹn."));
                    syncHudToClient(owner, FLASH_NONE, 0);
                }
                continue;
            }

            // Dựng vòm từng đợt mượt mà (0% freeze màn hình)
            int budget = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 130 : 220;
            int placed = 0;
            while (!domain.buildQueue.isEmpty() && placed < budget) {
                BlockPos pos = domain.buildQueue.poll();
                BlockState original = domain.level.getBlockState(pos);
                if (original.is(Blocks.BEDROCK) || domain.level.getBlockEntity(pos) != null) {
                    continue;
                }
                boolean isFloor = (pos.getY() == domain.center.getY() - 1);
                if (isFloor && !original.isAir() && !original.is(Blocks.WATER)) {
                    continue;
                }
                domain.savedBlocks.put(pos, original);
                int roll = RANDOM.nextInt(100);
                BlockState voidBlock;
                if (isFloor) {
                    voidBlock = Blocks.BLACK_CONCRETE.defaultBlockState();
                } else if (roll < 8) {
                    voidBlock = Blocks.SEA_LANTERN.defaultBlockState();
                } else if (roll < 24) {
                    voidBlock = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                } else {
                    voidBlock = Blocks.BLACK_CONCRETE.defaultBlockState();
                }
                domain.level.setBlock(pos, voidBlock, Block.UPDATE_CLIENTS);
                placed++;
            }

            // Hố Đen Vũ Trụ trên đỉnh Lãnh Địa (siêu nhẹ: chỉ 8 hạt mỗi 5 tick!)
            if (time % 5 == 0) {
                Vec3 holeCenter = Vec3.atCenterOf(domain.center).add(0, domain.radius - 4.2, 0);
                double spin = time * 0.14;
                int pts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 6 : 10;
                for (int i = 0; i < pts; i++) {
                    double a = spin + i * (Math.PI * 2.0 / pts);
                    spawnParticleSafe(domain.level, PARTICLE_VOID_WHITE,
                            holeCenter.x + Math.cos(a) * 3.4, holeCenter.y + Math.sin(a) * 0.85, holeCenter.z + Math.sin(a) * 3.4,
                            1, 0, 0, 0, 0);
                }
                spawnParticleSafe(domain.level, ParticleTypes.END_ROD,
                        domain.center.getX() + 0.5, domain.center.getY() + 4.5, domain.center.getZ() + 0.5,
                        3, 5.0, 2.5, 5.0, 0.01);
            }

            // Đóng băng mọi kẻ địch bên trong
            if (time % 6 == 0) {
                AABB area = new AABB(domain.center).inflate(domain.radius - 0.5);
                for (LivingEntity entity : domain.level.getEntitiesOfClass(LivingEntity.class, area,
                        e -> !e.getUUID().equals(ownerId) && e.isAlive())) {
                    entity.setDeltaMovement(Vec3.ZERO);
                    entity.hurtMarked = true;
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 10, false, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 10, false, false));
                    if (time % 18 == 0) {
                        entity.hurt(domain.level.damageSources().magic(), 6.5F);
                    }
                }
            }
        }
    }

    /**
     * Khôi phục địa hình Lãnh Địa theo từng đợt mượt mà (0% lag spike).
     */
    private static void tickDomainRestores() {
        if (RESTORING_DOMAINS.isEmpty()) {
            return;
        }
        int budget = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 140 : 240;
        for (DomainRestoreJob job : RESTORING_DOMAINS) {
            if (job.step(budget)) {
                RESTORING_DOMAINS.remove(job);
            }
        }
    }

    // ========================================================================
    // HỆ THỐNG CHÚ LINH & 4 BOSS ĐẶC CẤP (SUKUNA, JOGO, HANAMI, MAHITO)
    // ========================================================================

    private enum CurseType {
        FLY_HEAD("fly_head", "§5Oán Linh Cấp 3 (Cursed Fly)", false, 24.0, 5.0, 22, BossEvent.BossBarColor.PURPLE, PARTICLE_PURPLE),
        FINGER_BEARER("finger_bearer", "§c§lChú Linh Ngón Tay (Cấp 1)", false, 70.0, 8.0, 45, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA),
        JOGO("jogo", "§6§l🔥 BOSS ĐẶC CẤP: JOGO (Hỏa Diệm)", true, 150.0, 10.0, 120, BossEvent.BossBarColor.YELLOW, PARTICLE_RED),
        HANAMI("hanami", "§2§l🌿 BOSS ĐẶC CẤP: HANAMI (Rừng Rậm)", true, 180.0, 11.0, 130, BossEvent.BossBarColor.GREEN, PARTICLE_RCT),
        MAHITO("mahito", "§5§l👁 BOSS ĐẶC CẤP: MAHITO (Vô Vi)", true, 165.0, 10.0, 140, BossEvent.BossBarColor.PURPLE, PARTICLE_PURPLE),
        SUKUNA("sukuna", "§4§l☠ SIÊU BOSS: RYOMEN SUKUNA", true, 260.0, 14.0, 220, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA);

        final String id;
        final String displayName;
        final boolean isBoss;
        final double maxHp;
        final double attackDamage;
        final int xpReward;
        final BossEvent.BossBarColor barColor;
        final ParticleOptions auraParticle;

        CurseType(String id, String displayName, boolean isBoss, double maxHp, double attackDamage,
                  int xpReward, BossEvent.BossBarColor barColor, ParticleOptions auraParticle) {
            this.id = id;
            this.displayName = displayName;
            this.isBoss = isBoss;
            this.maxHp = maxHp;
            this.attackDamage = attackDamage;
            this.xpReward = xpReward;
            this.barColor = barColor;
            this.auraParticle = auraParticle;
        }
    }

    private static void tickCursedSpiritsAndSpawning(MinecraftServer server) {
        long tick = server.overworld().getGameTime();

        if (!ACTIVE_CURSES.isEmpty() && tick % 6 == 0) {
            for (UUID id : new ArrayList<>(ACTIVE_CURSES.keySet())) {
                BossTracker tracker = ACTIVE_CURSES.get(id);
                if (tracker == null) continue;
                Entity ent = tracker.level.getEntity(id);
                if (!(ent instanceof Mob mob) || !mob.isAlive()) {
                    if (tracker.bossBar != null) tracker.bossBar.removeAllPlayers();
                    ACTIVE_CURSES.remove(id);
                    continue;
                }

                if (tracker.bossBar != null) {
                    tracker.bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, mob.getHealth() / mob.getMaxHealth())));
                    for (ServerPlayer sp : tracker.level.players()) {
                        if (sp.distanceToSqr(mob) <= 42.0 * 42.0) {
                            tracker.bossBar.addPlayer(sp);
                        } else {
                            tracker.bossBar.removePlayer(sp);
                        }
                    }
                }

                if (tick % 12 == 0) {
                    spawnParticleSafe(tracker.level, tracker.type.auraParticle,
                            mob.getX(), mob.getY() + 1.1, mob.getZ(), tracker.type.isBoss ? 3 : 1, 0.4, 0.55, 0.4, 0.02);
                }

                if (tick >= tracker.nextSkillTick) {
                    LivingEntity target = mob.getTarget();
                    if (target == null) {
                        Player nearest = tracker.level.getNearestPlayer(mob, 24.0);
                        if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                            mob.setTarget(nearest);
                            target = nearest;
                        }
                    }
                    if (target != null && target.isAlive() && target.distanceTo(mob) <= 22.0) {
                        executeCurseSkill(tracker.level, mob, target, tracker.type);
                        tracker.nextSkillTick = tick + (tracker.type == CurseType.SUKUNA ? 65L : 85L);
                    } else {
                        tracker.nextSkillTick = tick + 30L;
                    }
                }
            }
        }

        int maxCurses = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 4 : 7;
        if (NATURAL_CURSE_SPAWN && tick % 800 == 0 && ACTIVE_CURSES.size() < maxCurses) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isCreative() || player.isSpectator()) continue;
                ServerLevel level = player.serverLevel();
                if (!level.isNight() && RANDOM.nextDouble() > 0.30) continue;

                long nearbyCurses = ACTIVE_CURSES.values().stream()
                        .filter(t -> t.level == level)
                        .map(t -> t.level.getEntity(t.entityId))
                        .filter(e -> e != null && e.isAlive() && e.distanceToSqr(player) < 45.0 * 45.0)
                        .count();
                if (nearbyCurses >= 2) continue;

                int roll = RANDOM.nextInt(100);
                CurseType spawnType;
                if (roll < 45) spawnType = CurseType.FLY_HEAD;
                else if (roll < 80) spawnType = CurseType.FINGER_BEARER;
                else {
                    CurseType[] bosses = {CurseType.JOGO, CurseType.HANAMI, CurseType.MAHITO, CurseType.SUKUNA};
                    spawnType = bosses[RANDOM.nextInt(bosses.length)];
                }
                spawnCurse(level, player, spawnType, false);
                break;
            }
        }
    }

    private static void executeCurseSkill(ServerLevel level, Mob mob, LivingEntity target, CurseType type) {
        Vec3 from = mob.getEyePosition();
        Vec3 dir = target.getEyePosition().subtract(from).normalize();

        switch (type) {
            case FINGER_BEARER -> {
                SmallFireball ball = new SmallFireball(level, mob, dir.x * 1.1, dir.y * 1.1, dir.z * 1.1);
                ball.setPos(from.x + dir.x, from.y, from.z + dir.z);
                level.addFreshEntity(ball);
                spawnParticleSafe(level, PARTICLE_SUKUNA, from.x, from.y, from.z, 5, 0.25, 0.25, 0.25, 0.03);
            }
            case JOGO -> {
                for (int i = -1; i <= 1; i++) {
                    Vec3 spread = dir.yRot(i * 0.22F);
                    SmallFireball fb = new SmallFireball(level, mob, spread.x * 1.25, spread.y * 1.25, spread.z * 1.25);
                    fb.setPos(from.x + spread.x, from.y, from.z + spread.z);
                    level.addFreshEntity(fb);
                }
                spawnShockwave(level, mob.position().add(0, 0.8, 0), PARTICLE_RED, 0.8, 5.0, 8);
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.7F);
            }
            case HANAMI -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                mob.heal(6.0F);
                drawHorizontalRing(level, PARTICLE_RCT, target.position().add(0, 0.3, 0), 1.6, 10);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 0.9F, 0.8F);
            }
            case MAHITO -> {
                Vec3 blink = target.position().subtract(target.getLookAngle().normalize().scale(2.8));
                drawParticleBeam(level, PARTICLE_PURPLE, mob.position().add(0, 1.0, 0), blink.add(0, 1.0, 0), 8);
                mob.teleportTo(blink.x, target.getY(), blink.z);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.2F);
            }
            case SUKUNA -> {
                drawParticleBeam(level, PARTICLE_SUKUNA, from, target.getEyePosition(), 10);
                spawnParticleSafe(level, ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.5, 0.5, 0.5, 0);
                target.hurt(level.damageSources().mobAttack(mob), 11.0F);
                spawnShockwave(level, mob.position().add(0, 1.0, 0), PARTICLE_SUKUNA, 0.8, 4.6, 7);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, 0.65F);
            }
            default -> { }
        }
    }

    private static void spawnCurse(ServerLevel level, ServerPlayer nearPlayer, CurseType type, boolean exactInFront) {
        double x;
        double z;
        if (exactInFront) {
            Vec3 look = nearPlayer.getLookAngle().normalize();
            x = nearPlayer.getX() + look.x * 9.0;
            z = nearPlayer.getZ() + look.z * 9.0;
        } else {
            double ang = RANDOM.nextDouble() * Math.PI * 2.0;
            double dist = 16.0 + RANDOM.nextDouble() * 10.0;
            x = nearPlayer.getX() + Math.cos(ang) * dist;
            z = nearPlayer.getZ() + Math.sin(ang) * dist;
        }
        int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        double y = exactInFront ? nearPlayer.getY() : Math.max(nearPlayer.getY() - 6.0, groundY + 0.2);

        Mob mob = switch (type) {
            case FLY_HEAD -> EntityType.STRAY.create(level);
            case FINGER_BEARER, SUKUNA -> EntityType.WITHER_SKELETON.create(level);
            case JOGO -> EntityType.BLAZE.create(level);
            case HANAMI -> EntityType.VINDICATOR.create(level);
            case MAHITO -> EntityType.EVOKER.create(level);
        };
        if (mob == null) return;

        mob.moveTo(x, y, z, nearPlayer.getYRot() + 180.0F, 0.0F);
        mob.setCustomName(Component.literal(type.displayName));
        mob.setCustomNameVisible(true);
        mob.getPersistentData().putString(NBT_CURSE_TYPE, type.id);

        AttributeInstance hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(type.maxHp);
        AttributeInstance atkAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) atkAttr.setBaseValue(type.attackDamage);
        AttributeInstance kbAttr = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null && type.isBoss) kbAttr.setBaseValue(0.45);
        mob.setHealth((float) type.maxHp);
        mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 24000, 0, false, false));

        switch (type) {
            case FINGER_BEARER -> {
                mob.setItemSlot(EquipmentSlot.CHEST, createDyedArmor(Items.LEATHER_CHESTPLATE, 0x2A0918));
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
            }
            case HANAMI -> {
                mob.setItemSlot(EquipmentSlot.HEAD, createDyedArmor(Items.LEATHER_HELMET, 0xE8E2D0));
                mob.setItemSlot(EquipmentSlot.CHEST, createDyedArmor(Items.LEATHER_CHESTPLATE, 0x264D28));
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            }
            case MAHITO -> {
                mob.setItemSlot(EquipmentSlot.HEAD, createDyedArmor(Items.LEATHER_HELMET, 0x7A9CC6));
                mob.setItemSlot(EquipmentSlot.CHEST, createDyedArmor(Items.LEATHER_CHESTPLATE, 0x2A2342));
            }
            case SUKUNA -> {
                mob.setItemSlot(EquipmentSlot.HEAD, createDyedArmor(Items.LEATHER_HELMET, 0xE88FA5));
                mob.setItemSlot(EquipmentSlot.CHEST, createDyedArmor(Items.LEATHER_CHESTPLATE, 0xF2EDE4));
                mob.setItemSlot(EquipmentSlot.LEGS, createDyedArmor(Items.LEATHER_LEGGINGS, 0x1A1114));
                ItemStack blade = new ItemStack(Items.NETHERITE_SWORD);
                blade.enchant(Enchantments.FIRE_ASPECT, 2);
                mob.setItemSlot(EquipmentSlot.MAINHAND, blade);
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 1, false, false));
            }
            default -> { }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            mob.setDropChance(slot, 0.0F);
        }

        level.addFreshEntity(mob);
        ServerBossEvent bossBar = type.isBoss
                ? new ServerBossEvent(Component.literal(type.displayName), type.barColor, BossEvent.BossBarOverlay.NOTCHED_10)
                : null;
        ACTIVE_CURSES.put(mob.getUUID(), new BossTracker(level, mob.getUUID(), type, bossBar, level.getGameTime() + 50L));

        spawnShockwave(level, new Vec3(x, y + 1.0, z), type.auraParticle, 0.6, type.isBoss ? 5.5 : 2.8, 8);
        if (type.isBoss) {
            level.playSound(null, x, y, z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9F, 1.05F);
            sendTitle(nearPlayer, "§4§l⚠ CHÚ LINH ĐẶC CẤP ⚠", type.displayName + " §7vừa xuất hiện!", 5, 42, 15);
        } else if (exactInFront) {
            nearPlayer.sendSystemMessage(Component.literal("§5[Chú Linh] §fĐã triệu hồi " + type.displayName + "§f!"));
        }
    }

    private static ItemStack createDyedArmor(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTagElement("display").putInt("color", color);
        return stack;
    }

    private static void dropCurseLoot(ServerLevel level, LivingEntity dead, CurseType type) {
        if (type.isBoss) {
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, type == CurseType.SUKUNA ? 5 : 2));
            dead.spawnAtLocation(new ItemStack(Items.AMETHYST_SHARD, 4));
            dead.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, type == CurseType.SUKUNA ? 3 : 1));
            if (type == CurseType.SUKUNA) {
                dead.spawnAtLocation(new ItemStack(Items.NETHERITE_SCRAP, 2));
                dead.spawnAtLocation(new ItemStack(Items.ENDER_EYE, 2));
            }
        } else if (type == CurseType.FINGER_BEARER) {
            dead.spawnAtLocation(new ItemStack(Items.GOLD_INGOT, 3));
            dead.spawnAtLocation(new ItemStack(Items.ENDER_PEARL, 1));
        } else {
            dead.spawnAtLocation(new ItemStack(Items.LAPIS_LAZULI, 2));
        }
    }

    private static LivingEntity findTargetInSight(ServerLevel level, Player player, double maxDistance) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB searchArea = player.getBoundingBox().expandTowards(look.scale(maxDistance)).inflate(2.5);

        LivingEntity closest = null;
        double bestDistance = maxDistance;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, searchArea, e -> e != player && e.isAlive())) {
            Vec3 toEntity = entity.getEyePosition().subtract(eyePos);
            double dist = toEntity.length();
            if (dist <= maxDistance && look.dot(toEntity.normalize()) > 0.90 && dist < bestDistance) {
                bestDistance = dist;
                closest = entity;
            }
        }
        return closest;
    }

    // ========================================================================
    // HÀM VẼ ĐỒ HỌA HÌNH HỌC 3D TỐI ƯU (CÓ CẮT KHOẢNG CÁCH & NGÂN SÁCH HẠT)
    // ========================================================================

    private static void spawnShockwave(ServerLevel level, Vec3 center, ParticleOptions particle,
                                       double startRadius, double endRadius, int duration) {
        int cap = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 4 : 8;
        if (ACTIVE_SHOCKWAVES.size() < cap) {
            ACTIVE_SHOCKWAVES.add(new ShockwaveRing(level, center, particle, startRadius, endRadius, duration));
        }
    }

    private static void drawHorizontalRing(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int points) {
        int scaledPoints = Math.max(5, (int) Math.round(points * LAG_FIX.getParticleMultiplier()));
        for (int i = 0; i < scaledPoints; i++) {
            double angle = (Math.PI * 2.0 * i) / scaledPoints;
            spawnParticleSafe(level, particle,
                    center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius,
                    1, 0, 0, 0, 0);
        }
    }

    private static void drawParticleBeam(ServerLevel level, ParticleOptions particle, Vec3 start, Vec3 end, int steps) {
        int scaledSteps = Math.max(4, (int) Math.round(steps * LAG_FIX.getParticleMultiplier()));
        for (int i = 0; i <= scaledSteps; i++) {
            double t = i / (double) scaledSteps;
            spawnParticleSafe(level, particle,
                    start.x + (end.x - start.x) * t,
                    start.y + (end.y - start.y) * t,
                    start.z + (end.z - start.z) * t,
                    1, 0.03, 0.03, 0.03, 0.01);
        }
    }

    private static void drawJaggedLightning(ServerLevel level, ParticleOptions core, ParticleOptions outer,
                                            Vec3 start, Vec3 end, int segments) {
        Vec3 prev = start;
        for (int i = 1; i <= segments; i++) {
            double t = i / (double) segments;
            Vec3 next = (i == segments) ? end : new Vec3(
                    start.x + (end.x - start.x) * t + (RANDOM.nextDouble() - 0.5) * 0.6,
                    start.y + (end.y - start.y) * t + (RANDOM.nextDouble() - 0.5) * 0.6,
                    start.z + (end.z - start.z) * t + (RANDOM.nextDouble() - 0.5) * 0.6
            );
            Vec3 mid = prev.add(next).scale(0.5);
            spawnParticleSafe(level, core, mid.x, mid.y, mid.z, 1, 0.05, 0.05, 0.05, 0.01);
            spawnParticleSafe(level, outer, next.x, next.y, next.z, 1, 0.06, 0.06, 0.06, 0.01);
            prev = next;
        }
    }

    /**
     * Hàm sinh hạt chống lag tuyệt đối:
     * - Kiểm tra có người chơi trong bán kính 34 block không (ở xa -> bỏ qua ngay!)
     * - Kiểm soát ngân sách hạt theo từng tick để GPU máy yếu KHÔNG BAO GIỜ bị nghẽn.
     */
    private static <T extends ParticleOptions> void spawnParticleSafe(
            ServerLevel level, T type, double x, double y, double z,
            int baseCount, double dx, double dy, double dz, double speed) {
        // Cắt hạt xa tầm nhìn (> 34 block)
        boolean anyNear = false;
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(x, y, z) <= 34.0 * 34.0) {
                anyNear = true;
                break;
            }
        }
        if (!anyNear) {
            return;
        }
        int scaled = Math.max(1, (int) Math.round(baseCount * LAG_FIX.getParticleMultiplier()));
        int capped = Math.min(scaled, (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 6 : 16);
        if (!LAG_FIX.consumeParticleBudget(capped)) {
            return;
        }
        level.sendParticles(type, x, y, z, capped, dx, dy, dz, speed);
    }

    // ========================================================================
    // LỆNH ĐIỀU KHIỂN (/gojo kit, craft, status, boss, ui, lagfix, clearlag, grief)
    // ========================================================================

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("gojo")
                        .then(Commands.literal("kit").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            giveIfMissing(p, createGojoBlindfold(), ITEM_BLINDFOLD);
                            giveIfMissing(p, createGojoItem(SKILL_INFINITY), SKILL_INFINITY);
                            giveIfMissing(p, createGojoItem(SKILL_SIX_EYES), SKILL_SIX_EYES);
                            giveIfMissing(p, createGojoItem(SKILL_BLUE), SKILL_BLUE);
                            giveIfMissing(p, createGojoItem(SKILL_RED), SKILL_RED);
                            giveIfMissing(p, createGojoItem(SKILL_PURPLE), SKILL_PURPLE);
                            giveIfMissing(p, createGojoItem(SKILL_BARRAGE), SKILL_BARRAGE);
                            giveIfMissing(p, createGojoItem(SKILL_SIMPLE_DOMAIN), SKILL_SIMPLE_DOMAIN);
                            giveIfMissing(p, createGojoItem(SKILL_RCT), SKILL_RCT);
                            giveIfMissing(p, createGojoItem(SKILL_DOMAIN), SKILL_DOMAIN);
                            setCE(p, MAX_CE);
                            syncHudToClient(p, FLASH_INFINITY, 15);
                            p.sendSystemMessage(Component.literal("§b§l[Gojo Mod] §aĐã nhận trọn bộ 10 kỹ năng & đầy " + MAX_CE + " Chú Lực!"));
                            return 1;
                        }))
                        .then(Commands.literal("ui")
                                .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String s = StringArgumentType.getString(ctx, "state").toLowerCase();
                                    boolean show = "on".equals(s) || "true".equals(s);
                                    if (show) HUD_HIDDEN_PLAYERS.remove(p.getUUID());
                                    else HUD_HIDDEN_PLAYERS.add(p.getUUID());
                                    syncHudToClient(p, FLASH_NONE, 0);
                                    p.sendSystemMessage(Component.literal("§b[UI Gojo] §fThanh giao diện Chú Thuật: " + (show ? "§aBẬT" : "§cẨN")));
                                    return 1;
                                })))
                        .then(Commands.literal("craft").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            p.sendSystemMessage(Component.literal("§b§l=== RÈN SINH TỒN (Shift + Chuột phải Bàn Chế Tạo) ==="));
                            p.sendSystemMessage(Component.literal("§7• §bVô Hạ Hạn: §f2 Kim Cương | §3Lục Nhãn: §f1 Ngọc Ender"));
                            p.sendSystemMessage(Component.literal("§7• §0Bịt Mắt Gojo: §f4 Len Đen | §4Liên Hoàn Hắc Thiểm: §f4 Que Quỷ Lửa/Đồng"));
                            p.sendSystemMessage(Component.literal("§7• §9Thương (Blue): §f8 Ngọc Lưu Ly | §bGiản Dị Lãnh Địa: §f4 Bụi Đá Sáng"));
                            p.sendSystemMessage(Component.literal("§7• §fPhản Chuyển (RCT): §f4 Thỏi Vàng | §cHách (Red): §f8 Đá Đỏ"));
                            p.sendSystemMessage(Component.literal("§7• §5Hư Thức Tử: §f4 Thạch Anh Tím | §dVô Lượng Không Xứ: §f2 Mắt Ender"));
                            return 1;
                        }))
                        .then(Commands.literal("status").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            CompoundTag data = getSurvivalData(p);
                            p.sendSystemMessage(Component.literal("§b§l=== HỒ SƠ SATORU GOJO ==="));
                            p.sendSystemMessage(Component.literal("§7• Cấp bậc: " + getColoredGradeTitle(Math.max(1, data.getInt(NBT_GRADE))) + " §7(XP: §e" + data.getInt(NBT_XP) + "§7)"));
                            p.sendSystemMessage(Component.literal("§7• Chú Lực: §b" + getCE(p) + "/" + MAX_CE + " §7| Chú Linh đang sống: §c" + ACTIVE_CURSES.size()));
                            p.sendSystemMessage(Component.literal(String.format("§7• Hiệu năng: §a%.1f TPS §7(%.1f ms) | Fix Lag: §e%s",
                                    LAG_FIX.getEstimatedTps(), LAG_FIX.getAverageMspt(), LAG_FIX.mode.name())));
                            return 1;
                        }))
                        .then(Commands.literal("boss")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    CurseType[] bosses = {CurseType.JOGO, CurseType.HANAMI, CurseType.MAHITO, CurseType.SUKUNA};
                                    spawnCurse(p.serverLevel(), p, bosses[RANDOM.nextInt(bosses.length)], true);
                                    return 1;
                                })
                                .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name").toLowerCase();
                                    CurseType type = switch (name) {
                                        case "sukuna" -> CurseType.SUKUNA;
                                        case "jogo" -> CurseType.JOGO;
                                        case "hanami" -> CurseType.HANAMI;
                                        case "mahito" -> CurseType.MAHITO;
                                        case "finger", "ngontay" -> CurseType.FINGER_BEARER;
                                        case "fly", "oanlinh" -> CurseType.FLY_HEAD;
                                        default -> null;
                                    };
                                    if (type == null) {
                                        ctx.getSource().sendFailure(Component.literal("§cChọn boss: sukuna, jogo, hanami, mahito, finger, fly"));
                                        return 0;
                                    }
                                    spawnCurse(p.serverLevel(), p, type, true);
                                    return 1;
                                })))
                        .then(Commands.literal("spawn")
                                .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                    String s = StringArgumentType.getString(ctx, "state").toLowerCase();
                                    NATURAL_CURSE_SPAWN = "on".equals(s) || "true".equals(s);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "§5[Chú Linh Sinh Tồn] §fTự xuất hiện quái JJK: " + (NATURAL_CURSE_SPAWN ? "§aBẬT" : "§cTẮT")), false);
                                    return 1;
                                })))
                        .then(Commands.literal("clearlag").executes(ctx -> {
                            int cleaned = LAG_FIX.runCleanup(ctx.getSource().getServer(), true);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    String.format("§a§l[Fix Lag] §fĐã dọn §e%d §frác/mũi tên/XP thừa! TPS: §a%.1f",
                                            cleaned, LAG_FIX.getEstimatedTps())), false);
                            return 1;
                        }))
                        .then(Commands.literal("lagfix")
                                .executes(ctx -> {
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            String.format("§a[Fix Lag] §fChế độ: §e%s §f| Mật độ hạt: §b%d%% §f| TPS: §a%.1f §7(Dùng: /gojo lagfix potato|ultra|auto|high)",
                                                    LAG_FIX.mode.name(), (int) (LAG_FIX.getParticleMultiplier() * 100), LAG_FIX.getEstimatedTps())), false);
                                    return 1;
                                })
                                .then(Commands.argument("mode", StringArgumentType.word()).executes(ctx -> {
                                    String m = StringArgumentType.getString(ctx, "mode").toLowerCase();
                                    switch (m) {
                                        case "potato", "yeu", "max" -> LAG_FIX.mode = LagFixEngine.Mode.POTATO;
                                        case "ultra" -> LAG_FIX.mode = LagFixEngine.Mode.ULTRA;
                                        case "auto" -> LAG_FIX.mode = LagFixEngine.Mode.AUTO;
                                        case "high" -> LAG_FIX.mode = LagFixEngine.Mode.HIGH;
                                        default -> {
                                            ctx.getSource().sendFailure(Component.literal("§cChọn chế độ: potato, ultra, auto, high"));
                                            return 0;
                                        }
                                    }
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "§a§l[Fix Lag] §fĐã chuyển sang: §e" + LAG_FIX.mode.name()
                                                    + (LAG_FIX.mode == LagFixEngine.Mode.POTATO ? " §7(Siêu nhẹ máy yếu!)" : "")), false);
                                    return 1;
                                })))
                        .then(Commands.literal("grief")
                                .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                    String s = StringArgumentType.getString(ctx, "state").toLowerCase();
                                    HOLLOW_PURPLE_GRIEF = "on".equals(s) || "true".equals(s);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "§5[Hư Thức Tử] §fPhá hủy địa hình: " + (HOLLOW_PURPLE_GRIEF ? "§cBẬT" : "§aTẮT (An toàn sinh tồn)")), false);
                                    return 1;
                                })))
        );
    }

    // ========================================================================
    // BỘ MÁY FIX LAG THẾ HỆ 2 (POTATO-PC ANTI-LAG ENGINE)
    // ========================================================================

    private static class LagFixEngine {
        enum Mode { POTATO, ULTRA, AUTO, HIGH }

        // Mặc định ULTRA để máy yếu chơi mượt ngay lập tức mà vẫn cực đẹp!
        volatile Mode mode = Mode.ULTRA;
        private long lastTickNanos = 0L;
        private double avgMspt = 50.0;
        private long tickCounter = 0L;
        private int particlesThisTick = 0;

        void onTick(MinecraftServer server) {
            particlesThisTick = 0;
            long now = System.nanoTime();
            if (lastTickNanos > 0L) {
                double deltaMs = (now - lastTickNanos) / 1_000_000.0;
                avgMspt = avgMspt * 0.92 + Math.min(deltaMs, 250.0) * 0.08;
            }
            lastTickNanos = now;
            tickCounter++;

            long interval = switch (mode) {
                case POTATO -> 400L; // Dọn rác nhẹ mỗi 20 giây
                case ULTRA -> 600L;  // Mỗi 30 giây
                case AUTO -> 900L;   // Mỗi 45 giây
                case HIGH -> 1600L;
            };
            if (tickCounter % interval == 0) {
                runCleanup(server, false);
            }
        }

        double getAverageMspt() {
            return avgMspt;
        }

        double getEstimatedTps() {
            return Math.min(20.0, 1000.0 / Math.max(50.0, avgMspt));
        }

        double getParticleMultiplier() {
            return switch (mode) {
                case POTATO -> 0.25;
                case ULTRA -> 0.45;
                case HIGH -> 1.0;
                case AUTO -> {
                    double tps = getEstimatedTps();
                    if (tps < 16.5) yield 0.25;
                    if (tps < 18.8) yield 0.5;
                    yield 0.8;
                }
            };
        }

        boolean consumeParticleBudget(int count) {
            int maxPerTick = switch (mode) {
                case POTATO -> 32;
                case ULTRA -> 68;
                case HIGH -> 200;
                case AUTO -> getEstimatedTps() >= 18.5 ? 115 : 55;
            };
            if (particlesThisTick >= maxPerTick) {
                return false;
            }
            particlesThisTick += Math.max(1, count);
            return true;
        }

        /**
         * Dọn rác thế giới an toàn:
         * - Xóa mũi tên cắm đất lâu, đồ rác rơi lâu (BẢO VỆ 100% đồ Gojo, kim cương, giáp, kiếm, đồ phù phép!)
         * - Gộp hàng chục ngọc XP thành 1 viên duy nhất để giảm entity tick.
         */
        int runCleanup(MinecraftServer server, boolean aggressive) {
            int removed = 0;
            int itemMaxAge = (mode == Mode.POTATO || aggressive) ? 1000 : 1800;

            for (ServerLevel level : server.getAllLevels()) {
                List<Entity> toDiscard = new ArrayList<>();
                List<ExperienceOrb> xpOrbs = new ArrayList<>();

                for (Entity entity : level.getAllEntities()) {
                    if (entity instanceof AbstractArrow arrow && arrow.tickCount > 220) {
                        toDiscard.add(arrow);
                    } else if (entity instanceof ItemEntity itemEntity && itemEntity.getAge() > itemMaxAge) {
                        ItemStack stack = itemEntity.getItem();
                        if (!isValuableItem(stack)) {
                            toDiscard.add(itemEntity);
                        }
                    } else if (entity instanceof ExperienceOrb orb && orb.isAlive()) {
                        xpOrbs.add(orb);
                    }
                }

                for (Entity e : toDiscard) {
                    e.discard();
                    removed++;
                }

                // Gộp các ngọc XP thừa (> 12 viên) thành 1 viên tổng duy nhất -> giảm lag cực mạnh sau khi đánh Boss!
                if (xpOrbs.size() > 12) {
                    int totalXp = 0;
                    ExperienceOrb anchor = xpOrbs.get(0);
                    for (ExperienceOrb orb : xpOrbs) {
                        totalXp += orb.getValue();
                        orb.discard();
                        removed++;
                    }
                    if (totalXp > 0) {
                        level.addFreshEntity(new ExperienceOrb(level, anchor.getX(), anchor.getY(), anchor.getZ(), totalXp));
                        removed--;
                    }
                }
            }
            return Math.max(0, removed);
        }

        private static boolean isValuableItem(ItemStack stack) {
            if (stack.isEmpty()) return false;
            if (!getSkillId(stack).isEmpty() || stack.isEnchanted() || stack.hasCustomHoverName()) return true;
            Item item = stack.getItem();
            if (item instanceof ArmorItem || item instanceof TieredItem) return true;
            return stack.is(Items.DIAMOND) || stack.is(Items.EMERALD) || stack.is(Items.NETHERITE_INGOT)
                    || stack.is(Items.NETHERITE_SCRAP) || stack.is(Items.NETHER_STAR)
                    || stack.is(Items.TOTEM_OF_UNDYING) || stack.is(Items.GOLDEN_APPLE)
                    || stack.is(Items.ENCHANTED_GOLDEN_APPLE) || stack.is(Items.ENDER_EYE)
                    || stack.is(Items.AMETHYST_SHARD) || stack.is(Items.GOLD_INGOT);
        }
    }

    // ========================================================================
    // GÓI TIN ĐỒNG BỘ UI (SERVER -> CLIENT) & TRẠNG THÁI CLIENT
    // ========================================================================

    public static class GojoHudSyncPacket {
        final int ce;
        final int maxCe;
        final int xp;
        final int nextXp;
        final int grade;
        final int flags;
        final String heldSkillName;
        final float cdRatio;
        final float cdSeconds;
        final float tps;
        final int lagMode;
        final int flashType;
        final int flashTicks;

        public GojoHudSyncPacket(int ce, int maxCe, int xp, int nextXp, int grade, int flags,
                                 String heldSkillName, float cdRatio, float cdSeconds,
                                 float tps, int lagMode, int flashType, int flashTicks) {
            this.ce = ce;
            this.maxCe = maxCe;
            this.xp = xp;
            this.nextXp = nextXp;
            this.grade = grade;
            this.flags = flags;
            this.heldSkillName = heldSkillName;
            this.cdRatio = cdRatio;
            this.cdSeconds = cdSeconds;
            this.tps = tps;
            this.lagMode = lagMode;
            this.flashType = flashType;
            this.flashTicks = flashTicks;
        }

        public static void encode(GojoHudSyncPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.ce);
            buf.writeVarInt(msg.maxCe);
            buf.writeVarInt(msg.xp);
            buf.writeVarInt(msg.nextXp);
            buf.writeVarInt(msg.grade);
            buf.writeVarInt(msg.flags);
            buf.writeUtf(msg.heldSkillName, 40);
            buf.writeFloat(msg.cdRatio);
            buf.writeFloat(msg.cdSeconds);
            buf.writeFloat(msg.tps);
            buf.writeVarInt(msg.lagMode);
            buf.writeVarInt(msg.flashType);
            buf.writeVarInt(msg.flashTicks);
        }

        public static GojoHudSyncPacket decode(FriendlyByteBuf buf) {
            return new GojoHudSyncPacket(
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readUtf(40),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt()
            );
        }

        public static void handle(GojoHudSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientHudState.apply(msg));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * Lưu trữ trạng thái UI phía Client bằng biến nguyên thủy (tuyệt đối an toàn cho Dedicated Server).
     */
    private static class ClientHudState {
        static volatile boolean synced = false;
        static volatile int ce = MAX_CE;
        static volatile int maxCe = MAX_CE;
        static volatile float smoothCe = MAX_CE;
        static volatile int xp = 0;
        static volatile int nextXp = 50;
        static volatile int grade = 1;
        static volatile int flags = 0;
        static volatile String heldSkillName = "";
        static volatile float cdRatio = 0.0F;
        static volatile float cdSeconds = 0.0F;
        static volatile float tps = 20.0F;
        static volatile int lagMode = 1;
        static volatile int flashType = FLASH_NONE;
        static volatile int flashTicks = 0;
        static volatile int flashMaxTicks = 1;

        static void apply(GojoHudSyncPacket msg) {
            synced = true;
            ce = msg.ce;
            maxCe = Math.max(1, msg.maxCe);
            xp = msg.xp;
            nextXp = Math.max(1, msg.nextXp);
            grade = msg.grade;
            flags = msg.flags;
            heldSkillName = msg.heldSkillName;
            cdRatio = msg.cdRatio;
            cdSeconds = msg.cdSeconds;
            tps = msg.tps;
            lagMode = msg.lagMode;
            if (msg.flashType != FLASH_NONE && msg.flashTicks > 0) {
                flashType = msg.flashType;
                flashTicks = msg.flashTicks;
                flashMaxTicks = msg.flashTicks;
            }
        }
    }

    // ========================================================================
    // GIAO DIỆN UI ANIME GOJO & HIỆU ỨNG MÀN HÌNH (CHỈ CHẠY PHÍA CLIENT - 0% LAG)
    // ========================================================================

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("gojo_anime_hud", (gui, g, partialTick, width, height) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui || !ClientHudState.synced) {
                    return;
                }
                renderCinematicScreenEffects(g, width, height);
                if ((ClientHudState.flags & FLAG_HUD_HIDDEN) == 0) {
                    renderGojoHudPanel(g, mc, width, height);
                }
            });
        }

        /**
         * Hiệu ứng viền & chớp màn hình Anime bằng đồ họa 2D siêu nhẹ (0.01ms GPU!).
         */
        private static void renderCinematicScreenEffects(GuiGraphics g, int w, int h) {
            long ms = System.currentTimeMillis();
            double pulse = 0.5 + 0.5 * Math.sin(ms * 0.006);

            // 1. Viền tỏa sáng khi bật VÔ HẠ HẠN hoặc LÃNH ĐỊA
            if ((ClientHudState.flags & FLAG_DOMAIN) != 0) {
                int alpha = (int) (36 + pulse * 26);
                int border = (alpha << 24) | 0x7A2BFF;
                drawScreenVignette(g, w, h, 26, border);
            } else if ((ClientHudState.flags & FLAG_INFINITY) != 0) {
                int alpha = (int) (22 + pulse * 18);
                int border = (alpha << 24) | 0x1EE6FF;
                drawScreenVignette(g, w, h, 18, border);
            }

            // 2. Viền nhập tâm Hắc Thiểm 120%
            if ((ClientHudState.flags & FLAG_ZONE) != 0) {
                int alpha = (int) (20 + pulse * 20);
                int border = (alpha << 24) | 0xE6152A;
                drawScreenVignette(g, w, h, 12, border);
            }

            // 3. Khung hình chớp điện ảnh khi tung tuyệt chiêu (Black Flash, Purple, Domain, RCT...)
            if (ClientHudState.flashTicks > 0) {
                float progress = ClientHudState.flashTicks / (float) Math.max(1, ClientHudState.flashMaxTicks);
                int rgb = switch (ClientHudState.flashType) {
                    case FLASH_BLACK_FLASH -> (ClientHudState.flashTicks % 3 == 0) ? 0x09020B : 0xE81028;
                    case FLASH_PURPLE -> 0xA820FF;
                    case FLASH_DOMAIN -> 0x62C8FF;
                    case FLASH_RCT -> 0x9EFFE6;
                    case FLASH_RED -> 0xFF2828;
                    case FLASH_BLUE -> 0x1E78FF;
                    default -> 0x2CE8FF;
                };
                int fullAlpha = (int) (Math.min(1.0F, progress) * (ClientHudState.flashType == FLASH_BLACK_FLASH ? 95 : 68));
                if (fullAlpha > 2) {
                    g.fill(0, 0, w, h, (fullAlpha << 24) | rgb);
                }
                int edgeAlpha = (int) (Math.min(1.0F, progress) * 160);
                drawScreenVignette(g, w, h, 34, (edgeAlpha << 24) | rgb);
            }
        }

        private static void drawScreenVignette(GuiGraphics g, int w, int h, int thickness, int topColor) {
            int clear = topColor & 0x00FFFFFF;
            // Cạnh trên & dưới
            g.fillGradient(0, 0, w, thickness, topColor, clear);
            g.fillGradient(0, h - thickness, w, h, clear, topColor);
            // Cạnh trái & phải
            g.fill(0, 0, Math.max(2, thickness / 5), h, topColor);
            g.fill(w - Math.max(2, thickness / 5), 0, w, h, topColor);
        }

        /**
         * Vẽ Bảng UI Satoru Gojo kính mờ cao cấp ở góc trên trái & huy hiệu FPS/TPS ở góc trên phải.
         */
        private static void renderGojoHudPanel(GuiGraphics g, Minecraft mc, int w, int h) {
            Font font = mc.font;
            int flags = ClientHudState.flags;
            boolean inf = (flags & FLAG_INFINITY) != 0;
            boolean eyes = (flags & FLAG_SIX_EYES) != 0;
            boolean zone = (flags & FLAG_ZONE) != 0;
            boolean sd = (flags & FLAG_SIMPLE_DOMAIN) != 0;
            boolean dom = (flags & FLAG_DOMAIN) != 0;
            boolean holding = (flags & FLAG_HOLDING_SKILL) != 0;

            // Màu chủ đạo động theo trạng thái mạnh nhất đang kích hoạt
            int accentTop = dom ? 0xFFB85CFF : (zone ? 0xFFFF2B45 : (inf ? 0xFF29F0FF : 0xFF38A9FF));
            int accentBot = dom ? 0xFF5D1EFF : (zone ? 0xFF8A081E : (inf ? 0xFF0077FF : 0xFF174DFF));

            int x = 10;
            int y = 10;
            int panelW = 166;
            boolean hasSkillRow = holding && !ClientHudState.heldSkillName.isEmpty();
            int panelH = hasSkillRow ? 66 : 52;

            // Khung nền kính tối + viền sáng 1px
            g.fill(x - 1, y - 1, x + panelW + 1, y + panelH + 1, (0xAA000000) | (accentTop & 0x00FFFFFF));
            g.fillGradient(x, y, x + panelW, y + panelH, 0xCC0A101E, 0xDD060912);
            // Thanh dọc phát sáng bên trái bảng
            g.fillGradient(x, y, x + 3, y + panelH, accentTop, accentBot);

            // Dòng tiêu đề: SATORU GOJO + Cấp bậc
            g.drawString(font, "§b§l✦ SATORU GOJO", x + 8, y + 6, 0xFFFFFF, true);
            String gradeTxt = getGradeTitle(ClientHudState.grade);
            int gradeW = font.width(gradeTxt);
            int gradeBg = (ClientHudState.grade >= 6) ? 0xCC996500 : 0xAA16304F;
            g.fill(x + panelW - gradeW - 10, y + 4, x + panelW - 5, y + 15, gradeBg);
            g.drawString(font, gradeTxt, x + panelW - gradeW - 7, y + 6, (ClientHudState.grade >= 6) ? 0xFFE66D : 0x9BE7FF, false);

            // Thanh Chú Lực (Cursed Energy Bar) chuyển sắc mượt mà
            int barX = x + 8;
            int barY = y + 20;
            int barW = panelW - 16;
            int barH = 11;
            float ceRatio = Math.max(0.0F, Math.min(1.0F, ClientHudState.smoothCe / (float) ClientHudState.maxCe));
            int fillW = Math.round(barW * ceRatio);

            g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xAA1E314A);
            g.fill(barX, barY, barX + barW, barY + barH, 0xDD080D17);
            if (fillW > 0) {
                g.fillGradient(barX, barY, barX + fillW, barY + barH, accentTop, accentBot);
                // Dải sáng bóng phía trên thanh năng lượng
                g.fill(barX, barY, barX + fillW, barY + 2, 0x55FFFFFF);
            }
            String ceText = "⚡ " + ClientHudState.ce + " / " + ClientHudState.maxCe + " CE";
            g.drawCenteredString(font, ceText, barX + barW / 2, barY + 2, 0xFFFFFF);

            // Thanh XP Thức Tỉnh Sinh Tồn mảnh gọn phía dưới
            int xpY = y + 36;
            float xpRatio = (ClientHudState.grade >= 6)
                    ? 1.0F
                    : Math.max(0.0F, Math.min(1.0F, ClientHudState.xp / (float) ClientHudState.nextXp));
            int xpFillW = Math.round(barW * xpRatio);
            g.fill(barX, xpY, barX + barW, xpY + 4, 0xCC121926);
            if (xpFillW > 0) {
                g.fillGradient(barX, xpY, barX + xpFillW, xpY + 4, 0xFFFFD84D, 0xFFFF8C00);
            }
            String xpLabel = (ClientHudState.grade >= 6)
                    ? "§6Đỉnh Cao Đặc Cấp (MAX)"
                    : "§7Thức Tỉnh: §e" + ClientHudState.xp + "§7/" + ClientHudState.nextXp + " XP";
            g.drawString(font, xpLabel, barX, xpY + 6, 0xDDDDDD, false);

            // Dòng kỹ năng đang cầm + Thanh hồi chiêu trực quan
            if (hasSkillRow) {
                int sY = y + 53;
                String skillTxt = "§f▸ " + ClientHudState.heldSkillName;
                g.drawString(font, skillTxt, barX, sY, 0xFFFFFF, false);
                if (ClientHudState.cdRatio > 0.01F) {
                    String cdTxt = String.format("§e%.1fs", ClientHudState.cdSeconds);
                    g.drawString(font, cdTxt, x + panelW - font.width(cdTxt) - 8, sY, 0xFFE066, false);
                    int cdW = Math.round(barW * (1.0F - ClientHudState.cdRatio));
                    g.fill(barX, sY + 9, barX + barW, sY + 11, 0xAA3B1C22);
                    g.fill(barX, sY + 9, barX + cdW, sY + 11, 0xFF38E8FF);
                } else {
                    String ready = "§aSẴN SÀNG";
                    g.drawString(font, ready, x + panelW - font.width(ready) - 8, sY, 0x5CFF9D, false);
                }
            }

            // Hàng Huy Hiệu Trạng Thái phát sáng ngay bên dưới bảng chính
            int badgeX = x;
            int badgeY = y + panelH + 4;
            if (inf) badgeX = drawStatusPill(g, font, badgeX, badgeY, "✦ VÔ HẠ HẠN", 0xFF0A3A4D, 0xFF2BF2FF);
            if (eyes) badgeX = drawStatusPill(g, font, badgeX, badgeY, "👁 LỤC NHÃN", 0xFF0E2A4A, 0xFF66C7FF);
            if (zone) badgeX = drawStatusPill(g, font, badgeX, badgeY, "⚡ HẮC THIỂM 120%", 0xFF470812, 0xFFFF334B);
            if (sd) badgeX = drawStatusPill(g, font, badgeX, badgeY, "🛡 GIẢN DỊ LĐ", 0xFF0E3845, 0xFF63FFE9);
            if (dom) drawStatusPill(g, font, badgeX, badgeY, "🌌 LÃNH ĐỊA", 0xFF2D0B4A, 0xFFD070FF);

            // Huy hiệu Hiệu Năng & Fix Lag gọn nhẹ ở góc trên phải
            int fps = mc.getFps();
            String modeName = switch (ClientHudState.lagMode) {
                case 0 -> "POTATO";
                case 1 -> "ULTRA";
                case 2 -> "AUTO";
                default -> "HIGH";
            };
            String fpsColor = fps >= 50 ? "§a" : (fps >= 30 ? "§e" : "§c");
            String perfText = fpsColor + fps + " FPS §8| §b" + String.format("%.0f TPS", ClientHudState.tps) + " §8| §a" + modeName;
            int perfW = font.width(perfText) + 10;
            int px = w - perfW - 8;
            int py = 8;
            g.fill(px - 1, py - 1, px + perfW + 1, py + 14, 0x8824B8FF);
            g.fill(px, py, px + perfW, py + 13, 0xBB090E19);
            g.drawString(font, perfText, px + 5, py + 3, 0xFFFFFF, false);
        }

        private static int drawStatusPill(GuiGraphics g, Font font, int x, int y, String text, int bgColor, int borderColor) {
            int pw = font.width(text) + 8;
            g.fill(x, y, x + pw, y + 12, borderColor);
            g.fill(x + 1, y + 1, x + pw - 1, y + 11, bgColor);
            g.drawString(font, text, x + 4, y + 2, borderColor, false);
            return x + pw + 4;
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            // Làm mượt chuyển động thanh Chú Lực & giảm dần hiệu ứng chớp màn hình
            ClientHudState.smoothCe += (ClientHudState.ce - ClientHudState.smoothCe) * 0.28F;
            if (ClientHudState.flashTicks > 0) {
                ClientHudState.flashTicks--;
            }
        }
    }

    // ========================================================================
    // CÁC LỚP DỮ LIỆU NỘI BỘ
    // ========================================================================

    private static class EnergyOrb {
        enum Type { BLUE, MAX_BLUE, RED_HOMING, PURPLE, PURPLE_NUKE }

        final Type type;
        final ServerLevel level;
        final UUID ownerId;
        Vec3 pos;
        Vec3 velocity;
        int age = 0;
        final int maxAge;

        EnergyOrb(Type type, ServerLevel level, UUID ownerId, Vec3 pos, Vec3 velocity, int maxAge) {
            this.type = type;
            this.level = level;
            this.ownerId = ownerId;
            this.pos = pos;
            this.velocity = velocity;
            this.maxAge = maxAge;
        }
    }

    private static class ShockwaveRing {
        final ServerLevel level;
        final Vec3 center;
        final ParticleOptions particle;
        final double startRadius;
        final double endRadius;
        final int duration;
        int age = 0;

        ShockwaveRing(ServerLevel level, Vec3 center, ParticleOptions particle,
                      double startRadius, double endRadius, int duration) {
            this.level = level;
            this.center = center;
            this.particle = particle;
            this.startRadius = startRadius;
            this.endRadius = endRadius;
            this.duration = duration;
        }
    }

    private static class BarrageTask {
        final ServerLevel level;
        final UUID playerId;
        final UUID targetId;
        int ticks = 0;
        int step = 0;

        BarrageTask(ServerLevel level, UUID playerId, UUID targetId) {
            this.level = level;
            this.playerId = playerId;
            this.targetId = targetId;
        }
    }

    private static class BossTracker {
        final ServerLevel level;
        final UUID entityId;
        final CurseType type;
        final ServerBossEvent bossBar;
        long nextSkillTick;

        BossTracker(ServerLevel level, UUID entityId, CurseType type, ServerBossEvent bossBar, long nextSkillTick) {
            this.level = level;
            this.entityId = entityId;
            this.type = type;
            this.bossBar = bossBar;
            this.nextSkillTick = nextSkillTick;
        }
    }

    private static class DomainInstance {
        final ServerLevel level;
        final UUID ownerId;
        final BlockPos center;
        final int radius;
        final long expireTick;
        final Queue<BlockPos> buildQueue;
        final Map<BlockPos, BlockState> savedBlocks = new HashMap<>();

        DomainInstance(ServerLevel level, UUID ownerId, BlockPos center, int radius,
                       long expireTick, Queue<BlockPos> buildQueue) {
            this.level = level;
            this.ownerId = ownerId;
            this.center = center;
            this.radius = radius;
            this.expireTick = expireTick;
            this.buildQueue = buildQueue;
        }
    }

    private static class DomainRestoreJob {
        final ServerLevel level;
        final Queue<Map.Entry<BlockPos, BlockState>> entries;

        DomainRestoreJob(ServerLevel level, Map<BlockPos, BlockState> savedBlocks) {
            this.level = level;
            this.entries = new ArrayDeque<>(savedBlocks.entrySet());
        }

        boolean step(int budget) {
            int done = 0;
            while (!entries.isEmpty() && done < budget) {
                Map.Entry<BlockPos, BlockState> e = entries.poll();
                level.setBlock(e.getKey(), e.getValue(), Block.UPDATE_CLIENTS);
                done++;
            }
            return entries.isEmpty();
        }

        void restoreAllNow() {
            while (!entries.isEmpty()) {
                Map.Entry<BlockPos, BlockState> e = entries.poll();
                level.setBlock(e.getKey(), e.getValue(), Block.UPDATE_CLIENTS);
            }
        }
    }
}
