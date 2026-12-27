package com.narutomod;

/*
 * ============================================================================
 * NARUTO SHINOBI MOD - MINECRAFT FORGE 1.20.1 (SINGLE-FILE EDITION)
 * ============================================================================
 *
 * HƯỚNG DẪN CÀI ĐẶT & BIÊN DỊCH:
 * 1. Tải Forge MDK phiên bản 1.20.1 từ https://files.minecraftforge.net/
 * 2. Giải nén và mở dự án bằng IntelliJ IDEA.
 * 3. Đặt tệp này vào đường dẫn:
 *    src/main/java/com/narutomod/NarutoMod.java
 * 4. Mở tệp src/main/resources/META-INF/mods.toml và đặt:
 *    modId="narutomod"
 *    displayName="Naruto Shinobi Mod"
 * 5. Chạy lệnh "./gradlew runClient" để chơi thử hoặc "./gradlew build" để xuất file .jar.
 * 6. Vào game, mở tab sáng tạo "Naruto Shinobi Mod" hoặc gõ lệnh "/naruto kit"
 *    để nhận ngay toàn bộ nhẫn thuật!
 * ============================================================================
 */

import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lớp chính quản lý toàn bộ Naruto Shinobi Mod:
 * - Hệ thống Chakra (tự hồi, tụ Chakra khi ngồi Shift, thanh HUD Action Bar)
 * - 7 Nhẫn thuật & Nhẫn cụ: Rasengan, Chidori, Sharingan, Ảnh Phân Thân,
 *   Hỏa Độn Cầu Lửa, Kunai Phi Lôi Thần, Áo Choàng Chakra Cửu Vĩ
 * - Lệnh hỗ trợ /naruto kit và /naruto chakra
 */
@Mod(NarutoMod.MODID)
public class NarutoMod {

    public static final String MODID = "narutomod";

    // Các hằng số cấu hình Chakra
    private static final int MAX_CHAKRA = 100;
    private static final int PASSIVE_REGEN_TICKS = 20;   // Hồi tự nhiên mỗi 1 giây
    private static final int CHARGE_REGEN_TICKS = 5;     // Tụ Chakra khi ngồi (Shift) mỗi 0.25 giây
    private static final double SHARINGAN_DODGE_CHANCE = 0.28; // 28% né đòn bằng Sharingan

    // Bộ đăng ký vật phẩm và tab sáng tạo của Forge
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // ========================================================================
    // ĐĂNG KÝ VẬT PHẨM NHẪN THUẬT & NHẪN CỤ
    // ========================================================================

    public static final RegistryObject<Item> RASENGAN = ITEMS.register("rasengan",
            () -> new RasenganItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CHIDORI = ITEMS.register("chidori",
            () -> new ChidoriItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SHARINGAN = ITEMS.register("sharingan",
            () -> new SharinganItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> SHADOW_CLONE_SCROLL = ITEMS.register("shadow_clone_scroll",
            () -> new ShadowCloneScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> FIREBALL_SCROLL = ITEMS.register("fireball_scroll",
            () -> new FireballJutsuItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> FLYING_RAIJIN_KUNAI = ITEMS.register("flying_raijin_kunai",
            () -> new FlyingRaijinKunaiItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> KURAMA_CLOAK = ITEMS.register("kurama_cloak",
            () -> new KuramaCloakItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Tab sáng tạo riêng cho Mod Naruto
    public static final RegistryObject<CreativeModeTab> NARUTO_TAB = CREATIVE_TABS.register("naruto_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Naruto Shinobi Mod"))
                    .icon(() -> new ItemStack(RASENGAN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(RASENGAN.get());
                        output.accept(CHIDORI.get());
                        output.accept(SHARINGAN.get());
                        output.accept(SHADOW_CLONE_SCROLL.get());
                        output.accept(FIREBALL_SCROLL.get());
                        output.accept(FLYING_RAIJIN_KUNAI.get());
                        output.accept(KURAMA_CLOAK.get());
                    })
                    .build());

    // ========================================================================
    // TRẠNG THÁI NGƯỜI CHƠI & PHÂN THÂN (THREAD-SAFE)
    // ========================================================================

    private static final Map<UUID, Integer> PLAYER_CHAKRA = new ConcurrentHashMap<>();
    private static final Set<UUID> ACTIVE_SHARINGAN = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> KURAMA_END_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SHADOW_CLONE_EXPIRE_TICK = new ConcurrentHashMap<>();
    private static final Random RANDOM = new Random();

    /**
     * Hàm khởi tạo Mod, đăng ký Event Bus cho cả vòng đời Mod và sự kiện trong game.
     */
    public NarutoMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);

        // Đăng ký lắng nghe sự kiện gameplay (tick, tấn công, lệnh, đăng xuất)
        MinecraftForge.EVENT_BUS.register(this);
    }

    // ========================================================================
    // QUẢN LÝ CHAKRA & HIỂN THỊ HUD
    // ========================================================================

    /**
     * Lấy lượng Chakra hiện tại của người chơi (mặc định đầy 100 khi mới vào).
     */
    public static int getChakra(Player player) {
        return PLAYER_CHAKRA.computeIfAbsent(player.getUUID(), id -> MAX_CHAKRA);
    }

    /**
     * Thiết lập lượng Chakra trong khoảng [0, MAX_CHAKRA].
     */
    public static void setChakra(Player player, int amount) {
        int clamped = Math.max(0, Math.min(MAX_CHAKRA, amount));
        PLAYER_CHAKRA.put(player.getUUID(), clamped);
    }

    /**
     * Tiêu hao Chakra khi thi triển nhẫn thuật. Trả về true nếu đủ Chakra.
     */
    public static boolean consumeChakra(Player player, int cost, String jutsuName) {
        // Trong chế độ Sáng tạo (Creative) không tốn Chakra
        if (player.isCreative()) {
            return true;
        }
        int current = getChakra(player);
        if (current < cost) {
            player.displayClientMessage(
                    Component.literal("§c[!] Không đủ Chakra để thi triển " + jutsuName + " (Cần " + cost + ", Hiện có " + current + ")"),
                    true
            );
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.7F, 1.0F);
            return false;
        }
        setChakra(player, current - cost);
        updateChakraHud(player);
        return true;
    }

    /**
     * Hiển thị thanh Chakra trực quan trên thanh Action Bar của người chơi.
     */
    public static void updateChakraHud(Player player) {
        int chakra = getChakra(player);
        int filledBars = chakra / 10;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            bar.append(i < filledBars ? "§b█" : "§8░");
        }

        String status = "";
        if (ACTIVE_SHARINGAN.contains(player.getUUID())) {
            status += " §c[Sharingan]";
        }
        Long kuramaUntil = KURAMA_END_TICK.get(player.getUUID());
        if (kuramaUntil != null && player.level().getGameTime() < kuramaUntil) {
            status += " §6[Cửu Vĩ]";
        }

        player.displayClientMessage(
                Component.literal("§b⚡ Chakra: " + bar + " §f" + chakra + "/" + MAX_CHAKRA + status),
                true
        );
    }

    /**
     * Kiểm tra xem người chơi có đang cầm vật phẩm thuộc mod Naruto hay không.
     */
    private static boolean isHoldingNarutoItem(Player player) {
        return isNarutoItem(player.getMainHandItem()) || isNarutoItem(player.getOffhandItem());
    }

    private static boolean isNarutoItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof RasenganItem
                || item instanceof ChidoriItem
                || item instanceof SharinganItem
                || item instanceof ShadowCloneScrollItem
                || item instanceof FireballJutsuItem
                || item instanceof FlyingRaijinKunaiItem
                || item instanceof KuramaCloakItem;
    }

    // ========================================================================
    // SỰ KIỆN TRONG GAME (TICK, SHARINGAN NÉ ĐÒN, PHÂN THÂN, LỆNH)
    // ========================================================================

    /**
     * Xử lý vòng lặp mỗi tick cho từng người chơi:
     * - Tụ Chakra khi ngồi (Shift) kèm hiệu ứng hạt xanh
     * - Hồi phục Chakra tự nhiên
     * - Duy trì hiệu ứng Sharingan và Áo choàng Cửu Vĩ
     */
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
            long gameTime = level.getGameTime();
            UUID uuid = player.getUUID();
            int chakra = getChakra(player);

            // 1. Tụ Chakra nhanh khi giữ Shift và đang cầm vật phẩm nhẫn thuật
            if (player.isShiftKeyDown() && isHoldingNarutoItem(player) && chakra < MAX_CHAKRA) {
                if (gameTime % CHARGE_REGEN_TICKS == 0) {
                    setChakra(player, chakra + 3);
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            player.getX(), player.getY() + 0.5, player.getZ(),
                            6, 0.45, 0.5, 0.45, 0.02);
                    if (gameTime % 20 == 0) {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.35F, 1.8F);
                    }
                    updateChakraHud(player);
                }
            } else if (gameTime % PASSIVE_REGEN_TICKS == 0 && chakra < MAX_CHAKRA) {
                // Hồi phục Chakra tự nhiên mỗi giây
                setChakra(player, chakra + 2);
            }

            // 2. Xử lý trạng thái Sharingan đang bật
            if (ACTIVE_SHARINGAN.contains(uuid)) {
                if (gameTime % 20 == 0) {
                    if (!player.isCreative()) {
                        int remaining = getChakra(player) - 2;
                        if (remaining <= 0) {
                            setChakra(player, 0);
                            ACTIVE_SHARINGAN.remove(uuid);
                            player.sendSystemMessage(Component.literal("§c[Sharingan] Đã tự tắt do cạn kiệt Chakra!"));
                        } else {
                            setChakra(player, remaining);
                        }
                    }
                    // Cấp hiệu ứng cường hóa thị giác & phản xạ của Sharingan
                    if (ACTIVE_SHARINGAN.contains(uuid)) {
                        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false));
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 1, false, false));
                        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, false, false));
                    }
                }
                if (gameTime % 6 == 0) {
                    level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                            player.getX(), player.getEyeY(), player.getZ(),
                            4, 0.35, 0.25, 0.35, 0.01);
                }
            }

            // 3. Xử lý hiệu ứng hào quang Áo Choàng Chakra Cửu Vĩ
            Long kuramaUntil = KURAMA_END_TICK.get(uuid);
            if (kuramaUntil != null) {
                if (gameTime >= kuramaUntil) {
                    KURAMA_END_TICK.remove(uuid);
                    player.sendSystemMessage(Component.literal("§6[Cửu Vĩ] §7Trạng thái Chakra Cửu Vĩ đã kết thúc."));
                } else if (gameTime % 3 == 0) {
                    level.sendParticles(ParticleTypes.FLAME,
                            player.getX(), player.getY() + 1.0, player.getZ(),
                            8, 0.45, 0.7, 0.45, 0.03);
                    level.sendParticles(ParticleTypes.LAVA,
                            player.getX(), player.getY() + 0.8, player.getZ(),
                            2, 0.3, 0.4, 0.3, 0.01);
                }
            }

            // 4. Cập nhật HUD Chakra định kỳ khi đang cầm nhẫn cụ hoặc bật trạng thái
            if (gameTime % 10 == 0 && (isHoldingNarutoItem(player) || ACTIVE_SHARINGAN.contains(uuid) || kuramaUntil != null)) {
                updateChakraHud(player);
            }
        } catch (Exception e) {
            // Đảm bảo ngoại lệ không làm gián đoạn vòng lặp tick của server
            System.err.println("[NarutoMod] Lỗi trong onPlayerTick: " + e.getMessage());
        }
    }

    /**
     * Phản xạ Sharingan: có cơ hội tự động né đòn tấn công và gây mù (Ảo thuật) lên kẻ địch.
     */
    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!ACTIVE_SHARINGAN.contains(player.getUUID())) {
            return;
        }

        try {
            if (RANDOM.nextDouble() < SHARINGAN_DODGE_CHANCE) {
                // Hủy sát thương (né đòn thành công)
                event.setCanceled(true);
                ServerLevel level = player.serverLevel();

                // Hiệu ứng khói Thế Thân / phản xạ Sharingan
                level.sendParticles(ParticleTypes.POOF,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        12, 0.4, 0.6, 0.4, 0.05);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.4F);

                // Phản Ảo Thuật (Genjutsu) làm mù & chậm kẻ tấn công trong 2.5 giây
                Entity attacker = event.getSource().getEntity();
                if (attacker instanceof LivingEntity livingAttacker) {
                    livingAttacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                    livingAttacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
                }

                player.displayClientMessage(Component.literal("§c✦ Sharingan đã nhìn thấu và né đòn!"), true);
            }
        } catch (Exception e) {
            System.err.println("[NarutoMod] Lỗi trong onLivingAttack: " + e.getMessage());
        }
    }

    /**
     * Dọn dẹp các Ảnh Phân Thân khi hết thời gian tồn tại (biến mất kèm làn khói trắng).
     */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SHADOW_CLONE_EXPIRE_TICK.isEmpty()) {
            return;
        }

        try {
            long currentTick = event.getServer().overworld().getGameTime();
            Iterator<Map.Entry<UUID, Long>> iterator = SHADOW_CLONE_EXPIRE_TICK.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<UUID, Long> entry = iterator.next();
                if (currentTick >= entry.getValue()) {
                    UUID cloneId = entry.getKey();
                    for (ServerLevel serverLevel : event.getServer().getAllLevels()) {
                        Entity clone = serverLevel.getEntity(cloneId);
                        if (clone != null) {
                            serverLevel.sendParticles(ParticleTypes.POOF,
                                    clone.getX(), clone.getY() + 0.8, clone.getZ(),
                                    20, 0.4, 0.5, 0.4, 0.05);
                            serverLevel.playSound(null, clone.getX(), clone.getY(), clone.getZ(),
                                    SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.6F, 1.5F);
                            clone.discard();
                            break;
                        }
                    }
                    iterator.remove();
                }
            }
        } catch (Exception e) {
            System.err.println("[NarutoMod] Lỗi khi dọn dẹp Ảnh Phân Thân: " + e.getMessage());
        }
    }

    /**
     * Giải phóng bộ nhớ khi người chơi thoát game.
     */
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        PLAYER_CHAKRA.remove(uuid);
        ACTIVE_SHARINGAN.remove(uuid);
        KURAMA_END_TICK.remove(uuid);
    }

    /**
     * Đăng ký lệnh "/naruto kit" và "/naruto chakra" để người chơi dễ dàng thử nghiệm.
     */
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("naruto")
                        .then(Commands.literal("kit").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getInventory().add(new ItemStack(RASENGAN.get()));
                            player.getInventory().add(new ItemStack(CHIDORI.get()));
                            player.getInventory().add(new ItemStack(SHARINGAN.get()));
                            player.getInventory().add(new ItemStack(SHADOW_CLONE_SCROLL.get()));
                            player.getInventory().add(new ItemStack(FIREBALL_SCROLL.get()));
                            player.getInventory().add(new ItemStack(FLYING_RAIJIN_KUNAI.get()));
                            player.getInventory().add(new ItemStack(KURAMA_CLOAK.get()));
                            setChakra(player, MAX_CHAKRA);
                            player.sendSystemMessage(Component.literal("§6[Naruto Mod] §aĐã nhận trọn bộ 7 Nhẫn Thuật & đầy 100 Chakra!"));
                            return 1;
                        }))
                        .then(Commands.literal("chakra").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            setChakra(player, MAX_CHAKRA);
                            updateChakraHud(player);
                            player.sendSystemMessage(Component.literal("§b[Naruto Mod] Đã hồi đầy 100/100 Chakra!"));
                            return 1;
                        }))
        );
    }

    // ========================================================================
    // 1. RASENGAN (LOA TOÀN HOÀN)
    // ========================================================================

    public static class RasenganItem extends Item {
        private static final int CHAKRA_COST = 35;

        public RasenganItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (!consumeChakra(player, CHAKRA_COST, "Rasengan")) {
                    return InteractionResultHolder.fail(stack);
                }

                // Lao vọt về phía trước theo hướng nhìn
                Vec3 look = player.getLookAngle().normalize();
                player.setDeltaMovement(look.x * 1.4, Math.max(0.2, look.y * 0.8), look.z * 1.4);
                player.hurtMarked = true;

                // Tạo hiệu ứng xoáy cầu Rasengan trước mặt
                Vec3 center = player.getEyePosition().add(look.scale(2.2));
                for (int i = 0; i < 36; i++) {
                    double angle = i * Math.PI / 6.0;
                    double radius = 0.85;
                    double px = center.x + Math.cos(angle) * radius;
                    double py = center.y + Math.sin(angle * 2) * 0.45;
                    double pz = center.z + Math.sin(angle) * radius;
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 1, 0, 0, 0, 0.02);
                    serverLevel.sendParticles(ParticleTypes.CLOUD, px, py, pz, 1, 0.05, 0.05, 0.05, 0.03);
                }

                // Gây sát thương diện rộng và đẩy lùi mạnh kẻ địch trong vùng xoáy
                AABB hitBox = new AABB(center.x - 2.8, center.y - 2.0, center.z - 2.8,
                        center.x + 2.8, center.y + 2.0, center.z + 2.8);
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox,
                        entity -> entity != player && entity.isAlive());

                for (LivingEntity target : targets) {
                    target.hurt(level.damageSources().playerAttack(player), 16.0F);
                    target.setDeltaMovement(look.x * 2.1, 0.65, look.z * 2.1);
                    target.hurtMarked = true;
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                            target.getX(), target.getY() + 1.0, target.getZ(),
                            2, 0.2, 0.2, 0.2, 0.0);
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.9F, 1.4F);
                player.sendSystemMessage(Component.literal("§b🌀 RASENGAN!"));
                player.getCooldowns().addCooldown(this, 60); // Hồi chiêu 3 giây
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§bLoa Toàn Hoàn - Nhẫn thuật cấp A"));
            tooltip.add(Component.literal("§7Chuột phải: Lao tới tung cầu xoáy gây 16 sát thương & đẩy lùi cực mạnh."));
            tooltip.add(Component.literal("§3Tiêu hao: 35 Chakra | Hồi chiêu: 3s"));
        }
    }

    // ========================================================================
    // 2. CHIDORI (THIÊN ĐIỂU)
    // ========================================================================

    public static class ChidoriItem extends Item {
        private static final int CHAKRA_COST = 40;

        public ChidoriItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (!consumeChakra(player, CHAKRA_COST, "Chidori")) {
                    return InteractionResultHolder.fail(stack);
                }

                Vec3 look = player.getLookAngle().normalize();
                // Lướt tốc độ ánh sáng
                player.setDeltaMovement(look.x * 2.2, Math.max(0.15, look.y * 0.6), look.z * 2.2);
                player.hurtMarked = true;

                // Dọc theo đường lướt 6 block, phóng tia sét và đâm xuyên mục tiêu
                Vec3 start = player.getEyePosition();
                for (double d = 1.0; d <= 6.0; d += 0.7) {
                    Vec3 point = start.add(look.scale(d));
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            point.x, point.y, point.z, 10, 0.35, 0.35, 0.35, 0.12);
                }

                Vec3 impactPos = start.add(look.scale(3.5));
                AABB hitBox = new AABB(impactPos.x - 3.0, impactPos.y - 2.0, impactPos.z - 3.0,
                        impactPos.x + 3.0, impactPos.y + 2.0, impactPos.z + 3.0);
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox,
                        entity -> entity != player && entity.isAlive());

                for (LivingEntity target : targets) {
                    target.hurt(level.damageSources().lightningBolt(), 19.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));

                    // Tạo tia sét trực quan không gây cháy công trình
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
                    if (bolt != null) {
                        bolt.moveTo(target.getX(), target.getY(), target.getZ());
                        bolt.setVisualOnly(true);
                        serverLevel.addFreshEntity(bolt);
                    }
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.3F);
                player.sendSystemMessage(Component.literal("§9⚡ CHIDORI!"));
                player.getCooldowns().addCooldown(this, 80); // Hồi chiêu 4 giây
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§9Thiên Điểu - Lôi Độn tốc độ cao"));
            tooltip.add(Component.literal("§7Chuột phải: Lướt nhanh, giáng sét gây 19 sát thương và làm tê liệt."));
            tooltip.add(Component.literal("§3Tiêu hao: 40 Chakra | Hồi chiêu: 4s"));
        }
    }

    // ========================================================================
    // 3. SHARINGAN (TẢ LUÂN NHÃN)
    // ========================================================================

    public static class SharinganItem extends Item {
        public SharinganItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide()) {
                UUID uuid = player.getUUID();
                if (ACTIVE_SHARINGAN.contains(uuid)) {
                    ACTIVE_SHARINGAN.remove(uuid);
                    player.sendSystemMessage(Component.literal("§7[Sharingan] Đã tắt Tả Luân Nhãn."));
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 0.6F);
                } else {
                    if (!consumeChakra(player, 10, "Sharingan")) {
                        return InteractionResultHolder.fail(stack);
                    }
                    ACTIVE_SHARINGAN.add(uuid);
                    player.sendSystemMessage(Component.literal("§c◉ SHARINGAN ĐÃ KÍCH HOẠT! (Tăng tốc, Sức mạnh, Nhìn đêm & 28% Né đòn)"));
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 0.5F, 1.8F);
                }
                updateChakraHud(player);
                player.getCooldowns().addCooldown(this, 20);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§cHuyết Kế Giới Hạn - Gia tộc Uchiha"));
            tooltip.add(Component.literal("§7Chuột phải: Bật/Tắt Sharingan. Tự động né đòn & phản Ảo thuật."));
            tooltip.add(Component.literal("§3Kích hoạt: 10 Chakra | Duy trì: 2 Chakra/giây"));
        }
    }

    // ========================================================================
    // 4. KAGE BUNSHIN NO JUTSU (ẢNH PHÂN THÂN CHI THUẬT)
    // ========================================================================

    public static class ShadowCloneScrollItem extends Item {
        private static final int CHAKRA_COST = 45;
        private static final long CLONE_DURATION_TICKS = 400L; // Tồn tại 20 giây

        public ShadowCloneScrollItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (!consumeChakra(player, CHAKRA_COST, "Ảnh Phân Thân")) {
                    return InteractionResultHolder.fail(stack);
                }

                long expireAt = serverLevel.getServer().overworld().getGameTime() + CLONE_DURATION_TICKS;

                // Triệu hồi 2 Ảnh Phân Thân trung thành chiến đấu hỗ trợ người chơi
                for (int i = -1; i <= 1; i += 2) {
                    Wolf clone = EntityType.WOLF.create(serverLevel);
                    if (clone != null) {
                        double spawnX = player.getX() + i * 1.6;
                        double spawnY = player.getY();
                        double spawnZ = player.getZ() + (i == -1 ? 1.2 : -1.2);

                        clone.moveTo(spawnX, spawnY, spawnZ, player.getYRot(), 0.0F);
                        clone.tame(player);
                        clone.setCustomName(Component.literal("§eẢnh Phân Thân (" + player.getName().getString() + ")"));
                        clone.setCustomNameVisible(true);

                        // Cường hóa sức mạnh cho phân thân
                        clone.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, (int) CLONE_DURATION_TICKS, 2));
                        clone.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, (int) CLONE_DURATION_TICKS, 1));
                        clone.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, (int) CLONE_DURATION_TICKS, 1));
                        clone.setHealth(clone.getMaxHealth());

                        serverLevel.addFreshEntity(clone);
                        SHADOW_CLONE_EXPIRE_TICK.put(clone.getUUID(), expireAt);

                        serverLevel.sendParticles(ParticleTypes.POOF,
                                spawnX, spawnY + 0.8, spawnZ, 22, 0.4, 0.6, 0.4, 0.05);
                    }
                }

                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5F, 1.8F);
                player.sendSystemMessage(Component.literal("§e☁ KAGE BUNSHIN NO JUTSU! (Triệu hồi 2 Ảnh Phân Thân)"));
                player.getCooldowns().addCooldown(this, 140); // Hồi chiêu 7 giây
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§eẢnh Phân Thân Chi Thuật - Nhẫn thuật cấm"));
            tooltip.add(Component.literal("§7Chuột phải: Triệu hồi 2 phân thân bảo vệ và tấn công mục tiêu trong 20s."));
            tooltip.add(Component.literal("§3Tiêu hao: 45 Chakra | Hồi chiêu: 7s"));
        }
    }

    // ========================================================================
    // 5. KATON: GOUKAKYUU NO JUTSU (HỎA ĐỘN: HÀO HỎA CẦU)
    // ========================================================================

    public static class FireballJutsuItem extends Item {
        private static final int CHAKRA_COST = 30;

        public FireballJutsuItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (!consumeChakra(player, CHAKRA_COST, "Hỏa Độn: Hào Hỏa Cầu")) {
                    return InteractionResultHolder.fail(stack);
                }

                Vec3 look = player.getLookAngle().normalize();
                LargeFireball fireball = new LargeFireball(level, player, look.x * 1.4, look.y * 1.4, look.z * 1.4, 2);
                fireball.setPos(
                        player.getX() + look.x * 1.6,
                        player.getEyeY() - 0.1 + look.y * 1.6,
                        player.getZ() + look.z * 1.6
                );
                level.addFreshEntity(fireball);

                // Vòng lửa bùng phát khi thổi Hỏa Độn
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        fireball.getX(), fireball.getY(), fireball.getZ(),
                        25, 0.5, 0.5, 0.5, 0.08);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F);

                player.sendSystemMessage(Component.literal("§6🔥 KATON: GOUKAKYUU NO JUTSU!"));
                player.getCooldowns().addCooldown(this, 50); // Hồi chiêu 2.5 giây
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§6Hỏa Độn: Hào Hỏa Cầu Chi Thuật"));
            tooltip.add(Component.literal("§7Chuột phải: Phóng quả cầu lửa khổng lồ thiêu rụi kẻ địch."));
            tooltip.add(Component.literal("§3Tiêu hao: 30 Chakra | Hồi chiêu: 2.5s"));
        }
    }

    // ========================================================================
    // 6. KUNAI PHI LÔI THẦN THUẬT (HIRAISHIN - MINATO)
    // ========================================================================

    public static class FlyingRaijinKunaiItem extends Item {
        private static final int THROW_COST = 8;
        private static final int TELEPORT_COST = 25;

        public FlyingRaijinKunaiItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (player.isShiftKeyDown()) {
                    // Shift + Chuột phải: Phi Lôi Thần Thuật - Dịch chuyển ngay sau lưng mục tiêu đang nhìn!
                    LivingEntity target = findTargetInSight(serverLevel, player, 24.0);
                    if (target == null) {
                        player.displayClientMessage(Component.literal("§e[Phi Lôi Thần] Không tìm thấy mục tiêu trong tầm nhìn (24 block)!"), true);
                        return InteractionResultHolder.fail(stack);
                    }
                    if (!consumeChakra(player, TELEPORT_COST, "Phi Lôi Thần Thuật")) {
                        return InteractionResultHolder.fail(stack);
                    }

                    // Hiệu ứng tia chớp vàng tại vị trí cũ
                    serverLevel.sendParticles(ParticleTypes.FLAME,
                            player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.3, 0.6, 0.3, 0.06);

                    // Tính toán vị trí ngay sau lưng mục tiêu
                    Vec3 targetLook = target.getLookAngle().normalize();
                    double destX = target.getX() - targetLook.x * 1.8;
                    double destY = target.getY();
                    double destZ = target.getZ() - targetLook.z * 1.8;

                    player.teleportTo(destX, destY, destZ);
                    target.hurt(level.damageSources().playerAttack(player), 12.0F);

                    // Hiệu ứng tia chớp vàng tại vị trí mới
                    serverLevel.sendParticles(ParticleTypes.CRIT,
                            target.getX(), target.getY() + 1.0, target.getZ(), 20, 0.4, 0.5, 0.4, 0.1);
                    level.playSound(null, destX, destY, destZ,
                            SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.6F);

                    player.sendSystemMessage(Component.literal("§e⚡ PHI LÔI THẦN THUẬT!"));
                    player.getCooldowns().addCooldown(this, 40);
                } else {
                    // Chuột phải thường: Phóng Kunai tốc độ cực cao
                    if (!consumeChakra(player, THROW_COST, "Phóng Kunai")) {
                        return InteractionResultHolder.fail(stack);
                    }
                    Arrow kunai = new Arrow(level, player);
                    kunai.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.8F, 0.3F);
                    kunai.setBaseDamage(8.0);
                    kunai.setCritArrow(true);
                    kunai.pickup = AbstractArrow.Pickup.DISALLOWED;
                    level.addFreshEntity(kunai);

                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.9F, 1.6F);
                    player.getCooldowns().addCooldown(this, 10);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        /**
         * Tìm thực thể sống gần tia nhìn của người chơi nhất trong bán kính cho trước.
         */
        @Nullable
        private static LivingEntity findTargetInSight(ServerLevel level, Player player, double maxDistance) {
            Vec3 eyePos = player.getEyePosition();
            Vec3 look = player.getLookAngle().normalize();
            AABB searchArea = player.getBoundingBox().expandTowards(look.scale(maxDistance)).inflate(2.0);

            LivingEntity closest = null;
            double bestDistance = maxDistance;

            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, searchArea,
                    e -> e != player && e.isAlive())) {
                Vec3 toEntity = entity.getEyePosition().subtract(eyePos);
                double dist = toEntity.length();
                if (dist > maxDistance) {
                    continue;
                }
                double alignment = look.dot(toEntity.normalize());
                if (alignment > 0.94 && dist < bestDistance) {
                    bestDistance = dist;
                    closest = entity;
                }
            }
            return closest;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§eKunai Tia Chớp Vàng - Hokage Đệ Tứ"));
            tooltip.add(Component.literal("§7Chuột phải: Phóng Kunai sắc bén (8 Chakra)."));
            tooltip.add(Component.literal("§7Shift + Chuột phải: Dịch chuyển sau lưng mục tiêu & chém chí mạng (25 Chakra)."));
        }
    }

    // ========================================================================
    // 7. KURAMA CHAKRA MODE (ÁO CHOÀNG CHAKRA CỬU VĨ)
    // ========================================================================

    public static class KuramaCloakItem extends Item {
        private static final int CHAKRA_COST = 60;
        private static final int DURATION_TICKS = 300; // 15 giây

        public KuramaCloakItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                if (!consumeChakra(player, CHAKRA_COST, "Trạng Thái Cửu Vĩ")) {
                    return InteractionResultHolder.fail(stack);
                }

                KURAMA_END_TICK.put(player.getUUID(), serverLevel.getGameTime() + DURATION_TICKS);

                // Cấp toàn diện sức mạnh Jinchuuriki Cửu Vĩ trong 15 giây
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURATION_TICKS, 2));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURATION_TICKS, 2));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION_TICKS, 2));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, DURATION_TICKS, 0));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, DURATION_TICKS, 2));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, DURATION_TICKS, 3));

                // Vụ nổ Chakra vàng đẩy văng kẻ địch xung quanh
                AABB auraBox = player.getBoundingBox().inflate(4.5);
                for (LivingEntity enemy : serverLevel.getEntitiesOfClass(LivingEntity.class, auraBox,
                        e -> e != player && e.isAlive())) {
                    Vec3 push = enemy.position().subtract(player.position()).normalize();
                    enemy.setDeltaMovement(push.x * 1.8, 0.7, push.z * 1.8);
                    enemy.hurtMarked = true;
                    enemy.hurt(level.damageSources().onFire(), 8.0F);
                    enemy.setSecondsOnFire(4);
                }

                serverLevel.sendParticles(ParticleTypes.FLAME,
                        player.getX(), player.getY() + 1.0, player.getZ(), 60, 1.2, 1.0, 1.2, 0.15);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.0F, 1.1F);

                player.sendSystemMessage(Component.literal("§6🦊 KÍCH HOẠT ÁO CHOÀNG CHAKRA CỬU VĨ! (15 giây)"));
                player.getCooldowns().addCooldown(this, 400); // Hồi chiêu 20 giây
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.literal("§6Chế Độ Chakra Cửu Vĩ - Jinchuuriki"));
            tooltip.add(Component.literal("§7Chuột phải: Bùng nổ khí thế, nhận siêu tốc độ, hồi máu, kháng lửa & giáp ảo 15s."));
            tooltip.add(Component.literal("§3Tiêu hao: 60 Chakra | Hồi chiêu: 20s"));
        }
    }
}
