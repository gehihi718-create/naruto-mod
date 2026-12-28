package com.gojojjk;

/*
 * ============================================================================
 * JUJUTSU KAISEN: SATORU GOJO MOD v5.0.0 - SHINJUKU SHOWDOWN EDITION
 * MINECRAFT FORGE 1.20.1 | JAVA 17 | 19 HD TEXTURES | ANIME CUTSCENES | LAG FIX v4
 * ============================================================================
 * NÂNG CẤP ĐỘT PHÁ TRONG PHIÊN BẢN v5.0.0:
 * 1. 19 VẬT PHẨM HD 128x128 + RƯƠNG CHÚ CỤ ĐẶC CẤP + ATLAS 256x64 SẮC NÉT.
 * 2. CƠ CHẾ NGUYÊN TÁC: Cháy Thuật Thức (CT Burnout 6s), Lãnh Địa Thu Nhỏ
 *    (Basketball Domain r=5), Thương Ném Quái (Blue Telekinesis), Đi trên Nước/Dung nham,
 *    Hitstop 0.8s, Shibuya Hanami Crush, Phản Đòn Hắc Thiểm (Parry 0.3s) & Honored One!
 * 3. ĐẠI CHIẾN SHINJUKU 3v1 (Sukuna + Mahoraga + Agito), Boss Uraume, Kenjaku,
 *    Sukuna Heian Era (20 Ngón Tay -> 1000 CE), Thanh Choáng Boss (Stagger/Guard Break)!
 * 4. HỆ THỐNG NHIỆM VỤ (/gojo quest), THỐNG KÊ (/gojo stats), TẮT CHỚP (/gojo ui flash off),
 *    Âm thanh nhịp tim Warden Heartbeat & CUTSCENE ANIME LETTERBOX 6 cảnh!
 * 5. TỐI ƯU LAG FIX v4 CHO CHIẾN ĐẤU KỊCH LIỆT (Zero Light-Engine Stall & Cache Target).
 * ============================================================================
 */

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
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
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Lớp điều phối chính của Satoru Gojo Mod v5.0.0 (Shinjuku Showdown Edition).
 */
@Mod(GojoJJKMod.MODID)
public class GojoJJKMod {

    public static final String MODID = "gojojjk";
    private static final String PROTOCOL_VERSION = "120";

    public static final SimpleChannel NETWORK = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "hud_sync_v120"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    // Khóa NBT chuẩn
    private static final String NBT_SKILL_KEY = "gojo_skill_id";
    private static final String NBT_PLAYER_ROOT = "gojo_jjk_survival_data";
    private static final String NBT_XP = "cursed_xp";
    private static final String NBT_GRADE = "sorcerer_grade";
    private static final String NBT_STARTER_GIVEN = "starter_given";
    private static final String NBT_CURSE_TYPE = "jjk_curse_type";
    private static final String NBT_SEALED_ENTITY = "prison_sealed_entity";
    private static final String NBT_SEALED_NAME = "prison_sealed_name";
    private static final String NBT_SEALED_CURSE = "prison_sealed_curse";
    private static final String NBT_SEALED_HP = "prison_sealed_hp";
    private static final String NBT_FINGERS_EATEN = "sukuna_fingers_eaten";
    private static final String NBT_STAT_BOSSES = "stat_bosses_killed";
    private static final String NBT_STAT_BF = "stat_black_flashes";
    private static final String NBT_STAT_MAX_COMBO = "stat_max_combo";
    private static final String NBT_STAT_CLASH_WINS = "stat_domain_clashes_won";
    private static final String NBT_STAT_PARRIES = "stat_parries";
    private static final String QUEST_DOMAIN_CLASH = "quest_domain_clash";
    private static final String QUEST_MAHORAGA_PURPLE = "quest_mahoraga_purple";
    private static final String QUEST_COMBO_HONORED = "quest_combo_honored";
    private static final String QUEST_SHINJUKU = "quest_shinjuku";
    private static final String QUEST_HEIAN_KING = "quest_heian_king";
    private static final String NBT_STORY_CHAPTER = "story_chapter";
    private static final String NBT_STORY_CLEARED = "story_cleared_max";
    private static final String NBT_ENDLESS_BEST = "stat_endless_best";
    private static final String NBT_VESSEL_FORM = "vessel_form";

    // Mã action từ GojoMenuScreen / GojoBoonScreen -> Server
    static final int MENU_SWITCH_FORM = 1;
    static final int MENU_START_STORY = 2;
    static final int MENU_START_ENDLESS = 3;
    static final int MENU_START_SHIBUYA = 4;
    static final int MENU_START_SHINJUKU = 5;
    static final int MENU_SUMMON_BOSS = 6;
    static final int MENU_STOP_CHALLENGE = 7;
    static final int MENU_CHOOSE_BOON = 8;
    static final int MENU_CYCLE_DOMAIN_MODE = 9;
    static final int MENU_TOGGLE_FLASH = 10;
    static final int MENU_TOGGLE_HUD_POS = 11;
    static final int MENU_CYCLE_LAG_MODE = 12;
    static final int MENU_GIVE_KIT = 13;
    static final int MENU_WARP_MAP = 14;
    static final int MENU_RETURN_HOME = 15;
    static final int MENU_SPAWN_SHRINE_HERE = 16;
    static final int MENU_TOGGLE_VEIN = 17;
    static final int MENU_TOGGLE_AUTOSMELT = 18;
    static final int MENU_TOGGLE_MAGNET = 19;
    static final int MENU_TOGGLE_KEEPINV = 20;
    static final int MENU_REPAIR_HELD = 21;
    static final int MENU_SPAWN_SUPPLY_DROP = 22;
    static final int MENU_SCAN_ORES = 23;
    static final int MENU_DAY_WEATHER = 24;
    static final int MENU_WAYPOINT_SAVE = 25;
    static final int MENU_WAYPOINT_WARP = 26;
    static final int MENU_QUICK_FORGE = 27;
    static final int MENU_UPGRADE_TREE = 28;
    static final int MENU_SUMMON_ALLY = 29;
    static final int MENU_QUICK_DUEL = 30;

    // Định danh kỹ năng & trang bị Satoru Gojo v5.0
    private static final String SKILL_LIMITLESS = "limitless_catalyst";
    private static final String SKILL_INFINITY = "infinity";
    private static final String SKILL_SIX_EYES = "six_eyes";
    private static final String SKILL_BLUE = "lapse_blue";
    private static final String SKILL_RED = "reversal_red";
    private static final String SKILL_PURPLE = "hollow_purple";
    private static final String SKILL_BARRAGE = "blue_barrage";
    private static final String SKILL_SIMPLE_DOMAIN = "simple_domain";
    private static final String SKILL_RCT = "reverse_cursed_technique";
    private static final String SKILL_DOMAIN = "unlimited_void";
    private static final String SKILL_FALLING_BLOSSOM = "falling_blossom";
    private static final String SKILL_CHANT = "cursed_chant";
    private static final String SKILL_BINDING_VOW = "binding_vow";
    private static final String SKILL_PRISON_REALM = "prison_realm";
    private static final String SKILL_SUKUNA_FINGER = "sukuna_finger";
    private static final String SKILL_CURSED_CHEST = "special_grade_chest";
    private static final String SKILL_CURSED_ELIXIR = "cursed_elixir";
    private static final String ITEM_BLINDFOLD_ID = "gojo_blindfold";

    // Mã phím tắt Client -> Server
    private static final int KEY_ACTION_INFINITY = 1;
    private static final int KEY_ACTION_CHANT = 2;
    private static final int KEY_ACTION_RCT = 3;
    private static final int KEY_ACTION_CYCLE_LIMITLESS = 4;
    private static final int KEY_ACTION_BLINK = 5;

    // Hệ sát thương cho cơ chế Bánh Xe Thích Nghi
    private static final String DMG_TYPE_BLUE = "blue";
    private static final String DMG_TYPE_RED = "red";
    private static final String DMG_TYPE_MELEE = "melee";
    private static final String DMG_TYPE_PURPLE = "purple";

    // Cờ bitmask đồng bộ trạng thái HUD (package-private để GojoVfxRenderer đọc trực tiếp)
    static final int FLAG_INFINITY = 1;
    static final int FLAG_SIX_EYES = 1 << 1;
    static final int FLAG_ZONE = 1 << 2;
    static final int FLAG_SIMPLE_DOMAIN = 1 << 3;
    static final int FLAG_DOMAIN = 1 << 4;
    static final int FLAG_HOLDING_SKILL = 1 << 5;
    static final int FLAG_HUD_HIDDEN = 1 << 6;
    static final int FLAG_FALLING_BLOSSOM = 1 << 7;
    static final int FLAG_BINDING_VOW = 1 << 8;
    static final int FLAG_UNSEALED_EYES = 1 << 9;
    static final int FLAG_DOMAIN_CLASH = 1 << 10;
    static final int FLAG_WHEEL_EQUIPPED = 1 << 11;
    static final int FLAG_CT_BURNOUT = 1 << 12;
    static final int FLAG_HONORED_ONE = 1 << 13;
    static final int FLAG_NO_FLASH = 1 << 14;
    static final int FLAG_TELEKINESIS = 1 << 15;
    static final int FLAG_SUKUNA_FORM = 1 << 16;
    static final int FLAG_BEAM_CLASH = 1 << 17;
    static final int FLAG_VEIN_OFF = 1 << 18;
    static final int FLAG_SMELT_OFF = 1 << 19;
    static final int FLAG_MAGNET_OFF = 1 << 20;
    static final int FLAG_YUTA_FORM = 1 << 21;
    static final int FLAG_RIKA_RING = 1 << 22;
    static final int FLAG_TOJI_FORM = 1 << 23;

    // Mã Cutscene Anime Letterbox (Client 2D - 0% lag)
    private static final int CUTSCENE_NONE = 0;
    private static final int CUTSCENE_DOMAIN = 1;
    private static final int CUTSCENE_PURPLE = 2;
    private static final int CUTSCENE_HONORED_ONE = 3;
    private static final int CUTSCENE_SHINJUKU = 4;
    private static final int CUTSCENE_HEIAN = 5;
    private static final int CUTSCENE_PARRY = 6;
    private static final int CUTSCENE_SUKUNA_SHRINE = 7;
    private static final int CUTSCENE_FUGA = 8;
    private static final int CUTSCENE_BEAM_CLASH_WIN = 9;
    private static final int CUTSCENE_LOVE_BEAM = 10;
    private static final int CUTSCENE_YUTA_DOMAIN = 11;
    private static final int CUTSCENE_TOJI_CHAIN = 12;
    private static final int CUTSCENE_TOJI_HEAVEN = 13;

    // Cờ blockupdate tránh stall Light Engine khi dựng/phá Lãnh Địa
    private static final int DOMAIN_BLOCK_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    // Mã hiệu ứng chớp màn hình điện ảnh (Client 2D - 0% lag)
    private static final int FLASH_NONE = 0;
    private static final int FLASH_BLACK_FLASH = 1;
    private static final int FLASH_PURPLE = 2;
    private static final int FLASH_DOMAIN = 3;
    private static final int FLASH_RCT = 4;
    private static final int FLASH_INFINITY = 5;
    private static final int FLASH_RED = 6;
    private static final int FLASH_BLUE = 7;
    private static final int FLASH_CHANT = 8;
    private static final int FLASH_VOW = 9;
    private static final int FLASH_CLASH = 10;

    // Cấu hình cân bằng
    private static final int MAX_CE = 600;
    private static final int PASSIVE_CE_REGEN = 5;
    private static final int FOCUS_CE_REGEN = 15;
    private static final float DAMAGE_SCALE = 2.00F;
    private static final double BASE_BLACK_FLASH_CHANCE = 0.20;
    private static final double CRIT_BLACK_FLASH_CHANCE = 0.42;
    private static final int DEFAULT_HUD_POS = 0;

    // 7 Cấp Thức Tỉnh Sinh Tồn
    private static final int[] GRADE_XP_THRESHOLDS = {0, 0, 50, 130, 240, 400, 650, 1000};
    private static final String[] CHANT_LINES = {
            "§b§l[1/3] CỬU CƯƠNG!",
            "§d§l[2/3] THIÊN QUANG!",
            "§5§l[3/3] Ô LÝ BIỂU LÝ — CÔNG SUẤT 200% SẴN SÀNG!"
    };

    // Bảng màu hạt chuyển sắc chuẩn Anime JJK
    private static final DustColorTransitionOptions PARTICLE_INFINITY =
            new DustColorTransitionOptions(new Vector3f(0.15F, 0.88F, 1.0F), new Vector3f(0.95F, 0.99F, 1.0F), 1.15F);
    private static final DustColorTransitionOptions PARTICLE_BLUE =
            new DustColorTransitionOptions(new Vector3f(0.05F, 0.35F, 1.0F), new Vector3f(0.48F, 0.95F, 1.0F), 1.7F);
    private static final DustColorTransitionOptions PARTICLE_RED =
            new DustColorTransitionOptions(new Vector3f(1.0F, 0.08F, 0.14F), new Vector3f(1.0F, 0.62F, 0.18F), 1.7F);
    private static final DustColorTransitionOptions PARTICLE_PURPLE =
            new DustColorTransitionOptions(new Vector3f(0.62F, 0.06F, 1.0F), new Vector3f(0.96F, 0.68F, 1.0F), 2.15F);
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
    private static final DustColorTransitionOptions PARTICLE_BLOSSOM =
            new DustColorTransitionOptions(new Vector3f(1.0F, 0.56F, 0.82F), new Vector3f(0.98F, 0.92F, 1.0F), 1.25F);
    private static final DustColorTransitionOptions PARTICLE_MAHORAGA_GOLD =
            new DustColorTransitionOptions(new Vector3f(1.0F, 0.84F, 0.18F), new Vector3f(1.0F, 0.96F, 0.75F), 1.35F);
    private static final DustColorTransitionOptions PARTICLE_VOW =
            new DustColorTransitionOptions(new Vector3f(0.88F, 0.05F, 0.25F), new Vector3f(0.32F, 0.02F, 0.18F), 1.5F);
    private static final DustColorTransitionOptions PARTICLE_FROST =
            new DustColorTransitionOptions(new Vector3f(0.55F, 0.92F, 1.0F), new Vector3f(0.96F, 0.99F, 1.0F), 1.4F);
    private static final DustColorTransitionOptions PARTICLE_GRAVITY =
            new DustColorTransitionOptions(new Vector3f(0.28F, 0.08F, 0.55F), new Vector3f(0.05F, 0.02F, 0.12F), 1.6F);
    private static final DustColorTransitionOptions PARTICLE_AGITO_HEAL =
            new DustColorTransitionOptions(new Vector3f(0.35F, 1.0F, 0.45F), new Vector3f(1.0F, 0.95F, 0.48F), 1.35F);

    // ========================================================================
    // ĐĂNG KÝ 18 VẬT PHẨM THẬT CÓ HÌNH ẢNH 64x64 HD RIÊNG & GIÁP 3D BỊT MẮT
    // ========================================================================

    private static final ArmorMaterial GOJO_BLINDFOLD_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 0; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return 5; }
        @Override public int getEnchantmentValue() { return 25; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.BLACK_WOOL); }
        @Override public String getName() { return MODID + ":gojo_blindfold"; }
        @Override public float getToughness() { return 2.5F; }
        @Override public float getKnockbackResistance() { return 0.15F; }
    };

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<Item> REG_BLINDFOLD = ITEMS.register("gojo_blindfold",
            () -> new GojoBlindfoldItem(GOJO_BLINDFOLD_MATERIAL, ArmorItem.Type.HELMET,
                    new Item.Properties().stacksTo(1).fireResistant()));

    public static final RegistryObject<Item> REG_LIMITLESS_CATALYST = ITEMS.register("limitless_catalyst",
            () -> new GojoSkillItem(SKILL_LIMITLESS, true,
                    "§dHợp Nhất 5 Thuật Thức: §9Thương §f• §cLiên Hoàn §f• §4Hách §f• §5Tử §f• §bLãnh Địa",
                    "§7Bấm phím §e[G] §7để xoay 5 chiêu ngay trên 1 ô Hotbar duy nhất!",
                    "§7Gõ §e/gojo menu §7để mở bảng Cốt Truyện, Tháp Vô Tận & Boss!"));

    public static final RegistryObject<Item> REG_INFINITY = ITEMS.register("infinity_orb",
            () -> new GojoSkillItem(SKILL_INFINITY, true,
                    "§bThuật Thức Vô Hạn - Bất Khả Xâm Phạm & Phản Đạn",
                    "§7Chuột phải hoặc phím §e[R]§7: Bật/Tắt kết giới 3D + Bay Lơ Lửng!",
                    "§7Giữ §eShift§7: Ép nát quái & Đảo ngược đạn x2 sát thương!"));

    public static final RegistryObject<Item> REG_SIX_EYES = ITEMS.register("six_eyes_prism",
            () -> new GojoSkillItem(SKILL_SIX_EYES, true,
                    "§3Đôi Mắt Của Kẻ Mạnh Nhất",
                    "§7Chuột phải hoặc phím §e[X]§7: Tốc biến 26 block (khóa mục tiêu -> Bọc Hậu!).",
                    "§7Shift + Chuột phải: Radar 42 block + gắn §cĐiểm Yếu (+25% DMG)§7."));

    public static final RegistryObject<Item> REG_BLUE = ITEMS.register("lapse_blue_orb",
            () -> new GojoSkillItem(SKILL_BLUE, true,
                    "§9Lực Hút Không Gian & Cộng Hưởng Tử",
                    "§7Chuột phải: Cầu Xanh hút quái & đạn | Shift: §bThương Cực Đại§7!",
                    "§d[Combo] Bắn Hách trúng cầu Blue -> Nổ Hư Thức Tử Cộng Hưởng!"));

    public static final RegistryObject<Item> REG_RED = ITEMS.register("reversal_red_orb",
            () -> new GojoSkillItem(SKILL_RED, true,
                    "§cLực Đẩy Nổ Bùng Phát & Truy Đuổi",
                    "§7Chuột phải: Sóng chấn động Đỏ | Shift: §cHách Truy Đuổi§7!",
                    "§d[Combo] Chạm cầu Blue tự kích nổ Resonance Hollow Purple!"));

    public static final RegistryObject<Item> REG_PURPLE = ITEMS.register("hollow_purple_orb",
            () -> new GojoSkillItem(SKILL_PURPLE, true,
                    "§dHợp Nhất Thương (Xanh) & Hách (Đỏ)",
                    "§7Chuột phải: §5Tử 200% §7xuyên thích nghi Mahoraga!",
                    "§7Shift + Chuột phải: §dTử Hạt Nhân 360° §7trên không!"));

    public static final RegistryObject<Item> REG_BARRAGE = ITEMS.register("black_flash_gauntlet",
            () -> new GojoSkillItem(SKILL_BARRAGE, true,
                    "§cCận Chiến Đỉnh Cao & Chuỗi Hắc Thiểm x4",
                    "§7Chuột phải: Tốc biến 3 nhịp + kết liễu §4Hắc Thiểm§7!",
                    "§7Shift + Chuột phải: §bThương Bộc Phá Diện Rộng§7!"));

    public static final RegistryObject<Item> REG_SIMPLE_DOMAIN = ITEMS.register("simple_domain_talisman",
            () -> new GojoSkillItem(SKILL_SIMPLE_DOMAIN, true,
                    "§bTân Âm Lưu - Kết Giới Phản Trảm & Chống Lãnh Địa",
                    "§7Chuột phải: Vòng bùa 8s phản trảm & triệt tiêu Phục Ma Ngự Trù Tử!"));

    public static final RegistryObject<Item> REG_FALLING_BLOSSOM = ITEMS.register("falling_blossom_crest",
            () -> new GojoSkillItem(SKILL_FALLING_BLOSSOM, true,
                    "§dBí Thuật Tam Đại Gia Tộc - Phản Đòn Tự Động",
                    "§7Chuột phải: Phản 100% cận chiến & giảm 65% sát thương Lãnh Địa (10s)!"));

    public static final RegistryObject<Item> REG_RCT = ITEMS.register("rct_elixir",
            () -> new GojoSkillItem(SKILL_RCT, true,
                    "§fNăng Lượng Dương - Tái Tạo & Hồi Phục Não Bộ",
                    "§7Chuột phải hoặc phím §e[C]§7: Hồi 14 máu & thanh tẩy hiệu ứng.",
                    "§bShift + [C] / Shift + Chuột phải: §fHồi Phục Não Bộ §7(xóa sạch hồi chiêu)!"));

    public static final RegistryObject<Item> REG_CHANT = ITEMS.register("incantation_scroll",
            () -> new GojoSkillItem(SKILL_CHANT, true,
                    "§dChú Văn: Cửu Cương • Thiên Quang • Ô Lý Biểu Lý",
                    "§7Chuột phải hoặc phím §e[V]§7: Tích tầng Niệm Chú (3/3 -> §5200% CÔNG SUẤT§7)!",
                    "§a[Domain Clash] Niệm chú khi đang Tranh Chấp Lãnh Địa đẩy +18 điểm thắng!"));

    public static final RegistryObject<Item> REG_BINDING_VOW = ITEMS.register("binding_vow_seal",
            () -> new GojoSkillItem(SKILL_BINDING_VOW, true,
                    "§cĐánh Đổi Sinh Tử - Đỉnh Cao Chú Thuật",
                    "§7Chuột phải: 15s nhận thêm 35% sát thương -> §c+80% DMG§7, hồi CE x3 & §450% Hắc Thiểm§7!"));

    public static final RegistryObject<Item> REG_PRISON_REALM = ITEMS.register("prison_realm_cube",
            () -> new GojoSkillItem(SKILL_PRISON_REALM, true,
                    "§5Chú Cụ Đặc Cấp - Phong Ấn Tuyệt Đối",
                    "§7Chuột phải mục tiêu (<10 block): Phong ấn vào khối lập phương!",
                    "§7Chuột phải lần nữa: Thả ra | §eShift+Chuột phải§7: Nghiền nát (+60 XP)!"));

    public static final RegistryObject<Item> REG_DOMAIN = ITEMS.register("unlimited_void_sigil",
            () -> new GojoSkillItem(SKILL_DOMAIN, true,
                    "§5Domain Expansion: Unlimited Void (3 Chế Độ)",
                    "§7Bấm §e[G] §7khi cầm: §dChuẩn (11b) §f• §b0.2s Shibuya §f• §6Thu Nhỏ (5b siêu bền)§7!",
                    "§7Chuột phải: Triển khai | §eShift+Chuột phải§7: Lãnh Địa 0.2s (0% lag)!"));

    public static final RegistryObject<Item> REG_INVERTED_SPEAR = ITEMS.register("inverted_spear_of_heaven",
            () -> new InvertedSpearItem(Tiers.NETHERITE, 4, -2.0F,
                    new Item.Properties().stacksTo(1).fireResistant()));

    public static final RegistryObject<Item> REG_MAHORAGA_WHEEL = ITEMS.register("mahoraga_wheel",
            () -> new GojoSkillItem("mahoraga_wheel", true,
                    "§6Chú Cụ Thích Nghi - Thập Chủng Ảnh Pháp",
                    "§7Cầm ở §eTay Phụ (Offhand)§7: Tự động xoay Bánh Xe Thích Nghi khi trúng đòn!",
                    "§aGiảm dần 15% -> 30% -> 45% sát thương cùng hệ trong 30 giây!"));

    public static final RegistryObject<Item> REG_SUKUNA_FINGER = ITEMS.register("sukuna_finger",
            () -> new GojoSkillItem(SKILL_SUKUNA_FINGER, false,
                    "§4Chú Vật Đặc Cấp - 1/20 Sức Mạnh Vua Lời Nguyền",
                    "§7Nuốt: §e+120 XP §f& tăng vĩnh viễn §b+20 Max CE §7(600 -> 1000 CE)!",
                    "§cĐủ 20/20 Ngón Tay sẽ đánh thức §4§lSukuna Heian Era (4 tay)§c!"));

    public static final RegistryObject<Item> REG_CURSED_CHEST = ITEMS.register("special_grade_chest",
            () -> new GojoSkillItem(SKILL_CURSED_CHEST, true,
                    "§6Rương Chú Cụ Đặc Cấp - Phần Thưởng Raid",
                    "§7Chuột phải để mở nhận ngẫu nhiên §cNgón Tay Sukuna§7, §bChú Cụ Đặc Cấp§7",
                    "§7hoặc tinh hoa §e+200 XP Chú Thuật§7!"));

    // ===== v8.0.0: NGUYÊN LIỆU CHẾ TẠO, 5 VŨ KHÍ ĐẶC CẤP & 2 BỘ GIÁP 3D =====
    private static final ArmorMaterial GOJO_UNIFORM_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 0; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return switch (type) { case HELMET -> 5; case CHESTPLATE -> 9; case LEGGINGS -> 7; case BOOTS -> 4; }; }
        @Override public int getEnchantmentValue() { return 25; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(REG_CURSED_SHARD.get()); }
        @Override public String getName() { return MODID + ":gojo_uniform"; }
        @Override public float getToughness() { return 3.0F; }
        @Override public float getKnockbackResistance() { return 0.15F; }
    };

    private static final ArmorMaterial SUKUNA_ROBE_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type type) { return 0; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return switch (type) { case HELMET -> 5; case CHESTPLATE -> 10; case LEGGINGS -> 7; case BOOTS -> 4; }; }
        @Override public int getEnchantmentValue() { return 25; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_GOLD; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(REG_CURSED_SHARD.get()); }
        @Override public String getName() { return MODID + ":sukuna_robe"; }
        @Override public float getToughness() { return 3.5F; }
        @Override public float getKnockbackResistance() { return 0.2F; }
    };

    public static final RegistryObject<Item> REG_CURSED_SHARD = ITEMS.register("cursed_shard",
            () -> new GojoSkillItem("cursed_shard", true,
                    "§dMảnh Chú Lực Tinh Khiết",
                    "§7Rơi từ mọi Chú Linh / Miếu Kho Báu sinh tồn.",
                    "§eDùng trên Bàn Chế Tạo để rèn Vũ Khí & Giáp JJK!"));

    public static final RegistryObject<Item> REG_PLAYFUL_CLOUD = ITEMS.register("playful_cloud",
            () -> new JjkCursedWeaponItem("playful_cloud", Tiers.NETHERITE, 7, -2.1F,
                    "§cChú Cụ Đặc Cấp: Du Vân (Tam Tiết Côn)",
                    "§7Chuột phải: §cXoay 360° Đập Nát (+45 Stagger Boss)!"));
    public static final RegistryObject<Item> REG_SPLIT_SOUL_KATANA = ITEMS.register("split_soul_katana",
            () -> new JjkCursedWeaponItem("split_soul_katana", Tiers.NETHERITE, 6, -1.9F,
                    "§dChú Cụ Đặc Cấp: Thích Hồn Đao",
                    "§7Chuột phải: §5Lướt Trảm Linh Hồn (xuyên giáp)!"));
    public static final RegistryObject<Item> REG_DRAGON_BONE = ITEMS.register("dragon_bone",
            () -> new JjkCursedWeaponItem("dragon_bone", Tiers.NETHERITE, 9, -2.5F,
                    "§6Chú Cụ Đặc Cấp: Long Cốt",
                    "§7Chuột phải: §ePhóng Phản Lực & Nện Nổ Động Năng!"));
    public static final RegistryObject<Item> REG_KAMUTOKE = ITEMS.register("kamutoke",
            () -> new JjkCursedWeaponItem("kamutoke", Tiers.NETHERITE, 5, -1.7F,
                    "§bChú Cụ Heian: Thần Vũ Giải",
                    "§7Chuột phải: §bGiáng 3 Tia Sét 3D Xuống Mục Tiêu!"));
    public static final RegistryObject<Item> REG_EXECUTIONER_SWORD = ITEMS.register("executioner_sword",
            () -> new JjkCursedWeaponItem("executioner_sword", Tiers.NETHERITE, 8, -2.0F,
                    "§eKiếm Pháp Quan: Trảm Tử Hình",
                    "§7Chuột phải: §eSóng Phán Quyết (x2.2 DMG khi Boss Choáng)!"));

    public static final RegistryObject<Item> REG_GOJO_CHEST = ITEMS.register("gojo_chestplate",
            () -> new JjkArmorItem(GOJO_UNIFORM_MATERIAL, ArmorItem.Type.CHESTPLATE, "§bĐồng Phục Satoru Gojo (Bộ 4 món: Hồi CE x2, +15% DMG, Miễn rơi)"));
    public static final RegistryObject<Item> REG_GOJO_LEGS = ITEMS.register("gojo_leggings",
            () -> new JjkArmorItem(GOJO_UNIFORM_MATERIAL, ArmorItem.Type.LEGGINGS, "§bQuần Chú Thuật Satoru Gojo"));
    public static final RegistryObject<Item> REG_GOJO_BOOTS = ITEMS.register("gojo_boots",
            () -> new JjkArmorItem(GOJO_UNIFORM_MATERIAL, ArmorItem.Type.BOOTS, "§bGiày Chú Thuật Satoru Gojo"));

    public static final RegistryObject<Item> REG_SUKUNA_CROWN = ITEMS.register("sukuna_crown",
            () -> new JjkArmorItem(SUKUNA_ROBE_MATERIAL, ArmorItem.Type.HELMET, "§cVương Miện Sukuna (Bộ 4 món: +20% DMG, Hút 3 HP, Kháng lửa)"));
    public static final RegistryObject<Item> REG_SUKUNA_ROBE = ITEMS.register("sukuna_robe",
            () -> new JjkArmorItem(SUKUNA_ROBE_MATERIAL, ArmorItem.Type.CHESTPLATE, "§cKimono Ryomen Sukuna"));
    public static final RegistryObject<Item> REG_SUKUNA_HAKAMA = ITEMS.register("sukuna_hakama",
            () -> new JjkArmorItem(SUKUNA_ROBE_MATERIAL, ArmorItem.Type.LEGGINGS, "§cHakama Ryomen Sukuna"));
    public static final RegistryObject<Item> REG_SUKUNA_SANDALS = ITEMS.register("sukuna_sandals",
            () -> new JjkArmorItem(SUKUNA_ROBE_MATERIAL, ArmorItem.Type.BOOTS, "§cDép Gỗ Vua Lời Nguyền"));
    public static final RegistryObject<Item> REG_RIKA_RING = ITEMS.register("rika_ring",
            () -> new GojoSkillItem("rika_ring", true,
                    "§dNhẫn Đính Ước Rika - Chú Cụ Đặc Cấp",
                    "§7Cầm ở §eTay Phụ (Offhand)§7: +25% Sát thương Thuật Thức & Hào quang vàng-hồng!",
                    "§7Chế tạo bằng Mảnh Chú Lực + Thỏi Vàng + Thạch Anh Tím."));
    public static final RegistryObject<Item> REG_CURSED_ELIXIR = ITEMS.register("cursed_elixir",
            () -> new GojoSkillItem(SKILL_CURSED_ELIXIR, false,
                    "§bThánh Thủy Chú Lực - Hồi Phục Tức Thời",
                    "§7Chuột phải: Hồi đầy §a100% Máu & CE§7, xóa §cCT Burnout§7!",
                    "§7Tặng Hồi Phục II + Hấp Thụ II (45s) • Ghép từ 2 Mảnh + Chai Thủy Tinh."));

    // Tab sáng tạo chứa toàn bộ 32 vật phẩm JJK v8.0.0 HD
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> GOJO_TAB = CREATIVE_TABS.register("gojo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.gojojjk.gojo_tab"))
                    .icon(() -> new ItemStack(REG_PURPLE.get()))
                    .displayItems((params, output) -> {
                        output.accept(new ItemStack(REG_CURSED_SHARD.get()));
                        output.accept(createGojoBlindfold());
                        output.accept(new ItemStack(REG_GOJO_CHEST.get()));
                        output.accept(new ItemStack(REG_GOJO_LEGS.get()));
                        output.accept(new ItemStack(REG_GOJO_BOOTS.get()));
                        output.accept(new ItemStack(REG_SUKUNA_CROWN.get()));
                        output.accept(new ItemStack(REG_SUKUNA_ROBE.get()));
                        output.accept(new ItemStack(REG_SUKUNA_HAKAMA.get()));
                        output.accept(new ItemStack(REG_SUKUNA_SANDALS.get()));
                        output.accept(new ItemStack(REG_INVERTED_SPEAR.get()));
                        output.accept(new ItemStack(REG_PLAYFUL_CLOUD.get()));
                        output.accept(new ItemStack(REG_SPLIT_SOUL_KATANA.get()));
                        output.accept(new ItemStack(REG_DRAGON_BONE.get()));
                        output.accept(new ItemStack(REG_KAMUTOKE.get()));
                        output.accept(new ItemStack(REG_EXECUTIONER_SWORD.get()));
                        output.accept(createGojoItem(SKILL_LIMITLESS));
                        output.accept(createGojoItem(SKILL_INFINITY));
                        output.accept(createGojoItem(SKILL_SIX_EYES));
                        output.accept(createGojoItem(SKILL_BLUE));
                        output.accept(createGojoItem(SKILL_RED));
                        output.accept(createGojoItem(SKILL_PURPLE));
                        output.accept(createGojoItem(SKILL_BARRAGE));
                        output.accept(createGojoItem(SKILL_SIMPLE_DOMAIN));
                        output.accept(createGojoItem(SKILL_FALLING_BLOSSOM));
                        output.accept(createGojoItem(SKILL_RCT));
                        output.accept(createGojoItem(SKILL_CHANT));
                        output.accept(createGojoItem(SKILL_BINDING_VOW));
                        output.accept(createGojoItem(SKILL_PRISON_REALM));
                        output.accept(createGojoItem(SKILL_DOMAIN));
                        output.accept(new ItemStack(REG_MAHORAGA_WHEEL.get()));
                        output.accept(new ItemStack(REG_RIKA_RING.get()));
                        output.accept(new ItemStack(REG_CURSED_ELIXIR.get()));
                        output.accept(new ItemStack(REG_SUKUNA_FINGER.get()));
                        output.accept(new ItemStack(REG_CURSED_CHEST.get()));
                    })
                    .build());

    // Trạng thái người chơi (An toàn đa luồng)
    private static final Map<UUID, Integer> PLAYER_CE = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PLAYER_LIMITLESS_MODE = new ConcurrentHashMap<>(); // 0..4
    private static final Map<UUID, Integer> PLAYER_COMBO_STEP = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_COMBO_EXPIRE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_COMBO_CD = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PLAYER_DOMAIN_MODE = new ConcurrentHashMap<>(); // 0=Std, 1=0.2s, 2=Basketball
    private static final Map<UUID, Integer> PLAYER_VESSEL_FORM = new ConcurrentHashMap<>(); // 0=Gojo, 1=Sukuna
    private static final Map<UUID, PlayerShrineTask> ACTIVE_PLAYER_SHRINES = new ConcurrentHashMap<>();
    private static final Map<UUID, BeamClashTask> ACTIVE_BEAM_CLASHES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> BOSS_CLASH_COOLDOWN = new ConcurrentHashMap<>();
    private static final Set<UUID> INFINITY_ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> HUD_HIDDEN_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> FLASH_DISABLED_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Integer> PLAYER_HUD_POS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SIMPLE_DOMAIN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> FALLING_BLOSSOM_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> BINDING_VOW_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> INFINITY_DISABLED_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> CT_BURNOUT_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HONORED_ONE_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> GRAVITY_LOCK_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PARRY_WINDOW_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PARRY_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> WALL_CRUSH_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RCT_AUTO_REVIVE_COOLDOWN = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> ZONE_UNTIL_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> CHANT_STACKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> CHANT_EXPIRE_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> BLACK_FLASH_CHAIN = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> BLACK_FLASH_CHAIN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> VULNERABLE_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Long>> SKILL_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Integer>> SKILL_COOLDOWN_TOTALS = new ConcurrentHashMap<>();
    private static final Map<UUID, TelekinesisTask> ACTIVE_TELEKINESIS = new ConcurrentHashMap<>();
    private static final List<HitstopTask> ACTIVE_HITSTOPS = new CopyOnWriteArrayList<>();
    private static final List<PendingTelegraph> ACTIVE_TELEGRAPHS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, TargetScanCache> CACHED_TARGET_SCAN = new ConcurrentHashMap<>();

    // Hệ thống Style Combo Rank (D -> C -> B -> A -> S -> SS -> HONORED ONE) & Bánh Xe Thích Nghi người chơi
    private static final Map<UUID, Integer> PLAYER_COMBO_SCORE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_COMBO_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Integer>> PLAYER_WHEEL_ADAPT = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PLAYER_WHEEL_EXPIRE = new ConcurrentHashMap<>();

    // Cầu năng lượng, sóng xung kích 3D, chuỗi combo, Lãnh Địa & Tranh Chấp
    private static final List<EnergyOrb> ACTIVE_ORBS = new CopyOnWriteArrayList<>();
    private static final List<ShockwaveRing> ACTIVE_SHOCKWAVES = new CopyOnWriteArrayList<>();
    private static final List<BarrageTask> ACTIVE_BARRAGES = new CopyOnWriteArrayList<>();
    private static final Map<UUID, DomainInstance> ACTIVE_DOMAINS = new ConcurrentHashMap<>();
    private static final List<DomainRestoreJob> RESTORING_DOMAINS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, BossShrineDomain> ACTIVE_BOSS_SHRINES = new ConcurrentHashMap<>();

    // Quản lý Quái Chú Linh, Boss Đặc Cấp & Đột Kích Shibuya
    private static final Map<UUID, BossTracker> ACTIVE_CURSES = new ConcurrentHashMap<>();
    private static final Map<UUID, ShibuyaRaid> ACTIVE_RAIDS = new ConcurrentHashMap<>();
    private static volatile boolean NATURAL_CURSE_SPAWN = true;
    // Tắt mặc định phá hủy địa hình để an toàn sinh tồn (bật bằng /gojo grief on)
    private static volatile boolean HOLLOW_PURPLE_GRIEF = false;
    private static volatile boolean BOSS_DOMAIN_ENABLED = true;
    private static volatile boolean AUTO_INFINITY_ENABLED = true;

    // Bộ tối ưu Fix Lag Thế Hệ 3
    private static final LagFixEngine LAG_FIX = new LagFixEngine();
    private static final Random RANDOM = new Random();

    public GojoJJKMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        JjkEntities.ENTITIES.register(modBus);
        CREATIVE_TABS.register(modBus);
        NETWORK.registerMessage(0, GojoHudSyncPacket.class,
                GojoHudSyncPacket::encode, GojoHudSyncPacket::decode, GojoHudSyncPacket::handle);
        NETWORK.registerMessage(1, GojoKeyActionPacket.class,
                GojoKeyActionPacket::encode, GojoKeyActionPacket::decode, GojoKeyActionPacket::handle);
        NETWORK.registerMessage(2, GojoVfxPacket.class,
                GojoVfxPacket::encode, GojoVfxPacket::decode, GojoVfxPacket::handle);
        NETWORK.registerMessage(3, GojoMenuActionPacket.class,
                GojoMenuActionPacket::encode, GojoMenuActionPacket::decode, GojoMenuActionPacket::handle);
        NETWORK.registerMessage(4, GojoOpenScreenPacket.class,
                GojoOpenScreenPacket::encode, GojoOpenScreenPacket::decode, GojoOpenScreenPacket::handle);
        MinecraftForge.EVENT_BUS.register(this);
    }

    // ========================================================================
    // LỚP VẬT PHẨM TÙY CHỈNH (CÓ TOOLTIP, ÁNH PHÁT SÁNG & ĐỒ HỌA PNG THẬT)
    // ========================================================================

    public static class GojoSkillItem extends Item {
        final String skillId;
        private final boolean foil;
        private final String[] tooltipLines;

        public GojoSkillItem(String skillId, boolean foil, String... tooltipLines) {
            super(new Item.Properties().stacksTo(
                    SKILL_SUKUNA_FINGER.equals(skillId) ? 20
                            : ((SKILL_CURSED_CHEST.equals(skillId) || SKILL_CURSED_ELIXIR.equals(skillId)) ? 16 : 1)
            ).fireResistant());
            this.skillId = skillId;
            this.foil = foil;
            this.tooltipLines = tooltipLines;
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return foil || super.isFoil(stack);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            for (String line : tooltipLines) {
                tooltip.add(Component.literal(line));
            }
        }
    }

    public static class GojoBlindfoldItem extends ArmorItem {
        public GojoBlindfoldItem(ArmorMaterial material, Type type, Properties properties) {
            super(material, type, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§bTrang bị Đặc Cấp - Lục Nhãn (Six Eyes)"));
            tooltip.add(Component.literal("§7Đội lên đầu: giảm §a50% Chú Lực tiêu hao§7, hồi CE x2 & Nhìn Đêm."));
            tooltip.add(Component.literal("§b[v5.0] Máu < 35% tự mở Tháo Bịt Mắt (+25% sát thương Thuật Thức)!"));
            tooltip.add(Component.literal("§8[Rèn sinh tồn: 4 Len Đen + Shift Chuột phải Bàn Chế Tạo]"));
        }
    }

    public static class InvertedSpearItem extends SwordItem {
        public InvertedSpearItem(Tiers tier, int attackDamage, float attackSpeed, Properties properties) {
            super(tier, attackDamage, attackSpeed, properties);
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§bChú Cụ Đặc Cấp của Toji Fushiguro"));
            tooltip.add(Component.literal("§7Đánh trúng Boss: §cPhá giáp phép, cắt hồi chiêu & xuyên Thích Nghi Mahoraga§7!"));
            tooltip.add(Component.literal("§aGây thêm +10 sát thương chuẩn Chú Lực mỗi nhát chém."));
        }
    }

    public static class JjkCursedWeaponItem extends SwordItem {
        final String weaponId;
        private final String line1, line2;

        public JjkCursedWeaponItem(String weaponId, Tiers tier, int atk, float spd, String line1, String line2) {
            super(tier, atk, spd, new Item.Properties().stacksTo(1).fireResistant());
            this.weaponId = weaponId;
            this.line1 = line1;
            this.line2 = line2;
        }

        @Override public boolean isFoil(ItemStack stack) { return true; }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal(line1));
            tooltip.add(Component.literal(line2));
            tooltip.add(Component.literal("§8Chế tạo trên Bàn Chế Tạo bằng Mảnh Chú Lực!"));
        }
    }

    public static class JjkArmorItem extends ArmorItem {
        private final String lore;

        public JjkArmorItem(ArmorMaterial mat, Type type, String lore) {
            super(mat, type, new Item.Properties().stacksTo(1).fireResistant());
            this.lore = lore;
        }

        @Override public boolean isFoil(ItemStack stack) { return true; }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal(lore));
        }
    }

    // ========================================================================
    // TẠO VẬT PHẨM THẬT GOJO v5.0 (100% TEXTURE PNG 128x128)
    // ========================================================================

    public static ItemStack createGojoBlindfold() {
        ItemStack stack = new ItemStack(REG_BLINDFOLD.get());
        stack.setHoverName(Component.literal("§0§l🕶 §b§lBịt Mắt Satoru Gojo"));
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_SKILL_KEY, ITEM_BLINDFOLD_ID);
        tag.putBoolean("Unbreakable", true);
        stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
        stack.enchant(Enchantments.RESPIRATION, 3);
        return stack;
    }

    public static ItemStack createGojoItem(String skillId) {
        ItemStack stack = switch (skillId) {
            case SKILL_LIMITLESS -> new ItemStack(REG_LIMITLESS_CATALYST.get());
            case SKILL_INFINITY -> new ItemStack(REG_INFINITY.get());
            case SKILL_SIX_EYES -> new ItemStack(REG_SIX_EYES.get());
            case SKILL_BLUE -> new ItemStack(REG_BLUE.get());
            case SKILL_RED -> new ItemStack(REG_RED.get());
            case SKILL_PURPLE -> new ItemStack(REG_PURPLE.get());
            case SKILL_BARRAGE -> new ItemStack(REG_BARRAGE.get());
            case SKILL_SIMPLE_DOMAIN -> new ItemStack(REG_SIMPLE_DOMAIN.get());
            case SKILL_FALLING_BLOSSOM -> new ItemStack(REG_FALLING_BLOSSOM.get());
            case SKILL_RCT -> new ItemStack(REG_RCT.get());
            case SKILL_CHANT -> new ItemStack(REG_CHANT.get());
            case SKILL_BINDING_VOW -> new ItemStack(REG_BINDING_VOW.get());
            case SKILL_PRISON_REALM -> new ItemStack(REG_PRISON_REALM.get());
            case SKILL_DOMAIN -> new ItemStack(REG_DOMAIN.get());
            case SKILL_SUKUNA_FINGER -> new ItemStack(REG_SUKUNA_FINGER.get());
            case SKILL_CURSED_CHEST -> new ItemStack(REG_CURSED_CHEST.get());
            case SKILL_CURSED_ELIXIR -> new ItemStack(REG_CURSED_ELIXIR.get());
            default -> ItemStack.EMPTY;
        };
        if (!stack.isEmpty()) {
            stack.getOrCreateTag().putString(NBT_SKILL_KEY, skillId);
        }
        return stack;
    }

    private static String getSkillId(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        Item item = stack.getItem();
        if (item == REG_BLINDFOLD.get()) return ITEM_BLINDFOLD_ID;
        if (item instanceof GojoSkillItem gsi) return gsi.skillId;
        if (stack.hasTag()) {
            CompoundTag tag = stack.getTag();
            if (tag != null) return tag.getString(NBT_SKILL_KEY);
        }
        return "";
    }

    private static int getVesselForm(Player player) {
        return Math.max(0, Math.min(3, PLAYER_VESSEL_FORM.getOrDefault(player.getUUID(), 0)));
    }

    static boolean isTojiForm(Player player) {
        return getVesselForm(player) == 3;
    }

    private static boolean isSukunaForm(Player player) {
        return getVesselForm(player) == 1;
    }

    private static boolean isYutaForm(Player player) {
        return getVesselForm(player) == 2;
    }

    private static boolean isHoldingRikaRing(Player player) {
        return player.getOffhandItem().is(REG_RIKA_RING.get())
                || player.getMainHandItem().is(REG_RIKA_RING.get());
    }

    private static String getLimitlessModeName(int mode) {
        return getLimitlessModeName(mode, 0);
    }

    private static String getLimitlessModeName(int mode, boolean sukuna) {
        return getLimitlessModeName(mode, sukuna ? 1 : 0);
    }

    private static String getLimitlessModeName(int mode, int vesselForm) {
        if (vesselForm == 3) {
            return switch (Math.floorMod(mode, 5)) {
                case 1 -> "§7Vạn Lý Xích";
                case 2 -> "§cDu Vân Cuồng Đập";
                case 3 -> "§2Ảnh Tốc Liên Trảm";
                case 4 -> "§aThiên Dữ Phá LĐ";
                default -> "§aThiên Nghịch Mâu";
            };
        }
        if (vesselForm == 2) {
            return switch (Math.floorMod(mode, 5)) {
                case 1 -> "§dRika Liên Trảm";
                case 2 -> "§bBăng Bạc (Sky)";
                case 3 -> "§dPure Love Beam";
                case 4 -> "§eChân Ái (Domain)";
                default -> "§eChú Ngôn (Speech)";
            };
        }
        if (vesselForm == 1) {
            return switch (Math.floorMod(mode, 5)) {
                case 1 -> "§4Bát (Cleave)";
                case 2 -> "§cNhện Cắt (Web)";
                case 3 -> "§6Khai (Fuga)";
                case 4 -> "§4Phục Ma Ngự Trù Tử";
                default -> "§cGiải (Dismantle)";
            };
        }
        return switch (Math.floorMod(mode, 5)) {
            case 1 -> "§eLiên Hoàn Hắc Thiểm";
            case 2 -> "§cHách (Red)";
            case 3 -> "§5Hư Thức: Tử";
            case 4 -> "§bVô Lượng Không Xứ";
            default -> "§9Thương (Blue)";
        };
    }

    private static String getDomainModeName(int mode) {
        return switch (mode % 3) {
            case 1 -> "§b0.2s Shibuya";
            case 2 -> "§6Thu Nhỏ (5b)";
            default -> "§dChuẩn (11b)";
        };
    }

    private static String getSkillShortName(String skillId, int limitlessMode) {
        return getSkillShortName(skillId, limitlessMode, 0);
    }

    private static String getSkillShortName(String skillId, int limitlessMode, boolean sukuna) {
        return getSkillShortName(skillId, limitlessMode, sukuna ? 1 : 0);
    }

    private static String getSkillShortName(String skillId, int limitlessMode, int vesselForm) {
        String prefix = vesselForm == 3 ? "Thiên Dữ [" : (vesselForm == 2 ? "Rika [" : (vesselForm == 1 ? "Ngự Trù Tử [" : "Vô Hạn ["));
        return switch (skillId) {
            case SKILL_LIMITLESS -> prefix + getLimitlessModeName(limitlessMode, vesselForm) + "§f]";
            case SKILL_INFINITY -> vesselForm == 3 ? "Thiên Dữ Phản Xạ [R]" : (vesselForm == 2 ? "Rika Hộ Thể [R]" : (vesselForm == 1 ? "Chú Giáp [R]" : "Vô Hạ Hạn [R]"));
            case SKILL_SIX_EYES -> vesselForm == 3 ? "Sát Thủ Bộ [X]" : (vesselForm == 2 ? "Ảnh Bộ [X]" : (vesselForm == 1 ? "Huyết Bộ [X]" : "Lục Nhãn [X]"));
            case SKILL_BLUE -> "Thương (Blue)";
            case SKILL_RED -> "Hách (Red)";
            case SKILL_PURPLE -> "Hư Thức: Tử";
            case SKILL_BARRAGE -> "Liên Hoàn Hắc Thiểm";
            case SKILL_SIMPLE_DOMAIN -> "Giản Dị Lãnh Địa";
            case SKILL_FALLING_BLOSSOM -> "Lạc Hoa Chi Tình";
            case SKILL_RCT -> "Phản Chuyển [C]";
            case SKILL_CHANT -> "Niệm Chú 200% [V]";
            case SKILL_BINDING_VOW -> "Thệ Ước Sinh Tử";
            case SKILL_PRISON_REALM -> "Ngục Môn Cương";
            case SKILL_DOMAIN -> "Vô Lượng Không Xứ";
            case SKILL_SUKUNA_FINGER -> "Ngón Tay Sukuna";
            case SKILL_CURSED_CHEST -> "Rương Đặc Cấp";
            case SKILL_CURSED_ELIXIR -> "Thánh Thủy Chú Lực";
            default -> "";
        };
    }

    private static boolean hasFullGojoArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(REG_BLINDFOLD.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(REG_GOJO_CHEST.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(REG_GOJO_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(REG_GOJO_BOOTS.get());
    }

    private static boolean hasFullSukunaArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(REG_SUKUNA_CROWN.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(REG_SUKUNA_ROBE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(REG_SUKUNA_HAKAMA.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(REG_SUKUNA_SANDALS.get());
    }

    private static boolean isWearingBlindfold(Player player) {
        return ITEM_BLINDFOLD_ID.equals(getSkillId(player.getItemBySlot(EquipmentSlot.HEAD)));
    }

    private static boolean isHoldingMahoragaWheel(Player player) {
        return player.getOffhandItem().is(REG_MAHORAGA_WHEEL.get())
                || player.getMainHandItem().is(REG_MAHORAGA_WHEEL.get());
    }

    private static boolean isUnsealedEyes(Player player) {
        return isWearingBlindfold(player) && player.getHealth() <= player.getMaxHealth() * 0.35F;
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
    // QUẢN LÝ CHÚ LỰC, COMBO RANK, NIỆM CHÚ 200%, THỆ ƯỚC & HỒI CHIÊU
    // ========================================================================

    private static int getFingersEaten(Player player) {
        return Math.max(0, Math.min(20, getSurvivalData(player).getInt(NBT_FINGERS_EATEN)));
    }

    private static int getMaxCE(Player player) {
        return MAX_CE + getFingersEaten(player) * 20 + JjkSurvivalQoL.getUpgradeLevel(player, 0) * 80;
    }

    static int getCE(Player player) {
        int max = getMaxCE(player);
        return Math.min(max, PLAYER_CE.computeIfAbsent(player.getUUID(), id -> max));
    }

    static void setCE(Player player, int amount) {
        PLAYER_CE.put(player.getUUID(), Math.max(0, Math.min(getMaxCE(player), amount)));
    }

    private static void addStat(ServerPlayer player, String key, int delta) {
        CompoundTag data = getSurvivalData(player);
        data.putInt(key, data.getInt(key) + delta);
    }

    private static void completeQuest(ServerPlayer player, String key, String title, int xp, int fingers, int chests) {
        CompoundTag data = getSurvivalData(player);
        if (data.getBoolean(key)) {
            return;
        }
        data.putBoolean(key, true);
        if (xp > 0) addSurvivalMasteryXp(player, xp);
        if (fingers > 0) {
            ItemStack f = new ItemStack(REG_SUKUNA_FINGER.get(), fingers);
            if (!player.getInventory().add(f)) player.drop(f, false);
        }
        if (chests > 0) {
            ItemStack c = new ItemStack(REG_CURSED_CHEST.get(), chests);
            if (!player.getInventory().add(c)) player.drop(c, false);
        }
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.2F);
        player.sendSystemMessage(Component.literal("§6§l✦ HOÀN THÀNH NHIỆM VỤ: §e" + title
                + " §a(+" + xp + " XP"
                + (fingers > 0 ? ", +" + fingers + " Ngón Tay" : "")
                + (chests > 0 ? ", +" + chests + " Rương Đặc Cấp" : "") + ")!"));
    }

    private static boolean isInCtBurnout(ServerPlayer player) {
        if (isTojiForm(player)) return false;
        return CT_BURNOUT_UNTIL.getOrDefault(player.getUUID(), 0L) > player.serverLevel().getGameTime();
    }

    private static float getCtBurnoutSeconds(ServerPlayer player) {
        long remain = CT_BURNOUT_UNTIL.getOrDefault(player.getUUID(), 0L) - player.serverLevel().getGameTime();
        return remain > 0 ? remain / 20.0F : 0.0F;
    }

    private static boolean blockIfCtBurnout(ServerPlayer player, String skillName) {
        if (isInCtBurnout(player)) {
            float sec = getCtBurnoutSeconds(player);
            player.displayClientMessage(Component.literal(
                    String.format("§c⚠ CHÁY THUẬT THỨC (%.1fs)! Không thể dùng %s — Bấm §f[Shift+C] §cHồi Não!", sec, skillName)), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.7F, 0.85F);
            return true;
        }
        return false;
    }

    private static void applyCtBurnout(ServerPlayer player) {
        UUID uuid = player.getUUID();
        long now = player.serverLevel().getGameTime();
        CT_BURNOUT_UNTIL.put(uuid, now + 120L);
        if (INFINITY_ACTIVE.remove(uuid) && HONORED_ONE_UNTIL.getOrDefault(uuid, 0L) <= now) {
            setInfinityFlight(player, false);
        }
        player.sendSystemMessage(Component.literal(
                "§c§l⚠ CHÁY THUẬT THỨC (6s)! §7Toàn bộ Thuật Thức bị khóa — Dùng §eShift + [C] §7(Hồi Phục Não Bộ) để xóa ngay!"));
        syncHudToClient(player, FLASH_RED, 14);
    }

    private static void triggerHitstop(ServerLevel level, Vec3 center, UUID attackerId, double radius) {
        if (ACTIVE_HITSTOPS.size() < 3) {
            ACTIVE_HITSTOPS.add(new HitstopTask(level, center, attackerId, radius, 16));
        }
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.35F, 0.45F);
        level.playSound(null, center.x, center.y, center.z,
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2F, 0.50F);
    }

    private static void addComboScore(ServerPlayer player, int pts) {
        UUID uuid = player.getUUID();
        long now = player.serverLevel().getGameTime();
        int prev = (PLAYER_COMBO_UNTIL.getOrDefault(uuid, 0L) > now)
                ? PLAYER_COMBO_SCORE.getOrDefault(uuid, 0) : 0;
        int next = Math.min(200, prev + pts);
        PLAYER_COMBO_SCORE.put(uuid, next);
        PLAYER_COMBO_UNTIL.put(uuid, now + 130L); // 6.5 giây duy trì combo
        CompoundTag data = getSurvivalData(player);
        if (next > data.getInt(NBT_STAT_MAX_COMBO)) {
            data.putInt(NBT_STAT_MAX_COMBO, next);
        }
        if (next >= 160) {
            completeQuest(player, QUEST_COMBO_HONORED, "Đạt hạng Combo HONORED ONE", 150, 1, 1);
        }
    }

    private static int getComboScore(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        if (PLAYER_COMBO_UNTIL.getOrDefault(player.getUUID(), 0L) < now) {
            PLAYER_COMBO_SCORE.remove(player.getUUID());
            return 0;
        }
        return PLAYER_COMBO_SCORE.getOrDefault(player.getUUID(), 0);
    }

    private static String getComboRankLabel(int score) {
        if (score >= 160) return "§b§l✦ HONORED ONE";
        if (score >= 120) return "§d§lSS";
        if (score >= 85) return "§6§lS";
        if (score >= 55) return "§c§lA";
        if (score >= 30) return "§e§lB";
        if (score >= 12) return "§a§lC";
        if (score > 0) return "§fD";
        return "";
    }

    private static int getChantStacks(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        long exp = CHANT_EXPIRE_TICK.getOrDefault(player.getUUID(), 0L);
        if (now > exp) {
            CHANT_STACKS.remove(player.getUUID());
            return 0;
        }
        return CHANT_STACKS.getOrDefault(player.getUUID(), 0);
    }

    private static float consumeChantMultiplier(ServerPlayer player) {
        int stacks = getChantStacks(player);
        if (stacks <= 0) {
            return 1.0F;
        }
        CHANT_STACKS.remove(player.getUUID());
        CHANT_EXPIRE_TICK.remove(player.getUUID());
        if (stacks >= 3) {
            return 1.60F; // 200% Output!
        }
        return 1.0F + stacks * 0.18F;
    }

    private static float getTotalSkillDamageMultiplier(ServerPlayer player, float chantMult) {
        float mult = DAMAGE_SCALE * chantMult;
        long now = player.serverLevel().getGameTime();
        if (BINDING_VOW_UNTIL.getOrDefault(player.getUUID(), 0L) > now) {
            mult *= 1.80F;
        }
        if (isUnsealedEyes(player)) {
            mult *= 1.25F;
        }
        if (isHoldingRikaRing(player)) {
            mult *= 1.25F;
        }
        int dmgLv = JjkSurvivalQoL.getUpgradeLevel(player, 1);
        if (dmgLv > 0) {
            mult *= (1.0F + dmgLv * 0.12F);
        }
        int chain = getBlackFlashChain(player);
        if (chain >= 4) {
            mult *= 1.35F;
        } else if (chain > 0) {
            mult *= (1.0F + chain * 0.06F);
        }
        if (getComboScore(player) >= 85) {
            mult *= 1.15F; // Thưởng hạng S+
        }
        ShibuyaRaid activeRun = ACTIVE_RAIDS.get(player.getUUID());
        if (activeRun != null && activeRun.boonPower > 0) {
            mult *= (1.0F + activeRun.boonPower * 0.18F);
        }
        return mult;
    }

    private static int getBlackFlashChain(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        if (BLACK_FLASH_CHAIN_UNTIL.getOrDefault(player.getUUID(), 0L) < now) {
            BLACK_FLASH_CHAIN.remove(player.getUUID());
            return 0;
        }
        return BLACK_FLASH_CHAIN.getOrDefault(player.getUUID(), 0);
    }

    private static int getEffectiveCost(Player player, int baseCost) {
        if (player.isCreative()) {
            return 0;
        }
        DomainInstance domain = ACTIVE_DOMAINS.get(player.getUUID());
        if (domain != null && player.blockPosition().distSqr(domain.center) <= 169) {
            return 0;
        }
        if (isTojiForm(player)) {
            baseCost = Math.max(5, baseCost / 2);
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
        if (HONORED_ONE_UNTIL.getOrDefault(player.getUUID(), 0L) > now) {
            cooldownTicks = Math.max(4, cooldownTicks / 2);
        }
        ShibuyaRaid activeRun = ACTIVE_RAIDS.get(player.getUUID());
        if (activeRun != null && activeRun.boonFlow > 0) {
            float scale = Math.max(0.45F, 1.0F - activeRun.boonFlow * 0.15F);
            cooldownTicks = Math.max(4, Math.round(cooldownTicks * scale));
        }
        int cdLv = JjkSurvivalQoL.getUpgradeLevel(player, 2);
        if (cdLv > 0) {
            cooldownTicks = Math.max(4, Math.round(cooldownTicks * Math.max(0.45F, 1.0F - cdLv * 0.10F)));
        }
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

    static CompoundTag getSurvivalData(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(NBT_PLAYER_ROOT)) {
            persistent.put(NBT_PLAYER_ROOT, new CompoundTag());
        }
        return persistent.getCompound(NBT_PLAYER_ROOT);
    }

    static int getSorcererGrade(Player player) {
        return Math.max(1, getSurvivalData(player).getInt(NBT_GRADE));
    }

    private static String getGradeTitle(int grade) {
        return switch (grade) {
            case 1 -> "Cấp 4";
            case 2 -> "Cấp 3";
            case 3 -> "Cấp 2";
            case 4 -> "Cấp 1";
            case 5 -> "Bán Đặc Cấp";
            case 6 -> "ĐẶC CẤP";
            default -> "HONORED ONE";
        };
    }

    private static String getColoredGradeTitle(int grade) {
        return switch (grade) {
            case 1 -> "§fCấp 4";
            case 2 -> "§aCấp 3";
            case 3 -> "§bCấp 2";
            case 4 -> "§9Cấp 1";
            case 5 -> "§dBán Đặc Cấp";
            case 6 -> "§6§lĐặc Cấp (Satoru Gojo)";
            default -> "§b§l✦ THIÊN THƯỢNG THIÊN HẠ (HONORED ONE) ✦";
        };
    }

    static void sendTitle(ServerPlayer player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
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
     * Đẩy thanh Tranh Chấp Lãnh Địa khi Gojo tương tác trực tiếp (đánh trúng Sukuna, Niệm Chú, hoặc bị đánh).
     */
    private static void pushDomainClash(ServerPlayer player, int delta, String reason) {
        DomainInstance domain = ACTIVE_DOMAINS.get(player.getUUID());
        if (domain == null) {
            return;
        }
        BossShrineDomain rival = findRivalShrine(domain);
        if (rival == null) {
            return;
        }
        // Lãnh Địa Thu Nhỏ (Basketball Domain) giảm 50% lực ép từ Sukuna!
        int appliedDelta = (delta < 0 && domain.isBasketball) ? Math.min(-1, delta / 2) : delta;
        domain.clashAdvantage = Math.max(-100, Math.min(100, domain.clashAdvantage + appliedDelta));
        if (appliedDelta > 0) {
            player.displayClientMessage(Component.literal("§d⚡ Tranh Chấp Lãnh Địa §a+" + appliedDelta + " §7(" + reason + ")"), true);
        } else {
            player.displayClientMessage(Component.literal("§c⚡ Tranh Chấp Lãnh Địa §4" + appliedDelta + " §7(" + reason
                    + (domain.isBasketball ? " • §6Giảm 50%§7" : "") + ")"), true);
        }
        resolveDomainClashOutcome(domain, rival, player);
        syncHudToClient(player, appliedDelta > 0 ? FLASH_CLASH : FLASH_RED, 8);
    }

    @Nullable
    private static BossShrineDomain findRivalShrine(DomainInstance domain) {
        for (BossShrineDomain shrine : ACTIVE_BOSS_SHRINES.values()) {
            if (shrine.level == domain.level && shrine.center.distSqr(domain.center) <= 484) {
                return shrine;
            }
        }
        return null;
    }

    private static void resolveDomainClashOutcome(DomainInstance domain, BossShrineDomain rival, @Nullable ServerPlayer owner) {
        if (domain.clashAdvantage >= 100) {
            ACTIVE_BOSS_SHRINES.remove(rival.bossId);
            Entity sukuna = domain.level.getEntity(rival.bossId);
            if (sukuna instanceof LivingEntity le && le.isAlive()) {
                dealJujutsuDamage(domain.level, le, owner, 55.0F * DAMAGE_SCALE, DMG_TYPE_PURPLE, true);
                le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 10, false, false));
                le.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 110, 4, false, false));
            }
            if (owner != null) {
                addComboScore(owner, 45);
                addStat(owner, NBT_STAT_CLASH_WINS, 1);
                completeQuest(owner, QUEST_DOMAIN_CLASH, "Thắng 1 trận Domain Clash", 150, 1, 0);
                syncHudToClient(owner, FLASH_DOMAIN, 26);
                sendTitle(owner, "§b§l✦ ÁP ĐẢO LÃNH ĐỊA! ✦", "§dPhục Ma Ngự Trù Tử Đã Sụp Đổ!", 4, 38, 10);
            }
        } else if (domain.clashAdvantage <= -100) {
            closeDomainSmooth(domain.ownerId);
            if (owner != null) {
                owner.hurt(domain.level.damageSources().magic(), 12.0F);
                applyCtBurnout(owner);
                syncHudToClient(owner, FLASH_RED, 22);
                sendTitle(owner, "§4§l✖ VỠ LÃNH ĐỊA! ✖", "§cSukuna đã áp đảo Vô Lượng Không Xứ! (Cháy Thuật Thức 6s)", 4, 36, 10);
            }
        }
    }

    private static boolean isSukunaType(CurseType type) {
        return type == CurseType.SUKUNA || type == CurseType.SUKUNA_HEIAN;
    }

    private static void addBossStagger(ServerLevel level, LivingEntity target, BossTracker tracker, float amount, @Nullable ServerPlayer attacker) {
        if (!tracker.type.isBoss) {
            return;
        }
        long now = level.getGameTime();
        if (tracker.staggeredUntil > now) {
            return;
        }
        if (attacker != null) {
            ShibuyaRaid activeRun = ACTIVE_RAIDS.get(attacker.getUUID());
            if (activeRun != null && activeRun.boonBreaker > 0) {
                amount *= (1.0F + activeRun.boonBreaker * 0.35F);
            }
        }
        tracker.stagger = Math.min(100.0F, tracker.stagger + amount);
        if (tracker.stagger >= 100.0F) {
            tracker.stagger = 0.0F;
            tracker.staggeredUntil = now + 60L; // Choáng 3 giây
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 10, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 4, false, false));
            spawnShockwave(level, target.position().add(0, 1.2, 0), PARTICLE_MAHORAGA_GOLD, 0.5, 4.8, 6);
            sendVfx(level, GojoVfxRenderer.VFX_DAMAGE_POPUP, target.position().add(0, target.getBbHeight() + 0.9, 0),
                    Vec3.ZERO, 0.0F, 0.0F, 0xFFD84D, 4, 28);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.35F, 0.75F);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 1.3F);
            if (attacker != null) {
                addComboScore(attacker, 20);
                attacker.sendSystemMessage(Component.literal(
                        "§e§l✦ PHÁ GIÁP BOSS! §6" + tracker.type.displayName + " §echoáng 3s & nhận §c+50% DMG §e— Niệm Chú [V] xả Tử!"));
                syncHudToClient(attacker, FLASH_CHANT, 12);
            }
        }
    }

    /**
     * Gây sát thương Thuật Thức tích hợp Điểm Yếu Lục Nhãn, Bánh Xe Mahoraga, Stagger/Damage Cap, Combo Rank & Domain Clash.
     */
    private static void dealJujutsuDamage(ServerLevel level, LivingEntity target, @Nullable ServerPlayer attacker,
                                          float baseDamage, String damageType, boolean bypassAdaptation) {
        if (target == null || !target.isAlive()) {
            return;
        }
        if (target instanceof JjkEntities.JjkCharacterEntity jc && jc.isAlly()) {
            return;
        }
        float finalDmg = baseDamage;
        long now = level.getGameTime();
        if (VULNERABLE_UNTIL.getOrDefault(target.getUUID(), 0L) > now) {
            finalDmg *= 1.25F;
        }

        BossTracker tracker = ACTIVE_CURSES.get(target.getUUID());
        if (tracker != null) {
            tracker.lastDamageType = damageType;
            if (tracker.type == CurseType.MAHORAGA && !bypassAdaptation) {
                int hits = tracker.adaptationHits.getOrDefault(damageType, 0) + 1;
                tracker.adaptationHits.put(damageType, hits);
                int levelAdapt = Math.min(3, hits / 3);
                if (hits % 3 == 0 && levelAdapt <= 3) {
                    level.playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.4F, 0.72F);
                    spawnShockwave(level, target.position().add(0, 2.5, 0), PARTICLE_MAHORAGA_GOLD, 0.4, 3.2, 6);
                    if (attacker != null) {
                        attacker.sendSystemMessage(Component.literal(
                                "§6§l⚙ BÁNH XE MAHORAGA ĐÃ XOAY! §eKháng hệ §f" + damageType.toUpperCase()
                                        + " §elên §c" + Math.min(85, levelAdapt * 30) + "%§e! Kết liễu bằng §5Tử 200% §ehoặc §bThiên Nghịch Mâu§e!"));
                    }
                }
                float resist = Math.min(0.85F, levelAdapt * 0.30F);
                finalDmg *= (1.0F - resist);
            }
            if (tracker.type.isBoss) {
                boolean staggered = tracker.staggeredUntil > now;
                if (staggered) {
                    finalDmg *= 1.50F;
                }
                float cap = target.getMaxHealth() * (staggered ? 0.38F : 0.28F);
                finalDmg = Math.min(finalDmg, cap);
                float staggerGain = DMG_TYPE_PURPLE.equals(damageType) ? 36.0F
                        : (DMG_TYPE_RED.equals(damageType) ? 15.0F : 12.0F);
                addBossStagger(level, target, tracker, staggerGain, attacker);
            }
        }

        target.hurt(level.damageSources().magic(), Math.max(1.0F, finalDmg));

        // 3D Floating Anime Damage Number Popup!
        boolean isStag = tracker != null && tracker.staggeredUntil > now;
        int popColor = isStag ? 0xFFD84D : (DMG_TYPE_PURPLE.equals(damageType) ? 0xC084FC : (DMG_TYPE_RED.equals(damageType) ? 0xFF4D6A : 0x38E8FF));
        double jx = (RANDOM.nextDouble() - 0.5) * 0.9, jz = (RANDOM.nextDouble() - 0.5) * 0.9;
        sendVfx(level, GojoVfxRenderer.VFX_DAMAGE_POPUP,
                target.position().add(jx, target.getBbHeight() + 0.4, jz),
                Vec3.ZERO, Math.max(1.0F, finalDmg), 0.0F, popColor, isStag ? 1 : 0, 22);

        if (attacker != null) {
            addComboScore(attacker, DMG_TYPE_PURPLE.equals(damageType) ? 20 : 10);
            if (tracker != null && isSukunaType(tracker.type)) {
                pushDomainClash(attacker, DMG_TYPE_PURPLE.equals(damageType) ? 22 : 16, "Trúng Thuật Thức");
            }
        }
    }

    /**
     * Đồng bộ toàn bộ trạng thái Gojo v5.0 lên Client HUD.
     */
    private static void syncHudToClient(ServerPlayer player, int flashType, int flashTicks) {
        syncHudToClient(player, flashType, flashTicks, CUTSCENE_NONE, 0, 0.0F, 0.0F);
    }

    private static void syncHudToClient(ServerPlayer player, int flashType, int flashTicks,
                                        int cutsceneType, int cutsceneTicks) {
        syncHudToClient(player, flashType, flashTicks, cutsceneType, cutsceneTicks, 0.0F, 0.0F);
    }

    private static void syncHudToClient(ServerPlayer player, int flashType, int flashTicks,
                                        int cutsceneType, int cutsceneTicks,
                                        float cameraShake, float fovPulse) {
        try {
            UUID uuid = player.getUUID();
            ServerLevel level = player.serverLevel();
            long now = level.getGameTime();
            CompoundTag data = getSurvivalData(player);
            int grade = Math.max(1, data.getInt(NBT_GRADE));
            int xp = data.getInt(NBT_XP);
            int nextXp = (grade < 7) ? GRADE_XP_THRESHOLDS[grade + 1] : 1000;
            int limitlessMode = PLAYER_LIMITLESS_MODE.getOrDefault(uuid, 0);
            int domainMode = PLAYER_DOMAIN_MODE.getOrDefault(uuid, 0);
            int maxCe = getMaxCE(player);
            int fingers = getFingersEaten(player);

            String heldId = getSkillId(player.getMainHandItem());
            if (heldId.isEmpty() || ITEM_BLINDFOLD_ID.equals(heldId)) {
                heldId = getSkillId(player.getOffhandItem());
            }

            int flags = 0;
            if (INFINITY_ACTIVE.contains(uuid)) flags |= FLAG_INFINITY;
            if (isWearingBlindfold(player)) flags |= FLAG_SIX_EYES;
            if (ZONE_UNTIL_TICK.getOrDefault(uuid, 0L) > now) flags |= FLAG_ZONE;
            if (SIMPLE_DOMAIN_UNTIL.getOrDefault(uuid, 0L) > now) flags |= FLAG_SIMPLE_DOMAIN;
            if (ACTIVE_DOMAINS.containsKey(uuid)) flags |= FLAG_DOMAIN;
            if (!heldId.isEmpty() && !ITEM_BLINDFOLD_ID.equals(heldId)) flags |= FLAG_HOLDING_SKILL;
            if (HUD_HIDDEN_PLAYERS.contains(uuid)) flags |= FLAG_HUD_HIDDEN;
            if (FALLING_BLOSSOM_UNTIL.getOrDefault(uuid, 0L) > now) flags |= FLAG_FALLING_BLOSSOM;
            if (BINDING_VOW_UNTIL.getOrDefault(uuid, 0L) > now) flags |= FLAG_BINDING_VOW;
            if (isUnsealedEyes(player)) flags |= FLAG_UNSEALED_EYES;
            if (isHoldingMahoragaWheel(player)) flags |= FLAG_WHEEL_EQUIPPED;
            if (isInCtBurnout(player)) flags |= FLAG_CT_BURNOUT;
            if (HONORED_ONE_UNTIL.getOrDefault(uuid, 0L) > now) flags |= FLAG_HONORED_ONE;
            if (FLASH_DISABLED_PLAYERS.contains(uuid)) flags |= FLAG_NO_FLASH;
            if (ACTIVE_TELEKINESIS.containsKey(uuid)) flags |= FLAG_TELEKINESIS;
            int vesselForm = getVesselForm(player);
            boolean sukunaForm = (vesselForm == 1);
            boolean yutaForm = (vesselForm == 2);
            boolean tojiForm = (vesselForm == 3);
            if (sukunaForm) flags |= FLAG_SUKUNA_FORM;
            if (yutaForm) flags |= FLAG_YUTA_FORM;
            if (tojiForm) flags |= FLAG_TOJI_FORM;
            if (isHoldingRikaRing(player)) flags |= FLAG_RIKA_RING;
            if (JjkSurvivalQoL.VEIN_DISABLED.contains(uuid)) flags |= FLAG_VEIN_OFF;
            if (JjkSurvivalQoL.SMELT_DISABLED.contains(uuid)) flags |= FLAG_SMELT_OFF;
            if (JjkSurvivalQoL.MAGNET_DISABLED.contains(uuid)) flags |= FLAG_MAGNET_OFF;

            int clashScore = 0;
            BeamClashTask beamClash = ACTIVE_BEAM_CLASHES.get(uuid);
            if (beamClash != null) {
                flags |= FLAG_BEAM_CLASH;
                clashScore = Math.max(-100, Math.min(100, beamClash.score));
            } else {
                DomainInstance myDomain = ACTIVE_DOMAINS.get(uuid);
                if (myDomain != null && findRivalShrine(myDomain) != null) {
                    flags |= FLAG_DOMAIN_CLASH;
                    clashScore = Math.max(-100, Math.min(100, myDomain.clashAdvantage));
                }
            }

            String cdLookupId = SKILL_LIMITLESS.equals(heldId)
                    ? switch (Math.floorMod(limitlessMode, 5)) {
                        case 1 -> SKILL_BARRAGE;
                        case 2 -> SKILL_RED;
                        case 3 -> SKILL_PURPLE;
                        case 4 -> SKILL_DOMAIN;
                        default -> SKILL_BLUE;
                    }
                    : heldId;
            float cdRatio = 0.0F;
            float cdSeconds = 0.0F;
            if (!cdLookupId.isEmpty()) {
                Map<String, Long> cdMap = SKILL_COOLDOWNS.get(uuid);
                if (cdMap != null) {
                    long readyAt = cdMap.getOrDefault(cdLookupId, 0L);
                    if (readyAt > now) {
                        int total = Math.max(1, SKILL_COOLDOWN_TOTALS
                                .getOrDefault(uuid, Map.of()).getOrDefault(cdLookupId, 40));
                        long remain = readyAt - now;
                        cdRatio = Math.min(1.0F, remain / (float) total);
                        cdSeconds = remain / 20.0F;
                    }
                }
            }

            // Dùng cache TargetScanCache để tránh raycast spam mỗi lần đồng bộ HUD
            String targetName = "";
            float targetHpRatio = 0.0F;
            String targetInfo = "";
            int targetStagger = -2;
            TargetScanCache cache = CACHED_TARGET_SCAN.get(uuid);
            if (cache != null && now - cache.updatedTick <= 14L) {
                targetName = cache.name;
                targetHpRatio = cache.hpRatio;
                targetInfo = cache.info;
                targetStagger = cache.stagger;
            }

            int questMask = 0;
            if (data.getBoolean(QUEST_DOMAIN_CLASH)) questMask |= 1;
            if (data.getBoolean(QUEST_MAHORAGA_PURPLE)) questMask |= 1 << 1;
            if (data.getBoolean(QUEST_COMBO_HONORED)) questMask |= 1 << 2;
            if (data.getBoolean(QUEST_SHINJUKU)) questMask |= 1 << 3;
            if (data.getBoolean(QUEST_HEIAN_KING)) questMask |= 1 << 4;

            GojoHudSyncPacket packet = new GojoHudSyncPacket(
                    getCE(player), maxCe, xp, nextXp, grade, flags,
                    getSkillShortName(heldId, limitlessMode, vesselForm), cdRatio, cdSeconds,
                    (float) LAG_FIX.getEstimatedTps(), LAG_FIX.mode.ordinal(),
                    flashType, flashTicks,
                    getChantStacks(player), getBlackFlashChain(player),
                    PLAYER_HUD_POS.getOrDefault(uuid, DEFAULT_HUD_POS),
                    targetName, targetHpRatio, targetInfo, clashScore,
                    limitlessMode, getComboScore(player),
                    getCtBurnoutSeconds(player), domainMode, targetStagger, fingers,
                    cutsceneType, cutsceneTicks,
                    cameraShake, fovPulse, questMask,
                    data.getInt(NBT_STAT_BOSSES), data.getInt(NBT_STAT_BF),
                    data.getInt(NBT_STAT_PARRIES), data.getInt(NBT_STAT_CLASH_WINS),
                    data.getInt(NBT_STAT_MAX_COMBO), data.getInt(NBT_STORY_CLEARED),
                    data.getInt(NBT_ENDLESS_BEST),
                    JjkSurvivalQoL.packUpgradeMask(player)
            );
            NETWORK.send(PacketDistributor.PLAYER.with(() -> player), packet);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi syncHudToClient: " + e.getMessage());
        }
    }

    private static void giveIfMissing(ServerPlayer player, ItemStack item, String skillId) {
        if (ITEM_BLINDFOLD_ID.equals(skillId) && isWearingBlindfold(player)) {
            return;
        }
        if (!hasSkillInInventory(player, skillId)) {
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
        }
    }

    // ========================================================================
    // SỰ KIỆN ĐĂNG NHẬP, HỒI SINH & THỨC TỈNH 7 CẤP (HONORED ONE)
    // ========================================================================

    private static MutableComponent clickableBtn(String label, String command, String hover) {
        return Component.literal(label).withStyle(style -> style
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(hover))));
    }

    private static void sendMenu(ServerPlayer player) {
        syncHudToClient(player, FLASH_NONE, 0);
        NETWORK.send(PacketDistributor.PLAYER.with(() -> player), new GojoOpenScreenPacket(1, 0, 0));
    }

    private static void switchVesselForm(ServerPlayer player, int form) {
        int clamped = Math.max(0, Math.min(3, form));
        UUID uuid = player.getUUID();
        PLAYER_VESSEL_FORM.put(uuid, clamped);
        getSurvivalData(player).putInt(NBT_VESSEL_FORM, clamped);
        CT_BURNOUT_UNTIL.remove(uuid);
        ServerLevel level = player.serverLevel();
        boolean sukuna = (clamped == 1);
        boolean yuta = (clamped == 2);
        boolean toji = (clamped == 3);
        int col = toji ? 0x34D399 : (yuta ? 0xFF66B8 : (sukuna ? 0xFF1A34 : 0x2CE8FF));
        int core = toji ? 0xE2E8F0 : (yuta ? 0xFFD84D : 0xFFFFFF);
        sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.25, 0), Vec3.ZERO,
                0.6F, 7.5F, col, core, 18);
        sendVfx(level, GojoVfxRenderer.VFX_LIGHTNING, player.position().add(0, 1.0, 0), Vec3.ZERO,
                4.2F, 5.0F, col, core, 14);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                toji ? SoundEvents.PLAYER_ATTACK_CRIT : (yuta ? SoundEvents.EXPERIENCE_ORB_PICKUP : (sukuna ? SoundEvents.WITHER_SPAWN : SoundEvents.BEACON_ACTIVATE)),
                SoundSource.PLAYERS, 0.9F, toji ? 0.85F : (yuta ? 1.25F : (sukuna ? 1.15F : 1.45F)));
        sendTitle(player,
                toji ? "§a§l⚔ TOJI FUSHIGURO ⚔" : (yuta ? "§d§l♥ YUTA & RIKA ♥" : (sukuna ? "§c§l☠ RYOMEN SUKUNA ☠" : "§b§l✦ SATORU GOJO ✦")),
                toji ? "§7Thiên Dữ Chú Phược • Miễn Burnout • -50% CE • Phá Lãnh Địa!"
                        : (yuta ? "§eĐặc Cấp • Ngôn Linh • Rika • Băng Mỏng • Tình Yêu • Lãnh Địa"
                        : (sukuna ? "§4Vua Lời Nguyền • Giải • Bát • Nhện Cắt • Fuga • Ngự Trù Tử"
                        : "§9Kẻ Mạnh Nhất • Thương • Hách • Tử • Vô Lượng Không Xứ")),
                4, 38, 10);
        syncHudToClient(player, toji ? FLASH_RCT : (yuta ? FLASH_CHANT : (sukuna ? FLASH_VOW : FLASH_INFINITY)), 18,
                toji ? CUTSCENE_TOJI_HEAVEN : (yuta ? CUTSCENE_YUTA_DOMAIN : (sukuna ? CUTSCENE_SUKUNA_SHRINE : CUTSCENE_DOMAIN)), 32, 0.55F, 0.18F);
    }

    private static void handleMenuAction(ServerPlayer player, int action, int arg, String str) {
        try {
            switch (action) {
                case MENU_SWITCH_FORM -> switchVesselForm(player, arg);
                case MENU_START_STORY -> startStoryChapter(player, Math.max(1, Math.min(7, arg)));
                case MENU_START_ENDLESS -> startEndlessTower(player);
                case MENU_START_SHIBUYA -> startShibuyaRaid(player);
                case MENU_START_SHINJUKU -> startShinjukuRaid(player);
                case MENU_STOP_CHALLENGE -> stopActiveChallenge(player, true);
                case MENU_CHOOSE_BOON -> chooseEndlessBoon(player, arg);
                case MENU_SUMMON_BOSS -> {
                    CurseType type = parseCurseType(str == null ? "" : str.toLowerCase());
                    if (type != null) {
                        spawnCurse(player.serverLevel(), player, type, true);
                    }
                }
                case MENU_CYCLE_DOMAIN_MODE -> {
                    int nextMode = (PLAYER_DOMAIN_MODE.getOrDefault(player.getUUID(), 0) + 1) % 3;
                    PLAYER_DOMAIN_MODE.put(player.getUUID(), nextMode);
                    player.displayClientMessage(Component.literal("§d[Lãnh Địa] §f" + getDomainModeName(nextMode)), true);
                    syncHudToClient(player, FLASH_DOMAIN, 8);
                }
                case MENU_TOGGLE_FLASH -> {
                    UUID uuid = player.getUUID();
                    if (FLASH_DISABLED_PLAYERS.contains(uuid)) FLASH_DISABLED_PLAYERS.remove(uuid);
                    else FLASH_DISABLED_PLAYERS.add(uuid);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_TOGGLE_HUD_POS -> {
                    UUID uuid = player.getUUID();
                    PLAYER_HUD_POS.put(uuid, PLAYER_HUD_POS.getOrDefault(uuid, 0) == 1 ? 0 : 1);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_CYCLE_LAG_MODE -> {
                    LagFixEngine.Mode[] vals = LagFixEngine.Mode.values();
                    LAG_FIX.mode = vals[(LAG_FIX.mode.ordinal() + 1) % vals.length];
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_GIVE_KIT -> {
                    giveIfMissing(player, createGojoItem(SKILL_LIMITLESS), SKILL_LIMITLESS);
                    player.sendSystemMessage(Component.literal("§b[Gojo] §aĐã kiểm tra & cấp lại Chú Thuật Vô Hạn!"));
                }
                case MENU_WARP_MAP -> JjkMapBuilder.warpToMap(player, arg);
                case MENU_RETURN_HOME -> JjkMapBuilder.returnHome(player);
                case MENU_SPAWN_SHRINE_HERE -> JjkMapBuilder.spawnSurvivalCursedShrine(player.serverLevel(), player, true);
                case MENU_TOGGLE_VEIN -> {
                    UUID uid = player.getUUID();
                    if (!JjkSurvivalQoL.VEIN_DISABLED.remove(uid)) JjkSurvivalQoL.VEIN_DISABLED.add(uid);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_TOGGLE_AUTOSMELT -> {
                    UUID uid = player.getUUID();
                    if (!JjkSurvivalQoL.SMELT_DISABLED.remove(uid)) JjkSurvivalQoL.SMELT_DISABLED.add(uid);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_TOGGLE_MAGNET -> {
                    UUID uid = player.getUUID();
                    if (!JjkSurvivalQoL.MAGNET_DISABLED.remove(uid)) JjkSurvivalQoL.MAGNET_DISABLED.add(uid);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_TOGGLE_KEEPINV -> JjkSurvivalQoL.toggleKeepInventory(player);
                case MENU_REPAIR_HELD -> JjkSurvivalQoL.repairHeldAndArmor(player);
                case MENU_SPAWN_SUPPLY_DROP -> JjkSurvivalQoL.spawnSupplyDrop(player, true);
                case MENU_SCAN_ORES -> JjkSurvivalQoL.scanNearbyOres(player);
                case MENU_DAY_WEATHER -> JjkSurvivalQoL.castDayAndClearWeather(player);
                case MENU_WAYPOINT_SAVE -> JjkSurvivalQoL.saveWaypoint(player, arg);
                case MENU_WAYPOINT_WARP -> JjkSurvivalQoL.warpWaypoint(player, arg);
                case MENU_QUICK_FORGE -> JjkSurvivalQoL.quickForge(player, arg);
                case MENU_UPGRADE_TREE -> {
                    JjkSurvivalQoL.upgradeSkillTree(player, arg);
                    syncHudToClient(player, FLASH_NONE, 0);
                }
                case MENU_SUMMON_ALLY -> JjkSurvivalQoL.summonAlly(player, str);
                case MENU_QUICK_DUEL -> startQuickDuel(player);
                default -> { }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi handleMenuAction: " + e.getMessage());
        }
    }

    private static void startQuickDuel(ServerPlayer player) {
        int mapId = 1 + RANDOM.nextInt(10);
        JjkMapBuilder.warpToMap(player, mapId);
        ServerLevel arena = player.server.overworld();
        player.setHealth(player.getMaxHealth());
        setCE(player, getMaxCE(player));
        CT_BURNOUT_UNTIL.remove(player.getUUID());
        CurseType[] pool = {CurseType.SUKUNA, CurseType.TOJI, CurseType.MAHORAGA, CurseType.JOGO,
                CurseType.KENJAKU, CurseType.KASHIMO, CurseType.YUTA, CurseType.MAKI, CurseType.CHOSO, CurseType.URAUME};
        CurseType boss = pool[RANDOM.nextInt(pool.length)];
        spawnCurse(arena, player, boss, true);
        sendTitle(player, "§e§l⚡ ĐẤU NHANH! ⚡", "§fĐối thủ: " + boss.displayName + " §7(Map #" + mapId + ")", 4, 44, 10);
        arena.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.2F, 1.0F);
        syncHudToClient(player, FLASH_CLASH, 18, CUTSCENE_NONE, 0, 0.55F, 0.16F);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            CompoundTag data = getSurvivalData(player);
            PLAYER_VESSEL_FORM.put(player.getUUID(), data.getInt(NBT_VESSEL_FORM));
            if (!data.getBoolean(NBT_STARTER_GIVEN)) {
                data.putBoolean(NBT_STARTER_GIVEN, true);
                data.putInt(NBT_GRADE, 1);
                giveIfMissing(player, createGojoItem(SKILL_LIMITLESS), SKILL_LIMITLESS);

                sendTitle(player, "§d§lJJK v12.0 STUDIO REMASTER", "§fĐồ họa Anime Studio • Combo 3 Đòn • Thuấn Tránh • Đấu Nhanh [M]", 10, 58, 15);
                player.sendSystemMessage(Component.literal("§d§l[JJK v12.0] §fBấm §e[M] §fMenu • §eĐánh thường 3 nhịp §fCombo Chú Thuật • §e[X] §fThuấn Tránh Hoàn Hảo!"));
            }
            JjkSurvivalQoL.applyHealthUpgrade(player);
            setCE(player, getMaxCE(player));
            syncHudToClient(player, FLASH_INFINITY, 14);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onPlayerLogin: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            JjkSurvivalQoL.applyHealthUpgrade(player);
            syncHudToClient(player, FLASH_NONE, 0);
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
        if (event.getEntity() instanceof ServerPlayer sp
                && (INFINITY_ACTIVE.contains(uuid) || HONORED_ONE_UNTIL.getOrDefault(uuid, 0L) > 0L)) {
            setInfinityFlight(sp, false);
        }
        PLAYER_CE.remove(uuid);
        PLAYER_LIMITLESS_MODE.remove(uuid);
        PLAYER_DOMAIN_MODE.remove(uuid);
        INFINITY_ACTIVE.remove(uuid);
        HUD_HIDDEN_PLAYERS.remove(uuid);
        FLASH_DISABLED_PLAYERS.remove(uuid);
        PLAYER_HUD_POS.remove(uuid);
        SIMPLE_DOMAIN_UNTIL.remove(uuid);
        FALLING_BLOSSOM_UNTIL.remove(uuid);
        BINDING_VOW_UNTIL.remove(uuid);
        INFINITY_DISABLED_UNTIL.remove(uuid);
        CT_BURNOUT_UNTIL.remove(uuid);
        HONORED_ONE_UNTIL.remove(uuid);
        GRAVITY_LOCK_UNTIL.remove(uuid);
        PARRY_WINDOW_UNTIL.remove(uuid);
        PARRY_COOLDOWN_UNTIL.remove(uuid);
        ZONE_UNTIL_TICK.remove(uuid);
        CHANT_STACKS.remove(uuid);
        CHANT_EXPIRE_TICK.remove(uuid);
        BLACK_FLASH_CHAIN.remove(uuid);
        BLACK_FLASH_CHAIN_UNTIL.remove(uuid);
        PLAYER_COMBO_SCORE.remove(uuid);
        PLAYER_COMBO_UNTIL.remove(uuid);
        PLAYER_WHEEL_ADAPT.remove(uuid);
        PLAYER_WHEEL_EXPIRE.remove(uuid);
        SKILL_COOLDOWNS.remove(uuid);
        SKILL_COOLDOWN_TOTALS.remove(uuid);
        ACTIVE_TELEKINESIS.remove(uuid);
        CACHED_TARGET_SCAN.remove(uuid);
        closeDomainInstant(uuid);
        ShibuyaRaid raid = ACTIVE_RAIDS.remove(uuid);
        if (raid != null) {
            raid.bar.removeAllPlayers();
        }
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
        ACTIVE_BOSS_SHRINES.clear();
        for (BossTracker tracker : ACTIVE_CURSES.values()) {
            if (tracker.bossBar != null) {
                tracker.bossBar.removeAllPlayers();
            }
        }
        for (ShibuyaRaid raid : ACTIVE_RAIDS.values()) {
            raid.bar.removeAllPlayers();
        }
        ACTIVE_RAIDS.clear();
        ACTIVE_CURSES.clear();
        ACTIVE_ORBS.clear();
        ACTIVE_SHOCKWAVES.clear();
        ACTIVE_BARRAGES.clear();
        ACTIVE_TELEKINESIS.clear();
        ACTIVE_HITSTOPS.clear();
        ACTIVE_TELEGRAPHS.clear();
        WALL_CRUSH_COOLDOWN.clear();
        CACHED_TARGET_SCAN.clear();
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        try {
            if (event.getEntity() instanceof ServerPlayer dyingPlayer) {
                long now = dyingPlayer.serverLevel().getGameTime();
                long cd = RCT_AUTO_REVIVE_COOLDOWN.getOrDefault(dyingPlayer.getUUID(), 0L);
                boolean hasRct = hasSkillInInventory(dyingPlayer, SKILL_RCT) || getSorcererGrade(dyingPlayer) >= 3;

                if (hasRct && now >= cd && getCE(dyingPlayer) >= 60) {
                    event.setCanceled(true);
                    setCE(dyingPlayer, getCE(dyingPlayer) - 60);
                    RCT_AUTO_REVIVE_COOLDOWN.put(dyingPlayer.getUUID(), now + 1100L);

                    dyingPlayer.setHealth(Math.max(12.0F, dyingPlayer.getMaxHealth() * 0.78F));
                    dyingPlayer.removeAllEffects();
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 3));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 220, 2));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 110, 2));
                    dyingPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 220, 0));

                    // Thức tỉnh "Thiên Thượng Thiên Hạ" (Honored One Awakening) trong 15s!
                    HONORED_ONE_UNTIL.put(dyingPlayer.getUUID(), now + 300L);
                    setInfinityFlight(dyingPlayer, true);
                    dyingPlayer.setDeltaMovement(0, 0.45, 0);
                    dyingPlayer.hurtMarked = true;

                    ServerLevel level = dyingPlayer.serverLevel();
                    spawnShockwave(level, dyingPlayer.position().add(0, 1.0, 0), PARTICLE_RCT, 0.8, 5.5, 8);
                    spawnShockwave(level, dyingPlayer.position().add(0, 1.6, 0), PARTICLE_MAHORAGA_GOLD, 0.4, 4.2, 7);
                    spawnParticleSafe(level, ParticleTypes.TOTEM_OF_UNDYING, dyingPlayer.getX(), dyingPlayer.getY() + 1.0, dyingPlayer.getZ(), 14, 0.5, 0.8, 0.5, 0.2);
                    level.playSound(null, dyingPlayer.getX(), dyingPlayer.getY(), dyingPlayer.getZ(),
                            SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.1F);

                    syncHudToClient(dyingPlayer, FLASH_RCT, 24, CUTSCENE_HONORED_ONE, 50);
                    sendTitle(dyingPlayer, "§6§l✦ HONORED ONE AWAKENING ✦", "§b\"Thiên thượng thiên hạ, duy ngã độc tôn!\" (15s -50% hồi chiêu)", 5, 48, 15);
                    return;
                }
            }

            LivingEntity dead = event.getEntity();
            ACTIVE_BOSS_SHRINES.remove(dead.getUUID());
            VULNERABLE_UNTIL.remove(dead.getUUID());
            WALL_CRUSH_COOLDOWN.remove(dead.getUUID());
            BossTracker tracker = ACTIVE_CURSES.remove(dead.getUUID());
            if (tracker != null) {
                if (tracker.bossBar != null) {
                    tracker.bossBar.removeAllPlayers();
                }
                if (dead.level() instanceof ServerLevel sl) {
                    sendVfx(sl, GojoVfxRenderer.VFX_RING, dead.position().add(0, 0.3, 0), Vec3.ZERO,
                            0.6F, tracker.type.isBoss ? 7.0F : 3.6F, 0xA83BFF, 0xFFFFFF, 16);
                    dropCurseLoot(sl, dead, tracker.type);
                    // Đặc tính quái mới khi chết
                    if (tracker.type == CurseType.TRANSFIGURED_HUMAN) {
                        sendVfx(sl, GojoVfxRenderer.VFX_SPHERE, dead.position().add(0, 1.0, 0), Vec3.ZERO, 0.5F, 3.2F, 0xB830FF, 0xFFFFFF, 12);
                        AABB burst = dead.getBoundingBox().inflate(3.5);
                        for (ServerPlayer sp : sl.getEntitiesOfClass(ServerPlayer.class, burst, p -> !p.isCreative() && !p.isSpectator())) {
                            sp.hurt(sl.damageSources().magic(), 6.0F);
                        }
                    } else if (tracker.type == CurseType.CURSED_WOMB && event.getSource().getEntity() instanceof ServerPlayer killerPlayer) {
                        spawnCurse(sl, killerPlayer, CurseType.FLY_HEAD, false);
                        spawnCurse(sl, killerPlayer, CurseType.FLY_HEAD, false);
                    }
                }
                if (event.getSource().getEntity() instanceof ServerPlayer killer) {
                    addSurvivalMasteryXp(killer, tracker.type.xpReward);
                    addComboScore(killer, tracker.type.isBoss ? 50 : 18);
                    if (hasFullSukunaArmor(killer)) {
                        killer.heal(3.0F);
                    }
                    if (tracker.type.isBoss) {
                        addStat(killer, NBT_STAT_BOSSES, 1);
                        if (tracker.type == CurseType.MAHORAGA && DMG_TYPE_PURPLE.equals(tracker.lastDamageType)) {
                            completeQuest(killer, QUEST_MAHORAGA_PURPLE, "Hạ Mahoraga bằng Hư Thức Tử", 250, 1, 1);
                        }
                        if (tracker.type == CurseType.SUKUNA_HEIAN) {
                            completeQuest(killer, QUEST_HEIAN_KING, "Đánh bại Sukuna Heian Era", 400, 0, 2);
                        }
                        sendTitle(killer, "§6§l✦ THANH TẨY ĐẶC CẤP ✦", "§eĐã tiêu diệt " + tracker.type.displayName + " §a(+" + tracker.type.xpReward + " XP)", 5, 45, 15);
                    }
                }
                return;
            }

            if (event.getSource().getEntity() instanceof ServerPlayer killer && dead instanceof Monster monster) {
                int xpGain = monster.getMaxHealth() >= 50.0F ? 45 : 15;
                addSurvivalMasteryXp(killer, xpGain);
                addComboScore(killer, 12);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingDeath: " + e.getMessage());
        }
    }

    static void addSurvivalMasteryXp(ServerPlayer player, int amount) {
        CompoundTag data = getSurvivalData(player);
        int newXp = data.getInt(NBT_XP) + amount;
        int grade = Math.max(1, data.getInt(NBT_GRADE));
        data.putInt(NBT_XP, newXp);

        int newGrade = grade;
        if (newXp >= 50 && newGrade < 2) {
            newGrade = 2;
            giveIfMissing(player, createGojoBlindfold(), ITEM_BLINDFOLD_ID);
            announceAwakening(player, newGrade, "§bBịt Mắt Satoru Gojo 3D");
        }
        if (newXp >= 130 && newGrade < 3) {
            newGrade = 3;
            giveIfMissing(player, createGojoItem(SKILL_SIMPLE_DOMAIN), SKILL_SIMPLE_DOMAIN);
            announceAwakening(player, newGrade, "§fPhản Chuyển [C] §fvà §bGiản Dị Lãnh Địa");
        }
        if (newXp >= 240 && newGrade < 4) {
            newGrade = 4;
            giveIfMissing(player, createGojoItem(SKILL_FALLING_BLOSSOM), SKILL_FALLING_BLOSSOM);
            announceAwakening(player, newGrade, "§cHách (Red) §fvà §dLạc Hoa Chi Tình");
        }
        if (newXp >= 400 && newGrade < 5) {
            newGrade = 5;
            giveIfMissing(player, createGojoItem(SKILL_BINDING_VOW), SKILL_BINDING_VOW);
            announceAwakening(player, newGrade, "§5Hư Thức: Tử 200% §fvà §4Thệ Ước Ràng Buộc");
        }
        if (newXp >= 650 && newGrade < 6) {
            newGrade = 6;
            giveIfMissing(player, createGojoItem(SKILL_DOMAIN), SKILL_DOMAIN);
            giveIfMissing(player, createGojoItem(SKILL_PRISON_REALM), SKILL_PRISON_REALM);
            announceAwakening(player, newGrade, "§dVô Lượng Không Xứ §fvà §5Ngục Môn Cương");
        }
        if (newXp >= 1000 && newGrade < 7) {
            newGrade = 7;
            announceAwakening(player, newGrade, "§bAuto-Infinity Tự Động & Đỉnh Cao Honored One");
        }

        if (newGrade != grade) {
            data.putInt(NBT_GRADE, newGrade);
        }
        syncHudToClient(player, FLASH_NONE, 0);
    }

    private static void announceAwakening(ServerPlayer player, int grade, String rewardText) {
        sendTitle(player, "§6§l✦ THỨC TỈNH CHÚ THUẬT ✦", getColoredGradeTitle(grade) + " §7▸ " + rewardText, 8, 52, 15);
        player.sendSystemMessage(Component.literal("§6§l✦ THỨC TỈNH! §fCấp bậc: " + getColoredGradeTitle(grade) + " §7| Lĩnh ngộ: " + rewardText));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.95F, 1.1F);
        spawnShockwave(player.serverLevel(), player.position().add(0, 1.0, 0), PARTICLE_INFINITY, 0.5, 4.6, 8);
        syncHudToClient(player, FLASH_INFINITY, 20);
    }

    // ========================================================================
    // RÈN SINH TỒN TRÊN BÀN CHẾ TẠO (SHIFT + CHUỘT PHẢI)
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
                forged = createGojoItem(SKILL_CURSED_CHEST);
                costCount = 2;
            } else if (held.is(Items.NETHER_STAR) && held.getCount() >= 1) {
                forged = createGojoItem(SKILL_LIMITLESS);
                costCount = 1;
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
            } else if (held.is(Items.QUARTZ) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_FALLING_BLOSSOM);
                costCount = 4;
            } else if (held.is(Items.GOLD_INGOT) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_RCT);
                costCount = 4;
            } else if (held.is(Items.PAPER) && held.getCount() >= 3) {
                forged = createGojoItem(SKILL_CHANT);
                costCount = 3;
            } else if (held.is(Items.SPIDER_EYE) && held.getCount() >= 2) {
                forged = createGojoItem(SKILL_BINDING_VOW);
                costCount = 2;
            } else if (held.is(Items.CRYING_OBSIDIAN) && held.getCount() >= 4) {
                forged = createGojoItem(SKILL_PRISON_REALM);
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
    // KÍCH HOẠT THUẬT THỨC (CHUỘT PHẢI HOẶC PHÍM TẮT R / V / C / G / X)
    // ========================================================================

    private static void handleKeyAction(ServerPlayer player, int action, boolean shift) {
        try {
            boolean survival = !player.isCreative();
            int grade = getSorcererGrade(player);
            switch (action) {
                case KEY_ACTION_INFINITY -> {
                    // Sinh tồn đơn giản: Vô Hạ Hạn mở khóa ngay từ Cấp 1!
                    toggleInfinity(player);
                }
                case KEY_ACTION_CHANT -> {
                    if (pushBeamClash(player, 15)) {
                        return;
                    }
                    if (survival && !hasSkillInInventory(player, SKILL_CHANT) && grade < 4) {
                        denyKeybind(player, "Niệm Chú 200% (Cần cuộn Niệm Chú hoặc Cấp 4 / Cấp 1 Chú Thuật)");
                        return;
                    }
                    castChantStack(player);
                }
                case KEY_ACTION_RCT -> {
                    if (survival && !hasSkillInInventory(player, SKILL_RCT) && grade < 3) {
                        denyKeybind(player, "Phản Chuyển RCT (Cần bình RCT hoặc Cấp 3 / Cấp 2 Chú Thuật)");
                        return;
                    }
                    castReverseCursedTechnique(player, shift);
                }
                case KEY_ACTION_CYCLE_LIMITLESS -> {
                    String heldId = getSkillId(player.getMainHandItem());
                    int cur = Math.floorMod(PLAYER_LIMITLESS_MODE.getOrDefault(player.getUUID(), 0), 5);
                    if (SKILL_DOMAIN.equals(heldId) || (SKILL_LIMITLESS.equals(heldId) && cur == 4 && shift)) {
                        int nextMode = (PLAYER_DOMAIN_MODE.getOrDefault(player.getUUID(), 0) + 1) % 3;
                        PLAYER_DOMAIN_MODE.put(player.getUUID(), nextMode);
                        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.0F + nextMode * 0.25F);
                        player.displayClientMessage(Component.literal("§d[Lãnh Địa] §fChế độ: " + getDomainModeName(nextMode)), true);
                        syncHudToClient(player, FLASH_DOMAIN, 6);
                        return;
                    }
                    if (survival && !hasSkillInInventory(player, SKILL_LIMITLESS)) {
                        denyKeybind(player, "Đổi chế độ (Cần Chú Thuật Vô Hạn hoặc cầm Ấn Lãnh Địa)");
                        return;
                    }
                    int next = cur;
                    for (int step = 1; step <= 5; step++) {
                        int cand = (cur + step) % 5;
                        boolean unlocked = !survival
                                || cand == 0
                                || (cand == 1 && (grade >= 2 || hasSkillInInventory(player, SKILL_BARRAGE)))
                                || (cand == 2 && (grade >= 4 || hasSkillInInventory(player, SKILL_RED)))
                                || (cand == 3 && (grade >= 5 || hasSkillInInventory(player, SKILL_PURPLE)))
                                || (cand == 4 && (grade >= 6 || hasSkillInInventory(player, SKILL_DOMAIN)));
                        if (unlocked) {
                            next = cand;
                            break;
                        }
                    }
                    PLAYER_LIMITLESS_MODE.put(player.getUUID(), next);
                    int vf = getVesselForm(player);
                    String prefix = vf == 3 ? "§a[Thiên Dữ] §fĐã chọn: " : (vf == 2 ? "§d[Yuta & Rika] §fĐã chọn: " : (vf == 1 ? "§c[Ngự Trù Tử] §fĐã chọn: " : "§b[Chú Thuật Vô Hạn] §fĐã chọn: "));
                    player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.05F + next * 0.16F);
                    player.displayClientMessage(Component.literal(prefix + getLimitlessModeName(next, vf)), true);
                    int fType = vf == 3 ? FLASH_RCT : (vf == 2 ? FLASH_CHANT : (vf == 1 ? FLASH_RED : switch (next) { case 1 -> FLASH_BLACK_FLASH; case 2 -> FLASH_RED; case 3 -> FLASH_PURPLE; case 4 -> FLASH_DOMAIN; default -> FLASH_BLUE; }));
                    syncHudToClient(player, fType, 6);
                }
                case KEY_ACTION_BLINK -> {
                    // Tốc Biến Lục Nhãn mở khóa ngay từ Cấp 1 (tầm 20b -> 26b ở Cấp 2 / Bịt Mắt)!
                    useSixEyes(player, shift);
                }
                default -> { }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi handleKeyAction: " + e.getMessage());
        }
    }

    private static void denyKeybind(ServerPlayer player, String reason) {
        player.displayClientMessage(Component.literal("§c[!] Chưa mở khóa: " + reason), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.7F, 1.1F);
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof JjkCursedWeaponItem cw) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer sp) {
                useCursedWeaponSkill(sp, cw.weaponId);
            }
            return;
        }
        String skillId = getSkillId(stack);
        if (skillId.isEmpty() || ITEM_BLINDFOLD_ID.equals(skillId) || "mahoraga_wheel".equals(skillId)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        try {
            switch (skillId) {
                case SKILL_LIMITLESS -> {
                    if (pushBeamClash(player, 14)) {
                        return;
                    }
                    int mode = Math.floorMod(PLAYER_LIMITLESS_MODE.getOrDefault(player.getUUID(), 0), 5);
                    int vf = getVesselForm(player);
                    if (vf == 3) {
                        switch (mode) {
                            case 1 -> castTojiChainWhip(player);
                            case 2 -> castTojiPlayfulSlam(player);
                            case 3 -> castTojiPhantomBlitz(player);
                            case 4 -> castTojiHeavenBreaker(player);
                            default -> castTojiSpearThrust(player);
                        }
                    } else if (vf == 2) {
                        switch (mode) {
                            case 1 -> castYutaRikaRush(player);
                            case 2 -> castYutaThinIceBreaker(player);
                            case 3 -> castYutaLoveBeam(player);
                            case 4 -> castYutaDomain(player);
                            default -> castYutaCursedSpeech(player);
                        }
                    } else if (vf == 1) {
                        switch (mode) {
                            case 1 -> castSukunaCleave(player);
                            case 2 -> castSukunaSpiderweb(player);
                            case 3 -> castSukunaFuga(player);
                            case 4 -> castMalevolentShrinePlayer(player);
                            default -> castSukunaDismantle(player);
                        }
                    } else {
                        switch (mode) {
                            case 1 -> castBlueBarrage(player);
                            case 2 -> castReversalRed(player);
                            case 3 -> castHollowPurple(player);
                            case 4 -> castUnlimitedVoid(player);
                            default -> castLapseBlue(player);
                        }
                    }
                }
                case SKILL_INFINITY -> toggleInfinity(player);
                case SKILL_SIX_EYES -> useSixEyes(player, player.isShiftKeyDown());
                case SKILL_BLUE -> castLapseBlue(player);
                case SKILL_RED -> castReversalRed(player);
                case SKILL_PURPLE -> castHollowPurple(player);
                case SKILL_BARRAGE -> castBlueBarrage(player);
                case SKILL_SIMPLE_DOMAIN -> castSimpleDomain(player);
                case SKILL_FALLING_BLOSSOM -> castFallingBlossom(player);
                case SKILL_RCT -> castReverseCursedTechnique(player, player.isShiftKeyDown());
                case SKILL_CHANT -> castChantStack(player);
                case SKILL_BINDING_VOW -> castBindingVow(player);
                case SKILL_PRISON_REALM -> castPrisonRealm(player, stack);
                case SKILL_DOMAIN -> castUnlimitedVoid(player);
                case SKILL_SUKUNA_FINGER -> consumeSukunaFinger(player, stack);
                case SKILL_CURSED_CHEST -> openCursedChest(player, stack);
                case SKILL_CURSED_ELIXIR -> useCursedElixir(player, stack);
                default -> { }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi khi thi triển " + skillId + ": " + e.getMessage());
        }
    }

    private static void useCursedElixir(ServerPlayer player, ItemStack stack) {
        if (!player.isCreative()) stack.shrink(1);
        ServerLevel level = player.serverLevel();
        player.setHealth(player.getMaxHealth());
        setCE(player, getMaxCE(player));
        CT_BURNOUT_UNTIL.remove(player.getUUID());
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 900, 1, false, false));
        sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.3, 0), Vec3.ZERO, 0.5F, 5.2F, 0x38BDF8, 0xFFD84D, 18);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.15F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.65F);
        player.displayClientMessage(Component.literal("§b✦ Thánh Thủy! §aHồi 100% Máu & CE • Xóa Burnout • Hấp Thụ II 45s!"), true);
        syncHudToClient(player, FLASH_RCT, 16);
    }

    private static void openCursedChest(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        int fingers = 1 + RANDOM.nextInt(2);
        ItemStack fingerStack = new ItemStack(REG_SUKUNA_FINGER.get(), fingers);
        if (!player.getInventory().add(fingerStack)) player.drop(fingerStack, false);

        int roll = RANDOM.nextInt(5);
        String rewardLabel;
        switch (roll) {
            case 0 -> {
                giveIfMissing(player, new ItemStack(REG_INVERTED_SPEAR.get()), "inverted_spear_of_heaven");
                rewardLabel = "§bThiên Nghịch Mâu";
            }
            case 1 -> {
                giveIfMissing(player, new ItemStack(REG_MAHORAGA_WHEEL.get()), "mahoraga_wheel");
                rewardLabel = "§6Bánh Xe Thích Nghi Mahoraga";
            }
            case 2 -> {
                giveIfMissing(player, createGojoItem(SKILL_PRISON_REALM), SKILL_PRISON_REALM);
                rewardLabel = "§5Ngục Môn Cương";
            }
            case 3 -> {
                ItemStack gap = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1);
                if (!player.getInventory().add(gap)) player.drop(gap, false);
                rewardLabel = "§eTáo Vàng Phù Phép";
            }
            default -> {
                addSurvivalMasteryXp(player, 200);
                rewardLabel = "§aTinh Hoa +200 XP Chú Thuật";
            }
        }
        spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_MAHORAGA_GOLD, 0.5, 4.5, 6);
        spawnShockwave(level, player.position().add(0, 1.3, 0), PARTICLE_PURPLE, 0.3, 3.6, 5);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.1F, 1.15F);
        syncHudToClient(player, FLASH_PURPLE, 14);
        player.sendSystemMessage(Component.literal("§6§l[Rương Đặc Cấp] §fNhận §c" + fingers + "x Ngón Tay Sukuna §fvà " + rewardLabel + "§f!"));
    }

    private static void consumeSukunaFinger(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        CompoundTag data = getSurvivalData(player);
        int prev = Math.max(0, Math.min(20, data.getInt(NBT_FINGERS_EATEN)));
        int next = Math.min(20, prev + 1);
        data.putInt(NBT_FINGERS_EATEN, next);
        int maxCe = getMaxCE(player);
        setCE(player, maxCe);
        addSurvivalMasteryXp(player, 120);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 2));
        spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_SUKUNA, 0.6, 5.2, 7);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 1.0F, 0.75F);
        player.sendSystemMessage(Component.literal(String.format(
                "§4§l[Ngón Tay Sukuna %d/20] §f+120 XP & Max CE tăng vĩnh viễn lên §b%d CE§f!", next, maxCe)));

        if (prev < 20 && next == 20) {
            spawnCurse(level, player, CurseType.SUKUNA_HEIAN, true);
            syncHudToClient(player, FLASH_VOW, 26, CUTSCENE_HEIAN, 68);
            sendTitle(player, "§4§l☠ 20/20 NGÓN TAY: HEIAN ERA ☠", "§cRyomen Sukuna (4 Tay) Đã Giáng Lâm!", 5, 62, 16);
        } else {
            syncHudToClient(player, FLASH_VOW, 18);
            if (RANDOM.nextDouble() < 0.25) {
                spawnCurse(level, player, CurseType.SUKUNA, true);
                player.sendSystemMessage(Component.literal("§4§l⚠ VUA LỜI NGUYỀN RYOMEN SUKUNA ĐÃ ĐÁNH THỨC!"));
            }
        }
    }

    private static void toggleInfinity(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Vô Hạ Hạn")) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (INFINITY_DISABLED_UNTIL.getOrDefault(player.getUUID(), 0L) > now) {
            player.displayClientMessage(Component.literal("§c[Vô Hạ Hạn] Kết giới đang bị Thiên Nghịch Mâu phong ấn tạm thời!"), true);
            return;
        }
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
            if (!consumeCE(player, 10, isTojiForm(player) ? "Thiên Dữ Phản Xạ" : (isYutaForm(player) ? "Kết Giới Rika" : (isSukunaForm(player) ? "Chú Giáp" : "Vô Hạ Hạn")))) {
                return;
            }
            INFINITY_ACTIVE.add(uuid);
            setInfinityFlight(player, true);
            int vfInf = getVesselForm(player);
            boolean sukuna = (vfInf == 1);
            boolean yuta = (vfInf == 2);
            boolean toji = (vfInf == 3);
            sendTitle(player,
                    toji ? "§a§l⚔ THIÊN DỮ PHẢN XẠ ⚔" : (yuta ? "§d§l♥ KẾT GIỚI RIKA ♥" : (sukuna ? "§c§l☠ CHÚ GIÁP HUYẾT TRẢM ☠" : "§b§l✦ VÔ HẠ HẠN ✦")),
                    toji ? "§7Tốc Độ & Cảm Giác Siêu Nhân • Phản Đạn"
                            : (yuta ? "§eNữ Hoàng Lời Nguyền Bảo Hộ • Phản Đạn"
                            : (sukuna ? "§4Phản Đạn & Hào Quang Vua Lời Nguyền" : "§fBất Khả Xâm Phạm • Shift Ép Nát & Phản Đạn x2")),
                    4, 34, 10);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    sukuna ? SoundEvents.WITHER_AMBIENT : SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.85F, toji ? 1.25F : (yuta ? 1.75F : (sukuna ? 1.4F : 1.6F)));
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, toji ? 1.15F : (yuta ? 1.65F : (sukuna ? 0.85F : 1.4F)));
            spawnShockwave(player.serverLevel(), player.position().add(0, 1.0, 0), sukuna ? PARTICLE_SUKUNA : PARTICLE_INFINITY, 0.6, 4.2, 7);
            syncHudToClient(player, toji ? FLASH_RCT : (yuta ? FLASH_CHANT : (sukuna ? FLASH_VOW : FLASH_INFINITY)), 16, CUTSCENE_NONE, 0, 0.25F, 0.0F);
        }
    }

    private static void useSixEyes(ServerPlayer player, boolean shift) {
        if (blockIfCtBurnout(player, "Lục Nhãn")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (shift) {
            if (!checkCooldown(player, SKILL_SIX_EYES, 50) || !consumeCE(player, 15, "Quét Lục Nhãn")) {
                return;
            }
            AABB area = player.getBoundingBox().inflate(42.0);
            List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
            long vulnUntil = level.getGameTime() + 160L;
            for (LivingEntity mob : mobs) {
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 180, 0, false, false));
                VULNERABLE_UNTIL.put(mob.getUUID(), vulnUntil);
            }
            spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_INFINITY, 1.0, 11.0, 10);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1F, 1.45F);
            player.sendSystemMessage(Component.literal("§3👁 Lục Nhãn phát hiện & gắn ấn Điểm Yếu (+25% DMG) lên §b" + mobs.size() + " §3mục tiêu!"));
            syncHudToClient(player, FLASH_INFINITY, 12);
            return;
        }

        if (!checkCooldown(player, SKILL_SIX_EYES, 26) || !consumeCE(player, 18, "Tốc Biến")) {
            return;
        }
        LivingEntity lockTarget = findTargetInSight(level, player, 26.0);
        Vec3 dest;
        if (lockTarget != null) {
            Vec3 behind = lockTarget.position().subtract(lockTarget.getLookAngle().normalize().scale(2.1));
            dest = new Vec3(behind.x, lockTarget.getY() + 0.1, behind.z);
        } else {
            Vec3 start = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();
            Vec3 end = start.add(look.scale(26.0));
            BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            dest = (hit.getType() == HitResult.Type.BLOCK)
                    ? hit.getLocation().subtract(look.scale(1.1))
                    : end;
        }

        int vfBlink = getVesselForm(player);
        boolean sukunaBlink = (vfBlink == 1);
        boolean yutaBlink = (vfBlink == 2);
        boolean tojiBlink = (vfBlink == 3);
        int blinkCol = tojiBlink ? 0x34D399 : (yutaBlink ? 0xFF66B8 : (sukunaBlink ? 0xFF1A34 : 0x22E6FF));
        drawParticleBeam(level, sukunaBlink ? PARTICLE_SUKUNA : PARTICLE_INFINITY, player.position().add(0, 1.0, 0), dest.add(0, 1.0, 0), 6);
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, player.position().add(0, 1.0, 0), dest.add(0, 1.0, 0),
                0.28F, 0.28F, blinkCol, tojiBlink ? 0xE2E8F0 : (yutaBlink ? 0xFFD84D : 0xFFFFFF), 10);
        sendVfx(level, GojoVfxRenderer.VFX_RING, dest.add(0, 0.2, 0), Vec3.ZERO,
                0.4F, 3.2F, blinkCol, tojiBlink ? 0xE2E8F0 : (yutaBlink ? 0xFFD84D : 0xFFFFFF), 12);
        // Check Perfect Dodge against any nearby charging Boss!
        boolean perfectDodge = false;
        for (LivingEntity b : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10.0), e -> e != player && e.isAlive())) {
            BossTracker bt = ACTIVE_CURSES.get(b.getUUID());
            if (bt != null && bt.charging) {
                perfectDodge = true;
                break;
            }
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        if (perfectDodge) {
            setCE(player, Math.min(getMaxCE(player), getCE(player) + 60));
            SKILL_COOLDOWNS.remove(player.getUUID());
            sendVfx(level, GojoVfxRenderer.VFX_DAMAGE_POPUP, dest.add(0, 2.3, 0), Vec3.ZERO, 0.0F, 0.0F, 0x2CE8FF, 3, 28);
            level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.65F);
            sendTitle(player, "§b§l★ THUẤN TRÁNH HOÀN HẢO! ★", "§e+60 CE & Xóa sạch Hồi Chiêu!", 2, 28, 8);
        }
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, tojiBlink ? 1.25F : (yutaBlink ? 1.45F : (sukunaBlink ? 0.9F : 1.6F)));
        syncHudToClient(player, tojiBlink ? FLASH_RCT : (yutaBlink ? FLASH_CHANT : (sukunaBlink ? FLASH_RED : FLASH_INFINITY)), 8, CUTSCENE_NONE, 0, 0.22F, 0.24F);
    }

    // ========================================================================
    // RYOMEN SUKUNA PLAYABLE VESSEL MOVESET (5 CHIÊU 3D OPENGL)
    // ========================================================================

    private static void useCursedWeaponSkill(ServerPlayer player, String weaponId) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        switch (weaponId) {
            case "playful_cloud" -> {
                if (!checkCooldown(player, "cw_cloud", 65) || !consumeCE(player, 20, "Du Vân")) return;
                sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.9, 0), Vec3.ZERO, 0.8F, 6.8F, 0xE6192E, 0xFFD84D, 16);
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, player.position().add(0, 1.1, 0), new Vec3(player.getYRot() * 0.01745F, 0.0, 0), 3.0F, 5.8F, 0xFF2842, 0xFFE680, 14);
                AABB area = player.getBoundingBox().inflate(6.0, 2.5, 6.0);
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                    dealJujutsuDamage(level, t, player, 28.0F, DMG_TYPE_MELEE, false);
                    BossTracker bt = ACTIVE_CURSES.get(t.getUUID());
                    if (bt != null) addBossStagger(level, t, bt, 45.0F, player);
                    Vec3 kb = t.position().subtract(player.position()).normalize();
                    t.setDeltaMovement(kb.x * 1.9, 0.65, kb.z * 1.9);
                    t.hurtMarked = true;
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.1F, 1.1F);
                syncHudToClient(player, FLASH_RED, 10, CUTSCENE_NONE, 0, 0.52F, 0.10F);
            }
            case "split_soul_katana" -> {
                if (!checkCooldown(player, "cw_ssk", 56) || !consumeCE(player, 22, "Thích Hồn Đao")) return;
                Vec3 dest = eye.add(look.scale(10.0));
                BlockHitResult hit = level.clip(new ClipContext(eye, dest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                if (hit.getType() == HitResult.Type.BLOCK) dest = hit.getLocation().subtract(look.scale(0.8));
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, player.position().add(0, 1.0, 0), dest, 0.35F, 0.35F, 0xA83BFF, 0xFFFFFF, 12);
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, dest, new Vec3(Math.atan2(look.z, look.x), 0.35, 0), 2.2F, 5.2F, 0xC084FC, 0xFFFFFF, 14);
                AABB area = new AABB(player.position(), dest).inflate(2.5);
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                    t.hurt(level.damageSources().magic(), 30.0F);
                    addComboScore(player, 18);
                }
                player.teleportTo(dest.x, dest.y, dest.z);
                player.fallDistance = 0.0F;
                level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 1.55F);
                syncHudToClient(player, FLASH_PURPLE, 10, CUTSCENE_NONE, 0, 0.44F, 0.22F);
            }
            case "dragon_bone" -> {
                if (!checkCooldown(player, "cw_db", 72) || !consumeCE(player, 24, "Long Cốt")) return;
                player.setDeltaMovement(look.x * 2.1, 0.72, look.z * 2.1);
                player.hurtMarked = true;
                sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.6, 0), Vec3.ZERO, 0.8F, 6.2F, 0xFFAA22, 0xFFFFFF, 16);
                AABB area = player.getBoundingBox().inflate(5.5, 3.0, 5.5);
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                    dealJujutsuDamage(level, t, player, 32.0F, DMG_TYPE_MELEE, false);
                    t.setDeltaMovement(look.x * 2.2, 0.8, look.z * 2.2);
                    t.hurtMarked = true;
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.2F);
                syncHudToClient(player, FLASH_RED, 10, CUTSCENE_NONE, 0, 0.58F, 0.20F);
            }
            case "kamutoke" -> {
                if (!checkCooldown(player, "cw_kamu", 78) || !consumeCE(player, 28, "Thần Vũ Giải")) return;
                LivingEntity target = findTargetInSight(level, player, 22.0);
                Vec3 strike = target != null ? target.position() : eye.add(look.scale(10.0));
                for (int i = 0; i < 3; i++) {
                    Vec3 p = strike.add((i - 1) * 2.2, 0, (i % 2) * 1.4);
                    sendVfx(level, GojoVfxRenderer.VFX_LIGHTNING, p.add(0, 14.0, 0), p, 2.5F, 4.0F, 0x38E8FF, 0xFFE66D, 16);
                    sendVfx(level, GojoVfxRenderer.VFX_RING, p.add(0, 0.2, 0), Vec3.ZERO, 0.4F, 4.6F, 0xFFD84D, 0x38E8FF, 16);
                }
                AABB area = new AABB(strike, strike).inflate(5.5, 5.0, 5.5);
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                    dealJujutsuDamage(level, t, player, 34.0F, DMG_TYPE_BLUE, false);
                }
                level.playSound(null, strike.x, strike.y, strike.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2F, 1.15F);
                syncHudToClient(player, FLASH_INFINITY, 12, CUTSCENE_NONE, 0, 0.65F, 0.14F);
            }
            case "executioner_sword" -> {
                if (!checkCooldown(player, "cw_exec", 86) || !consumeCE(player, 30, "Kiếm Pháp Quan")) return;
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(look.scale(1.0)), eye.add(look.scale(14.0)), 0.72F, 0.72F, 0xFFD84D, 0xFFFFFF, 16);
                sendVfx(level, GojoVfxRenderer.VFX_RING, eye.add(look.scale(5.0)), Vec3.ZERO, 0.8F, 6.0F, 0xFFD84D, 0xFFFFFF, 16);
                AABB area = new AABB(eye.add(look.scale(7.0)), eye.add(look.scale(7.0))).inflate(6.0, 3.5, 6.0);
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                    BossTracker bt = ACTIVE_CURSES.get(t.getUUID());
                    boolean stag = bt != null && bt.staggeredUntil > level.getGameTime();
                    float dmg = stag ? 76.0F : 32.0F;
                    dealJujutsuDamage(level, t, player, dmg, DMG_TYPE_PURPLE, stag);
                }
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.1F, 1.65F);
                syncHudToClient(player, FLASH_CHANT, 14, CUTSCENE_NONE, 0, 0.62F, 0.16F);
            }
            default -> { }
        }
    }

    private static void castSukunaDismantle(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            // World Cutting Slash — Trảm Kích Thế Giới!
            if (blockIfCtBurnout(player, "Trảm Kích Thế Giới")) return;
            if (!checkCooldown(player, SKILL_BLUE, 130) || !consumeCE(player, 68, "Trảm Kích Thế Giới")) return;
            ServerLevel level = player.serverLevel();
            float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();
            float baseYaw = (float) Math.atan2(look.z, look.x);
            sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(look.scale(1.0)), eye.add(look.scale(24.0)), 1.05F, 1.05F, 0xFFFFFF, 0xFF142E, 20);
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, eye.add(look.scale(8.5)), new Vec3(baseYaw, 0.0, 0), 4.5F, 10.5F, 0xFFFFFF, 0xFF142E, 22);
            sendVfx(level, GojoVfxRenderer.VFX_RING, eye.add(look.scale(10.0)), Vec3.ZERO, 1.2F, 11.0F, 0xFF142E, 0xFFFFFF, 18);
            AABB box = new AABB(eye.add(look.scale(11.0)), eye.add(look.scale(11.0))).inflate(11.5, 5.0, 11.5);
            for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                Vec3 toT = t.getEyePosition().subtract(eye);
                if (toT.length() <= 24.0 && look.dot(toT.normalize()) > 0.58) {
                    dealJujutsuDamage(level, t, player, 64.0F * dmgMult, DMG_TYPE_PURPLE, true);
                }
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 0.6F);
            sendTitle(player, "§f§l⚔ TRẢM KÍCH THẾ GIỚI ⚔", "§cWorld Cutting Slash — Chém Đứt Không Gian!", 3, 38, 10);
            syncHudToClient(player, FLASH_BLACK_FLASH, 22, CUTSCENE_SUKUNA_SHRINE, 40, 1.0F, 0.25F);
            return;
        }
        if (blockIfCtBurnout(player, "Giải (Dismantle)")) return;
        if (!checkCooldown(player, SKILL_BLUE, 26) || !consumeCE(player, 22, "Giải (Dismantle)")) return;
        ServerLevel level = player.serverLevel();
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        float baseYaw = (float) Math.atan2(look.z, look.x);
        // Triple flying crimson slash waves
        for (int i = 0; i < 3; i++) {
            double dist = 4.0 + i * 3.8;
            Vec3 p = eye.add(look.scale(dist)).add(0, (i - 1) * 0.25, 0);
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, p, new Vec3(baseYaw, (i - 1) * 0.45, 0),
                    2.6F + i * 0.45F, 5.2F + i * 0.6F, 0xFF1A34, 0xFFFFFF, 12);
        }
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(look.scale(1.0)), eye.add(look.scale(16.0)),
                0.35F, 0.35F, 0xCC0A22, 0xFFD8DE, 10);
        AABB box = new AABB(eye.add(look.scale(8.0)), eye.add(look.scale(8.0))).inflate(8.5, 4.0, 8.5);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            Vec3 toT = t.getEyePosition().subtract(eye);
            if (toT.length() <= 17.5 && look.dot(toT.normalize()) > 0.62) {
                dealJujutsuDamage(level, t, player, 22.0F * dmgMult, DMG_TYPE_BLUE, false);
                t.setDeltaMovement(look.x * 1.1, 0.32, look.z * 1.1);
                t.hurtMarked = true;
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.3F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.7F, 1.55F);
        syncHudToClient(player, FLASH_RED, 10, CUTSCENE_NONE, 0, 0.35F, 0.08F);
    }

    private static void castSukunaCleave(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Bát (Cleave)")) return;
        ServerLevel level = player.serverLevel();
        LivingEntity target = findTargetInSight(level, player, 18.0);
        if (target == null) {
            player.displayClientMessage(Component.literal("§c[Bát] Không có mục tiêu trong tầm nhìn (18 block)!"), true);
            return;
        }
        if (!checkCooldown(player, SKILL_BARRAGE, 64) || !consumeCE(player, 35, "Bát (Cleave)")) return;
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        Vec3 behind = target.position().subtract(target.getLookAngle().normalize().scale(1.6));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, player.position().add(0, 1.0, 0), target.position().add(0, 1.0, 0),
                0.28F, 0.28F, 0xFF142E, 0xFFFFFF, 10);
        player.teleportTo(behind.x, target.getY() + 0.05, behind.z);
        player.fallDistance = 0.0F;
        for (int i = 0; i < 4; i++) {
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, target.position().add(0, 1.1, 0),
                    new Vec3(i * 1.15, (i % 2 == 0 ? 0.6 : -0.6), 0),
                    1.6F, 4.2F, i % 2 == 0 ? 0xFF1A34 : 0xCC0A22, 0xFFFFFF, 14);
        }
        float missingBonus = (1.0F - (target.getHealth() / Math.max(1.0F, target.getMaxHealth()))) * 18.0F;
        dealJujutsuDamage(level, target, player, (30.0F + missingBonus) * dmgMult, DMG_TYPE_MELEE, false);
        sendVfx(level, GojoVfxRenderer.VFX_RING, target.position().add(0, 0.3, 0), Vec3.ZERO, 0.6F, 6.2F, 0xFF142E, 0xFFD8DE, 14);
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.9F, 1.4F);
        triggerHitstop(level, target.position(), player.getUUID(), 8.0);
        syncHudToClient(player, FLASH_BLACK_FLASH, 14, CUTSCENE_NONE, 0, 0.65F, 0.26F);
    }

    private static void castSukunaSpiderweb(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Nhện Cắt (Spiderweb)")) return;
        if (!checkCooldown(player, SKILL_RED, 96) || !consumeCE(player, 42, "Nhện Cắt (Spiderweb)")) return;
        ServerLevel level = player.serverLevel();
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        Vec3 c = player.position();
        sendVfx(level, GojoVfxRenderer.VFX_WEB, c, Vec3.ZERO, 1.2F, 11.5F, 0xFF1F38, 0xFFE6EA, 28);
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.2, 0), Vec3.ZERO, 0.8F, 12.0F, 0xCC0A22, 0xFFFFFF, 18);
        AABB box = new AABB(c, c).inflate(11.0, 4.5, 11.0);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 28.0F * dmgMult, DMG_TYPE_RED, false);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            t.setDeltaMovement(0, 0.85, 0);
            t.hurtMarked = true;
        }
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.68F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.3F, 0.55F);
        syncHudToClient(player, FLASH_VOW, 16, CUTSCENE_NONE, 0, 0.72F, -0.10F);
        player.sendSystemMessage(Component.literal("§c§l🕸 NHỆN CẮT (SPIDERWEB)! §7Nứt toác mặt đất 11 block!"));
    }

    private static void castSukunaFuga(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Khai (Fuga)")) return;
        ServerLevel level = player.serverLevel();
        LivingEntity clashBoss = findTargetInSight(level, player, 26.0);
        if (clashBoss != null && tryTriggerBeamClash(player, clashBoss, true)) {
            return;
        }
        if (!checkCooldown(player, SKILL_PURPLE, 180) || !consumeCE(player, 90, "Khai (Fuga)")) return;
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(18.0));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 impact = (hit.getType() == HitResult.Type.BLOCK) ? hit.getLocation() : end;
        if (clashBoss != null) impact = clashBoss.position();

        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(look.scale(1.0)), impact.add(0, 1.0, 0),
                0.75F, 0.75F, 0xFF6A00, 0xFFF5B8, 22);
        sendVfx(level, GojoVfxRenderer.VFX_PILLAR, impact, Vec3.ZERO, 2.2F, 6.2F, 0xFF4400, 0xFFEE88, 38);
        sendVfx(level, GojoVfxRenderer.VFX_RING, impact.add(0, 0.2, 0), Vec3.ZERO, 1.0F, 14.0F, 0xFF3300, 0xFFE680, 26);

        AABB box = new AABB(impact, impact).inflate(10.5, 10.0, 10.5);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 62.0F * dmgMult, DMG_TYPE_PURPLE, true);
            t.setSecondsOnFire(8);
        }
        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.PLAYERS, 1.6F, 0.6F);
        level.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 0.52F);
        sendTitle(player, "§6§l🔥 KHAI ■ FUGA 🔥", "§cHỏa Tiễn Thiêu Rụi Không Gian", 4, 34, 10);
        syncHudToClient(player, FLASH_RED, 22, CUTSCENE_FUGA, 42, 0.95F, 0.22F);
    }

    private static void castMalevolentShrinePlayer(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Phục Ma Ngự Trù Tử")) return;
        UUID uuid = player.getUUID();
        if (ACTIVE_PLAYER_SHRINES.containsKey(uuid)) {
            player.displayClientMessage(Component.literal("§cPhục Ma Ngự Trù Tử đang mở!"), true);
            return;
        }
        if (!checkCooldown(player, SKILL_DOMAIN, 380) || !consumeCE(player, 120, "Phục Ma Ngự Trù Tử")) return;
        ServerLevel level = player.serverLevel();
        Vec3 c = player.position();
        double r = 13.5;
        long now = level.getGameTime();
        ACTIVE_PLAYER_SHRINES.put(uuid, new PlayerShrineTask(level, uuid, c, r, now + 180L));
        sendVfx(level, GojoVfxRenderer.VFX_SHRINE, c, Vec3.ZERO, (float) r, (float) r, 0xCC0A22, 0xFF99AA, 180);
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.2, 0), Vec3.ZERO, 1.0F, (float) r + 2.0F, 0xFF1A34, 0xFFFFFF, 26);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.35F, 0.65F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.2F, 0.9F);
        sendTitle(player, "§4§l⛩ PHỤC MA NGỰ TRÙ TỬ ⛩", "§cMalevolent Shrine — Mưa Nhát Chém 3D!", 6, 48, 12);
        syncHudToClient(player, FLASH_VOW, 26, CUTSCENE_SUKUNA_SHRINE, 52, 0.90F, -0.18F);
    }

    // ========================================================================
    // YUTA OKKOTSU & RIKA ORIMOTO MOVESET (5 CHIÊU 3D OPENGL — v10.0.0)
    // ========================================================================

    private static void castYutaCursedSpeech(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Ngôn Linh")) return;
        if (!checkCooldown(player, SKILL_BLUE, 44) || !consumeCE(player, 24, "Ngôn Linh: Đứng Yên!")) return;
        ServerLevel level = player.serverLevel();
        Vec3 c = player.position().add(0, 1.0, 0);
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_RING, c, Vec3.ZERO, 0.8F, 11.5F, 0xFF66B8, 0xFFD84D, 18);
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.5, 0), Vec3.ZERO, 0.5F, 8.5F, 0xFFD84D, 0xFFFFFF, 14);
        int hits = 0;
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10.5, 5.0, 10.5),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 18.0F * dmgMult, DMG_TYPE_BLUE, false);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 5, false, false));
            t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 1, false, false));
            hits++;
        }
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.1F, 1.35F);
        player.displayClientMessage(Component.literal("§d[Ngôn Linh] §f\"ĐỨNG YÊN!\" — Khóa cứng §e" + hits + " §fmục tiêu!"), true);
        syncHudToClient(player, FLASH_CHANT, 10, CUTSCENE_NONE, 0, 0.42F, 0.14F);
    }

    private static void castYutaRikaRush(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Rika Loạn Đả")) return;
        if (!checkCooldown(player, SKILL_BARRAGE, 56) || !consumeCE(player, 32, "Rika Loạn Đả")) return;
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(11.0));
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(0, -0.2, 0), end, 0.75F, 0.75F, 0xFF66B8, 0xFFD84D, 14);
        for (int i = 0; i < 4; i++) {
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, eye.add(look.scale(3.0 + i * 2.1)),
                    new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, (RANDOM.nextDouble() - 0.5) * 1.1, 0),
                    1.6F, 4.0F, i % 2 == 0 ? 0xFF66B8 : 0xFFD84D, 0xFFFFFF, 12);
        }
        AABB box = player.getBoundingBox().expandTowards(look.scale(11.0)).inflate(2.8);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 28.0F * dmgMult, DMG_TYPE_MELEE, false);
            t.setDeltaMovement(look.scale(1.15).add(0, 0.35, 0));
            t.hurtMarked = true;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.3F, 0.72F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.7F, 1.35F);
        syncHudToClient(player, FLASH_CHANT, 12, CUTSCENE_NONE, 0, 0.55F, 0.18F);
    }

    private static void castYutaThinIceBreaker(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Băng Mỏng")) return;
        if (!checkCooldown(player, SKILL_RED, 68) || !consumeCE(player, 40, "Phá Băng Mỏng")) return;
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 hitPos = player.position().add(look.scale(4.2)).add(0, 1.0, 0);
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_DOME, hitPos, Vec3.ZERO, 0.6F, 4.8F, 0x93E8FF, 0xFF66B8, 16);
        sendVfx(level, GojoVfxRenderer.VFX_RING, hitPos, Vec3.ZERO, 0.8F, 7.2F, 0xFFFFFF, 0x67E8F9, 14);
        sendVfx(level, GojoVfxRenderer.VFX_SLASH, hitPos, new Vec3(player.getYRot() * Math.PI / 180.0, 0.3, 0), 2.2F, 5.6F, 0x93E8FF, 0xFFFFFF, 14);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(hitPos, hitPos).inflate(5.8),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 40.0F * dmgMult, DMG_TYPE_RED, true);
            t.setDeltaMovement(look.scale(0.9).add(0, 0.55, 0));
            t.hurtMarked = true;
        }
        level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.4F, 0.78F);
        level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9F, 1.25F);
        syncHudToClient(player, FLASH_INFINITY, 14, CUTSCENE_NONE, 0, 0.65F, 0.16F);
    }

    private static void castYutaLoveBeam(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Tình Yêu Thuần Khiết")) return;
        if (!checkCooldown(player, SKILL_PURPLE, 110) || !consumeCE(player, 75, "Tình Yêu Thuần Khiết")) return;
        ServerLevel level = player.serverLevel();
        Vec3 start = player.getEyePosition().add(0, -0.15, 0);
        Vec3 look = player.getLookAngle().normalize();
        LivingEntity boss = findTargetInSight(level, player, 26.0);
        if (boss != null && tryTriggerBeamClash(player, boss, false)) {
            return;
        }
        Vec3 end = start.add(look.scale(26.0));
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, start, end, 1.45F, 1.45F, 0xFF66B8, 0xFFD84D, 28);
        sendVfx(level, GojoVfxRenderer.VFX_RING, start.add(look.scale(1.8)), Vec3.ZERO, 0.8F, 5.2F, 0xFFD84D, 0xFFFFFF, 18);
        sendVfx(level, GojoVfxRenderer.VFX_PILLAR, end.add(0, -1.0, 0), Vec3.ZERO, 2.4F, 12.0F, 0xFF66B8, 0xFFFFFF, 22);
        AABB beamBox = new AABB(start, end).inflate(3.2);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, beamBox, e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 66.0F * dmgMult, DMG_TYPE_PURPLE, true);
            t.setDeltaMovement(look.scale(1.35).add(0, 0.45, 0));
            t.hurtMarked = true;
        }
        level.playSound(null, start.x, start.y, start.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.5F, 0.82F);
        level.playSound(null, start.x, start.y, start.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 1.65F);
        sendTitle(player, "§d§l♥ TÌNH YÊU THUẦN KHIẾT ♥", "§ePure Love Beam — Hủy Diệt Tất Cả!", 4, 34, 10);
        syncHudToClient(player, FLASH_PURPLE, 24, CUTSCENE_LOVE_BEAM, 42, 0.95F, 0.24F);
    }

    private static void castYutaDomain(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Chân Nhạn Tương Ái")) return;
        if (!checkCooldown(player, SKILL_DOMAIN, 320) || !consumeCE(player, 110, "Chân Nhạn Tương Ái")) return;
        ServerLevel level = player.serverLevel();
        Vec3 c = player.position();
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_DOME, c, Vec3.ZERO, 2.0F, 14.0F, 0xFF66B8, 0xFFD84D, 55);
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.2, 0), Vec3.ZERO, 1.0F, 15.0F, 0xFFD84D, 0xFFFFFF, 32);
        for (int i = 0; i < 6; i++) {
            double ang = (Math.PI * 2.0 * i) / 6.0;
            Vec3 p = c.add(Math.cos(ang) * 7.5, 0, Math.sin(ang) * 7.5);
            sendVfx(level, GojoVfxRenderer.VFX_PILLAR, p, Vec3.ZERO, 0.9F, 11.0F, i % 2 == 0 ? 0xFFD84D : 0xFF66B8, 0xFFFFFF, 40);
        }
        player.heal(6.0F);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(14.0, 8.0, 14.0),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 56.0F * dmgMult, DMG_TYPE_PURPLE, true);
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 3, false, false));
        }
        applyCtBurnout(player);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.4F, 1.35F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.4F, 1.1F);
        sendTitle(player, "§d§l♥ CHÂN NHẠN TƯƠNG ÁI ♥", "§eAuthentic Mutual Love — Trăm Thanh Kiếm Thuật Thức!", 6, 48, 12);
        syncHudToClient(player, FLASH_DOMAIN, 26, CUTSCENE_YUTA_DOMAIN, 52, 0.85F, -0.16F);
    }

    // ========================================================================
    // TOJI FUSHIGURO — HEAVENLY RESTRICTION MOVESET (5 CHIÊU 3D — v11.0.0)
    // ========================================================================

    private static void castTojiSpearThrust(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_BLUE, 34) || !consumeCE(player, 20, "Thiên Nghịch Mâu")) return;
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition().add(0, -0.15, 0);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(10.0));
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye, end, 0.42F, 0.42F, 0x34D399, 0xE2E8F0, 12);
        sendVfx(level, GojoVfxRenderer.VFX_SLASH, eye.add(look.scale(4.5)),
                new Vec3(player.getYRot() * Math.PI / 180.0, 0.1, 0), 2.0F, 5.2F, 0xE2E8F0, 0x34D399, 12);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(look.scale(10.0)).inflate(2.2),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 32.0F * dmgMult, DMG_TYPE_MELEE, true);
            t.setDeltaMovement(look.scale(1.1).add(0, 0.25, 0));
            t.hurtMarked = true;
        }
        level.playSound(null, eye.x, eye.y, eye.z, SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.9F, 1.45F);
        syncHudToClient(player, FLASH_RCT, 8, CUTSCENE_NONE, 0, 0.45F, 0.18F);
    }

    private static void castTojiChainWhip(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_BARRAGE, 48) || !consumeCE(player, 28, "Vạn Lý Xích")) return;
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition().add(0, -0.2, 0);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(16.0));
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye, end, 0.28F, 0.28F, 0xE2E8F0, 0x34D399, 16);
        sendVfx(level, GojoVfxRenderer.VFX_RING, end, Vec3.ZERO, 0.6F, 5.0F, 0x34D399, 0xFFFFFF, 14);
        int pulled = 0;
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(look.scale(16.0)).inflate(2.8),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 26.0F * dmgMult, DMG_TYPE_BLUE, false);
            Vec3 pull = player.position().subtract(t.position()).normalize().scale(1.35);
            t.setDeltaMovement(pull.x, 0.35, pull.z);
            t.hurtMarked = true;
            pulled++;
        }
        level.playSound(null, eye.x, eye.y, eye.z, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.4F, 0.85F);
        player.displayClientMessage(Component.literal("§a[Vạn Lý Xích] §fKéo & cắt đứt §e" + pulled + " §fmục tiêu!"), true);
        syncHudToClient(player, FLASH_RCT, 10, CUTSCENE_NONE, 0, 0.40F, 0.14F);
    }

    private static void castTojiPlayfulSlam(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_RED, 58) || !consumeCE(player, 36, "Du Vân Cuồng Đập")) return;
        ServerLevel level = player.serverLevel();
        Vec3 c = player.position().add(player.getLookAngle().normalize().scale(3.0));
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.25, 0), Vec3.ZERO, 0.8F, 9.0F, 0xEF4444, 0x34D399, 18);
        sendVfx(level, GojoVfxRenderer.VFX_PILLAR, c, Vec3.ZERO, 1.5F, 8.5F, 0x34D399, 0xFFFFFF, 16);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(7.5, 4.0, 7.5),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 46.0F * dmgMult, DMG_TYPE_MELEE, true);
            t.setDeltaMovement(t.position().subtract(c).normalize().scale(1.1).add(0, 0.65, 0));
            t.hurtMarked = true;
        }
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.78F);
        syncHudToClient(player, FLASH_RED, 14, CUTSCENE_NONE, 0, 0.75F, 0.18F);
    }

    private static void castTojiPhantomBlitz(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_PURPLE, 90) || !consumeCE(player, 55, "Ảnh Tốc Liên Trảm")) return;
        ServerLevel level = player.serverLevel();
        Vec3 start = player.position().add(0, 1.0, 0);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 dest = start.add(look.scale(14.0));
        BlockHitResult hit = level.clip(new ClipContext(start, dest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.BLOCK) {
            dest = hit.getLocation().subtract(look.scale(1.1));
        }
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, start, dest, 0.65F, 0.65F, 0x34D399, 0xE2E8F0, 16);
        for (int i = 0; i < 5; i++) {
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, start.add(look.scale(2.0 + i * 2.2)),
                    new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, (RANDOM.nextDouble() - 0.5) * 1.2, 0),
                    2.2F, 5.4F, i % 2 == 0 ? 0x34D399 : 0xE2E8F0, 0xFFFFFF, 14);
        }
        AABB box = new AABB(start, dest).inflate(3.2);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 64.0F * dmgMult, DMG_TYPE_PURPLE, true);
        }
        player.teleportTo(dest.x, dest.y, dest.z);
        player.fallDistance = 0.0F;
        level.playSound(null, dest.x, dest.y, dest.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.5F, 0.72F);
        sendTitle(player, "§a§l⚔ ẢNH TỐC LIÊN TRẢM ⚔", "§7Sát Thủ Chú Thuật Sư — Tốc Độ Vượt Âm!", 4, 34, 10);
        syncHudToClient(player, FLASH_RCT, 20, CUTSCENE_TOJI_CHAIN, 38, 0.85F, 0.24F);
    }

    private static void castTojiHeavenBreaker(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_DOMAIN, 240) || !consumeCE(player, 75, "Thiên Dữ Phá Lãnh Địa")) return;
        ServerLevel level = player.serverLevel();
        Vec3 c = player.position();
        float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
        int shattered = 0;
        for (UUID bid : new ArrayList<>(ACTIVE_BOSS_SHRINES.keySet())) {
            BossShrineDomain s = ACTIVE_BOSS_SHRINES.get(bid);
            if (s != null && s.level == level && c.distanceToSqr(Vec3.atCenterOf(s.center)) <= 22.0 * 22.0) {
                ACTIVE_BOSS_SHRINES.remove(bid);
                shattered++;
            }
        }
        sendVfx(level, GojoVfxRenderer.VFX_DOME, c, Vec3.ZERO, 2.0F, 15.0F, 0x34D399, 0xE2E8F0, 42);
        sendVfx(level, GojoVfxRenderer.VFX_RING, c.add(0, 0.25, 0), Vec3.ZERO, 1.0F, 16.0F, 0xE2E8F0, 0x34D399, 30);
        sendVfx(level, GojoVfxRenderer.VFX_SLASH, c.add(0, 1.8, 0), new Vec3(0.4, 0.3, 0), 3.6F, 10.5F, 0x34D399, 0xFFFFFF, 22);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 2, false, false));
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(15.0, 8.0, 15.0),
                e -> e != player && e.isAlive())) {
            dealJujutsuDamage(level, t, player, 68.0F * dmgMult, DMG_TYPE_PURPLE, true);
        }
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.6F, 0.55F);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.PLAYERS, 1.1F, 0.8F);
        sendTitle(player, "§a§l⚔ THIÊN DỮ PHÁ LÃNH ĐỊA ⚔",
                shattered > 0 ? "§eĐã ĐẬP VỠ " + shattered + " Lãnh Địa Boss!" : "§7Sức Mạnh Thể Chất Tuyệt Đối!", 6, 46, 12);
        syncHudToClient(player, FLASH_RCT, 26, CUTSCENE_TOJI_HEAVEN, 48, 0.95F, -0.18F);
    }

    private static void tickPlayerShrines(MinecraftServer server) {
        if (ACTIVE_PLAYER_SHRINES.isEmpty()) return;
        for (UUID uid : new ArrayList<>(ACTIVE_PLAYER_SHRINES.keySet())) {
            PlayerShrineTask st = ACTIVE_PLAYER_SHRINES.get(uid);
            if (st == null) continue;
            long now = st.level.getGameTime();
            ServerPlayer owner = server.getPlayerList().getPlayer(uid);
            if (now >= st.expireTick || owner == null || !owner.isAlive()) {
                ACTIVE_PLAYER_SHRINES.remove(uid);
                if (owner != null && owner.isAlive()) {
                    applyCtBurnout(owner);
                }
                continue;
            }
            if (now % 5 == 0) {
                sendVfx(st.level, GojoVfxRenderer.VFX_SLASH,
                        st.center.add((RANDOM.nextDouble() - 0.5) * st.radius * 1.4,
                                0.8 + RANDOM.nextDouble() * 3.2,
                                (RANDOM.nextDouble() - 0.5) * st.radius * 1.4),
                        new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, (RANDOM.nextDouble() - 0.5) * 1.2, 0),
                        1.8F, 4.8F, 0xFF1A34, 0xFFFFFF, 10);
            }
            if (now % 14 == 0) {
                AABB area = new AABB(st.center, st.center).inflate(st.radius, 7.0, st.radius);
                for (LivingEntity t : st.level.getEntitiesOfClass(LivingEntity.class, area, e -> e != owner && e.isAlive())) {
                    dealJujutsuDamage(st.level, t, owner, 14.0F, DMG_TYPE_BLUE, false);
                }
                st.level.playSound(null, st.center.x, st.center.y, st.center.z,
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 0.65F);
            }
        }
    }

    // ========================================================================
    // ĐỌ CHƯỞNG 3D TƯƠNG TÁC (INTERACTIVE BEAM CLASH!)
    // ========================================================================

    private static boolean tryTriggerBeamClash(ServerPlayer player, LivingEntity boss, boolean sukunaForm) {
        if (player == null || boss == null || !boss.isAlive()) return false;
        UUID pid = player.getUUID();
        if (ACTIVE_BEAM_CLASHES.containsKey(pid)) return false;
        BossTracker tracker = ACTIVE_CURSES.get(boss.getUUID());
        if (tracker == null || !tracker.type.isBoss) return false;
        boolean major = switch (tracker.type) {
            case SUKUNA, SUKUNA_HEIAN, JOGO, KENJAKU, KASHIMO, URAUME, CHOSO -> true;
            default -> false;
        };
        if (!major) return false;
        double dist = player.distanceTo(boss);
        if (dist < 3.0 || dist > 26.0) return false;
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        if (BOSS_CLASH_COOLDOWN.getOrDefault(boss.getUUID(), 0L) > now) return false;
        if (!tracker.phase2 && !tracker.charging && RANDOM.nextFloat() > 0.35F) return false;

        BOSS_CLASH_COOLDOWN.put(boss.getUUID(), now + 500L);
        int playerCol = isTojiForm(player) ? 0x34D399 : (isYutaForm(player) ? 0xFF66B8 : (sukunaForm ? 0xFF6A00 : 0xA422FF));
        int bossCol = switch (tracker.type) {
            case JOGO -> 0xFF5512;
            case URAUME -> 0x67E8F9;
            case KASHIMO -> 0x38BDF8;
            case KENJAKU -> 0x7A2BFF;
            default -> 0xFF1A34;
        };
        ACTIVE_BEAM_CLASHES.put(pid, new BeamClashTask(level, pid, boss.getUUID(), 80, playerCol, bossCol));
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4F, 1.0F);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(),
                SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.3F, 0.9F);
        sendTitle(player, "§d§l⚡ ĐỌ CHƯỞNG 3D! ⚡", "§eNhấn liên tục §f[V] §ehoặc §fChuột Phải §eđể đè bẹp Boss!", 2, 50, 8);
        syncHudToClient(player, FLASH_CLASH, 18, CUTSCENE_NONE, 0, 0.65F, -0.14F);
        return true;
    }

    private static boolean pushBeamClash(ServerPlayer player, int power) {
        BeamClashTask clash = ACTIVE_BEAM_CLASHES.get(player.getUUID());
        if (clash == null) return false;
        clash.score = Math.min(100, clash.score + power);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F + (clash.score + 100) * 0.004F);
        syncHudToClient(player, FLASH_CLASH, 5, CUTSCENE_NONE, 0, 0.30F, -0.05F);
        return true;
    }

    private static void tickBeamClashes(MinecraftServer server) {
        if (ACTIVE_BEAM_CLASHES.isEmpty()) return;
        for (UUID pid : new ArrayList<>(ACTIVE_BEAM_CLASHES.keySet())) {
            BeamClashTask c = ACTIVE_BEAM_CLASHES.get(pid);
            if (c == null) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(pid);
            Entity rawBoss = c.level.getEntity(c.bossId);
            if (player == null || !player.isAlive() || !(rawBoss instanceof LivingEntity boss) || !boss.isAlive()) {
                ACTIVE_BEAM_CLASHES.remove(pid);
                continue;
            }
            c.ticksLeft--;
            c.score = Math.max(-100, c.score - 2);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6, 4, false, false));
            boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6, 5, false, false));

            if (c.ticksLeft % 3 == 0) {
                Vec3 pEye = player.getEyePosition().add(0, -0.25, 0);
                Vec3 bEye = boss.getEyePosition().add(0, -0.25, 0);
                double ratio = 0.5 + (c.score / 200.0) * 0.38;
                Vec3 mid = pEye.add(bEye.subtract(pEye).scale(ratio));
                sendVfx(c.level, GojoVfxRenderer.VFX_BEAM, pEye, mid, 0.72F + (c.score > 0 ? 0.2F : 0.0F), 0.72F, c.playerCol, 0xFFFFFF, 7);
                sendVfx(c.level, GojoVfxRenderer.VFX_BEAM, bEye, mid, 0.72F + (c.score < 0 ? 0.2F : 0.0F), 0.72F, c.bossCol, 0xFFFFFF, 7);
                sendVfx(c.level, GojoVfxRenderer.VFX_SPHERE, mid, Vec3.ZERO, 1.3F, 2.3F, 0xFFFFFF, c.score >= 0 ? c.playerCol : c.bossCol, 7);
                sendVfx(c.level, GojoVfxRenderer.VFX_LIGHTNING, mid, Vec3.ZERO, 4.5F, 4.0F, c.score >= 0 ? c.playerCol : c.bossCol, 0xFFFFFF, 6);
                syncHudToClient(player, FLASH_NONE, 0, CUTSCENE_NONE, 0, 0.32F, 0.0F);
            }

            if (c.score >= 100 || c.score <= -100 || c.ticksLeft <= 0) {
                ACTIVE_BEAM_CLASHES.remove(pid);
                if (c.score >= 0) {
                    Vec3 bp = boss.position().add(0, 1.2, 0);
                    sendVfx(c.level, GojoVfxRenderer.VFX_SPHERE, bp, Vec3.ZERO, 1.5F, 9.5F, c.playerCol, 0xFFFFFF, 26);
                    sendVfx(c.level, GojoVfxRenderer.VFX_RING, bp, Vec3.ZERO, 0.8F, 15.0F, c.playerCol, 0xFFFFFF, 22);
                    sendVfx(c.level, GojoVfxRenderer.VFX_LIGHTNING, bp, Vec3.ZERO, 7.5F, 6.0F, c.playerCol, 0xFFFFFF, 20);
                    boss.hurt(c.level.damageSources().magic(), 85.0F);
                    BossTracker bt = ACTIVE_CURSES.get(boss.getUUID());
                    if (bt != null) {
                        bt.stagger = 0.0F;
                        bt.staggeredUntil = c.level.getGameTime() + 80L;
                    }
                    addSurvivalMasteryXp(player, 120);
                    addComboScore(player, 150);
                    CompoundTag data = getSurvivalData(player);
                    data.putInt(NBT_STAT_CLASH_WINS, data.getInt(NBT_STAT_CLASH_WINS) + 1);
                    c.level.playSound(null, bp.x, bp.y, bp.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.6F, 0.55F);
                    sendTitle(player, "§6§l✦ ÁP ĐẢO! THẮNG ĐỌ CHƯỞNG! ✦", "§e+120 XP • Boss Choáng 4s • +150 Combo!", 4, 48, 12);
                    syncHudToClient(player, FLASH_PURPLE, 24, CUTSCENE_BEAM_CLASH_WIN, 44, 1.0F, 0.25F);
                } else {
                    Vec3 push = player.position().subtract(boss.position()).normalize();
                    player.setDeltaMovement(push.x * 1.8, 0.55, push.z * 1.8);
                    player.hurtMarked = true;
                    player.hurt(c.level.damageSources().magic(), 12.0F);
                    c.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.3F, 0.65F);
                    sendTitle(player, "§c§lBỊ ĐẨY LÙI!", "§7Lần sau bấm [V] hoặc Chuột Phải nhanh hơn!", 4, 36, 10);
                    syncHudToClient(player, FLASH_RED, 18, CUTSCENE_NONE, 0, 0.75F, 0.0F);
                }
            }
        }
    }

    private static void castLapseBlue(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Thương (Blue)")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        UUID uuid = player.getUUID();
        boolean isMax = player.isShiftKeyDown();

        // Nếu đang giữ quái bằng Thương Telekinesis -> ném ngay!
        TelekinesisTask activeTk = ACTIVE_TELEKINESIS.get(uuid);
        if (activeTk != null && !activeTk.thrown) {
            throwTelekinesisTarget(player, activeTk);
            return;
        }

        // Bấm thường nhìn thẳng quái (<12 block) -> Giữ lơ lửng 2s rồi quăng (Blue Telekinesis)!
        if (!isMax) {
            LivingEntity grab = findTargetInSight(level, player, 12.0);
            if (grab != null && !(grab instanceof Player)) {
                if (!checkCooldown(player, SKILL_BLUE, 72) || !consumeCE(player, 32, "Thương: Ném Quái")) {
                    return;
                }
                float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
                ACTIVE_TELEKINESIS.put(uuid, new TelekinesisTask(level, uuid, grab.getUUID(), dmgMult));
                level.playSound(null, grab.getX(), grab.getY(), grab.getZ(),
                        SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.55F);
                syncHudToClient(player, FLASH_BLUE, 8);
                player.displayClientMessage(Component.literal("§9§l🌀 BLUE TELEKINESIS! §fĐang giữ mục tiêu (Chuột phải lần nữa để quăng ngay!)"), true);
                return;
            }
        }

        int cost = isMax ? 60 : 35;
        int cd = isMax ? 115 : 72;
        String name = isMax ? "Thương Cực Đại (Max Blue)" : "Thương (Blue)";

        if (!checkCooldown(player, SKILL_BLUE, cd) || !consumeCE(player, cost, name)) {
            return;
        }
        float chantMult = consumeChantMultiplier(player);
        float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
        Vec3 look = player.getLookAngle().normalize();
        Vec3 spawnPos = player.getEyePosition().add(look.scale(2.2));
        EnergyOrb.Type orbType = isMax ? EnergyOrb.Type.MAX_BLUE : EnergyOrb.Type.BLUE;
        if (ACTIVE_ORBS.size() < 5) {
            Vec3 vel = look.scale(isMax ? 0.55 : 0.72);
            ACTIVE_ORBS.add(new EnergyOrb(orbType, level, uuid, spawnPos, vel, isMax ? 84 : 64, dmgMult, chantMult >= 1.5F));
            sendVfx(level, GojoVfxRenderer.VFX_SPHERE, spawnPos, vel,
                    isMax ? 1.8F : 1.05F, isMax ? 2.4F : 1.25F, 0x1E80FF, 0xB8F4FF, isMax ? 40 : 30);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.15F, isMax ? 0.85F : 1.4F);
        syncHudToClient(player, FLASH_BLUE, isMax ? 16 : 10);
        if (isMax || chantMult >= 1.5F) {
            sendTitle(player, "§9§l🌀 THƯƠNG: " + (chantMult >= 1.5F ? "200% CỰC ĐẠI ✦" : "CỰC ĐẠI ✦"),
                    "§bMaximum Output: Lapse Blue", 4, 28, 8);
        } else {
            player.sendSystemMessage(Component.literal("§9§l🌀 THUẬT THỨC THUẬN CHUYỂN: THƯƠNG (BLUE)!"));
        }
    }

    private static void throwTelekinesisTarget(@Nullable ServerPlayer player, TelekinesisTask tk) {
        tk.thrown = true;
        tk.throwTicks = 0;
        Entity raw = tk.level.getEntity(tk.targetId);
        if (raw instanceof LivingEntity target && target.isAlive() && player != null) {
            Vec3 look = player.getLookAngle().normalize();
            tk.throwDir = look;
            target.setNoGravity(false);
            target.setDeltaMovement(look.x * 2.8, Math.max(0.28, look.y * 2.2 + 0.35), look.z * 2.8);
            target.hurtMarked = true;
            tk.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.8F, 1.4F);
            spawnShockwave(tk.level, target.position().add(0, 1.0, 0), PARTICLE_BLUE, 0.5, 3.2, 5);
            player.displayClientMessage(Component.literal("§9§l💥 QUĂNG MẠNH!"), true);
        } else {
            ACTIVE_TELEKINESIS.remove(tk.ownerId);
        }
    }

    private static void castReversalRed(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Hách (Red)")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            if (!checkCooldown(player, SKILL_RED, 104) || !consumeCE(player, 55, "Hách Truy Đuổi")) {
                return;
            }
            float chantMult = consumeChantMultiplier(player);
            float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
            Vec3 look = player.getLookAngle().normalize();
            Vec3 spawnPos = player.getEyePosition().add(look.scale(1.8));
            if (ACTIVE_ORBS.size() < 5) {
                ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.RED_HOMING, level, player.getUUID(),
                        spawnPos, look.scale(1.22), 54, dmgMult, chantMult >= 1.5F));
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.0F, 1.35F);
            syncHudToClient(player, FLASH_RED, 12);
            player.sendSystemMessage(Component.literal("§c§l💥 HÁCH TRUY ĐUỔI! §7(Khóa Boss hoặc cộng hưởng cầu Blue!)"));
            return;
        }

        if (!checkCooldown(player, SKILL_RED, 88) || !consumeCE(player, 45, "Hách (Red)")) {
            return;
        }
        float chantMult = consumeChantMultiplier(player);
        float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        for (EnergyOrb orb : ACTIVE_ORBS) {
            if (orb.level == level && (orb.type == EnergyOrb.Type.BLUE || orb.type == EnergyOrb.Type.MAX_BLUE)) {
                Vec3 toOrb = orb.pos.subtract(eye);
                if (toOrb.length() <= 18.0 && look.dot(toOrb.normalize()) > 0.72) {
                    triggerResonanceHollowPurple(level, player, orb.pos, dmgMult);
                    ACTIVE_ORBS.remove(orb);
                    return;
                }
            }
        }

        double maxDist = chantMult >= 1.5F ? 20.0 : 16.0;
        sendVfx(level, GojoVfxRenderer.VFX_BEAM, eye.add(look.scale(1.2)), eye.add(look.scale(maxDist)),
                chantMult >= 1.5F ? 1.25F : 0.85F, 0.85F, 0xFF1F38, 0xFFF0C8, 16);
        sendVfx(level, GojoVfxRenderer.VFX_RING, eye.add(look.scale(4.5)), Vec3.ZERO,
                0.8F, chantMult >= 1.5F ? 9.5F : 7.0F, 0xFF2842, 0xFFD49A, 14);
        sendVfx(level, GojoVfxRenderer.VFX_SPHERE, eye.add(look.scale(2.2)), Vec3.ZERO,
                0.9F, 2.2F, 0xFF1F38, 0xFFFFFF, 10);

        Vec3 center = eye.add(look.scale(8.5));
        AABB box = new AABB(center.x - 8.0, center.y - 4.5, center.z - 8.0,
                center.x + 8.0, center.y + 4.5, center.z + 8.0);
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, box, p -> p.getOwner() != player)) {
            proj.discard();
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
            Vec3 toTarget = target.getEyePosition().subtract(eye);
            if (toTarget.length() <= maxDist + 1.5 && look.dot(toTarget.normalize()) > 0.58) {
                dealJujutsuDamage(level, target, player, 28.0F * dmgMult, DMG_TYPE_RED, false);
                target.setDeltaMovement(look.x * 3.2, 1.05, look.z * 3.2);
                target.hurtMarked = true;
            }
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.8F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.7F, 1.35F);
        syncHudToClient(player, FLASH_RED, 16, CUTSCENE_NONE, 0, 0.58F, 0.14F);
        player.sendSystemMessage(Component.literal("§c§l💥 THUẬT THỨC NGHỊCH CHUYỂN: HÁCH" + (chantMult >= 1.5F ? " 200%!" : " (RED)!")));
    }

    private static void castHollowPurple(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Hư Thức: Tử")) {
            return;
        }
        boolean isNuke = player.isShiftKeyDown();
        if (!isNuke) {
            LivingEntity clashBoss = findTargetInSight(player.serverLevel(), player, 26.0);
            if (clashBoss != null && tryTriggerBeamClash(player, clashBoss, false)) {
                return;
            }
        }
        int cost = isNuke ? 135 : 95;
        int cd = isNuke ? 260 : 184;

        if (!checkCooldown(player, SKILL_PURPLE, cd) || !consumeCE(player, cost, isNuke ? "Tử Hạt Nhân" : "Hư Thức: Tử")) {
            return;
        }
        float chantMult = consumeChantMultiplier(player);
        float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
        Vec3 look = player.getLookAngle().normalize();

        if (isNuke) {
            Vec3 skyTarget = player.position().add(look.x * 5.0, 5.5, look.z * 5.0);
            if (ACTIVE_ORBS.size() < 5) {
                ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.PURPLE_NUKE, player.serverLevel(), player.getUUID(),
                        skyTarget, Vec3.ZERO, 40, dmgMult, chantMult >= 1.5F));
                sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_SPHERE, skyTarget, Vec3.ZERO,
                        1.4F, 4.2F, 0x9B28FF, 0xFFFFFF, 34);
                sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_RING, skyTarget, Vec3.ZERO,
                        1.0F, 15.0F, 0xA83BFF, 0xFF9EFF, 28);
            }
            sendTitle(player, "§5§l🟣 HƯ THỨC: TỬ KHÔNG GIỚI HẠN 🟣",
                    chantMult >= 1.5F ? "§d200% UNLIMITED HOLLOW PURPLE NUKE" : "§dUnlimited Hollow Purple Nuke", 5, 38, 12);
        } else {
            Vec3 spawnPos = player.getEyePosition().add(look.scale(2.8));
            Vec3 pVel = look.scale(1.32);
            if (ACTIVE_ORBS.size() < 5) {
                ACTIVE_ORBS.add(new EnergyOrb(EnergyOrb.Type.PURPLE, player.serverLevel(), player.getUUID(),
                        spawnPos, pVel, 56, dmgMult, chantMult >= 1.5F));
                sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_SPHERE, spawnPos, pVel.scale(0.8),
                        1.6F, 2.6F, 0xA422FF, 0xFFFFFF, 38);
                sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_BEAM, spawnPos, spawnPos.add(look.scale(26.0)),
                        1.15F, 1.15F, 0x8C28FF, 0xFFE6FF, 22);
            }
            sendTitle(player, "§5§l🟣 HƯ THỨC: TỬ " + (chantMult >= 1.5F ? "200% CỰC HẠN 🟣" : "200% 🟣"),
                    "§9Thương §f+ §cHách §f= §5Hủy Diệt Xuyên Thích Nghi", 4, 30, 10);
        }

        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1.35F, 1.05F);
        syncHudToClient(player, FLASH_PURPLE, 22, CUTSCENE_PURPLE, 42, 0.88F, 0.22F);
    }

    private static void castBlueBarrage(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Liên Hoàn Hắc Thiểm")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (player.isShiftKeyDown()) {
            if (!checkCooldown(player, SKILL_BARRAGE, 114) || !consumeCE(player, 48, "Thương Bộc Phá")) {
                return;
            }
            float chantMult = consumeChantMultiplier(player);
            float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
            double radius = chantMult >= 1.5F ? 9.5 : 7.5;
            AABB area = player.getBoundingBox().inflate(radius);
            List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
            spawnShockwave(level, player.position().add(0, 0.3, 0), PARTICLE_BLUE, 0.8, radius, 9);
            spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_BLACK_FLASH_CORE, 0.5, radius - 1.5, 7);
            spawnParticleSafe(level, ParticleTypes.FLASH, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);

            for (LivingEntity foe : foes) {
                dealJujutsuDamage(level, foe, player, 24.0F * dmgMult, DMG_TYPE_BLUE, false);
                Vec3 out = foe.position().subtract(player.position());
                Vec3 dir = out.lengthSqr() > 0.001 ? out.normalize() : new Vec3(0, 1, 0);
                foe.setDeltaMovement(dir.x * 2.0, 0.95, dir.z * 2.0);
                foe.hurtMarked = true;
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.15F, 0.75F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.1F);
            syncHudToClient(player, FLASH_BLACK_FLASH, 16, CUTSCENE_NONE, 0, 0.55F, 0.16F);
            sendTitle(player, "§9§l⚡ THƯƠNG BỘC PHÁ ⚡", "§cQuét Sạch " + foes.size() + " Kẻ Địch Xung Quanh!", 3, 24, 8);
            return;
        }

        if (!checkCooldown(player, SKILL_BARRAGE, 114) || !consumeCE(player, 45, "Liên Hoàn Hắc Thiểm")) {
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

        float chantMult = consumeChantMultiplier(player);
        float dmgMult = getTotalSkillDamageMultiplier(player, chantMult);
        ACTIVE_BARRAGES.add(new BarrageTask(level, player.getUUID(), target.getUUID(), dmgMult));
        player.sendSystemMessage(Component.literal("§b⚡ LIÊN HOÀN QUYỀN THƯƠNG! §7(Đang khóa mục tiêu tung §4Hắc Thiểm§7...)"));
    }

    private static void castSimpleDomain(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_SIMPLE_DOMAIN, 220) || !consumeCE(player, 35, "Giản Dị Lãnh Địa")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        SIMPLE_DOMAIN_UNTIL.put(player.getUUID(), level.getGameTime() + 160L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
        spawnShockwave(level, player.position().add(0, 0.2, 0), PARTICLE_SIMPLE_DOMAIN, 0.5, 4.6, 7);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1F, 1.1F);
        syncHudToClient(player, FLASH_INFINITY, 14);
        sendTitle(player, "§b§l🛡 GIẢN DỊ LÃNH ĐỊA 🛡", "§fTự Phản Trảm & Triệt Tiêu Phục Ma Ngự Trù Tử", 4, 28, 8);
    }

    private static void castFallingBlossom(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Lạc Hoa Chi Tình")) {
            return;
        }
        if (!checkCooldown(player, SKILL_FALLING_BLOSSOM, 280) || !consumeCE(player, 40, "Lạc Hoa Chi Tình")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        FALLING_BLOSSOM_UNTIL.put(player.getUUID(), level.getGameTime() + 200L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1));
        spawnShockwave(level, player.position().add(0, 0.9, 0), PARTICLE_BLOSSOM, 0.4, 3.8, 7);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2F, 1.65F);
        syncHudToClient(player, FLASH_INFINITY, 14);
        sendTitle(player, "§d§l🌸 LẠC HOA CHI TÌNH 🌸", "§fPhản Đòn 100% Cận Chiến & Giảm 65% Sát Thương Lãnh Địa", 4, 30, 8);
    }

    private static void castReverseCursedTechnique(ServerPlayer player, boolean shift) {
        ServerLevel level = player.serverLevel();
        if (shift) {
            if (!checkCooldown(player, SKILL_RCT + "_reset", 360) || !consumeCE(player, 45, "Hồi Phục Não Bộ")) {
                return;
            }
            if (player.getHealth() <= 5.0F && !player.isCreative()) {
                player.displayClientMessage(Component.literal("§c[!] Cần trên 5 máu để thực hiện Hồi Phục Não Bộ!"), true);
                return;
            }
            if (!player.isCreative()) {
                player.setHealth(Math.max(1.0F, player.getHealth() - 4.0F));
            }
            Map<String, Long> map = SKILL_COOLDOWNS.get(player.getUUID());
            if (map != null) {
                long resetCd = map.getOrDefault(SKILL_RCT + "_reset", 0L);
                map.clear();
                map.put(SKILL_RCT + "_reset", resetCd);
            }
            boolean clearedBurnout = CT_BURNOUT_UNTIL.remove(player.getUUID()) != null;
            spawnShockwave(level, player.position().add(0, 1.4, 0), PARTICLE_RCT, 0.4, 4.5, 8);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.1F, 1.55F);
            syncHudToClient(player, FLASH_RCT, 20);
            sendTitle(player, "§f§l✦ HỒI PHỤC NÃO BỘ ✦",
                    clearedBurnout ? "§bĐã Xóa Cháy Thuật Thức & Hồi Sạch Chiêu!" : "§bĐã Xóa Sạch Hồi Chiêu Toàn Bộ Thuật Thức!",
                    4, 32, 10);
            return;
        }

        if (!checkCooldown(player, SKILL_RCT, 104) || !consumeCE(player, 40, "Phản Chuyển Thuật Thức")) {
            return;
        }
        player.heal(14.0F);
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        player.removeEffect(MobEffects.BLINDNESS);
        player.removeEffect(MobEffects.WEAKNESS);
        player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 90, 2));

        drawHorizontalRing(level, PARTICLE_RCT, player.position().add(0, 0.3, 0), 1.4, 12);
        spawnParticleSafe(level, ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.4, 0.7, 0.4, 0.15);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.6F);
        syncHudToClient(player, FLASH_RCT, 16);
        player.sendSystemMessage(Component.literal("§f§l✨ PHẢN CHUYỂN THUẬT THỨC! §a(+14 Máu & Thanh tẩy hiệu ứng xấu)"));
    }

    private static void castChantStack(ServerPlayer player) {
        if (blockIfCtBurnout(player, "Niệm Chú 200%")) {
            return;
        }
        if (!checkCooldown(player, SKILL_CHANT, 24) || !consumeCE(player, 15, "Niệm Chú 200%")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        int current = getChantStacks(player);
        int next = Math.min(3, current + 1);
        CHANT_STACKS.put(player.getUUID(), next);
        CHANT_EXPIRE_TICK.put(player.getUUID(), level.getGameTime() + 400L);

        spawnShockwave(level, player.position().add(0, 0.8, 0), next >= 3 ? PARTICLE_PURPLE : PARTICLE_INFINITY, 0.5, 2.2 + next * 0.9, 6);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                next >= 3 ? SoundEvents.BEACON_ACTIVATE : SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 1.1F, 0.9F + next * 0.25F);
        syncHudToClient(player, FLASH_CHANT, next >= 3 ? 18 : 10);

        // Niệm Chú khi đang Tranh Chấp Lãnh Địa -> đẩy thanh thắng lên +18!
        pushDomainClash(player, 18, "Niệm Chú");

        String chantText = CHANT_LINES[next - 1];
        player.sendSystemMessage(Component.literal("§5[Niệm Chú] " + chantText));
        if (next >= 3) {
            sendTitle(player, "§5§l✦ CÔNG SUẤT 200% ✦", "§dChiêu Tấn Công Kế Tiếp Được Khuếch Đại Cực Hạn!", 4, 30, 8);
        }
    }

    private static void castBindingVow(ServerPlayer player) {
        if (!checkCooldown(player, SKILL_BINDING_VOW, 560) || !consumeCE(player, 25, "Thệ Ước Ràng Buộc")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BINDING_VOW_UNTIL.put(player.getUUID(), level.getGameTime() + 300L);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 2));

        spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_VOW, 0.5, 5.2, 8);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.75F, 1.4F);
        syncHudToClient(player, FLASH_VOW, 20);
        sendTitle(player, "§4§l🩸 THỆ ƯỚC RÀNG BUỘC 🩸", "§c+80% Sát Thương • Hồi CE x3 • 50% Hắc Thiểm (15s)", 4, 34, 10);
    }

    private static void castPrisonRealm(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        CompoundTag tag = stack.getOrCreateTag();

        if (tag.contains(NBT_SEALED_ENTITY)) {
            String sealedName = tag.getString(NBT_SEALED_NAME);
            String sealedCurse = tag.getString(NBT_SEALED_CURSE);
            String sealedType = tag.getString(NBT_SEALED_ENTITY);

            if (player.isShiftKeyDown()) {
                tag.remove(NBT_SEALED_ENTITY);
                tag.remove(NBT_SEALED_NAME);
                tag.remove(NBT_SEALED_CURSE);
                tag.remove(NBT_SEALED_HP);
                stack.setHoverName(Component.literal("§5§l▣ Ngục Môn Cương (Prison Realm)"));
                addSurvivalMasteryXp(player, 60);
                player.getInventory().add(new ItemStack(Items.AMETHYST_SHARD, 3));
                spawnShockwave(level, player.position().add(0, 1.0, 0), PARTICLE_PURPLE, 0.5, 4.5, 8);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.9F, 0.7F);
                syncHudToClient(player, FLASH_PURPLE, 14);
                player.sendSystemMessage(Component.literal("§5§l[Ngục Môn Cương] §aĐã thanh tẩy §f" + sealedName + " §avà hấp thụ §e+60 XP§a!"));
                return;
            }

            Vec3 look = player.getLookAngle().normalize();
            Vec3 dropPos = player.position().add(look.x * 4.5, 0.4, look.z * 4.5);
            if (!sealedCurse.isEmpty()) {
                CurseType cType = findCurseById(sealedCurse);
                if (cType != null) {
                    spawnCurse(level, player, cType, true);
                }
            } else {
                Optional<EntityType<?>> opt = EntityType.byString(sealedType);
                if (opt.isPresent()) {
                    Entity created = opt.get().create(level);
                    if (created != null) {
                        created.moveTo(dropPos.x, dropPos.y, dropPos.z, player.getYRot() + 180.0F, 0.0F);
                        if (created instanceof LivingEntity le && tag.getFloat(NBT_SEALED_HP) > 1.0F) {
                            le.setHealth(Math.min(le.getMaxHealth(), tag.getFloat(NBT_SEALED_HP)));
                        }
                        level.addFreshEntity(created);
                    }
                }
            }
            tag.remove(NBT_SEALED_ENTITY);
            tag.remove(NBT_SEALED_NAME);
            tag.remove(NBT_SEALED_CURSE);
            tag.remove(NBT_SEALED_HP);
            stack.setHoverName(Component.literal("§5§l▣ Ngục Môn Cương (Prison Realm)"));
            spawnShockwave(level, dropPos.add(0, 0.8, 0), PARTICLE_PURPLE, 0.5, 3.8, 7);
            level.playSound(null, dropPos.x, dropPos.y, dropPos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 0.8F, 1.4F);
            player.sendSystemMessage(Component.literal("§5[Ngục Môn Cương] §fĐã giải ấn §d" + sealedName + "§f!"));
            return;
        }

        if (!checkCooldown(player, SKILL_PRISON_REALM, 320) || !consumeCE(player, 65, "Ngục Môn Cương")) {
            return;
        }
        LivingEntity target = findTargetInSight(level, player, 10.5);
        if (target == null || target instanceof Player) {
            player.displayClientMessage(Component.literal("§e[Ngục Môn Cương] Hãy nhìn thẳng vào Chú Linh hoặc quái trong tầm 10 block!"), true);
            setCE(player, getCE(player) + getEffectiveCost(player, 65));
            return;
        }

        BossTracker bt = ACTIVE_CURSES.get(target.getUUID());
        if (bt != null && bt.type.isBoss && target.getHealth() > target.getMaxHealth() * 0.60F) {
            player.displayClientMessage(Component.literal("§c[Ngục Môn Cương] Cần hạ máu Boss xuống dưới 60% mới có thể phong ấn!"), true);
            setCE(player, getCE(player) + getEffectiveCost(player, 65));
            return;
        }

        String name = target.getDisplayName().getString();
        tag.putString(NBT_SEALED_ENTITY, EntityType.getKey(target.getType()).toString());
        tag.putString(NBT_SEALED_NAME, name);
        tag.putFloat(NBT_SEALED_HP, target.getHealth());
        if (bt != null) {
            tag.putString(NBT_SEALED_CURSE, bt.type.id);
            if (bt.bossBar != null) bt.bossBar.removeAllPlayers();
            ACTIVE_CURSES.remove(target.getUUID());
            ACTIVE_BOSS_SHRINES.remove(target.getUUID());
        } else {
            tag.putString(NBT_SEALED_CURSE, "");
        }
        stack.setHoverName(Component.literal("§5§l▣ Ngục Môn Cương §7[" + name + "]"));

        spawnShockwave(level, target.position().add(0, 1.0, 0), PARTICLE_PURPLE, 2.5, 0.3, 8);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 0.6F);
        target.discard();
        syncHudToClient(player, FLASH_PURPLE, 18);
        sendTitle(player, "§5§l▣ PHONG ẤN HOÀN TẤT ▣", "§dĐã giam giữ " + name + " vào Ngục Môn Cương!", 4, 34, 10);
    }

    private static void castUnlimitedVoid(ServerPlayer player) {
        UUID uuid = player.getUUID();
        ServerLevel level = player.serverLevel();
        int domainMode = PLAYER_DOMAIN_MODE.getOrDefault(uuid, 0) % 3;

        if (ACTIVE_DOMAINS.containsKey(uuid)) {
            closeDomainSmooth(uuid);
            applyCtBurnout(player);
            player.sendSystemMessage(Component.literal("§d[Lãnh Địa] §7Bạn đã thu hồi Vô Lượng Không Xứ (Cháy Thuật Thức 6s)."));
            syncHudToClient(player, FLASH_NONE, 0);
            return;
        }
        if (blockIfCtBurnout(player, "Vô Lượng Không Xứ")) {
            return;
        }

        // Chế độ 1 (hoặc giữ Shift): Lãnh Địa 0.2 Giây Shibuya
        if (player.isShiftKeyDown() || domainMode == 1) {
            if (!checkCooldown(player, SKILL_DOMAIN + "_02", 200) || !consumeCE(player, 75, "Lãnh Địa 0.2 Giây")) {
                return;
            }
            AABB area = player.getBoundingBox().inflate(18.0);
            List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
            float dmgMult = getTotalSkillDamageMultiplier(player, consumeChantMultiplier(player));
            for (LivingEntity victim : victims) {
                victim.setDeltaMovement(Vec3.ZERO);
                victim.hurtMarked = true;
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 10, false, false));
                victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, false, false));
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 10, false, false));
                dealJujutsuDamage(level, victim, player, 18.0F * dmgMult, DMG_TYPE_PURPLE, true);
            }
            sendVfx(level, GojoVfxRenderer.VFX_DOME, player.position(), Vec3.ZERO,
                    14.0F, 14.0F, 0x3C22B8, 0xA8EFFF, 32);
            sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.2, 0), Vec3.ZERO,
                    1.0F, 18.0F, 0x70D8FF, 0xFFFFFF, 22);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.1F, 1.25F);
            syncHudToClient(player, FLASH_DOMAIN, 20, CUTSCENE_DOMAIN, 44, 0.68F, -0.16F);
            sendTitle(player, "§b§l🌌 LÃNH ĐỊA 0.2 GIÂY 🌌", "§fĐóng Băng " + victims.size() + " Mục Tiêu Trong 5 Giây (0 Block • 0% Lag)!", 3, 34, 10);
            return;
        }

        boolean isBasketball = (domainMode == 2);
        if (!checkCooldown(player, SKILL_DOMAIN, 480) || !consumeCE(player, 140, isBasketball ? "Lãnh Địa Thu Nhỏ" : "Vô Lượng Không Xứ")) {
            return;
        }

        BlockPos center = player.blockPosition();
        int radius = isBasketball ? 5 : ((LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 9 : 11);
        Queue<BlockPos> buildQueue = new ArrayDeque<>();

        // Chuẩn v6.0: Vô Lượng Không Xứ chuẩn dựng bằng Vòm 3D OpenGL (0 block -> 0% lag chunk)!
        // Chỉ chế độ Thu Nhỏ (Basketball r=5) mới dựng vòm vật lý Obsidian nhỏ gọn (~160 block) + vỏ năng lượng 3D.
        if (isBasketball) {
            for (int dy = -2; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        boolean isShell = dist >= radius - 1.15 && dist <= radius + 0.35;
                        boolean isFloorRim = (dy == -1 && dist <= radius);
                        if (!isShell && !isFloorRim) continue;
                        BlockPos pos = center.offset(dx, dy, dz);
                        if (pos.getY() <= level.getMinBuildHeight() + 2 || pos.getY() >= level.getMaxBuildHeight() - 2) continue;
                        buildQueue.add(pos.immutable());
                    }
                }
            }
        }

        int durationTicks = isBasketball ? 280 : 240;
        long expireTick = level.getGameTime() + durationTicks;
        DomainInstance instance = new DomainInstance(level, uuid, center, radius, expireTick, buildQueue, isBasketball);
        ACTIVE_DOMAINS.put(uuid, instance);

        // Vòm 3D vũ trụ siêu đẹp cho cả 2 chế độ!
        sendVfx(level, GojoVfxRenderer.VFX_DOME, Vec3.atCenterOf(center).add(0, -0.4, 0), Vec3.ZERO,
                isBasketball ? 5.4F : (float) radius, isBasketball ? 5.4F : (float) radius,
                isBasketball ? 0x5B28FF : 0x261B88, isBasketball ? 0xFFD84D : 0x7CF4FF, durationTicks);
        sendVfx(level, GojoVfxRenderer.VFX_RING, Vec3.atCenterOf(center).add(0, 0.2, 0), Vec3.ZERO,
                1.0F, radius + 1.5F, 0x8C4DFF, 0xFFFFFF, 26);

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, durationTicks, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, durationTicks, 2));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, durationTicks + 20, 0, false, false));

        boolean clashing = findRivalShrine(instance) != null;

        spawnShockwave(level, Vec3.atCenterOf(center).add(0, 1.0, 0), PARTICLE_VOID_WHITE, 1.0, Math.max(2.0, radius - 1.0), 8);
        level.playSound(null, center, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 1.25F, 0.72F);
        level.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.1F, 0.65F);
        syncHudToClient(player, clashing ? FLASH_CLASH : FLASH_DOMAIN, 30, CUTSCENE_DOMAIN, 52, 0.85F, -0.20F);
        if (clashing) {
            sendTitle(player, isBasketball ? "§6§l◉ LÃNH ĐỊA THU NHỎ ◉" : "§d§l⚡ TRANH CHẤP LÃNH ĐỊA ⚡",
                    isBasketball ? "§eVòm bán kính 5 block • Giảm 50% lực ép Sukuna!" : "§fĐánh trúng Sukuna hoặc Niệm Chú §e[V] §fđể áp đảo!", 4, 48, 12);
        } else {
            sendTitle(player, isBasketball ? "§6§l◉ LÃNH ĐỊA THU NHỎ (r=5) ◉" : "§d§l🌌 LÃNH ĐỊA TRIỂN KHAI 🌌",
                    isBasketball ? "§eBasketball Domain • Siêu Bền 14s!" : "§fVô Lượng Không Xứ (Unlimited Void)", 6, 48, 15);
        }
    }

    private static void closeDomainSmooth(UUID ownerId) {
        DomainInstance domain = ACTIVE_DOMAINS.remove(ownerId);
        if (domain == null) {
            return;
        }
        domain.level.playSound(null, domain.center, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.65F);
        RESTORING_DOMAINS.add(new DomainRestoreJob(domain.level, domain.savedBlocks));
    }

    private static void closeDomainInstant(UUID ownerId) {
        DomainInstance domain = ACTIVE_DOMAINS.remove(ownerId);
        if (domain == null) {
            return;
        }
        try {
            for (Map.Entry<BlockPos, BlockState> entry : domain.savedBlocks.entrySet()) {
                domain.level.setBlock(entry.getKey(), entry.getValue(), DOMAIN_BLOCK_FLAGS);
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi khôi phục Lãnh Địa: " + e.getMessage());
        }
    }

    private static void triggerResonanceHollowPurple(ServerLevel level, ServerPlayer owner, Vec3 pos, float dmgMult) {
        sendVfx(level, GojoVfxRenderer.VFX_SPHERE, pos, Vec3.ZERO, 1.5F, 8.8F, 0xA820FF, 0xFFFFFF, 26);
        sendVfx(level, GojoVfxRenderer.VFX_RING, pos, Vec3.ZERO, 0.8F, 15.0F, 0xA820FF, 0x5CE1FF, 22);
        sendVfx(level, GojoVfxRenderer.VFX_RING, pos.add(0, 0.8, 0), Vec3.ZERO, 0.6F, 11.5F, 0xFF2842, 0xFFFFFF, 20);
        sendVfx(level, GojoVfxRenderer.VFX_LIGHTNING, pos, Vec3.ZERO, 8.0F, 6.0F, 0xC85CFF, 0xFFFFFF, 18);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 0.65F);
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0F, 0.6F);
        triggerHitstop(level, pos, owner != null ? owner.getUUID() : new UUID(0, 0), 16.0);

        AABB blast = new AABB(pos.x - 13.0, pos.y - 9.0, pos.z - 13.0, pos.x + 13.0, pos.y + 9.0, pos.z + 13.0);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, blast, e -> e != owner && e.isAlive())) {
            dealJujutsuDamage(level, victim, owner, 85.0F * dmgMult, DMG_TYPE_PURPLE, true);
            Vec3 push = victim.position().subtract(pos);
            Vec3 dir = push.lengthSqr() > 0.001 ? push.normalize() : new Vec3(0, 1, 0);
            victim.setDeltaMovement(dir.x * 2.9, 1.25, dir.z * 2.9);
            victim.hurtMarked = true;
        }
        if (HOLLOW_PURPLE_GRIEF) {
            carveHollowTunnel(level, BlockPos.containing(pos), 3);
        }
        if (owner != null) {
            addComboScore(owner, 35);
            syncHudToClient(owner, FLASH_PURPLE, 26, CUTSCENE_PURPLE, 48);
            sendTitle(owner, "§5§l🟣 HƯ THỨC: TỬ CỘNG HƯỞNG 🟣", "§9Thương §f× §cHách §f= §dVụ Nổ Shinjuku!", 4, 34, 10);
        }
    }

    // ========================================================================
    // VÔ HẠ HẠN, LẠC HOA, BÁNH XE MAHORAGA NGƯỜI CHƠI, THIÊN NGHỊCH MÂU & HẮC THIỂM
    // ========================================================================

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        ServerLevel level = sp.serverLevel();
        long now = level.getGameTime();
        UUID uid = sp.getUUID();
        PARRY_WINDOW_UNTIL.put(uid, now + 6L);

        // Visceral 3-Hit Anime Cursed Melee Combo (Left-Click with Limitless, Cursed Weapons, or Toji!)
        if (!(event.getTarget() instanceof LivingEntity target) || !target.isAlive()) return;
        ItemStack held = sp.getMainHandItem();
        boolean comboAllowed = isTojiForm(sp) || SKILL_LIMITLESS.equals(getSkillId(held))
                || held.getItem() instanceof JjkCursedWeaponItem;
        if (!comboAllowed || now < PLAYER_COMBO_CD.getOrDefault(uid, 0L)) return;

        int prev = now <= PLAYER_COMBO_EXPIRE.getOrDefault(uid, 0L) ? PLAYER_COMBO_STEP.getOrDefault(uid, 0) : 0;
        int step = (prev % 3) + 1;
        PLAYER_COMBO_STEP.put(uid, step);
        PLAYER_COMBO_EXPIRE.put(uid, now + 35L);
        PLAYER_COMBO_CD.put(uid, now + 6L);

        int vf = getVesselForm(sp);
        int col = vf == 3 ? 0x34D399 : (vf == 2 ? 0xFF66B8 : (vf == 1 ? 0xFF1A34 : 0x2CE8FF));
        float mult = getTotalSkillDamageMultiplier(sp, 1.0F);
        float yaw = (float) (sp.getYRot() * Math.PI / 180.0);
        Vec3 hitPos = target.position().add(0, 1.2, 0);

        if (step == 1) {
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, hitPos, new Vec3(yaw, 0.08, 0), 1.6F, 3.6F, col, 0xFFFFFF, 10);
            dealJujutsuDamage(level, target, sp, 10.0F * mult, DMG_TYPE_MELEE, false);
            setCE(sp, Math.min(getMaxCE(sp), getCE(sp) + 12));
            level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.15F);
        } else if (step == 2) {
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, hitPos, new Vec3(yaw, 0.65, 0), 1.8F, 4.0F, col, 0xFFFFFF, 11);
            dealJujutsuDamage(level, target, sp, 14.0F * mult, DMG_TYPE_MELEE, false);
            target.setDeltaMovement(target.getDeltaMovement().x * 0.4, 0.58, target.getDeltaMovement().z * 0.4);
            target.hurtMarked = true;
            setCE(sp, Math.min(getMaxCE(sp), getCE(sp) + 15));
            level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 1.35F);
        } else {
            boolean blackFlash = RANDOM.nextFloat() < 0.35F;
            float dmg = (blackFlash ? 28.0F : 19.0F) * mult;
            sendVfx(level, GojoVfxRenderer.VFX_RING, target.position().add(0, 0.25, 0), Vec3.ZERO, 0.6F, blackFlash ? 7.2F : 5.0F, blackFlash ? 0xFF1A38 : col, 0xFFFFFF, 14);
            sendVfx(level, GojoVfxRenderer.VFX_SLASH, hitPos, new Vec3(yaw, -0.35, 0), 2.2F, 5.2F, blackFlash ? 0xFF1A38 : col, 0xFFFFFF, 13);
            if (blackFlash) {
                sendVfx(level, GojoVfxRenderer.VFX_LIGHTNING, hitPos, Vec3.ZERO, 4.2F, 6.0F, 0xFF1A38, 0x05020A, 14);
                sendVfx(level, GojoVfxRenderer.VFX_DAMAGE_POPUP, hitPos.add(0, 1.1, 0), Vec3.ZERO, dmg, 0.0F, 0xFF2842, 2, 28);
                level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2F, 0.72F);
                syncHudToClient(sp, FLASH_BLACK_FLASH, 14, CUTSCENE_NONE, 0, 0.62F, 0.18F);
            } else {
                level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.1F, 0.85F);
                syncHudToClient(sp, FLASH_NONE, 0, CUTSCENE_NONE, 0, 0.32F, 0.08F);
            }
            dealJujutsuDamage(level, target, sp, dmg, DMG_TYPE_MELEE, blackFlash);
            Vec3 kb = sp.getLookAngle().normalize().scale(1.15);
            target.setDeltaMovement(kb.x, 0.38, kb.z);
            target.hurtMarked = true;
            setCE(sp, Math.min(getMaxCE(sp), getCE(sp) + 22));
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer sp) {
            PARRY_WINDOW_UNTIL.put(sp.getUUID(), sp.serverLevel().getGameTime() + 6L);
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            ServerLevel level = player.serverLevel();
            long now = level.getGameTime();
            UUID uuid = player.getUUID();
            String msgId = event.getSource().getMsgId();
            if ("outOfWorld".equals(msgId) || "genericKill".equals(msgId)) {
                return;
            }

            Entity attacker = event.getSource().getEntity();
            Entity direct = event.getSource().getDirectEntity();

            // Phản Đòn Hắc Thiểm (Black Flash Parry - khung 0.3s / 6 tick trước khi trúng đòn!)
            if (attacker instanceof LivingEntity foe && foe != player
                    && PARRY_WINDOW_UNTIL.getOrDefault(uuid, 0L) >= now
                    && PARRY_COOLDOWN_UNTIL.getOrDefault(uuid, 0L) <= now) {
                event.setCanceled(true);
                PARRY_WINDOW_UNTIL.remove(uuid);
                PARRY_COOLDOWN_UNTIL.put(uuid, now + 22L);
                addStat(player, NBT_STAT_PARRIES, 1);
                dealJujutsuDamage(level, foe, player, 24.0F * DAMAGE_SCALE, DMG_TYPE_MELEE, false);
                BossTracker bt = ACTIVE_CURSES.get(foe.getUUID());
                if (bt != null) {
                    // Phản đòn khi Naoya đang lao Mach 3 -> Phá Giáp 100% tức thì!
                    float parryStagger = (bt.type == CurseType.NAOYA && bt.charging) ? 100.0F : 35.0F;
                    bt.charging = false;
                    addBossStagger(level, foe, bt, parryStagger, player);
                }
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, foe.position().add(0, 1.2, 0),
                        new Vec3(player.getYRot() * Math.PI / 180.0, 0.45, 0), 1.4F, 4.2F, 0xFF1A38, 0xFFFFFF, 14);
                triggerBlackFlashVisuals(player, foe);
                triggerHitstop(level, foe.position().add(0, 1.0, 0), uuid, 12.0);
                syncHudToClient(player, FLASH_BLACK_FLASH, 20, CUTSCENE_PARRY, 32, 0.78F, 0.22F);
                sendTitle(player, "§4§l⚡ PHẢN ĐÒN HẮC THIỂM ⚡", "§cBlack Flash Parry! • Ngưng Đọng 0.8s", 2, 28, 8);
                return;
            }

            boolean isTojiBypass = false;
            if (attacker != null) {
                BossTracker bt = ACTIVE_CURSES.get(attacker.getUUID());
                if (bt != null && bt.type == CurseType.TOJI) {
                    isTojiBypass = true;
                }
            }

            if (FALLING_BLOSSOM_UNTIL.getOrDefault(uuid, 0L) > now && attacker instanceof LivingEntity foe && foe != player) {
                float reflectDmg = Math.max(8.0F, event.getAmount() * 1.15F) * DAMAGE_SCALE;
                dealJujutsuDamage(level, foe, player, reflectDmg, DMG_TYPE_MELEE, false);
                Vec3 push = foe.position().subtract(player.position());
                Vec3 dir = push.lengthSqr() > 0.001 ? push.normalize() : new Vec3(0, 1, 0);
                foe.setDeltaMovement(dir.x * 1.5, 0.55, dir.z * 1.5);
                foe.hurtMarked = true;
                spawnParticleSafe(level, PARTICLE_BLOSSOM, foe.getX(), foe.getY() + 1.0, foe.getZ(), 6, 0.4, 0.5, 0.4, 0.04);
                level.playSound(null, foe.getX(), foe.getY(), foe.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.55F);
            }

            boolean hasInfinity = INFINITY_ACTIVE.contains(uuid);
            if (!hasInfinity && AUTO_INFINITY_ENABLED && getSorcererGrade(player) >= 6
                    && INFINITY_DISABLED_UNTIL.getOrDefault(uuid, 0L) <= now
                    && event.getAmount() >= 5.0F && getCE(player) >= 12) {
                hasInfinity = true;
            }

            if (hasInfinity) {
                if (isTojiBypass) {
                    INFINITY_ACTIVE.remove(uuid);
                    setInfinityFlight(player, false);
                    INFINITY_DISABLED_UNTIL.put(uuid, now + 45L);
                    player.displayClientMessage(Component.literal("§c§l[!] THIÊN NGHỊCH MÂU của Toji đã XUYÊN THỦNG Vô Hạ Hạn (2.2s)!"), true);
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2F, 0.85F);
                    return;
                }
                int blockCost = getEffectiveCost(player, 4);
                if (getCE(player) >= blockCost) {
                    event.setCanceled(true);
                    setCE(player, getCE(player) - blockCost);

                    if (direct != null && direct != player) {
                        Vec3 push = direct.position().subtract(player.position());
                        Vec3 dir = push.lengthSqr() > 0.001 ? push.normalize() : new Vec3(0, 1, 0);
                        direct.setDeltaMovement(dir.x * 1.2, 0.35, dir.z * 1.2);
                        direct.hurtMarked = true;
                    }
                    spawnParticleSafe(level, PARTICLE_INFINITY,
                            player.getX(), player.getY() + 1.0, player.getZ(), 5, 0.45, 0.6, 0.45, 0.02);
                }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingAttack: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        try {
            // Xử lý người chơi bị đánh: Thệ Ước, Lạc Hoa, Bánh Xe Mahoraga, và Domain Clash bị đẩy lùi!
            if (event.getEntity() instanceof ServerPlayer victim) {
                ServerLevel level = victim.serverLevel();
                long now = level.getGameTime();
                UUID uuid = victim.getUUID();

                if (BINDING_VOW_UNTIL.getOrDefault(uuid, 0L) > now) {
                    event.setAmount(event.getAmount() * 1.35F);
                }
                if (FALLING_BLOSSOM_UNTIL.getOrDefault(uuid, 0L) > now) {
                    event.setAmount(event.getAmount() * 0.35F);
                }
                if (hasFullGojoArmor(victim) && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
                    event.setCanceled(true);
                    return;
                }
                // Bánh Xe Thích Nghi Mahoraga (cầm ở Offhand hoặc Mainhand)
                if (isHoldingMahoragaWheel(victim)) {
                    if (PLAYER_WHEEL_EXPIRE.getOrDefault(uuid, 0L) < now) {
                        PLAYER_WHEEL_ADAPT.remove(uuid);
                    }
                    String srcKey = event.getSource().getMsgId();
                    Map<String, Integer> adaptMap = PLAYER_WHEEL_ADAPT.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>());
                    int stacks = Math.min(3, adaptMap.getOrDefault(srcKey, 0) + 1);
                    adaptMap.put(srcKey, stacks);
                    PLAYER_WHEEL_EXPIRE.put(uuid, now + 600L);
                    float reduction = stacks * 0.15F; // 15% -> 30% -> 45%
                    event.setAmount(event.getAmount() * (1.0F - reduction));
                    if (stacks <= 3) {
                        level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                                SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.85F, 1.15F + stacks * 0.15F);
                        spawnShockwave(level, victim.position().add(0, 2.2, 0), PARTICLE_MAHORAGA_GOLD, 0.3, 1.8, 5);
                    }
                }
                // Nếu bị Sukuna đánh trúng khi đang Tranh Chấp Lãnh Địa -> bị đẩy lùi thanh thắng!
                Entity attacker = event.getSource().getEntity();
                if (attacker != null) {
                    BossTracker bt = ACTIVE_CURSES.get(attacker.getUUID());
                    if (bt != null && isSukunaType(bt.type)) {
                        pushDomainClash(victim, -15, "Bị Sukuna đánh trúng!");
                    }
                }
            }

            // Cận chiến của người chơi -> Thiên Nghịch Mâu, Domain Clash, Combo & Hắc Thiểm
            if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
                return;
            }
            if (hasFullGojoArmor(attacker)) event.setAmount(event.getAmount() * 1.15F);
            else if (hasFullSukunaArmor(attacker)) event.setAmount(event.getAmount() * 1.20F);
            if (event.getSource().getDirectEntity() != attacker || event.getEntity() == attacker) {
                return;
            }

            ServerLevel level = attacker.serverLevel();
            long now = level.getGameTime();
            LivingEntity target = event.getEntity();

            // Hiệu ứng đặc biệt khi chém bằng Thiên Nghịch Mâu (Inverted Spear of Heaven)
            if (attacker.getMainHandItem().is(REG_INVERTED_SPEAR.get())) {
                event.setAmount(event.getAmount() + 10.0F);
                BossTracker bt = ACTIVE_CURSES.get(target.getUUID());
                if (bt != null) {
                    bt.adaptationHits.clear(); // Phá sạch Thích Nghi của Mahoraga!
                    bt.nextSkillTick = Math.max(bt.nextSkillTick, now + 50L); // Ngắt chiêu Boss!
                    addBossStagger(level, target, bt, 18.0F, attacker);
                    spawnShockwave(level, target.position().add(0, 1.0, 0), PARTICLE_INFINITY, 0.4, 2.8, 6);
                }
            }

            addComboScore(attacker, 8);
            BossTracker targetBoss = ACTIVE_CURSES.get(target.getUUID());
            if (targetBoss != null && isSukunaType(targetBoss.type)) {
                pushDomainClash(attacker, 12, "Đánh trúng Sukuna");
            }

            boolean isCritJump = attacker.fallDistance > 0.1F && !attacker.onGround();
            double chance = isCritJump ? CRIT_BLACK_FLASH_CHANCE : BASE_BLACK_FLASH_CHANCE;
            if (ZONE_UNTIL_TICK.getOrDefault(attacker.getUUID(), 0L) > now) {
                chance += 0.14;
            }
            if (getComboScore(attacker) >= 85) {
                chance += 0.10;
            }
            if (BINDING_VOW_UNTIL.getOrDefault(attacker.getUUID(), 0L) > now) {
                chance = Math.max(chance, 0.50);
            }
            ShibuyaRaid activeRun = ACTIVE_RAIDS.get(attacker.getUUID());
            if (activeRun != null && activeRun.boonPower > 0) {
                chance = Math.min(0.85, chance + activeRun.boonPower * 0.12);
            }

            if (RANDOM.nextDouble() < chance) {
                int chain = Math.min(4, getBlackFlashChain(attacker) + 1);
                float bonusMult = 2.4F + chain * 0.25F;
                event.setAmount((event.getAmount() * bonusMult + 8.0F) * DAMAGE_SCALE);
                triggerBlackFlashVisuals(attacker, target);
                if (targetBoss != null && targetBoss.type.isBoss) {
                    addBossStagger(level, target, targetBoss, 26.0F, attacker);
                    if (isSukunaType(targetBoss.type)) {
                        pushDomainClash(attacker, 25, "HẮC THIỂM!");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onLivingHurt: " + e.getMessage());
        }
    }

    private static void triggerBlackFlashVisuals(ServerPlayer attacker, LivingEntity target) {
        ServerLevel level = attacker.serverLevel();
        long now = level.getGameTime();
        int chain = Math.min(4, getBlackFlashChain(attacker) + 1);
        BLACK_FLASH_CHAIN.put(attacker.getUUID(), chain);
        BLACK_FLASH_CHAIN_UNTIL.put(attacker.getUUID(), now + 260L);
        addStat(attacker, NBT_STAT_BF, 1);
        addComboScore(attacker, 25);

        setCE(attacker, getCE(attacker) + 35 + chain * 8);
        ZONE_UNTIL_TICK.put(attacker.getUUID(), now + 320L);
        attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1));
        attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, chain >= 3 ? 2 : 1));

        Vec3 hitCenter = target.position().add(0, target.getBbHeight() * 0.55, 0);
        if (chain >= 4) {
            Map<String, Long> map = SKILL_COOLDOWNS.get(attacker.getUUID());
            if (map != null) {
                map.clear();
            }
            attacker.heal(8.0F);
            triggerHitstop(level, hitCenter, attacker.getUUID(), 14.0);
        }
        sendVfx(level, GojoVfxRenderer.VFX_LIGHTNING, hitCenter, Vec3.ZERO,
                4.2F + chain * 0.5F, (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 3.0F : 6.0F,
                0xFF1028, 0x0A020C, 16);
        sendVfx(level, GojoVfxRenderer.VFX_RING, hitCenter, Vec3.ZERO,
                0.5F, 5.2F + chain * 0.6F, 0xFF1028, 0xFFFFFF, 14);
        sendVfx(level, GojoVfxRenderer.VFX_SLASH, hitCenter,
                new Vec3(attacker.getYRot() * Math.PI / 180.0, -0.35 + RANDOM.nextDouble() * 0.7, 0),
                1.2F, 3.8F, 0xFF142E, 0xFFFFFF, 12);
        level.playSound(null, hitCenter.x, hitCenter.y, hitCenter.z,
                SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.3F, 0.65F + chain * 0.08F);

        syncHudToClient(attacker, FLASH_BLACK_FLASH, 18, CUTSCENE_NONE, 0, 0.72F, 0.18F);
        String sub = (chain >= 4)
                ? "§6§lCHUỖI x4 MAX! • HỒI FULL KỸ NĂNG & +35% SÁT THƯƠNG!"
                : "§cKOKUSEN x" + chain + "! • §fNhập Tâm 120% & +" + (35 + chain * 8) + " CE";
        sendTitle(attacker, "§4§l⚡ HẮC THIỂM x" + chain + " ⚡", sub, 2, 24, 8);
    }

    // ========================================================================
    // VÒNG LẶP PLAYER TICK & SERVER TICK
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
            boolean vowActive = BINDING_VOW_UNTIL.getOrDefault(uuid, 0L) > time;
            boolean holdingGojo = !getSkillId(player.getMainHandItem()).isEmpty() || !getSkillId(player.getOffhandItem()).isEmpty();
            boolean highCombo = getComboScore(player) >= 85;
            int maxCe = getMaxCE(player);

            // Cửa sổ phản đòn Hắc Thiểm khi vung tay (0.3s / 6 tick)
            if (player.swinging && player.swingTime == 1) {
                PARRY_WINDOW_UNTIL.put(uuid, time + 6L);
            }
            // Full armor set passive bonuses & natural Survival Cursed Shrines
            if (time % 40 == 0) {
                if (hasFullGojoArmor(player)) {
                    setCE(player, Math.min(maxCe, getCE(player) + 12));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false));
                } else if (hasFullSukunaArmor(player)) {
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, false, false));
                }
            }
            if (time % 200 == 0) {
                JjkMapBuilder.tickNaturalLandmarks(player);
            }
            JjkSurvivalQoL.tickPlayer(player);

            // Trạng thái Honored One (bay lơ lửng 15s + hào quang vàng-xanh)
            Long honoredUntil = HONORED_ONE_UNTIL.get(uuid);
            boolean gravityLocked = GRAVITY_LOCK_UNTIL.getOrDefault(uuid, 0L) > time;
            if (honoredUntil != null) {
                if (time >= honoredUntil) {
                    HONORED_ONE_UNTIL.remove(uuid);
                    if (!INFINITY_ACTIVE.contains(uuid)) {
                        setInfinityFlight(player, false);
                    }
                } else {
                    if (!gravityLocked) {
                        setInfinityFlight(player, true);
                    }
                    if (time % 6 == 0) {
                        double a = time * 0.35;
                        spawnParticleSafe(level, PARTICLE_MAHORAGA_GOLD,
                                player.getX() + Math.cos(a) * 1.1, player.getY() + 1.0, player.getZ() + Math.sin(a) * 1.1,
                                1, 0, 0, 0, 0);
                        spawnParticleSafe(level, PARTICLE_INFINITY,
                                player.getX() - Math.cos(a) * 1.1, player.getY() + 1.4, player.getZ() - Math.sin(a) * 1.1,
                                1, 0, 0, 0, 0);
                    }
                }
            }

            // Trọng lực Kenjaku đè xuống đất (khóa bay 3s)
            if (gravityLocked) {
                setInfinityFlight(player, false);
                if (player.getDeltaMovement().y > -0.25) {
                    player.setDeltaMovement(player.getDeltaMovement().x, -0.55, player.getDeltaMovement().z);
                    player.hurtMarked = true;
                }
            }

            // Âm thanh nhịp tim kịch tính (Warden Heartbeat) khi Tranh Chấp Lãnh Địa hoặc Thệ Ước
            DomainInstance myDom = ACTIVE_DOMAINS.get(uuid);
            boolean inClash = myDom != null && findRivalShrine(myDom) != null;
            if ((inClash || vowActive) && time % 20 == 0) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.95F, inClash ? 1.15F : 0.95F);
            }

            if (wearingBlindfold && time % 40 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false));
            }

            // Vòng Bánh Xe Vàng 3D quay trên đầu người chơi khi cầm Bánh Xe Mahoraga!
            if (isHoldingMahoragaWheel(player) && time % 8 == 0) {
                double spin = time * 0.2;
                Vec3 halo = player.position().add(0, 2.35, 0);
                int pts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 3 : 6;
                for (int i = 0; i < pts; i++) {
                    double a = spin + i * (Math.PI * 2.0 / pts);
                    spawnParticleSafe(level, PARTICLE_MAHORAGA_GOLD,
                            halo.x + Math.cos(a) * 0.85, halo.y, halo.z + Math.sin(a) * 0.85,
                            1, 0, 0, 0, 0);
                }
            }

            if (player.isShiftKeyDown() && holdingGojo && getCE(player) < maxCe) {
                if (time % 6 == 0) {
                    int gain = (wearingBlindfold ? FOCUS_CE_REGEN + 6 : FOCUS_CE_REGEN) * (vowActive ? 2 : 1);
                    setCE(player, getCE(player) + gain);
                    drawHorizontalRing(level, PARTICLE_INFINITY, player.position().add(0, 0.15, 0), 1.05, 8);
                }
            } else if (time % 20 == 0 && getCE(player) < maxCe) {
                ShibuyaRaid activeRun = ACTIVE_RAIDS.get(uuid);
                double flowMult = (activeRun != null && activeRun.boonFlow > 0) ? (1.0 + activeRun.boonFlow * 0.35) : 1.0;
                int regen = (int) Math.round((PASSIVE_CE_REGEN * (wearingBlindfold ? 2 : 1) * (vowActive ? 3 : 1) + (highCombo ? 4 : 0)) * flowMult);
                setCE(player, getCE(player) + regen);
            }

            if (vowActive && time % 8 == 0) {
                drawHorizontalRing(level, PARTICLE_VOW, player.position().add(0, 0.25, 0), 1.35, 8);
            }
            if (FALLING_BLOSSOM_UNTIL.getOrDefault(uuid, 0L) > time && time % 6 == 0) {
                double a = time * 0.45;
                spawnParticleSafe(level, PARTICLE_BLOSSOM,
                        player.getX() + Math.cos(a) * 1.15, player.getY() + 1.0 + Math.sin(a * 2) * 0.35, player.getZ() + Math.sin(a) * 1.15,
                        1, 0, 0, 0, 0);
            }

            if (INFINITY_ACTIVE.contains(uuid)) {
                if (!gravityLocked) {
                    setInfinityFlight(player, true);
                }
                // Đi trên nước & dung nham khi bật Vô Hạ Hạn!
                if (!player.isShiftKeyDown() && !player.getAbilities().flying) {
                    BlockPos feet = player.blockPosition();
                    var fAt = level.getFluidState(feet);
                    var fBelow = level.getFluidState(feet.below());
                    boolean onLiquid = fAt.is(FluidTags.WATER) || fAt.is(FluidTags.LAVA)
                            || fBelow.is(FluidTags.WATER) || fBelow.is(FluidTags.LAVA);
                    if (onLiquid) {
                        Vec3 vel = player.getDeltaMovement();
                        if (vel.y < 0.02) {
                            player.setDeltaMovement(vel.x, 0.06, vel.z);
                            player.hurtMarked = true;
                        }
                        player.fallDistance = 0.0F;
                        player.clearFire();
                        if (time % 6 == 0) {
                            spawnParticleSafe(level, PARTICLE_INFINITY, player.getX(), player.getY() + 0.05, player.getZ(), 2, 0.35, 0.02, 0.35, 0.01);
                        }
                    }
                }
                if (time % 20 == 0) {
                    int drain = getEffectiveCost(player, 2);
                    if (getCE(player) < drain) {
                        INFINITY_ACTIVE.remove(uuid);
                        if (HONORED_ONE_UNTIL.getOrDefault(uuid, 0L) <= time) {
                            setInfinityFlight(player, false);
                        }
                        player.sendSystemMessage(Component.literal("§c[Vô Hạ Hạn] Tự tắt do hết Chú Lực!"));
                    } else {
                        setCE(player, getCE(player) - drain);
                    }
                }

                int ringPeriod = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 6 : 4;
                if (time % ringPeriod == 0) {
                    double baseAngle = time * 0.26;
                    Vec3 c = player.position().add(0, 1.05, 0);
                    int pts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 3 : 4;
                    for (int i = 0; i < pts; i++) {
                        double a = baseAngle + (Math.PI * 2.0 / pts) * i;
                        spawnParticleSafe(level, PARTICLE_INFINITY,
                                c.x + Math.cos(a) * 1.35, c.y + Math.sin(a) * 0.52, c.z + Math.sin(a) * 1.35,
                                1, 0, 0, 0, 0);
                    }
                }

                if (time % 4 == 0) {
                    boolean shiftPress = player.isShiftKeyDown();
                    AABB barrier = player.getBoundingBox().inflate(shiftPress ? 4.5 : 3.8);
                    for (Entity entity : level.getEntities(player, barrier)) {
                        if (entity instanceof Projectile proj && proj.getOwner() != player) {
                            if (shiftPress) {
                                Vec3 rev = proj.position().subtract(player.getEyePosition()).normalize().scale(1.85);
                                proj.setOwner(player);
                                proj.setNoGravity(false);
                                proj.setDeltaMovement(rev);
                                proj.hurtMarked = true;
                                spawnParticleSafe(level, PARTICLE_INFINITY, proj.getX(), proj.getY(), proj.getZ(), 2, 0.1, 0.1, 0.1, 0.02);
                                level.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.8F);
                            } else {
                                proj.setDeltaMovement(Vec3.ZERO);
                                proj.setNoGravity(true);
                                proj.hurtMarked = true;
                                if (proj.tickCount > 60) {
                                    proj.discard();
                                }
                            }
                        } else if (entity instanceof LivingEntity target && target != player && target.isAlive()) {
                            BossTracker bt = ACTIVE_CURSES.get(target.getUUID());
                            if (bt != null && bt.type == CurseType.TOJI) {
                                continue;
                            }
                            if (target instanceof Monster || bt != null) {
                                Vec3 push = target.position().subtract(player.position());
                                if (push.lengthSqr() > 0.001) {
                                    Vec3 dir = push.normalize();
                                    double force = shiftPress ? 1.15 : 0.6;
                                    target.setDeltaMovement(dir.x * force, shiftPress ? 0.24 : 0.12, dir.z * force);
                                    target.hurtMarked = true;
                                    if (shiftPress) {
                                        // Ép Nát Vào Tường (Shibuya Hanami Crush)!
                                        BlockPos wallPos = BlockPos.containing(target.position().add(dir.scale(1.15)).add(0, 0.8, 0));
                                        BlockState wallState = level.getBlockState(wallPos);
                                        BlockState wallAbove = level.getBlockState(wallPos.above());
                                        boolean hitWall = wallState.blocksMotion() || wallAbove.blocksMotion();
                                        if (hitWall && WALL_CRUSH_COOLDOWN.getOrDefault(target.getUUID(), 0L) <= time) {
                                            WALL_CRUSH_COOLDOWN.put(target.getUUID(), time + 18L);
                                            BlockState shatter = wallState.blocksMotion() ? wallState : wallAbove;
                                            dealJujutsuDamage(level, target, player, 26.0F * DAMAGE_SCALE, DMG_TYPE_BLUE, false);
                                            if (bt != null) {
                                                addBossStagger(level, target, bt, 28.0F, player);
                                            }
                                            spawnParticleSafe(level, new BlockParticleOption(ParticleTypes.BLOCK, shatter),
                                                    wallPos.getX() + 0.5, wallPos.getY() + 0.5, wallPos.getZ() + 0.5, 8, 0.4, 0.5, 0.4, 0.15);
                                            spawnParticleSafe(level, ParticleTypes.EXPLOSION,
                                                    target.getX(), target.getY() + 1.0, target.getZ(), 1, 0, 0, 0, 0);
                                            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                                                    SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.1F, 0.9F);
                                            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                                                    SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.2F, 0.7F);
                                            player.displayClientMessage(Component.literal("§b§l✦ SHIBUYA CRUSH! ÉP NÁT VÀO TƯỜNG! ✦"), true);
                                        } else if (time % 12 == 0) {
                                            dealJujutsuDamage(level, target, player, 6.0F * DAMAGE_SCALE, DMG_TYPE_BLUE, false);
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
            }

            Long sdUntil = SIMPLE_DOMAIN_UNTIL.get(uuid);
            if (sdUntil != null) {
                if (time >= sdUntil) {
                    SIMPLE_DOMAIN_UNTIL.remove(uuid);
                } else {
                    if (time % 5 == 0) {
                        drawHorizontalRing(level, PARTICLE_SIMPLE_DOMAIN, player.position().add(0, 0.15, 0), 4.5, 16);
                    }
                    if (time % 10 == 0) {
                        AABB sdArea = player.getBoundingBox().inflate(4.5);
                        for (LivingEntity foe : level.getEntitiesOfClass(LivingEntity.class, sdArea,
                                e -> e != player && e.isAlive() && (e instanceof Monster || ACTIVE_CURSES.containsKey(e.getUUID())))) {
                            dealJujutsuDamage(level, foe, player, 8.5F * DAMAGE_SCALE, DMG_TYPE_MELEE, false);
                            Vec3 away = foe.position().subtract(player.position());
                            Vec3 dir = away.lengthSqr() > 0.001 ? away.normalize() : new Vec3(0, 1, 0);
                            foe.setDeltaMovement(dir.x * 0.95, 0.35, dir.z * 0.95);
                            foe.hurtMarked = true;
                            spawnParticleSafe(level, ParticleTypes.SWEEP_ATTACK, foe.getX(), foe.getY() + 1.0, foe.getZ(), 1, 0, 0, 0, 0);
                            level.playSound(null, foe.getX(), foe.getY(), foe.getZ(),
                                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 1.4F);
                        }
                    }
                }
            }

            // Làm mới cache quét mục tiêu Lục Nhãn mỗi 6 tick (tránh raycast spam)
            if (time % 6 == 0) {
                LivingEntity scanned = findTargetInSight(level, player, 28.0);
                if (scanned != null && scanned.isAlive()) {
                    String tName = scanned.getDisplayName().getString();
                    if (tName.length() > 36) tName = tName.substring(0, 36);
                    float tHp = Math.max(0.0F, Math.min(1.0F, scanned.getHealth() / Math.max(1.0F, scanned.getMaxHealth())));
                    String tInfo;
                    int tStagger = -2;
                    BossTracker bt = ACTIVE_CURSES.get(scanned.getUUID());
                    if (bt != null) {
                        if (bt.type.isBoss) {
                            tStagger = (bt.staggeredUntil > time) ? -1 : Math.round(bt.stagger);
                        }
                        if (bt.type == CurseType.MAHORAGA) {
                            int maxAdapt = bt.adaptationHits.values().stream().mapToInt(h -> Math.min(3, h / 3)).max().orElse(0);
                            tInfo = String.format("HP %.0f/%.0f | Thích nghi %d/3", scanned.getHealth(), scanned.getMaxHealth(), maxAdapt);
                        } else if (isSukunaType(bt.type) && bt.phase2) {
                            tInfo = String.format("HP %.0f/%.0f | PHASE 2 TRẢM KÍCH", scanned.getHealth(), scanned.getMaxHealth());
                        } else {
                            tInfo = String.format("HP %.0f/%.0f | %s", scanned.getHealth(), scanned.getMaxHealth(), bt.type.isBoss ? "ĐẶC CẤP" : "CHÚ LINH");
                        }
                    } else {
                        tInfo = String.format("HP %.0f/%.0f", scanned.getHealth(), scanned.getMaxHealth());
                    }
                    CACHED_TARGET_SCAN.put(uuid, new TargetScanCache(tName, tHp, tInfo, tStagger, time));
                } else {
                    CACHED_TARGET_SCAN.remove(uuid);
                }
            }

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
            tickTelekinesis(server);
            tickHitstops();
            tickTelegraphs(server);
            tickEnergyOrbs(server);
            tickShockwaves();
            tickBarrages(server);
            tickDomains(server);
            tickPlayerShrines(server);
            tickBeamClashes(server);
            tickBossShrines(server);
            tickDomainRestores();
            tickCursedSpiritsAndSpawning(server);
            tickShibuyaRaids(server);
        } catch (Exception e) {
            System.err.println("[GojoJJKMod] Lỗi onServerTick: " + e.getMessage());
        }
    }

    private static void tickTelegraphs(MinecraftServer server) {
        if (ACTIVE_TELEGRAPHS.isEmpty()) {
            return;
        }
        for (PendingTelegraph tg : ACTIVE_TELEGRAPHS) {
            tg.ticksLeft--;
            if (tg.ticksLeft > 0) {
                continue;
            }
            ACTIVE_TELEGRAPHS.remove(tg);
            Entity rawBoss = tg.level.getEntity(tg.bossId);
            if (!(rawBoss instanceof Mob boss) || !boss.isAlive()) {
                continue;
            }
            if (tg.kind == PendingTelegraph.Kind.PIERCING_BLOOD) {
                Vec3 from = boss.getEyePosition();
                Vec3 to = tg.targetPos;
                sendVfx(tg.level, GojoVfxRenderer.VFX_BEAM, from, to, 0.65F, 0.65F, 0xCC0A22, 0xFF99AA, 14);
                tg.level.playSound(null, from.x, from.y, from.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.25F, 1.35F);
                AABB hitBox = new AABB(from, to).inflate(1.3);
                for (ServerPlayer sp : tg.level.getEntitiesOfClass(ServerPlayer.class, hitBox, p -> !p.isCreative() && !p.isSpectator())) {
                    sp.hurt(tg.level.damageSources().magic(), 13.0F);
                }
            } else if (tg.kind == PendingTelegraph.Kind.LIGHTNING_STRIKE) {
                Vec3 top = tg.targetPos.add(0, 14.0, 0);
                sendVfx(tg.level, GojoVfxRenderer.VFX_LIGHTNING, top, tg.targetPos, 3.0F, 3.0F, 0x2CE8FF, 0xFFFFFF, 16);
                sendVfx(tg.level, GojoVfxRenderer.VFX_RING, tg.targetPos.add(0, 0.15, 0), Vec3.ZERO, 0.5F, 4.8F, 0x2CE8FF, 0xFFD84D, 14);
                tg.level.playSound(null, tg.targetPos.x, tg.targetPos.y, tg.targetPos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.4F, 1.1F);
                AABB blast = new AABB(tg.targetPos.x - 3.6, tg.targetPos.y - 2.0, tg.targetPos.z - 3.6,
                        tg.targetPos.x + 3.6, tg.targetPos.y + 4.0, tg.targetPos.z + 3.6);
                for (ServerPlayer sp : tg.level.getEntitiesOfClass(ServerPlayer.class, blast, p -> !p.isCreative() && !p.isSpectator())) {
                    sp.hurt(tg.level.damageSources().lightningBolt(), 14.0F);
                }
            } else if (tg.kind == PendingTelegraph.Kind.MACH3_DASH) {
                BossTracker bt = ACTIVE_CURSES.get(boss.getUUID());
                if (bt != null) bt.charging = true;
                sendVfx(tg.level, GojoVfxRenderer.VFX_TELEGRAPH, boss.position().add(0, 0.12, 0), Vec3.ZERO,
                        5.5F, 5.5F, 0xFF1A38, 0xFFD84D, 28);
                Vec3 dashDir = tg.targetPos.subtract(boss.position());
                Vec3 norm = dashDir.lengthSqr() > 0.001 ? dashDir.normalize() : new Vec3(1, 0, 0);
                sendVfx(tg.level, GojoVfxRenderer.VFX_BEAM, boss.position().add(0, 1.0, 0), tg.targetPos.add(0, 1.0, 0),
                        0.45F, 0.45F, 0xDDE8FF, 0xFFFFFF, 12);
                boss.setDeltaMovement(norm.x * 2.8, 0.32, norm.z * 2.8);
                boss.hurtMarked = true;
                tg.level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.1F, 1.75F);
            }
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
                    spawnShockwave(orb.level, orb.pos, PARTICLE_BLUE, 0.8, orb.type == EnergyOrb.Type.MAX_BLUE ? 7.5 : 4.5, 8);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.2F);
                }
                ACTIVE_ORBS.remove(orb);
                continue;
            }

            ServerPlayer owner = server.getPlayerList().getPlayer(orb.ownerId);

            if (orb.type == EnergyOrb.Type.BLUE || orb.type == EnergyOrb.Type.MAX_BLUE) {
                boolean isMax = (orb.type == EnergyOrb.Type.MAX_BLUE);
                BlockPos nextPos = BlockPos.containing(orb.pos.add(orb.velocity));
                if (orb.level.getBlockState(nextPos).isAir() && orb.age < 18) {
                    orb.pos = orb.pos.add(orb.velocity);
                }

                if (orb.age % 2 == 0) {
                    double rad = (isMax ? 2.3 : 1.25) * (orb.amplified ? 1.3 : 1.0);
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
                    double pullRadius = (isMax ? 10.5 : 7.5) * (orb.amplified ? 1.25 : 1.0);
                    AABB pullArea = new AABB(orb.pos.x - pullRadius, orb.pos.y - 5.5, orb.pos.z - pullRadius,
                            orb.pos.x + pullRadius, orb.pos.y + 5.5, orb.pos.z + pullRadius);
                    for (Projectile proj : orb.level.getEntitiesOfClass(Projectile.class, pullArea, p -> p.getOwner() != owner)) {
                        Vec3 pull = orb.pos.subtract(proj.position()).normalize().scale(0.65);
                        proj.setDeltaMovement(pull);
                        proj.hurtMarked = true;
                    }
                    for (LivingEntity target : orb.level.getEntitiesOfClass(LivingEntity.class, pullArea, e -> e != owner && e.isAlive())) {
                        Vec3 pull = orb.pos.subtract(target.position());
                        double dist = pull.length();
                        if (dist > 0.4) {
                            Vec3 dir = pull.normalize();
                            Vec3 swirl = isMax ? new Vec3(-dir.z * 0.35, 0.24, dir.x * 0.35) : new Vec3(0, 0.12, 0);
                            target.setDeltaMovement(dir.scale(isMax ? 0.74 : 0.58).add(swirl));
                            target.hurtMarked = true;
                        }
                        if (orb.age % 8 == 0 && dist <= (isMax ? 5.0 : 3.6)) {
                            dealJujutsuDamage(orb.level, target, owner, (isMax ? 9.0F : 6.0F) * orb.damageMultiplier, DMG_TYPE_BLUE, false);
                        }
                    }
                }
            } else if (orb.type == EnergyOrb.Type.RED_HOMING) {
                for (EnergyOrb other : ACTIVE_ORBS) {
                    if (other != orb && other.level == orb.level
                            && (other.type == EnergyOrb.Type.BLUE || other.type == EnergyOrb.Type.MAX_BLUE)
                            && other.pos.distanceTo(orb.pos) < 3.6) {
                        triggerResonanceHollowPurple(orb.level, owner, other.pos, Math.max(orb.damageMultiplier, other.damageMultiplier));
                        ACTIVE_ORBS.remove(other);
                        ACTIVE_ORBS.remove(orb);
                        return;
                    }
                }

                LivingEntity homingTarget = null;
                double bestD = 24.0;
                AABB search = new AABB(orb.pos.x - 16, orb.pos.y - 9, orb.pos.z - 16, orb.pos.x + 16, orb.pos.y + 9, orb.pos.z + 16);
                for (LivingEntity e : orb.level.getEntitiesOfClass(LivingEntity.class, search, ent -> ent != owner && ent.isAlive())) {
                    double d = e.position().distanceTo(orb.pos);
                    if (d < bestD) {
                        bestD = d;
                        homingTarget = e;
                    }
                }
                if (homingTarget != null && orb.age > 5) {
                    Vec3 desired = homingTarget.getEyePosition().subtract(orb.pos).normalize().scale(1.28);
                    orb.velocity = orb.velocity.scale(0.65).add(desired.scale(0.35));
                }
                orb.pos = orb.pos.add(orb.velocity);
                spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x, orb.pos.y, orb.pos.z, 5, 0.22, 0.22, 0.22, 0.03);

                boolean hit = (homingTarget != null && homingTarget.getEyePosition().distanceTo(orb.pos) < 2.2)
                        || !orb.level.getBlockState(BlockPos.containing(orb.pos)).isAir();
                if (hit || orb.age >= orb.maxAge - 1) {
                    spawnParticleSafe(orb.level, ParticleTypes.FLASH, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    spawnParticleSafe(orb.level, ParticleTypes.SONIC_BOOM, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    spawnShockwave(orb.level, orb.pos, PARTICLE_RED, 0.6, orb.amplified ? 7.8 : 6.0, 8);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.9F);
                    double r = orb.amplified ? 7.2 : 5.6;
                    AABB blast = new AABB(orb.pos.x - r, orb.pos.y - 4.0, orb.pos.z - r, orb.pos.x + r, orb.pos.y + 4.0, orb.pos.z + r);
                    for (LivingEntity victim : orb.level.getEntitiesOfClass(LivingEntity.class, blast, ent -> ent != owner && ent.isAlive())) {
                        dealJujutsuDamage(orb.level, victim, owner, 34.0F * orb.damageMultiplier, DMG_TYPE_RED, false);
                        Vec3 push = victim.position().subtract(orb.pos);
                        Vec3 dir = push.lengthSqr() > 0.001 ? push.normalize() : new Vec3(0, 1, 0);
                        victim.setDeltaMovement(dir.x * 2.4, 0.9, dir.z * 2.4);
                        victim.hurtMarked = true;
                    }
                    ACTIVE_ORBS.remove(orb);
                }
            } else if (orb.type == EnergyOrb.Type.PURPLE) {
                if (orb.age <= 16) {
                    if (owner != null) {
                        Vec3 look = owner.getLookAngle().normalize();
                        orb.pos = owner.getEyePosition().add(look.scale(3.0));
                        orb.velocity = look.scale(1.42);
                    }
                    double angle = orb.age * 0.78;
                    double r = Math.max(0.1, (16 - orb.age) * 0.14);
                    spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x + Math.cos(angle) * r, orb.pos.y, orb.pos.z + Math.sin(angle) * r, 3, 0.15, 0.15, 0.15, 0.02);
                    spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x - Math.cos(angle) * r, orb.pos.y, orb.pos.z - Math.sin(angle) * r, 3, 0.15, 0.15, 0.15, 0.02);
                    if (orb.age == 16) {
                        spawnParticleSafe(orb.level, ParticleTypes.FLASH, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                        spawnShockwave(orb.level, orb.pos, PARTICLE_PURPLE, 0.6, orb.amplified ? 7.2 : 5.2, 8);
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
                    double helixR = orb.amplified ? 2.4 : 1.8;
                    Vec3 offset = side.scale(Math.cos(helixAngle) * helixR).add(up.scale(Math.sin(helixAngle) * helixR));

                    spawnParticleSafe(orb.level, PARTICLE_PURPLE, orb.pos.x, orb.pos.y, orb.pos.z, 8, 0.85, 0.85, 0.85, 0.04);
                    spawnParticleSafe(orb.level, PARTICLE_BLUE, orb.pos.x + offset.x, orb.pos.y + offset.y, orb.pos.z + offset.z, 2, 0.1, 0.1, 0.1, 0.02);
                    spawnParticleSafe(orb.level, PARTICLE_RED, orb.pos.x - offset.x, orb.pos.y - offset.y, orb.pos.z - offset.z, 2, 0.1, 0.1, 0.1, 0.02);
                    if (orb.age % 5 == 0) {
                        spawnParticleSafe(orb.level, ParticleTypes.SONIC_BOOM, orb.pos.x, orb.pos.y, orb.pos.z, 1, 0, 0, 0, 0);
                    }

                    double hitR = orb.amplified ? 5.2 : 4.1;
                    AABB hitArea = new AABB(orb.pos.x - hitR, orb.pos.y - hitR, orb.pos.z - hitR,
                            orb.pos.x + hitR, orb.pos.y + hitR, orb.pos.z + hitR);
                    for (LivingEntity target : orb.level.getEntitiesOfClass(LivingEntity.class, hitArea, e -> e != owner && e.isAlive())) {
                        dealJujutsuDamage(orb.level, target, owner, 58.0F * orb.damageMultiplier, DMG_TYPE_PURPLE, true);
                        target.setDeltaMovement(orb.velocity.x * 1.6, 0.7, orb.velocity.z * 1.6);
                        target.hurtMarked = true;
                    }

                    if (HOLLOW_PURPLE_GRIEF) {
                        carveHollowTunnel(orb.level, BlockPos.containing(orb.pos), orb.amplified ? 3 : 2);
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
                    spawnShockwave(orb.level, orb.pos, PARTICLE_PURPLE, 1.2, orb.amplified ? 16.5 : 13.5, 12);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 2.0F, 0.6F);
                    orb.level.playSound(null, orb.pos.x, orb.pos.y, orb.pos.z,
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0F, 0.55F);

                    if (owner != null) {
                        syncHudToClient(owner, FLASH_PURPLE, 26);
                    }

                    double nr = orb.amplified ? 18.0 : 14.5;
                    AABB nukeBox = new AABB(orb.pos.x - nr, orb.pos.y - 10.0, orb.pos.z - nr,
                            orb.pos.x + nr, orb.pos.y + 10.0, orb.pos.z + nr);
                    for (LivingEntity victim : orb.level.getEntitiesOfClass(LivingEntity.class, nukeBox, e -> e != owner && e.isAlive())) {
                        dealJujutsuDamage(orb.level, victim, owner, 72.0F * orb.damageMultiplier, DMG_TYPE_PURPLE, true);
                        Vec3 push = victim.position().subtract(orb.pos);
                        Vec3 dir = push.lengthSqr() > 0.001 ? push.normalize() : new Vec3(0, 1, 0);
                        victim.setDeltaMovement(dir.x * 2.8, 1.2, dir.z * 2.8);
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

    private static void tickTelekinesis(MinecraftServer server) {
        if (ACTIVE_TELEKINESIS.isEmpty()) {
            return;
        }
        for (UUID ownerId : new ArrayList<>(ACTIVE_TELEKINESIS.keySet())) {
            TelekinesisTask tk = ACTIVE_TELEKINESIS.get(ownerId);
            if (tk == null) continue;
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            Entity raw = tk.level.getEntity(tk.targetId);
            if (owner == null || !(raw instanceof LivingEntity target) || !target.isAlive()) {
                if (raw instanceof LivingEntity le) le.setNoGravity(false);
                ACTIVE_TELEKINESIS.remove(ownerId);
                continue;
            }
            if (!tk.thrown) {
                tk.holdTicks++;
                Vec3 holdPos = owner.getEyePosition().add(owner.getLookAngle().normalize().scale(4.2)).add(0, -0.4, 0);
                Vec3 pull = holdPos.subtract(target.position());
                target.setNoGravity(true);
                target.setDeltaMovement(pull.scale(0.55));
                target.hurtMarked = true;
                if (tk.holdTicks % 4 == 0) {
                    spawnParticleSafe(tk.level, PARTICLE_BLUE, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.3, 0.3, 0.3, 0.02);
                }
                if (tk.holdTicks >= 40) {
                    throwTelekinesisTarget(owner, tk);
                }
            } else {
                tk.throwTicks++;
                BlockPos ahead = BlockPos.containing(target.position().add(tk.throwDir.scale(0.95)).add(0, 0.6, 0));
                BlockState wallState = tk.level.getBlockState(ahead);
                boolean hitWall = wallState.blocksMotion();
                boolean hitOther = !tk.level.getEntitiesOfClass(LivingEntity.class,
                        target.getBoundingBox().inflate(0.8), e -> e != owner && e != target && e.isAlive()).isEmpty();
                if (hitWall || hitOther) {
                    dealJujutsuDamage(tk.level, target, owner, 32.0F * tk.damageMultiplier, DMG_TYPE_BLUE, false);
                    spawnShockwave(tk.level, target.position().add(0, 1.0, 0), PARTICLE_BLUE, 0.5, 4.2, 6);
                    if (hitWall) {
                        spawnParticleSafe(tk.level, new BlockParticleOption(ParticleTypes.BLOCK, wallState),
                                ahead.getX() + 0.5, ahead.getY() + 0.5, ahead.getZ() + 0.5, 8, 0.4, 0.5, 0.4, 0.15);
                    }
                    tk.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.1F, 0.95F);
                    ACTIVE_TELEKINESIS.remove(ownerId);
                } else if (tk.throwTicks >= 18) {
                    ACTIVE_TELEKINESIS.remove(ownerId);
                }
            }
        }
    }

    private static void tickHitstops() {
        if (ACTIVE_HITSTOPS.isEmpty()) {
            return;
        }
        for (HitstopTask hs : ACTIVE_HITSTOPS) {
            hs.ticksLeft--;
            AABB box = new AABB(hs.center.x - hs.radius, hs.center.y - hs.radius * 0.6, hs.center.z - hs.radius,
                    hs.center.x + hs.radius, hs.center.y + hs.radius * 0.6, hs.center.z + hs.radius);
            for (LivingEntity e : hs.level.getEntitiesOfClass(LivingEntity.class, box,
                    ent -> ent.isAlive() && !ent.getUUID().equals(hs.attackerId) && !(ent instanceof Player))) {
                e.setDeltaMovement(Vec3.ZERO);
                e.hurtMarked = true;
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 127, false, false));
            }
            if (hs.ticksLeft <= 0) {
                ACTIVE_HITSTOPS.remove(hs);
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
            if (ring.age % 2 != 0) {
                continue;
            }
            double t = ring.age / (double) ring.duration;
            double currentRadius = ring.startRadius + (ring.endRadius - ring.startRadius) * t;
            int points = Math.max(4, Math.min(10, (int) (currentRadius * 1.4)));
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
                dealJujutsuDamage(task.level, target, player, 11.0F * task.damageMultiplier, DMG_TYPE_MELEE, false);
                target.setDeltaMovement(0, 0.28, 0);
                target.hurtMarked = true;
                spawnParticleSafe(task.level, PARTICLE_BLUE, target.getX(), target.getY() + 1.0, target.getZ(), 6, 0.4, 0.5, 0.4, 0.06);
                task.level.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.35F);
            } else {
                dealJujutsuDamage(task.level, target, player, 28.0F * task.damageMultiplier, DMG_TYPE_MELEE, false);
                Vec3 knock = target.position().subtract(player.position());
                Vec3 dir = knock.lengthSqr() > 0.001 ? knock.normalize() : new Vec3(0, 1, 0);
                target.setDeltaMovement(dir.x * 2.4, 0.85, dir.z * 2.4);
                target.hurtMarked = true;
                triggerBlackFlashVisuals(player, target);
                ACTIVE_BARRAGES.remove(task);
            }
        }
    }

    /**
     * Dựng Lãnh Địa theo đợt mượt & Tranh Chấp Lãnh Địa tương tác (Sukuna ép xuống, Gojo đánh/Niệm Chú để thắng!).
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
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            if (time >= domain.expireTick) {
                closeDomainSmooth(ownerId);
                if (owner != null) {
                    applyCtBurnout(owner);
                    owner.sendSystemMessage(Component.literal("§d[Lãnh Địa] §7Vô Lượng Không Xứ kết thúc, địa hình đang khôi phục nguyên vẹn."));
                    syncHudToClient(owner, FLASH_NONE, 0);
                }
                continue;
            }

            int budget = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 64 : 110;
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
                boolean isApex = pos.getX() == domain.center.getX() && pos.getZ() == domain.center.getZ()
                        && pos.getY() >= domain.center.getY() + domain.radius - 1;
                BlockState voidBlock;
                if (isFloor) {
                    voidBlock = Blocks.BLACK_CONCRETE.defaultBlockState();
                } else if (isApex) {
                    voidBlock = Blocks.SEA_LANTERN.defaultBlockState();
                } else if (domain.isBasketball) {
                    voidBlock = (RANDOM.nextInt(100) < 35)
                            ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                            : Blocks.OBSIDIAN.defaultBlockState();
                } else {
                    int roll = RANDOM.nextInt(100);
                    if (roll < 12) voidBlock = Blocks.AMETHYST_BLOCK.defaultBlockState();
                    else if (roll < 28) voidBlock = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                    else voidBlock = Blocks.BLACK_CONCRETE.defaultBlockState();
                }
                domain.level.setBlock(pos, voidBlock, DOMAIN_BLOCK_FLAGS);
                placed++;
            }

            // Tranh Chấp Lãnh Địa tương tác: Basketball Domain giảm 50% áp lực từ Sukuna!
            BossShrineDomain rival = findRivalShrine(domain);
            if (rival != null && time % 15 == 0) {
                int drain = domain.isBasketball ? 2 : (4 + RANDOM.nextInt(3));
                domain.clashAdvantage = Math.max(-100, domain.clashAdvantage - drain);
                Vec3 mid = Vec3.atCenterOf(domain.center).add(Vec3.atCenterOf(rival.center)).scale(0.5).add(0, 1.5, 0);
                spawnShockwave(domain.level, mid, PARTICLE_PURPLE, 0.8, 5.5, 5);
                spawnShockwave(domain.level, mid, PARTICLE_SUKUNA, 0.8, 5.5, 5);
                resolveDomainClashOutcome(domain, rival, owner);
            }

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

            if (time % 6 == 0) {
                AABB area = new AABB(domain.center).inflate(domain.radius - 0.5);
                for (LivingEntity entity : domain.level.getEntitiesOfClass(LivingEntity.class, area,
                        e -> !e.getUUID().equals(ownerId) && e.isAlive())) {
                    // Trong lúc Tranh Chấp Lãnh Địa, Sukuna không bị đóng băng để đánh tay đôi kịch tính!
                    boolean isClashingSukuna = rival != null && entity.getUUID().equals(rival.bossId);
                    if (!isClashingSukuna) {
                        entity.setDeltaMovement(Vec3.ZERO);
                        entity.hurtMarked = true;
                        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 10, false, false));
                        entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
                        entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 10, false, false));
                    }
                    if (time % 18 == 0 && !isClashingSukuna) {
                        dealJujutsuDamage(domain.level, entity, owner, 7.5F * DAMAGE_SCALE, DMG_TYPE_PURPLE, true);
                    }
                }
            }
        }
    }

    private static void tickBossShrines(MinecraftServer server) {
        if (ACTIVE_BOSS_SHRINES.isEmpty()) {
            return;
        }
        for (UUID bossId : new ArrayList<>(ACTIVE_BOSS_SHRINES.keySet())) {
            BossShrineDomain shrine = ACTIVE_BOSS_SHRINES.get(bossId);
            if (shrine == null) continue;
            long now = shrine.level.getGameTime();
            Entity boss = shrine.level.getEntity(bossId);
            if (now >= shrine.expireTick || boss == null || !boss.isAlive()) {
                ACTIVE_BOSS_SHRINES.remove(bossId);
                continue;
            }
            if (now % 40 == 0) {
                sendVfx(shrine.level, GojoVfxRenderer.VFX_SHRINE, Vec3.atCenterOf(shrine.center),
                        Vec3.ZERO, (float) shrine.radius, (float) shrine.radius, 0xCC0A22, 0xFF99AA, 46);
            }
            if (now % 6 == 0) {
                sendVfx(shrine.level, GojoVfxRenderer.VFX_RING, Vec3.atCenterOf(shrine.center).add(0, 0.25, 0),
                        Vec3.ZERO, (float) shrine.radius - 0.8F, (float) shrine.radius + 0.4F, 0xE6152A, 0xFF8899, 10);
                sendVfx(shrine.level, GojoVfxRenderer.VFX_SLASH,
                        Vec3.atCenterOf(shrine.center).add((RANDOM.nextDouble() - 0.5) * 10.0, 1.0 + RANDOM.nextDouble() * 2.5, (RANDOM.nextDouble() - 0.5) * 10.0),
                        new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, (RANDOM.nextDouble() - 0.5) * 1.1, 0),
                        1.5F, 4.2F, 0xFF142E, 0xFFFFFF, 9);
            }
            if (now % 16 == 0) {
                AABB area = new AABB(shrine.center).inflate(shrine.radius);
                for (ServerPlayer sp : shrine.level.getEntitiesOfClass(ServerPlayer.class, area, p -> !p.isCreative() && !p.isSpectator())) {
                    boolean protectedByDomain = ACTIVE_DOMAINS.containsKey(sp.getUUID())
                            || SIMPLE_DOMAIN_UNTIL.getOrDefault(sp.getUUID(), 0L) > now;
                    if (!protectedByDomain) {
                        sp.hurt(shrine.level.damageSources().magic(), 5.5F);
                        shrine.level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.9F, 0.7F);
                    }
                }
            }
        }
    }

    private static void tickDomainRestores() {
        if (RESTORING_DOMAINS.isEmpty()) {
            return;
        }
        int budget = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 64 : 110;
        for (DomainRestoreJob job : RESTORING_DOMAINS) {
            if (job.step(budget)) {
                RESTORING_DOMAINS.remove(job);
            }
        }
    }

    // ========================================================================
    // 17 CHÚ LINH & BOSS ĐẶC CẤP, 7 CHƯƠNG CỐT TRUYỆN & THÁP VÔ TẬN (/gojo menu)
    // ========================================================================

    static enum CurseType {
        FLY_HEAD("fly_head", "§5Oán Linh Cấp 3 (Cursed Fly)", false, 30.0, 5.0, 24, BossEvent.BossBarColor.PURPLE, PARTICLE_PURPLE),
        TRANSFIGURED_HUMAN("transfigured_human", "§dBiến Dị Nhân (Transfigured)", false, 45.0, 7.0, 32, BossEvent.BossBarColor.PINK, PARTICLE_PURPLE),
        BLOOD_CURSE("blood_curse", "§4Huyết Oán Linh (Blood Curse)", false, 85.0, 8.5, 48, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA),
        FINGER_BEARER("finger_bearer", "§c§lChú Linh Ngón Tay (Cấp 1)", false, 90.0, 8.0, 50, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA),
        CURSED_WOMB("cursed_womb", "§5§lThai Nguyền (Cursed Womb)", false, 110.0, 9.0, 65, BossEvent.BossBarColor.PURPLE, PARTICLE_GRAVITY),
        JOGO("jogo", "§6§l🔥 BOSS ĐẶC CẤP: JOGO (Hỏa Diệm)", true, 280.0, 10.0, 140, BossEvent.BossBarColor.YELLOW, PARTICLE_RED),
        HANAMI("hanami", "§2§l🌿 BOSS ĐẶC CẤP: HANAMI (Rừng Rậm)", true, 320.0, 11.0, 145, BossEvent.BossBarColor.GREEN, PARTICLE_RCT),
        MAHITO("mahito", "§5§l👁 BOSS ĐẶC CẤP: MAHITO (Vô Vi)", true, 300.0, 11.0, 155, BossEvent.BossBarColor.PURPLE, PARTICLE_PURPLE),
        TOJI("toji", "§8§l🗡 BOSS ĐẶC CẤP: TOJI FUSHIGURO", true, 360.0, 13.0, 190, BossEvent.BossBarColor.WHITE, PARTICLE_INFINITY),
        URAUME("uraume", "§b§l❄ BOSS ĐẶC CẤP: URAUME (Băng Ngưng)", true, 340.0, 12.0, 200, BossEvent.BossBarColor.BLUE, PARTICLE_FROST),
        CHOSO("choso", "§4§l🩸 BOSS ĐẶC CẤP: CHOSO (Xuyên Huyết)", true, 360.0, 12.0, 210, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA),
        NAOYA("naoya", "§f§l💨 BOSS ĐẶC CẤP: NAOYA (Mach 3)", true, 380.0, 13.0, 230, BossEvent.BossBarColor.WHITE, PARTICLE_INFINITY),
        KASHIMO("kashimo", "§b§l⚡ BOSS ĐẶC CẤP: KASHIMO (Lôi Thần)", true, 400.0, 14.0, 250, BossEvent.BossBarColor.BLUE, PARTICLE_INFINITY),
        KENJAKU("kenjaku", "§5§l🧠 BOSS ĐẶC CẤP: KENJAKU (Trọng Lực)", true, 420.0, 13.0, 260, BossEvent.BossBarColor.PURPLE, PARTICLE_GRAVITY),
        AGITO("agito", "§a§l⚡ HỢP THÚ NGẠC THỔ: AGITO", true, 360.0, 12.0, 240, BossEvent.BossBarColor.GREEN, PARTICLE_AGITO_HEAL),
        MAHORAGA("mahoraga", "§6§l⚙ SIÊU BOSS: MAHORAGA (Thích Nghi)", true, 480.0, 14.0, 300, BossEvent.BossBarColor.YELLOW, PARTICLE_MAHORAGA_GOLD),
        YUTA("yuta", "§d§l💍 BOSS ĐẶC CẤP: YUTA OKKOTSU (Rika)", true, 460.0, 13.5, 290, BossEvent.BossBarColor.PINK, PARTICLE_BLOSSOM),
        MAKI("maki", "§a§l🗡 BOSS ĐẶC CẤP: MAKI ZENIN (Thiên Dữ)", true, 420.0, 14.0, 270, BossEvent.BossBarColor.GREEN, PARTICLE_AGITO_HEAL),
        SUKUNA("sukuna", "§4§l☠ SIÊU BOSS: RYOMEN SUKUNA", true, 550.0, 15.0, 340, BossEvent.BossBarColor.RED, PARTICLE_SUKUNA),
        SUKUNA_HEIAN("sukuna_heian", "§4§l☠ VUA LỜI NGUYỀN: SUKUNA HEIAN (4 TAY)", true, 750.0, 18.0, 500, BossEvent.BossBarColor.RED, PARTICLE_VOW);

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

    private static CurseType findCurseById(String id) {
        for (CurseType t : CurseType.values()) {
            if (t.id.equals(id)) return t;
        }
        return null;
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
                    ACTIVE_BOSS_SHRINES.remove(id);
                    ACTIVE_CURSES.remove(id);
                    continue;
                }

                if (tracker.bossBar != null) {
                    tracker.bossBar.setProgress(Math.max(0.0F, Math.min(1.0F, mob.getHealth() / mob.getMaxHealth())));
                    for (ServerPlayer sp : tracker.level.players()) {
                        if (sp.distanceToSqr(mob) <= 44.0 * 44.0) {
                            tracker.bossBar.addPlayer(sp);
                        } else {
                            tracker.bossBar.removePlayer(sp);
                        }
                    }
                }

                // Boss đang bị Phá Giáp (Stagger / Guard Break) -> đóng băng 3s, bỏ qua tung chiêu
                if (tracker.staggeredUntil > tick) {
                    mob.setDeltaMovement(Vec3.ZERO);
                    mob.hurtMarked = true;
                    if (tick % 12 == 0) {
                        spawnParticleSafe(tracker.level, PARTICLE_MAHORAGA_GOLD, mob.getX(), mob.getY() + 2.4, mob.getZ(), 2, 0.35, 0.1, 0.35, 0.02);
                    }
                    continue;
                }

                if (tracker.type == CurseType.MAHORAGA) {
                    double spin = tick * 0.18;
                    Vec3 halo = mob.position().add(0, 2.75, 0);
                    int pts = (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 3 : 6;
                    for (int i = 0; i < pts; i++) {
                        double a = spin + i * (Math.PI * 2.0 / pts);
                        spawnParticleSafe(tracker.level, PARTICLE_MAHORAGA_GOLD,
                                halo.x + Math.cos(a) * 1.15, halo.y, halo.z + Math.sin(a) * 1.15,
                                1, 0, 0, 0, 0);
                    }
                } else if (tick % 12 == 0) {
                    spawnParticleSafe(tracker.level, tracker.type.auraParticle,
                            mob.getX(), mob.getY() + 1.1, mob.getZ(), tracker.type.isBoss ? 2 : 1, 0.4, 0.55, 0.4, 0.02);
                }

                if (isSukunaType(tracker.type) && !tracker.phase2 && mob.getHealth() <= mob.getMaxHealth() * 0.50F) {
                    tracker.phase2 = true;
                    boolean heian = tracker.type == CurseType.SUKUNA_HEIAN;
                    mob.heal(heian ? 70.0F : 45.0F);
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 2, false, false));
                    spawnShockwave(tracker.level, mob.position().add(0, 1.0, 0), heian ? PARTICLE_VOW : PARTICLE_SUKUNA, 0.8, 9.5, 8);
                    tracker.level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.4F, heian ? 0.55F : 0.7F);
                    if (BOSS_DOMAIN_ENABLED) {
                        ACTIVE_BOSS_SHRINES.put(mob.getUUID(), new BossShrineDomain(tracker.level, mob.getUUID(), mob.blockPosition(), heian ? 14.0 : 12.0, tick + (heian ? 320L : 260L)));
                    }
                    for (ServerPlayer sp : tracker.level.players()) {
                        if (sp.distanceToSqr(mob) <= 36.0 * 36.0) {
                            sendTitle(sp, heian ? "§4§l☠ PHỤC MA NGỰ TRÙ TỬ: HEIAN ☠" : "§4§l☠ PHỤC MA NGỰ TRÙ TỬ ☠",
                                    "§cMở Lãnh Địa Thu Nhỏ [G] + Đánh/Niệm Chú [V] để Tranh Chấp!", 5, 48, 12);
                            syncHudToClient(sp, FLASH_CLASH, 22);
                        }
                    }
                }

                if (tick >= tracker.nextSkillTick) {
                    LivingEntity target = mob.getTarget();
                    if (target == null) {
                        Player nearest = tracker.level.getNearestPlayer(mob, 26.0);
                        if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                            mob.setTarget(nearest);
                            target = nearest;
                        }
                    }
                    if (target != null && target.isAlive() && target.distanceTo(mob) <= 24.0) {
                        executeCurseSkill(tracker.level, mob, target, tracker);
                        tracker.nextSkillTick = tick + (isSukunaType(tracker.type) || tracker.type == CurseType.TOJI ? 60L : 82L);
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
                if (roll < 42) spawnType = CurseType.FLY_HEAD;
                else if (roll < 76) spawnType = CurseType.FINGER_BEARER;
                else {
                    CurseType[] bosses = {CurseType.JOGO, CurseType.HANAMI, CurseType.MAHITO, CurseType.TOJI, CurseType.URAUME, CurseType.KENJAKU, CurseType.MAHORAGA, CurseType.SUKUNA};
                    spawnType = bosses[RANDOM.nextInt(bosses.length)];
                }
                spawnCurse(level, player, spawnType, false);
                break;
            }
        }
    }

    private static void executeCurseSkill(ServerLevel level, Mob mob, LivingEntity target, BossTracker tracker) {
        Vec3 from = mob.getEyePosition();
        Vec3 dir = target.getEyePosition().subtract(from).normalize();

        switch (tracker.type) {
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
                spawnShockwave(level, mob.position().add(0, 0.8, 0), PARTICLE_RED, 0.8, 5.2, 8);
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.7F);
            }
            case HANAMI -> {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                mob.heal(7.0F);
                drawHorizontalRing(level, PARTICLE_RCT, target.position().add(0, 0.3, 0), 1.6, 10);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 0.9F, 0.8F);
            }
            case MAHITO -> {
                Vec3 blink = target.position().subtract(target.getLookAngle().normalize().scale(2.8));
                drawParticleBeam(level, PARTICLE_PURPLE, mob.position().add(0, 1.0, 0), blink.add(0, 1.0, 0), 8);
                mob.teleportTo(blink.x, target.getY(), blink.z);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 65, 1));
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 1.2F);
            }
            case TOJI -> {
                Vec3 dash = target.position().subtract(mob.position());
                Vec3 d = dash.lengthSqr() > 0.001 ? dash.normalize() : new Vec3(1, 0, 0);
                drawParticleBeam(level, PARTICLE_INFINITY, mob.position().add(0, 1.0, 0), target.position().add(0, 1.0, 0), 8);
                mob.setDeltaMovement(d.x * 1.9, 0.42, d.z * 1.9);
                mob.hurtMarked = true;
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.25F, 1.6F);
            }
            case MAHORAGA -> {
                mob.heal(8.0F);
                spawnShockwave(level, mob.position().add(0, 1.0, 0), PARTICLE_MAHORAGA_GOLD, 0.8, 6.2, 8);
                if (target.distanceTo(mob) <= 7.0) {
                    target.hurt(level.damageSources().mobAttack(mob), 11.0F);
                    Vec3 kb = target.position().subtract(mob.position()).normalize();
                    target.setDeltaMovement(kb.x * 1.8, 0.65, kb.z * 1.8);
                    target.hurtMarked = true;
                }
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.2F, 0.8F);
            }
            case URAUME -> {
                spawnShockwave(level, mob.position().add(0, 0.8, 0), PARTICLE_FROST, 0.6, 8.5, 7);
                AABB frostBox = mob.getBoundingBox().inflate(9.5);
                for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, frostBox, e -> e != mob && e.isAlive() && !ACTIVE_CURSES.containsKey(e.getUUID()))) {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 3));
                    victim.setTicksFrozen(Math.min(200, victim.getTicksFrozen() + 100));
                    victim.hurt(level.damageSources().magic(), 9.0F);
                }
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.3F, 1.6F);
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 1.1F, 0.85F);
            }
            case KENJAKU -> {
                spawnShockwave(level, target.position().add(0, 0.4, 0), PARTICLE_GRAVITY, 4.5, 0.5, 7);
                if (target instanceof ServerPlayer sp) {
                    GRAVITY_LOCK_UNTIL.put(sp.getUUID(), level.getGameTime() + 60L); // Khóa bay 3s!
                    setInfinityFlight(sp, false);
                    sp.setDeltaMovement(0, -1.35, 0);
                    sp.hurtMarked = true;
                    sp.displayClientMessage(Component.literal("§5§l[KENJAKU] §dTrọng Lực đè nặng — Khóa bay Vô Hạ Hạn trong 3 giây!"), true);
                }
                target.hurt(level.damageSources().magic(), 8.0F);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.9F, 0.6F);
                // Triệu hồi tối đa 2 Oán Linh (giới hạn tổng 4 còn sống)
                tracker.summons.removeIf(uid -> {
                    Entity s = level.getEntity(uid);
                    return s == null || !s.isAlive();
                });
                if (tracker.summons.size() < 4 && target instanceof ServerPlayer sp) {
                    int spawnCount = Math.min(2, 4 - tracker.summons.size());
                    for (int i = 0; i < spawnCount; i++) {
                        UUID sid = spawnCurse(level, sp, CurseType.FLY_HEAD, false);
                        if (sid != null) tracker.summons.add(sid);
                    }
                }
            }
            case AGITO -> {
                mob.heal(15.0F);
                spawnShockwave(level, mob.position().add(0, 1.1, 0), PARTICLE_AGITO_HEAL, 0.5, 6.0, 6);
                for (BossTracker ally : ACTIVE_CURSES.values()) {
                    if (ally.entityId.equals(mob.getUUID()) || !ally.type.isBoss) continue;
                    Entity ae = ally.level.getEntity(ally.entityId);
                    if (ae instanceof LivingEntity ale && ale.isAlive() && ale.distanceToSqr(mob) <= 22.0 * 22.0) {
                        ale.heal(25.0F);
                        drawParticleBeam(level, PARTICLE_AGITO_HEAL, mob.position().add(0, 1.4, 0), ale.position().add(0, 1.4, 0), 7);
                    }
                }
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.HOSTILE, 1.1F, 1.4F);
            }
            case TRANSFIGURED_HUMAN -> {
                Vec3 rush = target.position().subtract(mob.position());
                Vec3 d = rush.lengthSqr() > 0.001 ? rush.normalize() : new Vec3(1, 0, 0);
                mob.setDeltaMovement(d.x * 1.45, 0.35, d.z * 1.45);
                mob.hurtMarked = true;
                sendVfx(level, GojoVfxRenderer.VFX_RING, mob.position().add(0, 0.5, 0), Vec3.ZERO, 0.3F, 2.2F, 0xC44DFF, 0xFFFFFF, 8);
            }
            case CURSED_WOMB -> {
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, from, target.getEyePosition(), 0.25F, 0.25F, 0x9922FF, 0xFFFFFF, 10);
                target.hurt(level.damageSources().magic(), 7.5F);
            }
            case BLOOD_CURSE -> {
                mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
                Vec3 blink = target.position().subtract(target.getLookAngle().normalize().scale(2.5));
                mob.teleportTo(blink.x, target.getY(), blink.z);
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, target.position().add(0, 1.0, 0),
                        new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, 0.2, 0), 1.0F, 3.0F, 0xDD1028, 0xFFFFFF, 10);
                target.hurt(level.damageSources().mobAttack(mob), 8.0F);
            }
            case CHOSO -> {
                // Xuyên Huyết: hiện tia đỏ cảnh báo 3D 1s trước khi bắn!
                Vec3 aimEnd = from.add(dir.scale(22.0));
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, from, aimEnd, 0.14F, 0.14F, 0xFF2848, 0xFFE6EE, 20);
                ACTIVE_TELEGRAPHS.add(new PendingTelegraph(level, mob.getUUID(), PendingTelegraph.Kind.PIERCING_BLOOD, aimEnd, 20));
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 0.9F, 1.55F);
                if (target instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.literal("§c⚠ CHOSO đang tích §4XUYÊN HUYẾT§c — Tốc biến [X] né!"), true);
                }
            }
            case KASHIMO -> {
                // Lôi Thần: vòng sấm xanh vàng dưới chân 1s trước khi giáng sét!
                Vec3 strikePos = target.position();
                sendVfx(level, GojoVfxRenderer.VFX_RING, strikePos.add(0, 0.1, 0), Vec3.ZERO, 0.5F, 3.8F, 0x2CE8FF, 0xFFD84D, 20);
                ACTIVE_TELEGRAPHS.add(new PendingTelegraph(level, mob.getUUID(), PendingTelegraph.Kind.LIGHTNING_STRIKE, strikePos, 20));
                level.playSound(null, strikePos.x, strikePos.y, strikePos.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.1F, 1.8F);
                if (target instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.literal("§b⚠ KASHIMO khóa sét — Rời khỏi vòng tròn ngay!"), true);
                }
            }
            case NAOYA -> {
                // Mach 3: tia laser trắng 0.9s trước khi lao! Parry lúc lao -> Phá Giáp 100%!
                Vec3 chargeTarget = target.position();
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, mob.position().add(0, 1.0, 0), chargeTarget.add(0, 1.0, 0),
                        0.12F, 0.12F, 0xFFFFFF, 0x70D8FF, 18);
                ACTIVE_TELEGRAPHS.add(new PendingTelegraph(level, mob.getUUID(), PendingTelegraph.Kind.MACH3_DASH, chargeTarget, 18));
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.85F, 2.0F);
                if (target instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.literal("§f⚠ NAOYA nạp §bMACH 3§f — Chém đúng lúc để §ePARRY PHÁ GIÁP 100%!"), true);
                }
            }
            case YUTA -> {
                // Pure Love Beam (Rika)!
                Vec3 end = target.getEyePosition();
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, from, end, 0.95F, 0.95F, 0xF472B6, 0xFFFFFF, 18);
                sendVfx(level, GojoVfxRenderer.VFX_RING, end, Vec3.ZERO, 0.8F, 6.2F, 0xF472B6, 0xFFFFFF, 16);
                target.hurt(level.damageSources().magic(), 13.5F);
                level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.1F, 1.35F);
            }
            case MAKI -> {
                // Supersonic Split Soul Katana Dash
                Vec3 makiDir = target.position().subtract(mob.position()).normalize();
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, mob.position().add(0, 1.0, 0), target.position().add(0, 1.0, 0), 0.3F, 0.3F, 0x22C55E, 0xFFFFFF, 10);
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, target.position().add(0, 1.1, 0), new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, 0.3, 0), 1.8F, 4.4F, 0x22C55E, 0xFFFFFF, 12);
                mob.setDeltaMovement(makiDir.x * 1.45, 0.25, makiDir.z * 1.45);
                mob.hurtMarked = true;
                target.hurt(level.damageSources().magic(), 12.0F);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.15F, 1.4F);
            }
            case SUKUNA -> {
                sendVfx(level, GojoVfxRenderer.VFX_BEAM, from, target.getEyePosition(), 0.35F, 0.35F, 0xE6152A, 0xFFFFFF, 10);
                sendVfx(level, GojoVfxRenderer.VFX_SLASH, target.position().add(0, 1.1, 0),
                        new Vec3(RANDOM.nextDouble() * Math.PI * 2.0, 0.3, 0), 1.4F, 4.0F, 0xFF142E, 0xFFFFFF, 11);
                if (tracker.phase2) {
                    boolean blocked = target instanceof ServerPlayer sp
                            && SIMPLE_DOMAIN_UNTIL.getOrDefault(sp.getUUID(), 0L) > level.getGameTime();
                    if (!blocked) {
                        target.hurt(level.damageSources().magic(), 13.0F);
                        if (target instanceof ServerPlayer sp) {
                            pushDomainClash(sp, -15, "Trúng Trảm Kích Thế Giới!");
                        }
                    }
                    sendVfx(level, GojoVfxRenderer.VFX_RING, target.position().add(0, 0.6, 0), Vec3.ZERO, 0.6F, 5.2F, 0xFF1028, 0x0A020C, 12);
                } else {
                    target.hurt(level.damageSources().mobAttack(mob), 11.0F);
                }
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.3F, 0.65F);
            }
            case SUKUNA_HEIAN -> {
                drawParticleBeam(level, PARTICLE_VOW, from, target.getEyePosition(), 8);
                spawnParticleSafe(level, ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.6, 0.6, 0.6, 0);
                if (RANDOM.nextBoolean()) {
                    // Fuga — Khai Hỏa Tiễn!
                    for (int i = -1; i <= 1; i++) {
                        Vec3 spread = dir.yRot(i * 0.16F);
                        SmallFireball fuga = new SmallFireball(level, mob, spread.x * 1.45, spread.y * 1.45, spread.z * 1.45);
                        fuga.setPos(from.x + spread.x, from.y, from.z + spread.z);
                        level.addFreshEntity(fuga);
                    }
                    spawnShockwave(level, mob.position().add(0, 1.0, 0), PARTICLE_RED, 0.7, 7.0, 6);
                    level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.3F, 0.55F);
                } else {
                    // World Cutting Slash
                    boolean blocked = target instanceof ServerPlayer sp
                            && SIMPLE_DOMAIN_UNTIL.getOrDefault(sp.getUUID(), 0L) > level.getGameTime();
                    if (!blocked) {
                        target.hurt(level.damageSources().magic(), 17.0F);
                        if (target instanceof ServerPlayer sp) {
                            pushDomainClash(sp, -20, "Heian Trảm Kích!");
                        }
                    }
                    spawnShockwave(level, target.position().add(0, 1.0, 0), PARTICLE_BLACK_FLASH_CORE, 0.6, 6.2, 6);
                    level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.0F, 0.7F);
                }
            }
            default -> { }
        }
    }

    private static void startShibuyaRaid(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (ACTIVE_RAIDS.containsKey(uuid)) {
            player.sendSystemMessage(Component.literal("§e[Raid] Bạn đang trong một chế độ! Gõ §f/gojo stop §eđể dừng."));
            return;
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.literal("§5§l⚔ SỰ KIỆN SHIBUYA — ĐỢT 1/3 ⚔"),
                BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6
        );
        bar.addPlayer(player);
        ShibuyaRaid raid = new ShibuyaRaid(player.serverLevel(), uuid, bar, ShibuyaRaid.Kind.SHIBUYA);
        ACTIVE_RAIDS.put(uuid, raid);
        spawnShibuyaWave(player, raid, 1);
    }

    private static void startShinjukuRaid(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (ACTIVE_RAIDS.containsKey(uuid)) {
            player.sendSystemMessage(Component.literal("§e[Shinjuku] Bạn đang trong một chế độ! Gõ §f/gojo stop §eđể dừng."));
            return;
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.literal("§4§l☠ ĐẠI CHIẾN SHINJUKU 3v1 — SUKUNA • MAHORAGA • AGITO ☠"),
                BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10
        );
        bar.addPlayer(player);
        ShibuyaRaid raid = new ShibuyaRaid(player.serverLevel(), uuid, bar, ShibuyaRaid.Kind.SHINJUKU);
        raid.waveEntities.clear();
        ServerLevel level = player.serverLevel();
        for (CurseType t : new CurseType[]{CurseType.SUKUNA, CurseType.MAHORAGA, CurseType.AGITO}) {
            UUID sid = spawnCurse(level, player, t, false);
            if (sid != null) raid.waveEntities.add(sid);
        }
        ACTIVE_RAIDS.put(uuid, raid);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAID_HORN.get(), SoundSource.PLAYERS, 1.4F, 0.85F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.2F, 0.9F);
        syncHudToClient(player, FLASH_CLASH, 28, CUTSCENE_SHINJUKU, 66);
        sendTitle(player, "§4§l☠ ĐẠI CHIẾN SHINJUKU 3v1 ☠", "§eHạ §aAgito §etrước để ngắt hồi máu cho Sukuna & Mahoraga!", 6, 58, 15);
    }

    private static String getStoryChapterTitle(int ch) {
        return switch (ch) {
            case 1 -> "Học Viện Chú Thuật";
            case 2 -> "Quá Khứ Ẩn Giấu";
            case 3 -> "Phục Kích Rừng Đêm";
            case 4 -> "Biến Cố Shibuya";
            case 5 -> "Tử Diệt Hồi Du";
            case 6 -> "Quyết Chiến Shinjuku 3v1";
            default -> "Vua Lời Nguyền Tối Thượng";
        };
    }

    private static void startStoryChapter(ServerPlayer player, int chapter) {
        int ch = Math.max(1, Math.min(7, chapter));
        UUID uuid = player.getUUID();
        if (ACTIVE_RAIDS.containsKey(uuid)) {
            stopActiveChallenge(player, false);
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.literal("§b§l📖 CHƯƠNG " + ch + "/7: " + getStoryChapterTitle(ch)),
                BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10
        );
        bar.addPlayer(player);
        ShibuyaRaid run = new ShibuyaRaid(player.serverLevel(), uuid, bar, ShibuyaRaid.Kind.STORY);
        run.chapter = ch;
        run.totalWaves = (ch == 4) ? 2 : 1;
        getSurvivalData(player).putInt(NBT_STORY_CHAPTER, ch);
        ACTIVE_RAIDS.put(uuid, run);
        spawnStoryWave(player, run, 1);
    }

    private static void spawnStoryWave(ServerPlayer player, ShibuyaRaid run, int wave) {
        run.wave = wave;
        run.waveEntities.clear();
        CurseType[] lineup = switch (run.chapter) {
            case 1 -> new CurseType[]{CurseType.FLY_HEAD, CurseType.FLY_HEAD, CurseType.CURSED_WOMB, CurseType.FINGER_BEARER};
            case 2 -> new CurseType[]{CurseType.TOJI, CurseType.TRANSFIGURED_HUMAN, CurseType.TRANSFIGURED_HUMAN};
            case 3 -> new CurseType[]{CurseType.JOGO, CurseType.HANAMI};
            case 4 -> wave == 1
                    ? new CurseType[]{CurseType.CHOSO, CurseType.MAHITO}
                    : new CurseType[]{CurseType.KENJAKU, CurseType.BLOOD_CURSE, CurseType.BLOOD_CURSE};
            case 5 -> new CurseType[]{CurseType.KASHIMO, CurseType.URAUME, CurseType.NAOYA};
            case 6 -> new CurseType[]{CurseType.SUKUNA, CurseType.MAHORAGA, CurseType.AGITO};
            default -> new CurseType[]{CurseType.SUKUNA_HEIAN, CurseType.URAUME};
        };
        for (CurseType t : lineup) {
            UUID sid = spawnCurse(player.serverLevel(), player, t, false);
            if (sid != null) run.waveEntities.add(sid);
        }
        run.bar.setName(Component.literal("§b§l📖 CHƯƠNG " + run.chapter + "/7: " + getStoryChapterTitle(run.chapter)
                + (run.totalWaves > 1 ? " (" + wave + "/" + run.totalWaves + ")" : "")));
        run.bar.setProgress(1.0F);
        if (run.chapter == 6) {
            syncHudToClient(player, FLASH_CLASH, 24, CUTSCENE_SHINJUKU, 60);
        } else if (run.chapter == 7) {
            syncHudToClient(player, FLASH_VOW, 24, CUTSCENE_HEIAN, 60);
        }
        sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_VEIL, player.position(), Vec3.ZERO,
                26.0F, 26.0F, 0x1B0D36, 0x7A3BFF, 260);
        sendTitle(player, "§b§lCHƯƠNG " + run.chapter + ": " + getStoryChapterTitle(run.chapter),
                "§7Đánh bại toàn bộ Chú Linh để mở chương kế tiếp!", 5, 48, 12);
    }

    private static void startEndlessTower(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (ACTIVE_RAIDS.containsKey(uuid)) {
            stopActiveChallenge(player, false);
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.literal("§6§l🗼 THÁP VÔ TẬN — TẦNG 1 🗼"),
                BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10
        );
        bar.addPlayer(player);
        ShibuyaRaid run = new ShibuyaRaid(player.serverLevel(), uuid, bar, ShibuyaRaid.Kind.ENDLESS);
        run.floor = 1;
        ACTIVE_RAIDS.put(uuid, run);
        spawnEndlessFloor(player, run);
    }

    private static void spawnEndlessFloor(ServerPlayer player, ShibuyaRaid run) {
        run.waitingForBoon = false;
        run.waveEntities.clear();
        ServerLevel level = player.serverLevel();
        int f = run.floor;
        List<CurseType> lineup = new ArrayList<>();
        if (f % 5 == 0) {
            CurseType[] majors = {CurseType.SUKUNA, CurseType.MAHORAGA, CurseType.KENJAKU, CurseType.KASHIMO, CurseType.SUKUNA_HEIAN};
            lineup.add(majors[(f / 5 - 1) % majors.length]);
            lineup.add(CurseType.AGITO);
        } else if (f % 2 == 0) {
            CurseType[] bosses = {CurseType.JOGO, CurseType.HANAMI, CurseType.MAHITO, CurseType.TOJI, CurseType.URAUME, CurseType.CHOSO, CurseType.NAOYA, CurseType.KASHIMO};
            lineup.add(bosses[(f + RANDOM.nextInt(3)) % bosses.length]);
            lineup.add(CurseType.BLOOD_CURSE);
        } else {
            CurseType[] mobs = {CurseType.FLY_HEAD, CurseType.TRANSFIGURED_HUMAN, CurseType.BLOOD_CURSE, CurseType.CURSED_WOMB, CurseType.FINGER_BEARER};
            int count = Math.min(4, 2 + f / 3);
            for (int i = 0; i < count; i++) {
                lineup.add(mobs[RANDOM.nextInt(mobs.length)]);
            }
        }
        double hpScale = 1.0 + (f - 1) * 0.12;
        for (CurseType t : lineup) {
            UUID sid = spawnCurse(level, player, t, false);
            if (sid != null) {
                run.waveEntities.add(sid);
                Entity ent = level.getEntity(sid);
                if (ent instanceof Mob m) {
                    AttributeInstance hpAttr = m.getAttribute(Attributes.MAX_HEALTH);
                    if (hpAttr != null) {
                        double newHp = Math.round(t.maxHp * hpScale);
                        hpAttr.setBaseValue(newHp);
                        m.setHealth((float) newHp);
                    }
                }
            }
        }
        CompoundTag data = getSurvivalData(player);
        if (f > data.getInt(NBT_ENDLESS_BEST)) {
            data.putInt(NBT_ENDLESS_BEST, f);
        }
        run.bar.setName(Component.literal("§6§l🗼 THÁP VÔ TẬN — TẦNG " + f + " §7(HP x" + String.format("%.1f", hpScale) + ")"));
        run.bar.setProgress(1.0F);
        sendVfx(level, GojoVfxRenderer.VFX_VEIL, player.position(), Vec3.ZERO,
                24.0F, 24.0F, 0x18102A, 0xFFD84D, 240);
        sendTitle(player, "§6§l🗼 TẦNG " + f + " 🗼",
                String.format("§eBuff: §c+%d Lực §7• §b+%d Dòng §7• §6+%d Phá Giáp", run.boonPower, run.boonFlow, run.boonBreaker),
                4, 38, 10);
    }

    private static void offerEndlessBoons(ServerPlayer player, ShibuyaRaid run) {
        run.waitingForBoon = true;
        run.bar.setName(Component.literal("§e§l✦ CHỌN BUFF ROGUELIKE TRƯỚC TẦNG " + (run.floor + 1) + " ✦"));
        run.bar.setProgress(1.0F);
        player.sendSystemMessage(Component.literal("§6§l════ ✦ CHỌN 1 BUFF TẦNG " + run.floor + " ✦ ════"));
        player.sendSystemMessage(Component.literal("  ").append(clickableBtn("§c§l[1: ⚡ Hắc Thiểm Cuồng Bạo]", "/gojo boon 1", "+12% Hắc Thiểm & +18% Sát thương chiêu")));
        player.sendSystemMessage(Component.literal("  ").append(clickableBtn("§b§l[2: 🌊 Dòng Chảy Vô Hạn]", "/gojo boon 2", "+35% Hồi CE & -15% Hồi chiêu")));
        player.sendSystemMessage(Component.literal("  ").append(clickableBtn("§6§l[3: 💥 Phá Giáp Cực Hạn]", "/gojo boon 3", "+35% Stagger Boss & Hồi đầy máu")));
        NETWORK.send(PacketDistributor.PLAYER.with(() -> player), new GojoOpenScreenPacket(2, run.floor, 0));
    }

    private static void chooseEndlessBoon(ServerPlayer player, int idx) {
        ShibuyaRaid run = ACTIVE_RAIDS.get(player.getUUID());
        if (run == null || run.kind != ShibuyaRaid.Kind.ENDLESS || !run.waitingForBoon) {
            player.sendSystemMessage(Component.literal("§eHiện không có lượt chọn Buff Tháp Vô Tận nào!"));
            return;
        }
        switch (idx) {
            case 1 -> {
                run.boonPower++;
                player.sendSystemMessage(Component.literal("§c§l[Buff] Đã chọn Hắc Thiểm Cuồng Bạo (Tầng x" + run.boonPower + ")!"));
            }
            case 2 -> {
                run.boonFlow++;
                setCE(player, getMaxCE(player));
                player.sendSystemMessage(Component.literal("§b§l[Buff] Đã chọn Dòng Chảy Vô Hạn (Tầng x" + run.boonFlow + ")!"));
            }
            default -> {
                run.boonBreaker++;
                player.setHealth(player.getMaxHealth());
                player.sendSystemMessage(Component.literal("§6§l[Buff] Đã chọn Phá Giáp Cực Hạn (Tầng x" + run.boonBreaker + " & Full HP)!"));
            }
        }
        run.floor++;
        spawnEndlessFloor(player, run);
    }

    private static void stopActiveChallenge(ServerPlayer player, boolean notify) {
        ShibuyaRaid run = ACTIVE_RAIDS.remove(player.getUUID());
        if (run != null) {
            run.bar.removeAllPlayers();
            if (notify) {
                player.sendSystemMessage(Component.literal("§e[Gojo] Đã dừng chế độ thử thách hiện tại."));
            }
        } else if (notify) {
            player.sendSystemMessage(Component.literal("§7Không có chế độ nào đang chạy."));
        }
    }

    private static void spawnShibuyaWave(ServerPlayer player, ShibuyaRaid raid, int wave) {
        raid.wave = wave;
        raid.waveEntities.clear();
        ServerLevel level = player.serverLevel();
        CurseType[] lineup = switch (wave) {
            case 1 -> new CurseType[]{CurseType.FLY_HEAD, CurseType.FLY_HEAD, CurseType.FINGER_BEARER};
            case 2 -> new CurseType[]{CurseType.JOGO, CurseType.HANAMI};
            default -> new CurseType[]{CurseType.TOJI, CurseType.MAHORAGA};
        };
        for (CurseType t : lineup) {
            UUID spawnedId = spawnCurse(level, player, t, false);
            if (spawnedId != null) {
                raid.waveEntities.add(spawnedId);
            }
        }
        raid.bar.setName(Component.literal("§5§l⚔ SỰ KIỆN SHIBUYA — ĐỢT " + wave + "/3 ⚔"));
        raid.bar.setProgress(1.0F);
        sendTitle(player, "§5§l⚔ SHIBUYA ĐỢT " + wave + "/3 ⚔", "§fThanh tẩy toàn bộ Chú Linh để qua đợt tiếp theo!", 5, 42, 12);
    }

    private static void tickShibuyaRaids(MinecraftServer server) {
        if (ACTIVE_RAIDS.isEmpty()) {
            return;
        }
        long tick = server.overworld().getGameTime();
        if (tick % 20 != 0) {
            return;
        }
        for (UUID ownerId : new ArrayList<>(ACTIVE_RAIDS.keySet())) {
            ShibuyaRaid raid = ACTIVE_RAIDS.get(ownerId);
            if (raid == null || raid.waitingForBoon) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(ownerId);
            if (player == null || !player.isAlive()) {
                raid.bar.removeAllPlayers();
                ACTIVE_RAIDS.remove(ownerId);
                continue;
            }
            int alive = 0;
            for (UUID eid : raid.waveEntities) {
                Entity e = raid.level.getEntity(eid);
                if (e != null && e.isAlive()) {
                    alive++;
                }
            }
            raid.bar.setProgress(Math.max(0.0F, alive / (float) Math.max(1, raid.waveEntities.size())));
            if (alive == 0) {
                switch (raid.kind) {
                    case SHINJUKU -> {
                        raid.bar.removeAllPlayers();
                        ACTIVE_RAIDS.remove(ownerId);
                        addSurvivalMasteryXp(player, 500);
                        ItemStack chests = new ItemStack(REG_CURSED_CHEST.get(), 2);
                        ItemStack fingers = new ItemStack(REG_SUKUNA_FINGER.get(), 3);
                        if (!player.getInventory().add(chests)) player.drop(chests, false);
                        if (!player.getInventory().add(fingers)) player.drop(fingers, false);
                        completeQuest(player, QUEST_SHINJUKU, "Hoàn thành Đại chiến Shinjuku 3v1", 300, 1, 1);
                        sendTitle(player, "§6§l✦ TOÀN THẮNG SHINJUKU! ✦", "§e+500 XP • 2 Rương Đặc Cấp & 3 Ngón Tay Sukuna!", 6, 60, 15);
                        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.3F, 1.0F);
                    }
                    case STORY -> {
                        if (raid.wave < raid.totalWaves) {
                            spawnStoryWave(player, raid, raid.wave + 1);
                        } else {
                            raid.bar.removeAllPlayers();
                            ACTIVE_RAIDS.remove(ownerId);
                            CompoundTag data = getSurvivalData(player);
                            if (raid.chapter > data.getInt(NBT_STORY_CLEARED)) {
                                data.putInt(NBT_STORY_CLEARED, raid.chapter);
                            }
                            int xpGain = 120 + raid.chapter * 60;
                            addSurvivalMasteryXp(player, xpGain);
                            ItemStack chest = new ItemStack(REG_CURSED_CHEST.get(), 1);
                            ItemStack finger = new ItemStack(REG_SUKUNA_FINGER.get(), 1);
                            if (!player.getInventory().add(chest)) player.drop(chest, false);
                            if (!player.getInventory().add(finger)) player.drop(finger, false);
                            if (raid.chapter == 6) {
                                completeQuest(player, QUEST_SHINJUKU, "Hoàn thành Đại chiến Shinjuku 3v1", 300, 1, 1);
                            }
                            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.25F, 1.05F);
                            sendTitle(player, "§6§l✦ HOÀN THÀNH CHƯƠNG " + raid.chapter + "/7! ✦",
                                    "§e+" + xpGain + " XP • 1 Rương Đặc Cấp & 1 Ngón Tay!", 6, 56, 14);
                            if (raid.chapter < 7) {
                                int next = raid.chapter + 1;
                                player.sendSystemMessage(Component.literal("  ").append(clickableBtn(
                                        "§a§l[▶ TIẾP TỤC CHƯƠNG " + next + ": " + getStoryChapterTitle(next) + "]",
                                        "/gojo story " + next, "Chơi tiếp Chương " + next)));
                            } else {
                                player.sendSystemMessage(Component.literal("§b§l✦ BẠN ĐÃ PHÁ ĐẢO TOÀN BỘ 7 CHƯƠNG CỐT TRUYỆN JJK! §eThử sức với /gojo endless!"));
                            }
                        }
                    }
                    case ENDLESS -> {
                        addSurvivalMasteryXp(player, 40 + raid.floor * 15);
                        if (raid.floor % 2 == 0) {
                            offerEndlessBoons(player, raid);
                        } else {
                            raid.floor++;
                            spawnEndlessFloor(player, raid);
                        }
                    }
                    default -> {
                        if (raid.wave < 3) {
                            spawnShibuyaWave(player, raid, raid.wave + 1);
                        } else {
                            raid.bar.removeAllPlayers();
                            ACTIVE_RAIDS.remove(ownerId);
                            addSurvivalMasteryXp(player, 300);
                            player.getInventory().add(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
                            player.getInventory().add(new ItemStack(REG_SUKUNA_FINGER.get(), 2));
                            ItemStack chest = new ItemStack(REG_CURSED_CHEST.get(), 1);
                            if (!player.getInventory().add(chest)) player.drop(chest, false);
                            sendTitle(player, "§6§l✦ CHIẾN THẮNG SHIBUYA! ✦", "§e+300 XP • 1 Rương Đặc Cấp, 2 Ngón Tay & Táo Vàng!", 6, 55, 15);
                            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.2F, 1.0F);
                        }
                    }
                }
            }
        }
    }

    static UUID spawnCurse(ServerLevel level, ServerPlayer nearPlayer, CurseType type, boolean exactInFront) {
        double x;
        double z;
        if (exactInFront) {
            Vec3 look = nearPlayer.getLookAngle().normalize();
            x = nearPlayer.getX() + look.x * 9.0;
            z = nearPlayer.getZ() + look.z * 9.0;
        } else {
            double ang = RANDOM.nextDouble() * Math.PI * 2.0;
            double dist = 14.0 + RANDOM.nextDouble() * 9.0;
            x = nearPlayer.getX() + Math.cos(ang) * dist;
            z = nearPlayer.getZ() + Math.sin(ang) * dist;
        }
        int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        double y = exactInFront ? nearPlayer.getY() : Math.max(nearPlayer.getY() - 6.0, groundY + 0.2);

        // Spawn REAL custom humanoid JJK character entity with 64x64 anime skin!
        JjkEntities.JjkCharacterEntity mob = JjkEntities.JJK_CHARACTER.get().create(level);
        if (mob == null) return null;
        mob.setCharId(type.id);
        float scale = switch (type) {
            case MAHORAGA -> 1.48F;
            case SUKUNA_HEIAN -> 1.28F;
            case AGITO -> 1.32F;
            case HANAMI -> 1.22F;
            case FLY_HEAD -> 0.82F;
            case JOGO -> 0.96F;
            default -> 1.04F;
        };
        mob.setVisualScale(scale);

        mob.moveTo(x, y, z, nearPlayer.getYRot() + 180.0F, 0.0F);
        mob.setCustomName(Component.literal(type.displayName));
        mob.setCustomNameVisible(true);
        mob.getPersistentData().putString(NBT_CURSE_TYPE, type.id);

        AttributeInstance hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(type.maxHp);
        AttributeInstance atkAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) atkAttr.setBaseValue(type.attackDamage);
        AttributeInstance kbAttr = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null && type.isBoss) kbAttr.setBaseValue(type == CurseType.MAHORAGA ? 0.70 : 0.45);
        mob.setHealth((float) type.maxHp);
        mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 24000, 0, false, false));

        // Equip iconic held Cursed Weapons ONLY (no leather armor covering real anime skins!)
        switch (type) {
            case FINGER_BEARER -> mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_SUKUNA_FINGER.get()));
            case TOJI -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_INVERTED_SPEAR.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 2, false, false));
            }
            case MAHORAGA -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_EXECUTIONER_SWORD.get()));
                mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(REG_MAHORAGA_WHEEL.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 1, false, false));
            }
            case SUKUNA -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_PLAYFUL_CLOUD.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 1, false, false));
            }
            case SUKUNA_HEIAN -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_KAMUTOKE.get()));
                mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.NETHERITE_SWORD));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 2, false, false));
            }
            case YUTA -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_SPLIT_SOUL_KATANA.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 1, false, false));
            }
            case MAKI -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_SPLIT_SOUL_KATANA.get()));
                mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(REG_DRAGON_BONE.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 2, false, false));
            }
            case KASHIMO -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_KAMUTOKE.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 2, false, false));
            }
            case KENJAKU -> mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_PRISON_REALM.get()));
            case URAUME -> mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BLUE_ICE));
            case NAOYA -> {
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(REG_DRAGON_BONE.get()));
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 3, false, false));
            }
            case AGITO -> mob.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 24000, 0, false, false));
            case TRANSFIGURED_HUMAN -> mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 24000, 2, false, false));
            default -> { }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            mob.setDropChance(slot, 0.0F);
        }

        level.addFreshEntity(mob);
        ServerBossEvent bossBar = type.isBoss
                ? new ServerBossEvent(Component.literal(type.displayName), type.barColor, BossEvent.BossBarOverlay.NOTCHED_10)
                : null;
        ACTIVE_CURSES.put(mob.getUUID(), new BossTracker(level, mob.getUUID(), type, bossBar, level.getGameTime() + 45L));

        spawnShockwave(level, new Vec3(x, y + 1.0, z), type.auraParticle, 0.6, type.isBoss ? 5.8 : 2.8, 8);
        if (type.isBoss) {
            level.playSound(null, x, y, z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.9F, 1.05F);
            sendTitle(nearPlayer, "§4§l⚠ CHÚ LINH ĐẶC CẤP ⚠", type.displayName + " §7vừa xuất hiện!", 5, 42, 15);
        } else if (exactInFront) {
            nearPlayer.sendSystemMessage(Component.literal("§5[Chú Linh] §fĐã triệu hồi " + type.displayName + "§f!"));
        }
        return mob.getUUID();
    }

    private static ItemStack createDyedArmor(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTagElement("display").putInt("color", color);
        return stack;
    }

    private static void dropCurseLoot(ServerLevel level, LivingEntity dead, CurseType type) {
        // Every curse drops Cursed Shards for survival crafting!
        dead.spawnAtLocation(new ItemStack(REG_CURSED_SHARD.get(), type.isBoss ? (3 + RANDOM.nextInt(3)) : (1 + RANDOM.nextInt(2))));
        if (type == CurseType.YUTA || type == CurseType.MAKI) {
            dead.spawnAtLocation(new ItemStack(REG_SPLIT_SOUL_KATANA.get(), 1));
            dead.spawnAtLocation(new ItemStack(REG_CURSED_CHEST.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
            return;
        }
        if (type == CurseType.SUKUNA_HEIAN) {
            dead.spawnAtLocation(new ItemStack(REG_CURSED_CHEST.get(), 2));
            dead.spawnAtLocation(new ItemStack(Items.NETHER_STAR, 2));
            dead.spawnAtLocation(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 2));
            dead.spawnAtLocation(new ItemStack(Items.NETHERITE_INGOT, 3));
        } else if (type == CurseType.SUKUNA) {
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 2));
            dead.spawnAtLocation(new ItemStack(REG_CURSED_CHEST.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 6));
            dead.spawnAtLocation(new ItemStack(Items.NETHERITE_SCRAP, 3));
        } else if (type == CurseType.MAHORAGA) {
            dead.spawnAtLocation(new ItemStack(REG_MAHORAGA_WHEEL.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 5));
            dead.spawnAtLocation(new ItemStack(Items.NETHER_STAR, 1));
        } else if (type == CurseType.TOJI) {
            dead.spawnAtLocation(new ItemStack(REG_INVERTED_SPEAR.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
            dead.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 2));
        } else if (type == CurseType.URAUME) {
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.BLUE_ICE, 16));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
        } else if (type == CurseType.KENJAKU) {
            dead.spawnAtLocation(new ItemStack(REG_CURSED_CHEST.get(), 1));
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.AMETHYST_SHARD, 8));
        } else if (type == CurseType.AGITO) {
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 3));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
        } else if (type == CurseType.CHOSO || type == CurseType.KASHIMO || type == CurseType.NAOYA) {
            dead.spawnAtLocation(new ItemStack(REG_CURSED_CHEST.get(), 1));
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
        } else if (type.isBoss) {
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.DIAMOND, 3));
            dead.spawnAtLocation(new ItemStack(Items.GOLDEN_APPLE, 2));
        } else if (type == CurseType.FINGER_BEARER) {
            dead.spawnAtLocation(new ItemStack(REG_SUKUNA_FINGER.get(), 1));
            dead.spawnAtLocation(new ItemStack(Items.GOLD_INGOT, 3));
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
    // HÀM VẼ ĐỒ HỌA 3D TỐI ƯU
    // ========================================================================

    static void sendVfx(ServerLevel level, int kind, Vec3 p1, Vec3 p2,
                                float r1, float r2, int colorRgb, int coreRgb, int durationTicks) {
        GojoVfxPacket pkt = new GojoVfxPacket(kind, p1.x, p1.y, p1.z, p2.x, p2.y, p2.z,
                r1, r2, colorRgb, coreRgb, durationTicks);
        NETWORK.send(PacketDistributor.NEAR.with(
                () -> new PacketDistributor.TargetPoint(p1.x, p1.y, p1.z, 64.0, level.dimension())), pkt);
    }

    private static void spawnShockwave(ServerLevel level, Vec3 center, ParticleOptions particle,
                                       double startRadius, double endRadius, int duration) {
        int color = 0x2CE8FF;
        if (particle == PARTICLE_RED || particle == PARTICLE_SUKUNA) color = 0xFF2842;
        else if (particle == PARTICLE_PURPLE) color = 0xA828FF;
        else if (particle == PARTICLE_BLUE) color = 0x1E80FF;
        else if (particle == PARTICLE_MAHORAGA_GOLD) color = 0xFFD84D;
        else if (particle == PARTICLE_RCT || particle == PARTICLE_AGITO_HEAL) color = 0x5EFFCE;
        else if (particle == PARTICLE_BLOSSOM) color = 0xFF8AD4;
        else if (particle == PARTICLE_VOW || particle == PARTICLE_BLACK_FLASH_CORE) color = 0xFF1434;
        else if (particle == PARTICLE_GRAVITY) color = 0x7028D8;
        else if (particle == PARTICLE_FROST) color = 0x9BEFFF;
        sendVfx(level, GojoVfxRenderer.VFX_RING, center, Vec3.ZERO,
                (float) startRadius, (float) endRadius, color, 0xFFFFFF, Math.max(8, duration * 2));
    }

    private static void drawHorizontalRing(ServerLevel level, ParticleOptions particle, Vec3 center, double radius, int points) {
        int scaledPoints = Math.max(4, Math.min(10, (int) Math.round(points * LAG_FIX.getParticleMultiplier())));
        for (int i = 0; i < scaledPoints; i++) {
            double angle = (Math.PI * 2.0 * i) / scaledPoints;
            spawnParticleSafe(level, particle,
                    center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius,
                    1, 0, 0, 0, 0);
        }
    }

    private static void drawParticleBeam(ServerLevel level, ParticleOptions particle, Vec3 start, Vec3 end, int steps) {
        int scaledSteps = Math.max(4, Math.min(10, (int) Math.round(steps * LAG_FIX.getParticleMultiplier())));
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

    private static <T extends ParticleOptions> void spawnParticleSafe(
            ServerLevel level, T type, double x, double y, double z,
            int baseCount, double dx, double dy, double dz, double speed) {
        boolean anyNear = false;
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(x, y, z) <= 28.0 * 28.0) {
                anyNear = true;
                break;
            }
        }
        if (!anyNear) {
            return;
        }
        int scaled = Math.max(1, (int) Math.round(baseCount * LAG_FIX.getParticleMultiplier()));
        int capped = Math.min(scaled, (LAG_FIX.mode == LagFixEngine.Mode.POTATO) ? 4 : 10);
        if (!LAG_FIX.consumeParticleBudget(capped)) {
            return;
        }
        level.sendParticles(type, x, y, z, capped, dx, dy, dz, speed);
    }

    // ========================================================================
    // LỆNH ĐIỀU KHIỂN (/gojo kit, duel, boss, raid, ui, grief, lagfix, craft)
    // ========================================================================

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("gojo")
                        .then(Commands.literal("kit")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    // Bộ gọn 8 món vừa khít thanh Hotbar (các chiêu nhanh dùng R/V/C/G/X!)
                                    giveIfMissing(p, createGojoBlindfold(), ITEM_BLINDFOLD_ID);
                                    giveIfMissing(p, createGojoItem(SKILL_LIMITLESS), SKILL_LIMITLESS);
                                    giveIfMissing(p, createGojoItem(SKILL_BARRAGE), SKILL_BARRAGE);
                                    giveIfMissing(p, createGojoItem(SKILL_SIMPLE_DOMAIN), SKILL_SIMPLE_DOMAIN);
                                    giveIfMissing(p, createGojoItem(SKILL_FALLING_BLOSSOM), SKILL_FALLING_BLOSSOM);
                                    giveIfMissing(p, createGojoItem(SKILL_BINDING_VOW), SKILL_BINDING_VOW);
                                    giveIfMissing(p, createGojoItem(SKILL_PRISON_REALM), SKILL_PRISON_REALM);
                                    giveIfMissing(p, createGojoItem(SKILL_DOMAIN), SKILL_DOMAIN);
                                    setCE(p, getMaxCE(p));
                                    syncHudToClient(p, FLASH_INFINITY, 15);
                                    p.sendSystemMessage(Component.literal("§b§l[Gojo v6.0.0] §aĐã nhận bộ chiến đấu gọn 8 ô! §7(Phím tắt: [R] Vô Hạ Hạn, [V] Niệm Chú, [C] RCT, [G] Đổi 5 Chiêu, [X] Tốc Biến | §e/gojo menu §7mở bảng)"));
                                    return 1;
                                })
                                .then(Commands.literal("full").executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    giveIfMissing(p, createGojoBlindfold(), ITEM_BLINDFOLD_ID);
                                    giveIfMissing(p, createGojoItem(SKILL_LIMITLESS), SKILL_LIMITLESS);
                                    giveIfMissing(p, createGojoItem(SKILL_INFINITY), SKILL_INFINITY);
                                    giveIfMissing(p, createGojoItem(SKILL_SIX_EYES), SKILL_SIX_EYES);
                                    giveIfMissing(p, createGojoItem(SKILL_BLUE), SKILL_BLUE);
                                    giveIfMissing(p, createGojoItem(SKILL_RED), SKILL_RED);
                                    giveIfMissing(p, createGojoItem(SKILL_PURPLE), SKILL_PURPLE);
                                    giveIfMissing(p, createGojoItem(SKILL_BARRAGE), SKILL_BARRAGE);
                                    giveIfMissing(p, createGojoItem(SKILL_SIMPLE_DOMAIN), SKILL_SIMPLE_DOMAIN);
                                    giveIfMissing(p, createGojoItem(SKILL_FALLING_BLOSSOM), SKILL_FALLING_BLOSSOM);
                                    giveIfMissing(p, createGojoItem(SKILL_RCT), SKILL_RCT);
                                    giveIfMissing(p, createGojoItem(SKILL_CHANT), SKILL_CHANT);
                                    giveIfMissing(p, createGojoItem(SKILL_BINDING_VOW), SKILL_BINDING_VOW);
                                    giveIfMissing(p, createGojoItem(SKILL_PRISON_REALM), SKILL_PRISON_REALM);
                                    giveIfMissing(p, createGojoItem(SKILL_DOMAIN), SKILL_DOMAIN);
                                    p.getInventory().add(new ItemStack(REG_INVERTED_SPEAR.get()));
                                    p.getInventory().add(new ItemStack(REG_MAHORAGA_WHEEL.get()));
                                    p.getInventory().add(new ItemStack(REG_SUKUNA_FINGER.get(), 3));
                                    p.getInventory().add(new ItemStack(REG_CURSED_CHEST.get(), 1));
                                    setCE(p, getMaxCE(p));
                                    syncHudToClient(p, FLASH_INFINITY, 15);
                                    p.sendSystemMessage(Component.literal("§b§l[Gojo v6.0.0] §aĐã nhận đủ 19 vật phẩm HD & đầy " + getMaxCE(p) + " Chú Lực!"));
                                    return 1;
                                })))
                        .then(Commands.literal("duel")
                                .then(Commands.argument("boss", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "boss").toLowerCase();
                                    CurseType type = parseCurseType(name);
                                    if (type == null) {
                                        ctx.getSource().sendFailure(Component.literal("§cChọn đối thủ: sukuna, heian, mahoraga, agito, choso, kashimo, naoya, uraume, kenjaku, toji, jogo, hanami, mahito"));
                                        return 0;
                                    }
                                    p.setHealth(p.getMaxHealth());
                                    setCE(p, getMaxCE(p));
                                    Map<String, Long> map = SKILL_COOLDOWNS.get(p.getUUID());
                                    if (map != null) map.clear();
                                    CT_BURNOUT_UNTIL.remove(p.getUUID());
                                    spawnCurse(p.serverLevel(), p, type, true);
                                    sendTitle(p, "§c§l⚔ ĐẤU TRƯỜNG 1v1 ⚔", "§fSatoru Gojo §cVS " + type.displayName, 4, 42, 12);
                                    p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RAID_HORN.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
                                    if (type == CurseType.SUKUNA_HEIAN) {
                                        syncHudToClient(p, FLASH_VOW, 24, CUTSCENE_HEIAN, 60);
                                    }
                                    return 1;
                                })))
                        .then(Commands.literal("chant").executes(ctx -> {
                            castChantStack(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("raid").executes(ctx -> {
                            startShibuyaRaid(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("menu").executes(ctx -> {
                            sendMenu(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("form")
                                .then(Commands.argument("vessel", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String v = StringArgumentType.getString(ctx, "vessel").toLowerCase();
                                    switchVesselForm(p, v.startsWith("t") ? 3 : (v.startsWith("y") ? 2 : (v.startsWith("s") ? 1 : 0)));
                                    return 1;
                                })))
                        .then(Commands.literal("map")
                                .then(Commands.argument("dest", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    String dest = StringArgumentType.getString(ctx, "dest").toLowerCase();
                                    switch (dest) {
                                        case "shibuya" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_SHIBUYA);
                                        case "jujutsu", "school", "dojo" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_JUJUTSU_HIGH);
                                        case "shinjuku" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_SHINJUKU);
                                        case "shrine", "mieu" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_SHRINE);
                                        case "beach", "dagon" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_DAGON_BEACH);
                                        case "ice", "uraume" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_ICE_PEAK);
                                        case "void", "cosmos" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_VOID_SANCTUARY);
                                        case "sendai", "colony" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_SENDAI_COLONY);
                                        case "tomb", "star" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_TOMB_STAR);
                                        case "rooftop", "sky" -> JjkMapBuilder.warpToMap(p, JjkMapBuilder.MAP_SHINJUKU_SKY);
                                        default -> JjkMapBuilder.returnHome(p);
                                    }
                                    return 1;
                                })))
                        .then(Commands.literal("story")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    int nextCh = Math.min(7, getSurvivalData(p).getInt(NBT_STORY_CLEARED) + 1);
                                    startStoryChapter(p, nextCh);
                                    return 1;
                                })
                                .then(Commands.argument("chapter", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    int ch;
                                    try {
                                        ch = Integer.parseInt(StringArgumentType.getString(ctx, "chapter"));
                                    } catch (NumberFormatException ex) {
                                        ch = 1;
                                    }
                                    startStoryChapter(p, ch);
                                    return 1;
                                })))
                        .then(Commands.literal("endless").executes(ctx -> {
                            startEndlessTower(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("boon")
                                .then(Commands.argument("choice", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    int c;
                                    try {
                                        c = Integer.parseInt(StringArgumentType.getString(ctx, "choice"));
                                    } catch (NumberFormatException ex) {
                                        c = 1;
                                    }
                                    chooseEndlessBoon(p, c);
                                    return 1;
                                })))
                        .then(Commands.literal("stop").executes(ctx -> {
                            stopActiveChallenge(ctx.getSource().getPlayerOrException(), true);
                            return 1;
                        }))
                        .then(Commands.literal("shinjuku").executes(ctx -> {
                            startShinjukuRaid(ctx.getSource().getPlayerOrException());
                            return 1;
                        }))
                        .then(Commands.literal("quest").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            CompoundTag data = getSurvivalData(p);
                            p.sendSystemMessage(Component.literal("§6§l=== BẢNG NHIỆM VỤ CHÚ THUẬT SƯ v5.0 ==="));
                            p.sendSystemMessage(Component.literal((data.getBoolean(QUEST_DOMAIN_CLASH) ? "§a[✔] " : "§7[ ] ") + "Thắng 1 trận Domain Clash §8(Thưởng: 150 XP + 1 Ngón Tay)"));
                            p.sendSystemMessage(Component.literal((data.getBoolean(QUEST_MAHORAGA_PURPLE) ? "§a[✔] " : "§7[ ] ") + "Hạ Mahoraga bằng Hư Thức Tử §8(Thưởng: 250 XP + 1 Ngón Tay + 1 Rương)"));
                            p.sendSystemMessage(Component.literal((data.getBoolean(QUEST_COMBO_HONORED) ? "§a[✔] " : "§7[ ] ") + "Đạt hạng Combo HONORED ONE §8(Thưởng: 150 XP + 1 Ngón Tay + 1 Rương)"));
                            p.sendSystemMessage(Component.literal((data.getBoolean(QUEST_SHINJUKU) ? "§a[✔] " : "§7[ ] ") + "Hoàn thành Đại chiến Shinjuku 3v1 §8(Thưởng: 300 XP + 1 Ngón Tay + 1 Rương)"));
                            p.sendSystemMessage(Component.literal((data.getBoolean(QUEST_HEIAN_KING) ? "§a[✔] " : "§7[ ] ") + "Đánh bại Sukuna Heian Era (20 ngón) §8(Thưởng: 400 XP + 2 Rương Đặc Cấp)"));
                            return 1;
                        }))
                        .then(Commands.literal("stats").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            CompoundTag data = getSurvivalData(p);
                            p.sendSystemMessage(Component.literal("§b§l=== THỐNG KÊ CHIẾN ĐẤU SATORU GOJO ==="));
                            p.sendSystemMessage(Component.literal("§7• Boss Đặc Cấp đã diệt: §c" + data.getInt(NBT_STAT_BOSSES)));
                            p.sendSystemMessage(Component.literal("§7• Hắc Thiểm thành công: §4" + data.getInt(NBT_STAT_BF)));
                            p.sendSystemMessage(Component.literal("§7• Phản Đòn Hắc Thiểm (Parry): §e" + data.getInt(NBT_STAT_PARRIES)));
                            p.sendSystemMessage(Component.literal("§7• Thắng Domain Clash: §d" + data.getInt(NBT_STAT_CLASH_WINS)));
                            p.sendSystemMessage(Component.literal("§7• Điểm Combo cao nhất: §6" + data.getInt(NBT_STAT_MAX_COMBO) + " §7(" + getComboRankLabel(data.getInt(NBT_STAT_MAX_COMBO)) + "§7)"));
                            p.sendSystemMessage(Component.literal("§7• Ngón Tay Sukuna đã nuốt: §4" + getFingersEaten(p) + "/20 §7(Max CE: §b" + getMaxCE(p) + "§7)"));
                            p.sendSystemMessage(Component.literal("§7• Cốt Truyện: §a" + data.getInt(NBT_STORY_CLEARED) + "/7 Chương §7| Kỷ lục Tháp Vô Tận: §6Tầng " + data.getInt(NBT_ENDLESS_BEST)));
                            return 1;
                        }))
                        .then(Commands.literal("ui")
                                .then(Commands.literal("flash")
                                        .then(Commands.argument("state", StringArgumentType.word()).executes(ctx -> {
                                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                                            String s = StringArgumentType.getString(ctx, "state").toLowerCase();
                                            boolean on = "on".equals(s) || "true".equals(s);
                                            if (on) FLASH_DISABLED_PLAYERS.remove(p.getUUID());
                                            else FLASH_DISABLED_PLAYERS.add(p.getUUID());
                                            syncHudToClient(p, FLASH_NONE, 0);
                                            p.sendSystemMessage(Component.literal("§b[UI Gojo] §fHiệu ứng chớp màn hình: " + (on ? "§aBẬT" : "§eTẮT (Dịu mắt)")));
                                            return 1;
                                        })))
                                .then(Commands.literal("pos")
                                        .then(Commands.argument("side", StringArgumentType.word()).executes(ctx -> {
                                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                                            String side = StringArgumentType.getString(ctx, "side").toLowerCase();
                                            int posVal = "right".equals(side) ? 1 : 0;
                                            PLAYER_HUD_POS.put(p.getUUID(), posVal);
                                            syncHudToClient(p, FLASH_NONE, 0);
                                            p.sendSystemMessage(Component.literal("§b[UI Gojo] §fĐã chuyển bảng HUD sang góc trên " + (posVal == 1 ? "§ePHẢI" : "§eTRÁI")));
                                            return 1;
                                        })))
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
                            p.sendSystemMessage(Component.literal("§7• §dChú Thuật Vô Hạn (Gộp 3 chiêu): §f1 Sao Nether | §bVô Hạ Hạn: §f2 Kim Cương"));
                            p.sendSystemMessage(Component.literal("§7• §0Bịt Mắt 3D: §f4 Len Đen | §3Lục Nhãn: §f1 Ngọc Ender | §4Liên Hoàn: §f4 Que Quỷ Lửa/Đồng"));
                            p.sendSystemMessage(Component.literal("§7• §9Thương: §f8 Ngọc Lưu Ly | §cHách: §f8 Đá Đỏ | §5Tử: §f4 Thạch Anh Tím"));
                            p.sendSystemMessage(Component.literal("§7• §bGiản Dị LĐ: §f4 Bụi Đá Sáng | §dLạc Hoa: §f4 Thạch Anh | §fRCT: §f4 Thỏi Vàng"));
                            p.sendSystemMessage(Component.literal("§7• §5Niệm Chú: §f3 Giấy | §4Thệ Ước: §f2 Mắt Nhện | §5Ngục Môn Cương: §f4 Hắc Diện Thạch Khóc | §dLãnh Địa: §f2 Mắt Ender"));
                            return 1;
                        }))
                        .then(Commands.literal("status").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            CompoundTag data = getSurvivalData(p);
                            p.sendSystemMessage(Component.literal("§b§l=== HỒ SƠ SATORU GOJO v6.0.0 ==="));
                            p.sendSystemMessage(Component.literal("§7• Cấp bậc: " + getColoredGradeTitle(Math.max(1, data.getInt(NBT_GRADE))) + " §7(XP: §e" + data.getInt(NBT_XP) + "§7)"));
                            p.sendSystemMessage(Component.literal("§7• Chú Lực: §b" + getCE(p) + "/" + getMaxCE(p) + " §7| Ngón Tay: §4" + getFingersEaten(p) + "/20 §7| Phá địa hình: " + (HOLLOW_PURPLE_GRIEF ? "§cBẬT" : "§aTẮT")));
                            p.sendSystemMessage(Component.literal(String.format("§7• Hiệu năng: §a%.1f TPS §7(%.1f ms) | Fix Lag v4: §e%s §7| Boss: §c%d",
                                    LAG_FIX.getEstimatedTps(), LAG_FIX.getAverageMspt(), LAG_FIX.mode.name(), ACTIVE_CURSES.size())));
                            return 1;
                        }))
                        .then(Commands.literal("boss")
                                .executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    CurseType[] bosses = {CurseType.JOGO, CurseType.HANAMI, CurseType.MAHITO, CurseType.TOJI, CurseType.URAUME, CurseType.KENJAKU, CurseType.AGITO, CurseType.MAHORAGA, CurseType.SUKUNA};
                                    spawnCurse(p.serverLevel(), p, bosses[RANDOM.nextInt(bosses.length)], true);
                                    return 1;
                                })
                                .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    CurseType type = parseCurseType(StringArgumentType.getString(ctx, "name").toLowerCase());
                                    if (type == null) {
                                        ctx.getSource().sendFailure(Component.literal("§cChọn boss: sukuna, heian, mahoraga, agito, uraume, kenjaku, toji, jogo, hanami, mahito, finger, fly"));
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
                                            String.format("§a[Fix Lag v3] §fChế độ: §e%s §f| Mật độ hạt: §b%d%% §f| TPS: §a%.1f §7(/gojo lagfix potato|ultra|auto|high)",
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
                                            "§a§l[Fix Lag v3] §fĐã chuyển sang: §e" + LAG_FIX.mode.name()), false);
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

    @Nullable
    private static CurseType parseCurseType(String name) {
        return switch (name) {
            case "sukuna" -> CurseType.SUKUNA;
            case "heian", "sukuna_heian" -> CurseType.SUKUNA_HEIAN;
            case "mahoraga" -> CurseType.MAHORAGA;
            case "yuta" -> CurseType.YUTA;
            case "maki" -> CurseType.MAKI;
            case "agito" -> CurseType.AGITO;
            case "uraume" -> CurseType.URAUME;
            case "choso" -> CurseType.CHOSO;
            case "naoya" -> CurseType.NAOYA;
            case "kashimo" -> CurseType.KASHIMO;
            case "kenjaku" -> CurseType.KENJAKU;
            case "toji" -> CurseType.TOJI;
            case "jogo" -> CurseType.JOGO;
            case "hanami" -> CurseType.HANAMI;
            case "mahito" -> CurseType.MAHITO;
            case "womb", "thai" -> CurseType.CURSED_WOMB;
            case "blood", "huyet" -> CurseType.BLOOD_CURSE;
            case "human", "bindi" -> CurseType.TRANSFIGURED_HUMAN;
            case "finger", "ngontay" -> CurseType.FINGER_BEARER;
            case "fly", "oanlinh" -> CurseType.FLY_HEAD;
            default -> null;
        };
    }

    // ========================================================================
    // BỘ MÁY FIX LAG THẾ HỆ 4 (COMBAT-AWARE)
    // ========================================================================

    private static class LagFixEngine {
        enum Mode { POTATO, ULTRA, AUTO, HIGH }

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
                case POTATO -> 400L;
                case ULTRA -> 600L;
                case AUTO -> 900L;
                case HIGH -> 1600L;
            };
            if (tickCounter % interval == 0) {
                runCleanup(server, false);
            }
        }

        double getAverageMspt() { return avgMspt; }
        double getEstimatedTps() { return Math.min(20.0, 1000.0 / Math.max(50.0, avgMspt)); }

        private boolean isIntenseCombat() {
            return ACTIVE_CURSES.size() >= 2 || !ACTIVE_DOMAINS.isEmpty()
                    || !ACTIVE_BOSS_SHRINES.isEmpty() || ACTIVE_ORBS.size() >= 2;
        }

        double getParticleMultiplier() {
            if (getEstimatedTps() < 16.5) return 0.22;
            double combatScale = isIntenseCombat() ? 0.65 : 1.0;
            return switch (mode) {
                case POTATO -> 0.22 * combatScale;
                case ULTRA -> 0.40 * combatScale;
                case HIGH -> 0.85 * combatScale;
                case AUTO -> (getEstimatedTps() < 18.8 ? 0.45 : 0.70) * combatScale;
            };
        }

        boolean consumeParticleBudget(int count) {
            boolean combat = isIntenseCombat();
            int maxPerTick = switch (mode) {
                case POTATO -> combat ? 10 : 14;
                case ULTRA -> combat ? 18 : 28;
                case HIGH -> combat ? 55 : 90;
                case AUTO -> combat ? 26 : 44;
            };
            if (particlesThisTick >= maxPerTick) return false;
            particlesThisTick += Math.max(1, count);
            return true;
        }

        int runCleanup(MinecraftServer server, boolean aggressive) {
            int removed = 0;
            int itemMaxAge = (mode == Mode.POTATO || aggressive) ? 900 : 1600;

            for (ServerLevel level : server.getAllLevels()) {
                List<Entity> toDiscard = new ArrayList<>();
                List<ExperienceOrb> xpOrbs = new ArrayList<>();

                for (Entity entity : level.getAllEntities()) {
                    if (entity instanceof AbstractArrow arrow && arrow.tickCount > 100) {
                        toDiscard.add(arrow);
                    } else if (entity instanceof SmallFireball fb && fb.tickCount > 100) {
                        toDiscard.add(fb);
                    } else if (entity instanceof ItemEntity itemEntity && itemEntity.getAge() > itemMaxAge) {
                        if (!isValuableItem(itemEntity.getItem())) {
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
            if (item instanceof ArmorItem || item instanceof TieredItem || item == REG_INVERTED_SPEAR.get()) return true;
            return stack.is(Items.DIAMOND) || stack.is(Items.EMERALD) || stack.is(Items.NETHERITE_INGOT)
                    || stack.is(Items.NETHERITE_SCRAP) || stack.is(Items.NETHER_STAR)
                    || stack.is(Items.TOTEM_OF_UNDYING) || stack.is(Items.GOLDEN_APPLE)
                    || stack.is(Items.ENCHANTED_GOLDEN_APPLE) || stack.is(Items.ENDER_EYE)
                    || stack.is(Items.AMETHYST_SHARD) || stack.is(Items.GOLD_INGOT)
                    || stack.is(Items.GOLD_BLOCK);
        }
    }

    // ========================================================================
    // GÓI TIN ĐỒNG BỘ UI v5.0 & GÓI TIN PHÍM TẮT CLIENT -> SERVER
    // ========================================================================

    public static class GojoKeyActionPacket {
        final int action;
        final boolean shift;

        public GojoKeyActionPacket(int action, boolean shift) {
            this.action = action;
            this.shift = shift;
        }

        public static void encode(GojoKeyActionPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.action);
            buf.writeBoolean(msg.shift);
        }

        public static GojoKeyActionPacket decode(FriendlyByteBuf buf) {
            return new GojoKeyActionPacket(buf.readVarInt(), buf.readBoolean());
        }

        public static void handle(GojoKeyActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer sender = ctx.get().getSender();
                if (sender != null) {
                    handleKeyAction(sender, msg.action, msg.shift);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class GojoHudSyncPacket {
        final int ce, maxCe, xp, nextXp, grade, flags;
        final String heldSkillName;
        final float cdRatio, cdSeconds, tps;
        final int lagMode, flashType, flashTicks, chantStacks, bfChain, hudPos;
        final String targetName;
        final float targetHpRatio;
        final String targetInfo;
        final int clashScore, limitlessMode, comboScore;
        final float burnoutSeconds;
        final int domainMode, targetStagger, fingersEaten, cutsceneType, cutsceneTicks;
        final float cameraShake, fovPulse;
        final int questMask, statBosses, statBlackFlashes, statParries, statClashWins, statMaxCombo, storyClearedMax, endlessBestFloor, upgradeMask;

        public GojoHudSyncPacket(int ce, int maxCe, int xp, int nextXp, int grade, int flags,
                                 String heldSkillName, float cdRatio, float cdSeconds,
                                 float tps, int lagMode, int flashType, int flashTicks,
                                 int chantStacks, int bfChain, int hudPos,
                                 String targetName, float targetHpRatio, String targetInfo, int clashScore,
                                 int limitlessMode, int comboScore,
                                 float burnoutSeconds, int domainMode, int targetStagger, int fingersEaten,
                                 int cutsceneType, int cutsceneTicks,
                                 float cameraShake, float fovPulse, int questMask,
                                 int statBosses, int statBlackFlashes, int statParries,
                                 int statClashWins, int statMaxCombo, int storyClearedMax, int endlessBestFloor, int upgradeMask) {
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
            this.chantStacks = chantStacks;
            this.bfChain = bfChain;
            this.hudPos = hudPos;
            this.targetName = targetName;
            this.targetHpRatio = targetHpRatio;
            this.targetInfo = targetInfo;
            this.clashScore = clashScore;
            this.limitlessMode = limitlessMode;
            this.comboScore = comboScore;
            this.burnoutSeconds = burnoutSeconds;
            this.domainMode = domainMode;
            this.targetStagger = targetStagger;
            this.fingersEaten = fingersEaten;
            this.cutsceneType = cutsceneType;
            this.cutsceneTicks = cutsceneTicks;
            this.cameraShake = cameraShake;
            this.fovPulse = fovPulse;
            this.questMask = questMask;
            this.statBosses = statBosses;
            this.statBlackFlashes = statBlackFlashes;
            this.statParries = statParries;
            this.statClashWins = statClashWins;
            this.statMaxCombo = statMaxCombo;
            this.storyClearedMax = storyClearedMax;
            this.endlessBestFloor = endlessBestFloor;
            this.upgradeMask = upgradeMask;
        }

        public static void encode(GojoHudSyncPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.ce);
            buf.writeVarInt(msg.maxCe);
            buf.writeVarInt(msg.xp);
            buf.writeVarInt(msg.nextXp);
            buf.writeVarInt(msg.grade);
            buf.writeVarInt(msg.flags);
            buf.writeUtf(msg.heldSkillName, 48);
            buf.writeFloat(msg.cdRatio);
            buf.writeFloat(msg.cdSeconds);
            buf.writeFloat(msg.tps);
            buf.writeVarInt(msg.lagMode);
            buf.writeVarInt(msg.flashType);
            buf.writeVarInt(msg.flashTicks);
            buf.writeVarInt(msg.chantStacks);
            buf.writeVarInt(msg.bfChain);
            buf.writeVarInt(msg.hudPos);
            buf.writeUtf(msg.targetName, 48);
            buf.writeFloat(msg.targetHpRatio);
            buf.writeUtf(msg.targetInfo, 48);
            buf.writeVarInt(msg.clashScore);
            buf.writeVarInt(msg.limitlessMode);
            buf.writeVarInt(msg.comboScore);
            buf.writeFloat(msg.burnoutSeconds);
            buf.writeVarInt(msg.domainMode);
            buf.writeVarInt(msg.targetStagger);
            buf.writeVarInt(msg.fingersEaten);
            buf.writeVarInt(msg.cutsceneType);
            buf.writeVarInt(msg.cutsceneTicks);
            buf.writeFloat(msg.cameraShake);
            buf.writeFloat(msg.fovPulse);
            buf.writeVarInt(msg.questMask);
            buf.writeVarInt(msg.statBosses);
            buf.writeVarInt(msg.statBlackFlashes);
            buf.writeVarInt(msg.statParries);
            buf.writeVarInt(msg.statClashWins);
            buf.writeVarInt(msg.statMaxCombo);
            buf.writeVarInt(msg.storyClearedMax);
            buf.writeVarInt(msg.endlessBestFloor);
            buf.writeVarInt(msg.upgradeMask);
        }

        public static GojoHudSyncPacket decode(FriendlyByteBuf buf) {
            return new GojoHudSyncPacket(
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readUtf(48),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readUtf(48), buf.readFloat(), buf.readUtf(48), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(),
                    buf.readFloat(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(),
                    buf.readFloat(), buf.readFloat(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()
            );
        }

        public static void handle(GojoHudSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> ClientHudState.apply(msg));
            ctx.get().setPacketHandled(true);
        }
    }

    public static class GojoVfxPacket {
        final int kind;
        final double x, y, z, x2, y2, z2;
        final float radius, endRadius;
        final int colorRgb, coreRgb, duration;

        public GojoVfxPacket(int kind, double x, double y, double z, double x2, double y2, double z2,
                             float radius, float endRadius, int colorRgb, int coreRgb, int duration) {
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

        public static void encode(GojoVfxPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.kind);
            buf.writeDouble(msg.x);
            buf.writeDouble(msg.y);
            buf.writeDouble(msg.z);
            buf.writeDouble(msg.x2);
            buf.writeDouble(msg.y2);
            buf.writeDouble(msg.z2);
            buf.writeFloat(msg.radius);
            buf.writeFloat(msg.endRadius);
            buf.writeInt(msg.colorRgb);
            buf.writeInt(msg.coreRgb);
            buf.writeVarInt(msg.duration);
        }

        public static GojoVfxPacket decode(FriendlyByteBuf buf) {
            return new GojoVfxPacket(
                    buf.readVarInt(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(), buf.readFloat(),
                    buf.readInt(), buf.readInt(), buf.readVarInt()
            );
        }

        public static void handle(GojoVfxPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    GojoVfxRenderer.addEffect(msg.kind, msg.x, msg.y, msg.z, msg.x2, msg.y2, msg.z2,
                            msg.radius, msg.endRadius, msg.colorRgb, msg.coreRgb, msg.duration)));
            ctx.get().setPacketHandled(true);
        }
    }

    public static class GojoMenuActionPacket {
        final int action, arg;
        final String str;

        public GojoMenuActionPacket(int action, int arg, String str) {
            this.action = action;
            this.arg = arg;
            this.str = (str == null) ? "" : str;
        }

        public static void encode(GojoMenuActionPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.action);
            buf.writeVarInt(msg.arg);
            buf.writeUtf(msg.str, 32);
        }

        public static GojoMenuActionPacket decode(FriendlyByteBuf buf) {
            return new GojoMenuActionPacket(buf.readVarInt(), buf.readVarInt(), buf.readUtf(32));
        }

        public static void handle(GojoMenuActionPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer sender = ctx.get().getSender();
                if (sender != null) {
                    handleMenuAction(sender, msg.action, msg.arg, msg.str);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class GojoOpenScreenPacket {
        final int screenId, arg1, arg2;

        public GojoOpenScreenPacket(int screenId, int arg1, int arg2) {
            this.screenId = screenId;
            this.arg1 = arg1;
            this.arg2 = arg2;
        }

        public static void encode(GojoOpenScreenPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.screenId);
            buf.writeVarInt(msg.arg1);
            buf.writeVarInt(msg.arg2);
        }

        public static GojoOpenScreenPacket decode(FriendlyByteBuf buf) {
            return new GojoOpenScreenPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(GojoOpenScreenPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    GojoCameraEffects.openScreen(msg.screenId, msg.arg1, msg.arg2)));
            ctx.get().setPacketHandled(true);
        }
    }

    static class ClientHudState {
        static volatile boolean synced = false;
        static volatile int ce = MAX_CE, maxCe = MAX_CE;
        static volatile float smoothCe = MAX_CE;
        static volatile int xp = 0, nextXp = 50, grade = 1, flags = 0;
        static volatile String heldSkillName = "";
        static volatile float cdRatio = 0.0F, cdSeconds = 0.0F, tps = 20.0F;
        static volatile int lagMode = 1, flashType = FLASH_NONE, flashTicks = 0, flashMaxTicks = 1;
        static volatile int chantStacks = 0, bfChain = 0, hudPos = DEFAULT_HUD_POS;
        static volatile String targetName = "", targetInfo = "";
        static volatile float targetHpRatio = 0.0F;
        static volatile int clashScore = 0, limitlessMode = 0, comboScore = 0;
        static volatile float burnoutSeconds = 0.0F;
        static volatile int domainMode = 0, targetStagger = -2, fingersEaten = 0;
        static volatile int cutsceneType = CUTSCENE_NONE, cutsceneTicks = 0, cutsceneMaxTicks = 1;
        static volatile int questMask = 0, statBosses = 0, statBlackFlashes = 0, statParries = 0;
        static volatile int statClashWins = 0, statMaxCombo = 0, storyClearedMax = 0, endlessBestFloor = 0, upgradeMask = 0;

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
            chantStacks = msg.chantStacks;
            bfChain = msg.bfChain;
            hudPos = msg.hudPos;
            targetName = msg.targetName;
            targetHpRatio = msg.targetHpRatio;
            targetInfo = msg.targetInfo;
            clashScore = msg.clashScore;
            limitlessMode = msg.limitlessMode;
            comboScore = msg.comboScore;
            burnoutSeconds = msg.burnoutSeconds;
            domainMode = msg.domainMode;
            targetStagger = msg.targetStagger;
            fingersEaten = msg.fingersEaten;
            if (msg.flashType != FLASH_NONE && msg.flashTicks > 0) {
                flashType = msg.flashType;
                flashTicks = msg.flashTicks;
                flashMaxTicks = msg.flashTicks;
                if (msg.flashType == FLASH_BLACK_FLASH || msg.flashType == FLASH_PURPLE) {
                    int impCol = (msg.flashType == FLASH_BLACK_FLASH) ? 0xFF1A38 : 0xB83BFF;
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GojoCameraEffects.addImpactFrame(2, impCol));
                }
            }
            if (msg.cutsceneType != CUTSCENE_NONE && msg.cutsceneTicks > 0) {
                cutsceneType = msg.cutsceneType;
                cutsceneTicks = msg.cutsceneTicks;
                cutsceneMaxTicks = msg.cutsceneTicks;
            }
            questMask = msg.questMask;
            statBosses = msg.statBosses;
            statBlackFlashes = msg.statBlackFlashes;
            statParries = msg.statParries;
            statClashWins = msg.statClashWins;
            statMaxCombo = msg.statMaxCombo;
            storyClearedMax = msg.storyClearedMax;
            endlessBestFloor = msg.endlessBestFloor;
            upgradeMask = msg.upgradeMask;
            if (msg.cameraShake > 0.01F) {
                float s = msg.cameraShake;
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GojoCameraEffects.addShake(s));
            }
            if (Math.abs(msg.fovPulse) > 0.01F) {
                float f = msg.fovPulse;
                boolean sukuna = (msg.flags & FLAG_SUKUNA_FORM) != 0;
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                    GojoCameraEffects.addFovPulse(f);
                    if (f >= 0.15F) {
                        GojoCameraEffects.addSpeedlines(14, sukuna ? 0xFF2842 : 0x2CE8FF);
                    }
                });
            }
        }
    }

    // ========================================================================
    // GIAO DIỆN ANIME HUD v5.0 (ICON ATLAS 256x64 + CUTSCENE LETTERBOX + KEYBIND)
    // ========================================================================

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        private static final ResourceLocation HUD_ICONS_TEX =
                new ResourceLocation(MODID, "textures/gui/gojo_hud_icons.png");
        private static final ResourceLocation SUKUNA_ICONS_TEX =
                new ResourceLocation(MODID, "textures/gui/sukuna_hud_icons.png");
        private static final ResourceLocation YUTA_ICONS_TEX =
                new ResourceLocation(MODID, "textures/gui/yuta_hud_icons.png");
        private static final ResourceLocation TOJI_ICONS_TEX =
                new ResourceLocation(MODID, "textures/gui/toji_hud_icons.png");
        private static final ResourceLocation CUTIN_GOJO_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_gojo_eyes.png");
        private static final ResourceLocation CUTIN_PURPLE_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_purple.png");
        private static final ResourceLocation CUTIN_SUKUNA_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_sukuna.png");
        private static final ResourceLocation CUTIN_HONORED_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_honored.png");
        private static final ResourceLocation CUTIN_YUTA_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_yuta.png");
        private static final ResourceLocation CUTIN_TOJI_TEX =
                new ResourceLocation(MODID, "textures/gui/cutin_toji.png");

        public static final KeyMapping KEY_INFINITY = new KeyMapping(
                "key.gojojjk.infinity", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R, "key.categories.gojojjk");
        public static final KeyMapping KEY_CHANT = new KeyMapping(
                "key.gojojjk.chant", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V, "key.categories.gojojjk");
        public static final KeyMapping KEY_RCT = new KeyMapping(
                "key.gojojjk.rct", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C, "key.categories.gojojjk");
        public static final KeyMapping KEY_CYCLE = new KeyMapping(
                "key.gojojjk.cycle", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G, "key.categories.gojojjk");
        public static final KeyMapping KEY_BLINK = new KeyMapping(
                "key.gojojjk.blink", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X, "key.categories.gojojjk");
        public static final KeyMapping KEY_MENU = new KeyMapping(
                "key.gojojjk.menu", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_M, "key.categories.gojojjk");

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(KEY_INFINITY);
            event.register(KEY_CHANT);
            event.register(KEY_RCT);
            event.register(KEY_CYCLE);
            event.register(KEY_BLINK);
            event.register(KEY_MENU);
        }

        @SubscribeEvent
        public static void registerOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("gojo_anime_hud_v120", (gui, g, partialTick, width, height) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null || mc.options.hideGui || !ClientHudState.synced) {
                    return;
                }
                renderCinematicScreenEffects(g, width, height);
                if ((ClientHudState.flags & FLAG_HUD_HIDDEN) == 0) {
                    renderGojoHudPanel(g, mc, width, height);
                    renderSixEyesInspector(g, mc.font, width);
                }
                if (ClientHudState.cutsceneTicks > 0) {
                    renderAnimeCutscene(g, mc.font, width, height);
                }
            });
        }

        private static void renderCinematicScreenEffects(GuiGraphics g, int w, int h) {
            long ms = System.currentTimeMillis();
            double pulse = 0.5 + 0.5 * Math.sin(ms * 0.006);

            if ((ClientHudState.flags & FLAG_DOMAIN_CLASH) != 0) {
                int alpha = (int) (55 + pulse * 30);
                g.fillGradient(0, 0, w / 2, 22, (alpha << 24) | 0x8C3BFF, 0x008C3BFF);
                g.fillGradient(w / 2, 0, w, 22, (alpha << 24) | 0xE6152A, 0x00E6152A);
            } else if ((ClientHudState.flags & FLAG_DOMAIN) != 0) {
                int alpha = (int) (36 + pulse * 26);
                drawScreenVignette(g, w, h, 26, (alpha << 24) | 0x7A2BFF);
            } else if ((ClientHudState.flags & FLAG_HONORED_ONE) != 0) {
                int alpha = (int) (30 + pulse * 24);
                drawScreenVignette(g, w, h, 22, (alpha << 24) | 0xFFD84D);
            } else if ((ClientHudState.flags & FLAG_INFINITY) != 0) {
                int alpha = (int) (20 + pulse * 16);
                drawScreenVignette(g, w, h, 16, (alpha << 24) | 0x1EE6FF);
            }

            if ((ClientHudState.flags & FLAG_BINDING_VOW) != 0 || (ClientHudState.flags & FLAG_ZONE) != 0) {
                int alpha = (int) (24 + pulse * 22);
                drawScreenVignette(g, w, h, 12, (alpha << 24) | 0xE6152A);
            } else if ((ClientHudState.flags & FLAG_RIKA_RING) != 0) {
                int alpha = (int) (18 + pulse * 14);
                drawScreenVignette(g, w, h, 14, (alpha << 24) | 0xFF66B8);
            }

            boolean noFlash = (ClientHudState.flags & FLAG_NO_FLASH) != 0;
            GojoCameraEffects.renderSpeedlines(g, w, h);
            if (ClientHudState.flashTicks > 0 && !noFlash) {
                float progress = ClientHudState.flashTicks / (float) Math.max(1, ClientHudState.flashMaxTicks);
                int rgb = switch (ClientHudState.flashType) {
                    case FLASH_BLACK_FLASH -> (ClientHudState.flashTicks % 3 == 0) ? 0x09020B : 0xE81028;
                    case FLASH_PURPLE -> 0xA820FF;
                    case FLASH_DOMAIN -> 0x62C8FF;
                    case FLASH_RCT -> 0x9EFFE6;
                    case FLASH_RED, FLASH_VOW -> 0xFF2828;
                    case FLASH_BLUE -> 0x1E78FF;
                    case FLASH_CHANT -> 0xD46BFF;
                    case FLASH_CLASH -> (ClientHudState.flashTicks % 2 == 0) ? 0x8C3BFF : 0xE6152A;
                    default -> 0x2CE8FF;
                };
                int fullAlpha = (int) (Math.min(1.0F, progress) * (ClientHudState.flashType == FLASH_BLACK_FLASH ? 76 : 52));
                if (fullAlpha > 2) {
                    g.fill(0, 0, w, h, (fullAlpha << 24) | rgb);
                }
                int edgeAlpha = (int) (Math.min(1.0F, progress) * 140);
                drawScreenVignette(g, w, h, 32, (edgeAlpha << 24) | rgb);
            }
        }

        private static void renderAnimeCutscene(GuiGraphics g, Font font, int w, int h) {
            float total = Math.max(1, ClientHudState.cutsceneMaxTicks);
            float elapsed = total - ClientHudState.cutsceneTicks;
            float inT = Math.min(1.0F, elapsed / 7.0F);
            float outT = Math.min(1.0F, ClientHudState.cutsceneTicks / 9.0F);
            float ease = Math.min(inT, outT);
            ease = ease * ease * (3.0F - 2.0F * ease);

            int barH = Math.round((h / 6.0F) * ease);
            int accent = switch (ClientHudState.cutsceneType) {
                case CUTSCENE_PURPLE, CUTSCENE_BEAM_CLASH_WIN -> 0xFFAD3BFF;
                case CUTSCENE_HONORED_ONE -> 0xFFFFD84D;
                case CUTSCENE_LOVE_BEAM, CUTSCENE_YUTA_DOMAIN -> 0xFFFF66B8;
                case CUTSCENE_TOJI_CHAIN, CUTSCENE_TOJI_HEAVEN -> 0xFF34D399;
                case CUTSCENE_SHINJUKU, CUTSCENE_HEIAN, CUTSCENE_SUKUNA_SHRINE, CUTSCENE_FUGA -> 0xFFFF243C;
                case CUTSCENE_PARRY -> 0xFFFF1A38;
                default -> 0xFF38D4FF;
            };
            String kanji = switch (ClientHudState.cutsceneType) {
                case CUTSCENE_PURPLE -> "虚式「茈」";
                case CUTSCENE_HONORED_ONE -> "天上天下唯我独尊";
                case CUTSCENE_LOVE_BEAM -> "純愛砲 • 里香";
                case CUTSCENE_YUTA_DOMAIN -> "領域展開「真贋相愛」";
                case CUTSCENE_TOJI_CHAIN -> "天逆鉾 • 万里鎖";
                case CUTSCENE_TOJI_HEAVEN -> "天与呪縛 • 領域破壊";
                case CUTSCENE_SHINJUKU -> "新宿決戦 • 3 vs 1";
                case CUTSCENE_HEIAN -> "両面宿儺 • 平安";
                case CUTSCENE_PARRY -> "黒閃 • 反撃";
                case CUTSCENE_SUKUNA_SHRINE -> "領域展開「伏魔御廚子」";
                case CUTSCENE_FUGA -> "「開」■ フーガ";
                case CUTSCENE_BEAM_CLASH_WIN -> "圧倒 • 勝利！";
                default -> "領域展開「無量空処」";
            };
            String sub = switch (ClientHudState.cutsceneType) {
                case CUTSCENE_PURPLE -> "§dHƯ THỨC: TỬ — HOLLOW PURPLE";
                case CUTSCENE_HONORED_ONE -> "§e\"THIÊN THƯỢNG THIÊN HẠ, DUY NGÃ ĐỘC TÔN!\"";
                case CUTSCENE_LOVE_BEAM -> "§dTÌNH YÊU THUẦN KHIẾT — PURE LOVE BEAM";
                case CUTSCENE_YUTA_DOMAIN -> "§dCHÂN NHẠN TƯƠNG ÁI — AUTHENTIC MUTUAL LOVE";
                case CUTSCENE_TOJI_CHAIN -> "§aẢNH TỐC LIÊN TRẢM — HEAVENLY BLITZ";
                case CUTSCENE_TOJI_HEAVEN -> "§aTHIÊN DỮ PHÁ LÃNH ĐỊA — DOMAIN BREAKER";
                case CUTSCENE_SHINJUKU -> "§cSUKUNA • MAHORAGA • AGITO";
                case CUTSCENE_HEIAN -> "§4VUA LỜI NGUYỀN • 20/20 NGÓN TAY";
                case CUTSCENE_PARRY -> "§cPHẢN ĐÒN HẮC THIỂM • HITSTOP 0.8s";
                case CUTSCENE_SUKUNA_SHRINE -> "§cPHỤC MA NGỰ TRÙ TỬ — MALEVOLENT SHRINE";
                case CUTSCENE_FUGA -> "§6KHAI ■ FUGA — HỎA TIỄN THIÊU RỤI";
                case CUTSCENE_BEAM_CLASH_WIN -> "§eÁP ĐẢO ĐỌ CHƯỞNG — STAGGER 4s!";
                default -> "§bVÔ LƯỢNG KHÔNG XỨ — UNLIMITED VOID";
            };
            ResourceLocation cutinTex = switch (ClientHudState.cutsceneType) {
                case CUTSCENE_PURPLE, CUTSCENE_BEAM_CLASH_WIN -> CUTIN_PURPLE_TEX;
                case CUTSCENE_HONORED_ONE -> CUTIN_HONORED_TEX;
                case CUTSCENE_LOVE_BEAM, CUTSCENE_YUTA_DOMAIN -> CUTIN_YUTA_TEX;
                case CUTSCENE_TOJI_CHAIN, CUTSCENE_TOJI_HEAVEN -> CUTIN_TOJI_TEX;
                case CUTSCENE_SHINJUKU, CUTSCENE_HEIAN, CUTSCENE_SUKUNA_SHRINE, CUTSCENE_FUGA -> CUTIN_SUKUNA_TEX;
                default -> CUTIN_GOJO_TEX;
            };

            if (barH > 0) {
                g.fill(0, 0, w, barH, 0xE804060C);
                g.fill(0, h - barH, w, h, 0xE804060C);
                int stripAlpha = Math.round(230 * ease);
                int stripColor = (stripAlpha << 24) | (accent & 0x00FFFFFF);
                g.fill(0, barH - 2, w, barH, stripColor);
                g.fill(0, h - barH, w, h - barH + 2, stripColor);
            }
            // Slide-in HD 512x128 Anime Cut-In Portrait Banner across center strip
            int bannerW = Math.min(w - 24, 340);
            int bannerH = Math.max(44, Math.round(bannerW * 0.20F));
            int slideOff = Math.round((1.0F - ease) * w * 0.55F);
            int bx = (w - bannerW) / 2 - slideOff;
            int by = (h - bannerH) / 2 - 14;
            if (ease > 0.12F) {
                g.blit(cutinTex, bx, by, bannerW, bannerH, 0.0F, 0.0F, 512, 128, 512, 128);
            }
            if (ease > 0.35F) {
                g.drawCenteredString(font, kanji, w / 2, Math.max(4, barH / 2 - 4), accent);
                g.drawCenteredString(font, sub, w / 2, h - barH / 2 - 4, 0xFFFFFF);
            }
        }

        private static void drawCornerBrackets(GuiGraphics g, int x, int y, int w, int h, int color) {
            int len = 7;
            g.fill(x - 1, y - 1, x - 1 + len, y, color);
            g.fill(x - 1, y - 1, x, y - 1 + len, color);
            g.fill(x + w + 1 - len, y - 1, x + w + 1, y, color);
            g.fill(x + w, y - 1, x + w + 1, y - 1 + len, color);
            g.fill(x - 1, y + h, x - 1 + len, y + h + 1, color);
            g.fill(x - 1, y + h + 1 - len, x, y + h + 1, color);
            g.fill(x + w + 1 - len, y + h, x + w + 1, y + h + 1, color);
            g.fill(x + w, y + h + 1 - len, x + w + 1, y + h + 1, color);
        }

        private static void drawScreenVignette(GuiGraphics g, int w, int h, int thickness, int topColor) {
            int clear = topColor & 0x00FFFFFF;
            g.fillGradient(0, 0, w, thickness, topColor, clear);
            g.fillGradient(0, h - thickness, w, h, clear, topColor);
            g.fill(0, 0, Math.max(2, thickness / 5), h, topColor);
            g.fill(w - Math.max(2, thickness / 5), 0, w, h, topColor);
        }

        private static void renderSixEyesInspector(GuiGraphics g, Font font, int w) {
            boolean beamClash = (ClientHudState.flags & FLAG_BEAM_CLASH) != 0;
            boolean clashing = beamClash || (ClientHudState.flags & FLAG_DOMAIN_CLASH) != 0;
            if (clashing) {
                int cw = 210;
                int cx = (w - cw) / 2;
                int cy = 10;
                g.fill(cx - 1, cy - 1, cx + cw + 1, cy + 31, beamClash ? 0xEEFFD84D : 0xCC9D4DFF);
                g.fill(cx, cy, cx + cw, cy + 30, 0xDD0B0E17);
                int gojoW = Math.round((cw - 4) * ((ClientHudState.clashScore + 100) / 200.0F));
                g.fillGradient(cx + 2, cy + 12, cx + 2 + Math.max(2, gojoW), cy + 19, 0xFF9B4DFF, 0xFF38C8FF);
                g.fillGradient(cx + 2 + Math.max(2, gojoW), cy + 12, cx + cw - 2, cy + 19, 0xFFE6192E, 0xFF7A0614);
                g.drawCenteredString(font, beamClash ? "§e§l⚡ ĐỌ CHƯỞNG 3D — BEAM CLASH ⚡" : "§dVÔ LƯỢNG §fVS §cNGỰ TRÙ TỬ", w / 2, cy + 2, 0xFFFFFF);
                g.drawCenteredString(font, beamClash ? "§fBấm liên tục §e[V] §fhoặc §eChuột Phải§f!" : "§eĐánh Sukuna hoặc bấm [V] Niệm Chú!", w / 2, cy + 21, 0xFFE66D);
                return;
            }

            if (ClientHudState.targetName == null || ClientHudState.targetName.isEmpty()) {
                return;
            }
            int iw = 176;
            int ix = (w - iw) / 2;
            int iy = 10;
            boolean hasStagger = ClientHudState.targetStagger != -2;
            int ih = hasStagger ? 36 : 26;
            g.fill(ix - 1, iy - 1, ix + iw + 1, iy + ih + 1, 0x9938C8FF);
            g.fill(ix, iy, ix + iw, iy + ih, 0xD9070C18);
            drawCornerBrackets(g, ix, iy, iw, ih, ClientHudState.targetStagger == -1 ? 0xFFFFD84D : 0xFF38C8FF);
            g.blit(HUD_ICONS_TEX, ix + 4, iy + 5, 16, 16, 32.0F, 0.0F, 32, 32, 256, 64);
            g.drawCenteredString(font, "§b" + ClientHudState.targetName, w / 2 + 6, iy + 3, 0xFFFFFF);
            int fillW = Math.round((iw - 28) * Math.max(0.0F, Math.min(1.0F, ClientHudState.targetHpRatio)));
            g.fill(ix + 22, iy + 13, ix + iw - 6, iy + 17, 0xCC1E293B);
            if (fillW > 0) {
                g.fillGradient(ix + 22, iy + 13, ix + 22 + fillW, iy + 17, 0xFFEF4444, 0xFF991B1B);
            }
            g.drawCenteredString(font, "§7" + ClientHudState.targetInfo, w / 2 + 6, iy + 18, 0xCBD5E1);
            if (ClientHudState.targetStagger == -1) {
                g.fill(ix + 22, iy + 27, ix + iw - 6, iy + 34, 0xCC7A4E00);
                g.drawCenteredString(font, "§e§l✦ PHÁ GIÁP! +50% DMG ✦", w / 2 + 6, iy + 26, 0xFFE66D);
            } else if (ClientHudState.targetStagger >= 0) {
                int sW = Math.round((iw - 28) * Math.max(0.0F, Math.min(1.0F, ClientHudState.targetStagger / 100.0F)));
                g.fill(ix + 22, iy + 29, ix + iw - 6, iy + 33, 0xCC1E293B);
                if (sW > 0) {
                    g.fillGradient(ix + 22, iy + 29, ix + 22 + sW, iy + 33, 0xFFFFD84D, 0xFFFF8800);
                }
            }
        }

        private static void renderGojoHudPanel(GuiGraphics g, Minecraft mc, int w, int h) {
            Font font = mc.font;
            int flags = ClientHudState.flags;
            boolean inf = (flags & FLAG_INFINITY) != 0;
            boolean eyes = (flags & FLAG_SIX_EYES) != 0;
            boolean zone = (flags & FLAG_ZONE) != 0;
            boolean sd = (flags & FLAG_SIMPLE_DOMAIN) != 0;
            boolean fb = (flags & FLAG_FALLING_BLOSSOM) != 0;
            boolean vow = (flags & FLAG_BINDING_VOW) != 0;
            boolean dom = (flags & FLAG_DOMAIN) != 0;
            boolean wheel = (flags & FLAG_WHEEL_EQUIPPED) != 0;
            boolean burnout = (flags & FLAG_CT_BURNOUT) != 0;
            boolean honored = (flags & FLAG_HONORED_ONE) != 0;
            boolean tk = (flags & FLAG_TELEKINESIS) != 0;
            boolean holding = (flags & FLAG_HOLDING_SKILL) != 0;
            boolean sukuna = (flags & FLAG_SUKUNA_FORM) != 0;
            boolean yuta = (flags & FLAG_YUTA_FORM) != 0;
            boolean toji = (flags & FLAG_TOJI_FORM) != 0;

            int accentTop = burnout ? 0xFFFF4D2E : (toji ? 0xFF34D399 : (yuta ? 0xFFFF66B8 : (sukuna ? 0xFFFF243C : (honored ? 0xFFFFD84D : (dom ? 0xFFB85CFF : (vow || zone ? 0xFFFF2B45 : (inf ? 0xFF29F0FF : 0xFF38A9FF)))))));
            int accentBot = burnout ? 0xFF7A1408 : (toji ? 0xFF065F46 : (yuta ? 0xFFB8860B : (sukuna ? 0xFF7A0614 : (honored ? 0xFF00C2FF : (dom ? 0xFF5D1EFF : (vow || zone ? 0xFF8A081E : (inf ? 0xFF0077FF : 0xFF174DFF)))))));

            int panelW = 186;
            boolean hasSkillRow = holding && !ClientHudState.heldSkillName.isEmpty();
            int panelH = (hasSkillRow ? 84 : 70) + (burnout ? 14 : 0);
            int x = (ClientHudState.hudPos == 1) ? (w - panelW - 10) : 10;
            int y = 10;

            g.fill(x - 1, y - 1, x + panelW + 1, y + panelH + 1, (0xAA000000) | (accentTop & 0x00FFFFFF));
            g.fillGradient(x, y, x + panelW, y + panelH, 0xD8080D1A, 0xE604070E);
            g.fillGradient(x, y, x + 3, y + panelH, accentTop, accentBot);
            drawCornerBrackets(g, x, y, panelW, panelH, accentTop);

            // Vẽ icon 32x32 từ atlas 256x64 thu xuống 14x14 cực sắc nét
            if (toji) {
                g.blit(TOJI_ICONS_TEX, x + 6, y + 3, 14, 14, 160.0F, 0.0F, 32, 32, 256, 64);
                g.drawString(font, "§a§lTOJI FUSHIGURO", x + 23, y + 6, 0xFFFFFF, true);
            } else if (yuta) {
                g.blit(YUTA_ICONS_TEX, x + 6, y + 3, 14, 14, 160.0F, 0.0F, 32, 32, 256, 64);
                g.drawString(font, "§d§lYUTA & RIKA", x + 23, y + 6, 0xFFFFFF, true);
            } else if (sukuna) {
                g.blit(SUKUNA_ICONS_TEX, x + 6, y + 3, 14, 14, 160.0F, 0.0F, 32, 32, 256, 64);
                g.drawString(font, "§c§lRYOMEN SUKUNA", x + 23, y + 6, 0xFFFFFF, true);
            } else {
                float iconU = inf ? 0.0F : 32.0F;
                g.blit(HUD_ICONS_TEX, x + 6, y + 3, 14, 14, iconU, 0.0F, 32, 32, 256, 64);
                g.drawString(font, "§b§lSATORU GOJO", x + 23, y + 6, 0xFFFFFF, true);
            }
            String gradeTxt = getGradeTitle(ClientHudState.grade);
            int gradeW = font.width(gradeTxt);
            int gradeBg = (ClientHudState.grade >= 6) ? 0xCC996500 : 0xAA16304F;
            g.fill(x + panelW - gradeW - 10, y + 4, x + panelW - 5, y + 15, gradeBg);
            g.drawString(font, gradeTxt, x + panelW - gradeW - 7, y + 6, (ClientHudState.grade >= 6) ? 0xFFE66D : 0x9BE7FF, false);

            // Thanh Chú Lực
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
                g.fill(barX, barY, barX + fillW, barY + 2, 0x55FFFFFF);
            }
            g.drawCenteredString(font, "⚡ " + ClientHudState.ce + "/" + ClientHudState.maxCe + " CE  §4☠" + ClientHudState.fingersEaten + "/20", barX + barW / 2, barY + 2, 0xFFFFFF);

            // Thanh XP Thức Tỉnh 7 Cấp
            int xpY = y + 35;
            float xpRatio = (ClientHudState.grade >= 7)
                    ? 1.0F
                    : Math.max(0.0F, Math.min(1.0F, ClientHudState.xp / (float) ClientHudState.nextXp));
            int xpFillW = Math.round(barW * xpRatio);
            g.fill(barX, xpY, barX + barW, xpY + 4, 0xCC121926);
            if (xpFillW > 0) {
                g.fillGradient(barX, xpY, barX + xpFillW, xpY + 4, 0xFFFFD84D, 0xFFFF8C00);
            }
            String xpLabel = (ClientHudState.grade >= 7)
                    ? "§bHonored One (MAX)"
                    : "§7XP: §e" + ClientHudState.xp + "§7/" + ClientHudState.nextXp;
            g.drawString(font, xpLabel, barX, xpY + 6, 0xDDDDDD, false);

            // Hạng Style Combo (D -> S -> HONORED ONE) bên phải dòng XP
            String rankLabel = getComboRankLabel(ClientHudState.comboScore);
            if (!rankLabel.isEmpty()) {
                String comboTxt = "§7Rank: " + rankLabel;
                g.drawString(font, comboTxt, x + panelW - font.width(comboTxt) - 8, xpY + 6, 0xFFFFFF, false);
            }

            // Dòng Niệm Chú 200% + Chế độ [G] + Chuỗi Hắc Thiểm
            int metaY = y + 52;
            String chantTxt = ClientHudState.chantStacks >= 3
                    ? "§d§lNIỆM CHÚ 200%"
                    : "§7Niệm[V]: §d" + ClientHudState.chantStacks + "/3";
            g.drawString(font, chantTxt, barX, metaY, 0xFFFFFF, false);
            if (ClientHudState.bfChain > 0) {
                String chainTxt = "§c§lHẮC THIỂM x" + ClientHudState.bfChain;
                g.drawString(font, chainTxt, x + panelW - font.width(chainTxt) - 8, metaY, 0xFF4D6A, false);
            } else {
                String modeHint = "§7[G] " + getLimitlessModeName(ClientHudState.limitlessMode, toji ? 3 : (yuta ? 2 : (sukuna ? 1 : 0)));
                g.drawString(font, modeHint, x + panelW - font.width(modeHint) - 8, metaY, 0xFFFFFF, false);
            }

            int nextY = y + 66;
            if (hasSkillRow) {
                g.drawString(font, "§f▸ " + ClientHudState.heldSkillName, barX, nextY, 0xFFFFFF, false);
                if (ClientHudState.cdRatio > 0.01F) {
                    String cdTxt = String.format("§e%.1fs", ClientHudState.cdSeconds);
                    g.drawString(font, cdTxt, x + panelW - font.width(cdTxt) - 8, nextY, 0xFFE066, false);
                    int cdW = Math.round(barW * (1.0F - ClientHudState.cdRatio));
                    g.fill(barX, nextY + 10, barX + barW, nextY + 12, 0xAA3B1C22);
                    g.fill(barX, nextY + 10, barX + cdW, nextY + 12, 0xFF38E8FF);
                } else {
                    String ready = "§aSẴN SÀNG";
                    g.drawString(font, ready, x + panelW - font.width(ready) - 8, nextY, 0x5CFF9D, false);
                }
                nextY += 14;
            }

            // Cảnh báo Cháy Thuật Thức (CT Burnout) nhấp nháy!
            if (burnout) {
                int bg = ((System.currentTimeMillis() / 220) % 2 == 0) ? 0xDD6E1008 : 0xCC420A06;
                g.fill(barX, nextY, barX + barW, nextY + 11, bg);
                g.drawCenteredString(font, String.format("§c⚠ BURNOUT %.1fs • [Shift+C]", ClientHudState.burnoutSeconds),
                        barX + barW / 2, nextY + 2, 0xFFFFB0A0);
            }

            // Tối đa 4 huy hiệu gọn gàng (không rối màn hình!)
            int[] cursor = {x, y + panelH + 4};
            int maxRight = x + panelW;
            if (burnout) drawWrappedPill(g, font, cursor, x, maxRight, "⚠ BURNOUT", 0xFF4F0E06, 0xFFFF5A3C);
            else if (honored) drawWrappedPill(g, font, cursor, x, maxRight, "✦ HONORED", 0xFF4F3804, 0xFFFFD84D);
            if (inf) drawWrappedPill(g, font, cursor, x, maxRight, "INF", 0xFF0A3A4D, 0xFF2BF2FF);
            if (vow) drawWrappedPill(g, font, cursor, x, maxRight, "VOW", 0xFF470812, 0xFFFF334B);
            if (wheel) drawWrappedPill(g, font, cursor, x, maxRight, "WHEEL", 0xFF453208, 0xFFFFD84D);

            // Thanh 5 Chiêu Thức Trực Quan ở góc dưới-PHẢI (không đè Hotbar vanilla!)
            renderAbilityBar(g, font, w, h);

            // Huy hiệu FPS / TPS / LagFix đối diện bảng HUD chính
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
            int px = (ClientHudState.hudPos == 1) ? 8 : (w - perfW - 8);
            int py = 8;
            g.fill(px - 1, py - 1, px + perfW + 1, py + 14, 0x8824B8FF);
            g.fill(px, py, px + perfW, py + 13, 0xBB090E19);
            g.drawString(font, perfText, px + 5, py + 3, 0xFFFFFF, false);
        }

        private static void renderAbilityBar(GuiGraphics g, Font font, int w, int h) {
            int slotSize = 22;
            int gap = 3;
            int count = 5;
            int totalW = count * slotSize + (count - 1) * gap;
            int startX = w - totalW - 10;
            int startY = h - slotSize - 10;
            int activeMode = Math.floorMod(ClientHudState.limitlessMode, 5);
            boolean sukuna = (ClientHudState.flags & FLAG_SUKUNA_FORM) != 0;
            boolean yuta = (ClientHudState.flags & FLAG_YUTA_FORM) != 0;
            boolean toji = (ClientHudState.flags & FLAG_TOJI_FORM) != 0;
            int[] iconU = (sukuna || yuta || toji) ? new int[]{0, 32, 64, 96, 128} : new int[]{64, 160, 96, 128, 192};
            int[] minGrades = {1, 2, 4, 5, 6};
            int[] accents = toji
                    ? new int[]{0xFF34D399, 0xFFE2E8F0, 0xFFEF4444, 0xFF10B981, 0xFF6EE7B7}
                    : (yuta
                    ? new int[]{0xFFFF66B8, 0xFFFFD84D, 0xFF93E8FF, 0xFFFF3388, 0xFFFFB84D}
                    : (sukuna
                    ? new int[]{0xFFFF243C, 0xFFE6152A, 0xFFFF5570, 0xFFFF8C1A, 0xFFFF142E}
                    : new int[]{0xFF2C9EFF, 0xFFFFD84D, 0xFFFF2C44, 0xFFB83BFF, 0xFF56E4FF}));
            ResourceLocation atlas = toji ? TOJI_ICONS_TEX : (yuta ? YUTA_ICONS_TEX : (sukuna ? SUKUNA_ICONS_TEX : HUD_ICONS_TEX));

            g.drawString(font, "§7[G] Đổi Chiêu  •  §e[M] Menu JJK", startX, startY - 10, 0xCBD5E1, true);
            for (int i = 0; i < count; i++) {
                int sx = startX + i * (slotSize + gap);
                boolean selected = (i == activeMode);
                boolean locked = ClientHudState.grade < minGrades[i];
                int border = selected ? accents[i] : (locked ? 0x66334155 : 0xAA475569);
                int bg = selected ? 0xDD111D33 : 0xBB070B14;
                g.fill(sx - 1, startY - 1, sx + slotSize + 1, startY + slotSize + 1, border);
                g.fill(sx, startY, sx + slotSize, startY + slotSize, bg);
                g.blit(atlas, sx + 3, startY + 3, 16, 16, iconU[i], 0.0F, 32, 32, 256, 64);
                if (locked) {
                    g.fill(sx, startY, sx + slotSize, startY + slotSize, 0xAA04060C);
                    g.drawCenteredString(font, "§7C" + minGrades[i], sx + slotSize / 2, startY + 7, 0x94A3B8);
                } else if (selected && ClientHudState.cdRatio > 0.01F) {
                    int cdH = Math.round(slotSize * ClientHudState.cdRatio);
                    g.fill(sx, startY + slotSize - cdH, sx + slotSize, startY + slotSize, 0xAA0D2A42);
                }
            }
        }

        private static void drawWrappedPill(GuiGraphics g, Font font, int[] cursor, int startX, int maxRight,
                                            String text, int bgColor, int borderColor) {
            int pw = font.width(text) + 8;
            if (cursor[0] > startX && cursor[0] + pw > maxRight) {
                cursor[0] = startX;
                cursor[1] += 14;
            }
            int x = cursor[0];
            int y = cursor[1];
            g.fill(x, y, x + pw, y + 12, borderColor);
            g.fill(x + 1, y + 1, x + pw - 1, y + 11, bgColor);
            g.drawString(font, text, x + 4, y + 2, borderColor, false);
            cursor[0] = x + pw + 4;
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            ClientHudState.smoothCe += (ClientHudState.ce - ClientHudState.smoothCe) * 0.28F;
            if (ClientHudState.flashTicks > 0) {
                ClientHudState.flashTicks--;
            }
            if (ClientHudState.cutsceneTicks > 0) {
                ClientHudState.cutsceneTicks--;
            }

            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) {
                return;
            }
            boolean shift = mc.player.isShiftKeyDown();
            while (ClientModEvents.KEY_INFINITY.consumeClick()) {
                NETWORK.sendToServer(new GojoKeyActionPacket(KEY_ACTION_INFINITY, shift));
            }
            while (ClientModEvents.KEY_CHANT.consumeClick()) {
                NETWORK.sendToServer(new GojoKeyActionPacket(KEY_ACTION_CHANT, shift));
            }
            while (ClientModEvents.KEY_RCT.consumeClick()) {
                NETWORK.sendToServer(new GojoKeyActionPacket(KEY_ACTION_RCT, shift));
            }
            while (ClientModEvents.KEY_CYCLE.consumeClick()) {
                NETWORK.sendToServer(new GojoKeyActionPacket(KEY_ACTION_CYCLE_LIMITLESS, shift));
            }
            while (ClientModEvents.KEY_BLINK.consumeClick()) {
                NETWORK.sendToServer(new GojoKeyActionPacket(KEY_ACTION_BLINK, shift));
            }
            while (ClientModEvents.KEY_MENU.consumeClick()) {
                GojoCameraEffects.openScreen(1, 0, 0);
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
        final float damageMultiplier;
        final boolean amplified;

        EnergyOrb(Type type, ServerLevel level, UUID ownerId, Vec3 pos, Vec3 velocity,
                  int maxAge, float damageMultiplier, boolean amplified) {
            this.type = type;
            this.level = level;
            this.ownerId = ownerId;
            this.pos = pos;
            this.velocity = velocity;
            this.maxAge = maxAge;
            this.damageMultiplier = damageMultiplier;
            this.amplified = amplified;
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
        final float damageMultiplier;
        int ticks = 0;
        int step = 0;

        BarrageTask(ServerLevel level, UUID playerId, UUID targetId, float damageMultiplier) {
            this.level = level;
            this.playerId = playerId;
            this.targetId = targetId;
            this.damageMultiplier = damageMultiplier;
        }
    }

    private static class BossTracker {
        final ServerLevel level;
        final UUID entityId;
        final CurseType type;
        final ServerBossEvent bossBar;
        long nextSkillTick;
        boolean phase2 = false;
        boolean charging = false;
        float stagger = 0.0F;
        long staggeredUntil = 0L;
        String lastDamageType = "";
        final List<UUID> summons = new ArrayList<>();
        final Map<String, Integer> adaptationHits = new ConcurrentHashMap<>();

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
        final boolean isBasketball;
        int clashAdvantage = 15;

        DomainInstance(ServerLevel level, UUID ownerId, BlockPos center, int radius,
                       long expireTick, Queue<BlockPos> buildQueue, boolean isBasketball) {
            this.level = level;
            this.ownerId = ownerId;
            this.center = center;
            this.radius = radius;
            this.expireTick = expireTick;
            this.buildQueue = buildQueue;
            this.isBasketball = isBasketball;
        }
    }

    private static class TelekinesisTask {
        final ServerLevel level;
        final UUID ownerId;
        final UUID targetId;
        final float damageMultiplier;
        int holdTicks = 0;
        int throwTicks = 0;
        boolean thrown = false;
        Vec3 throwDir = Vec3.ZERO;

        TelekinesisTask(ServerLevel level, UUID ownerId, UUID targetId, float damageMultiplier) {
            this.level = level;
            this.ownerId = ownerId;
            this.targetId = targetId;
            this.damageMultiplier = damageMultiplier;
        }
    }

    private static class HitstopTask {
        final ServerLevel level;
        final Vec3 center;
        final UUID attackerId;
        final double radius;
        int ticksLeft;

        HitstopTask(ServerLevel level, Vec3 center, UUID attackerId, double radius, int ticksLeft) {
            this.level = level;
            this.center = center;
            this.attackerId = attackerId;
            this.radius = radius;
            this.ticksLeft = ticksLeft;
        }
    }

    private static class TargetScanCache {
        final String name;
        final float hpRatio;
        final String info;
        final int stagger;
        final long updatedTick;

        TargetScanCache(String name, float hpRatio, String info, int stagger, long updatedTick) {
            this.name = name;
            this.hpRatio = hpRatio;
            this.info = info;
            this.stagger = stagger;
            this.updatedTick = updatedTick;
        }
    }

    private static class PlayerShrineTask {
        final ServerLevel level;
        final UUID ownerId;
        final Vec3 center;
        final double radius;
        final long expireTick;

        PlayerShrineTask(ServerLevel level, UUID ownerId, Vec3 center, double radius, long expireTick) {
            this.level = level;
            this.ownerId = ownerId;
            this.center = center;
            this.radius = radius;
            this.expireTick = expireTick;
        }
    }

    private static class BeamClashTask {
        final ServerLevel level;
        final UUID playerId;
        final UUID bossId;
        int ticksLeft;
        int score = 0;
        final int playerCol;
        final int bossCol;

        BeamClashTask(ServerLevel level, UUID playerId, UUID bossId, int ticksLeft, int playerCol, int bossCol) {
            this.level = level;
            this.playerId = playerId;
            this.bossId = bossId;
            this.ticksLeft = ticksLeft;
            this.playerCol = playerCol;
            this.bossCol = bossCol;
        }
    }

    private static class BossShrineDomain {
        final ServerLevel level;
        final UUID bossId;
        final BlockPos center;
        final double radius;
        final long expireTick;

        BossShrineDomain(ServerLevel level, UUID bossId, BlockPos center, double radius, long expireTick) {
            this.level = level;
            this.bossId = bossId;
            this.center = center;
            this.radius = radius;
            this.expireTick = expireTick;
        }
    }

    private static class PendingTelegraph {
        enum Kind { PIERCING_BLOOD, LIGHTNING_STRIKE, MACH3_DASH }

        final ServerLevel level;
        final UUID bossId;
        final Kind kind;
        final Vec3 targetPos;
        int ticksLeft;

        PendingTelegraph(ServerLevel level, UUID bossId, Kind kind, Vec3 targetPos, int ticksLeft) {
            this.level = level;
            this.bossId = bossId;
            this.kind = kind;
            this.targetPos = targetPos;
            this.ticksLeft = ticksLeft;
        }
    }

    private static class ShibuyaRaid {
        enum Kind { SHIBUYA, SHINJUKU, STORY, ENDLESS }

        final ServerLevel level;
        final UUID ownerId;
        final ServerBossEvent bar;
        final Kind kind;
        int wave = 1;
        int totalWaves = 3;
        int chapter = 1;
        int floor = 1;
        boolean waitingForBoon = false;
        int boonPower = 0;
        int boonFlow = 0;
        int boonBreaker = 0;
        final List<UUID> waveEntities = new ArrayList<>();

        ShibuyaRaid(ServerLevel level, UUID ownerId, ServerBossEvent bar, Kind kind) {
            this.level = level;
            this.ownerId = ownerId;
            this.bar = bar;
            this.kind = kind;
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
                level.setBlock(e.getKey(), e.getValue(), DOMAIN_BLOCK_FLAGS);
                done++;
            }
            return entries.isEmpty();
        }

        void restoreAllNow() {
            while (!entries.isEmpty()) {
                Map.Entry<BlockPos, BlockState> e = entries.poll();
                level.setBlock(e.getKey(), e.getValue(), DOMAIN_BLOCK_FLAGS);
            }
        }
    }
}
