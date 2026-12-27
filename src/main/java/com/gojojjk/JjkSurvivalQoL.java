package com.gojojjk;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jujutsu Sorcerer survival passives, Vein Miner, Tree Capitator, Auto-Smelt,
 * Cursed Magnet, Supply Drops & anti-grind QoL (all toggleable in [K] Menu).
 */
@Mod.EventBusSubscriber(modid = GojoJJKMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class JjkSurvivalQoL {

    public static final Set<UUID> VEIN_DISABLED = ConcurrentHashMap.newKeySet();
    public static final Set<UUID> SMELT_DISABLED = ConcurrentHashMap.newKeySet();
    public static final Set<UUID> MAGNET_DISABLED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> MINING_BUSY = ConcurrentHashMap.newKeySet();
    private static final Random RNG = new Random();

    private static final int MAX_ORE_VEIN = 48;
    private static final int MAX_TREE_LOGS = 64;

    public static void tickPlayer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        long time = level.getGameTime();
        UUID uuid = player.getUUID();
        int grade = GojoJJKMod.getSorcererGrade(player);
        int ce = GojoJJKMod.getCE(player);

        // 1. Always-on Jujutsu Sorcerer Passives (every 40 ticks)
        if (time % 40 == 0) {
            int hasteAmp = grade >= 3 ? 1 : 0;
            int jumpAmp = grade >= 3 ? 1 : 0;
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, hasteAmp, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, jumpAmp, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false));

            if (grade >= 3) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, true, false));
                if (ce >= 80) {
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 120, 0, true, false));
                }
                // Cursed Satiety: spend tiny CE instead of stopping to eat every minute
                if (player.getFoodData().getFoodLevel() < 18 && ce >= 120) {
                    player.getFoodData().setFoodLevel(Math.min(20, player.getFoodData().getFoodLevel() + 1));
                    player.getFoodData().setSaturation(Math.min(20.0F, player.getFoodData().getSaturationLevel() + 1.5F));
                }
            }
            if (grade >= 5) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, true, false));
            }
            if (GojoJJKMod.isTojiForm(player)) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false));
            }
        }

        // Cursed Energy fall cushion at Grade 5+
        if (grade >= 5 && player.fallDistance > 4.0F && ce >= 20 && player.getDeltaMovement().y < -0.5) {
            if (player.onGround() || !level.getBlockState(player.blockPosition().below(2)).isAir()) {
                player.fallDistance = 0.0F;
                GojoJJKMod.setCE(player, Math.max(0, ce - 10));
                GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_RING, player.position().add(0, 0.2, 0),
                        Vec3.ZERO, 0.4F, 2.8F, 0x2CE8FF, 0xFFFFFF, 10);
            }
        }

        // 2. Cursed Magnet (every 8 ticks)
        if (time % 8 == 0 && !MAGNET_DISABLED.contains(uuid)) {
            AABB area = player.getBoundingBox().inflate(7.5);
            Vec3 target = player.position().add(0, 0.9, 0);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && !e.hasPickUpDelay())) {
                Vec3 dir = target.subtract(item.position());
                if (dir.lengthSqr() > 0.25) {
                    item.setDeltaMovement(dir.normalize().scale(0.55));
                    item.hurtMarked = true;
                }
            }
            for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, area, ExperienceOrb::isAlive)) {
                Vec3 dir = target.subtract(orb.position());
                if (dir.lengthSqr() > 0.25) {
                    orb.setDeltaMovement(dir.normalize().scale(0.60));
                    orb.hurtMarked = true;
                }
            }
        }

        // 3. Periodic Cursed Supply Drop in Overworld Survival (~every 3 minutes)
        if (time % 3600 == 1800 && level == player.server.overworld()
                && player.getX() < 2200 && !player.isCreative()) {
            spawnSupplyDrop(player, false);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        UUID uuid = player.getUUID();
        // Hold Shift to mine a single block normally
        if (player.isShiftKeyDown() || VEIN_DISABLED.contains(uuid) || MINING_BUSY.contains(uuid)) {
            return;
        }

        BlockState originState = event.getState();
        BlockPos originPos = event.getPos();
        if (originState.getBlock() instanceof CropBlock crop && crop.isMaxAge(originState)) {
            event.setCanceled(true);
            ItemStack tool = player.getMainHandItem();
            if (!player.isCreative()) {
                for (ItemStack drop : Block.getDrops(originState, level, originPos, null, player, tool)) {
                    giveOrDrop(player, drop);
                }
            }
            level.setBlock(originPos, crop.getStateForAge(0), Block.UPDATE_ALL);
            GojoJJKMod.addSurvivalMasteryXp(player, 2);
            level.playSound(null, originPos.getX(), originPos.getY(), originPos.getZ(),
                    SoundEvents.CROP_BREAK, SoundSource.PLAYERS, 0.85F, 1.15F);
            player.displayClientMessage(Component.literal("§a🌾 Thu hoạch & tự gieo lại! §e(+2 XP)"), true);
            return;
        }
        boolean isOre = isOreBlock(originState);
        boolean isLog = !isOre && originState.is(BlockTags.LOGS);
        if (!isOre && !isLog) {
            return;
        }

        Block targetBlock = originState.getBlock();
        int maxCount = isOre ? MAX_ORE_VEIN : MAX_TREE_LOGS;
        List<BlockPos> cluster = findConnected(level, originPos, targetBlock, maxCount);
        boolean smelt = isOre && !SMELT_DISABLED.contains(uuid);
        // If only 1 ore and auto-smelt is disabled, let vanilla handle it with zero overhead
        if (cluster.size() <= 1 && !smelt) {
            return;
        }

        MINING_BUSY.add(uuid);
        try {
            event.setCanceled(true);
            ItemStack tool = player.getMainHandItem();
            boolean creative = player.isCreative();
            int broken = 0;
            int totalXp = 0;
            int toolDamageCount = 0;

            for (BlockPos p : cluster) {
                BlockState st = level.getBlockState(p);
                if (st.getBlock() != targetBlock) continue;
                BlockEntity be = level.getBlockEntity(p);
                List<ItemStack> drops = Block.getDrops(st, level, p, be, player, tool);
                if (!creative) {
                    for (ItemStack raw : drops) {
                        ItemStack out = smelt ? autoSmelt(raw) : raw;
                        giveOrDrop(player, out);
                        if (isOre && GojoJJKMod.getSorcererGrade(player) >= 4 && RNG.nextFloat() < 0.50F) {
                            giveOrDrop(player, out.copy());
                        }
                    }
                    if (isOre) {
                        totalXp += Math.max(1, st.getExpDrop(level, level.getRandom(), p, 0, 0));
                    }
                }
                level.removeBlock(p, false);
                broken++;
                if (!creative && tool.isDamageableItem() && broken % (isOre ? 3 : 4) == 0) {
                    toolDamageCount++;
                }
            }

            if (broken <= 0) return;

            if (!creative && toolDamageCount > 0 && tool.isDamageableItem()) {
                int remain = tool.getMaxDamage() - tool.getDamageValue();
                int safeDmg = Math.max(0, Math.min(toolDamageCount, remain - 2));
                if (safeDmg > 0) {
                    tool.hurtAndBreak(safeDmg, player, pl -> pl.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                }
            }

            if (totalXp > 0) {
                player.giveExperiencePoints(totalXp);
            }

            if (isOre) {
                int masteryXp = broken * 3;
                GojoJJKMod.addSurvivalMasteryXp(player, masteryXp);
                if (RNG.nextFloat() < 0.25F) {
                    int bonusShards = 1 + RNG.nextInt(2);
                    giveOrDrop(player, new ItemStack(GojoJJKMod.REG_CURSED_SHARD.get(), bonusShards));
                }
                GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_RING, Vec3.atCenterOf(originPos),
                        Vec3.ZERO, 0.4F, Math.min(6.0F, 1.5F + broken * 0.22F),
                        smelt ? 0xFF9922 : 0x2CE8FF, 0xFFFFFF, 14);
                level.playSound(null, originPos.getX(), originPos.getY(), originPos.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.35F);
                player.displayClientMessage(Component.literal(
                        "§b⛏ Đào Chuỗi" + (smelt ? " §6(+Tự Nung)" : "") + ": §e" + broken + " quặng §a(+" + masteryXp + " XP Chú Thuật)"), true);
            } else {
                GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_RING, Vec3.atCenterOf(originPos),
                        Vec3.ZERO, 0.4F, 4.2F, 0x34D399, 0xFFFFFF, 12);
                level.playSound(null, originPos.getX(), originPos.getY(), originPos.getZ(),
                        SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.0F, 1.1F);
                player.displayClientMessage(Component.literal("§a🪓 Đốn Cây: §e" + broken + " khối gỗ"), true);
            }
        } finally {
            MINING_BUSY.remove(uuid);
        }
    }

    private static boolean isOreBlock(BlockState state) {
        return state.is(Tags.Blocks.ORES) || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static List<BlockPos> findConnected(ServerLevel level, BlockPos start, Block targetBlock, int maxCount) {
        List<BlockPos> result = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty() && result.size() < maxCount) {
            BlockPos cur = queue.poll();
            result.add(cur);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos next = cur.offset(dx, dy, dz);
                        if (level.isInWorldBounds(next) && !visited.contains(next) && level.getBlockState(next).getBlock() == targetBlock) {
                            visited.add(next);
                            queue.add(next);
                            if (visited.size() >= maxCount) break;
                        }
                    }
                    if (visited.size() >= maxCount) break;
                }
                if (visited.size() >= maxCount) break;
            }
        }
        return result;
    }

    private static ItemStack autoSmelt(ItemStack stack) {
        Item item = stack.getItem();
        Item out = null;
        if (item == Items.RAW_IRON) out = Items.IRON_INGOT;
        else if (item == Items.RAW_GOLD) out = Items.GOLD_INGOT;
        else if (item == Items.RAW_COPPER) out = Items.COPPER_INGOT;
        else if (item == Items.ANCIENT_DEBRIS.asItem()) out = Items.NETHERITE_SCRAP;
        return out == null ? stack : new ItemStack(out, stack.getCount());
    }

    private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    public static void toggleKeepInventory(ServerPlayer player) {
        GameRules.BooleanValue rule = player.server.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY);
        boolean next = !rule.get();
        rule.set(next, player.server);
        player.sendSystemMessage(Component.literal("§b[Sinh Tồn] §fGiữ đồ khi chết (keepInventory): " + (next ? "§aBẬT" : "§cTẮT")));
    }

    public static void repairHeldAndArmor(ServerPlayer player) {
        int ce = GojoJJKMod.getCE(player);
        if (!player.isCreative() && ce < 50) {
            player.displayClientMessage(Component.literal("§cCần ít nhất 50 CE để Sửa Đồ & Hồi No!"), true);
            return;
        }
        if (!player.isCreative()) {
            GojoJJKMod.setCE(player, ce - 50);
        }
        repairStack(player.getMainHandItem());
        for (ItemStack armor : player.getArmorSlots()) {
            repairStack(armor);
        }
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(16.0F);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.85F, 1.35F);
        GojoJJKMod.sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_RING, player.position().add(0, 1.0, 0),
                Vec3.ZERO, 0.4F, 3.6F, 0xFFD84D, 0xFFFFFF, 14);
        player.displayClientMessage(Component.literal("§a✦ Đã sửa 50% độ bền trang bị & hồi đầy thanh đói (-50 CE)!"), true);
    }

    private static void repairStack(ItemStack stack) {
        if (!stack.isEmpty() && stack.isDamageableItem() && stack.getDamageValue() > 0) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - Math.max(1, stack.getMaxDamage() / 2)));
        }
    }

    public static void spawnSupplyDrop(ServerPlayer player, boolean forced) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();
        double dist = forced ? 8.0 : 24.0;
        int sx = (int) Math.floor(player.getX() + look.x * dist);
        int sz = (int) Math.floor(player.getZ() + look.z * dist);
        int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (sy < level.getMinBuildHeight() + 5) return;

        BlockPos pos = new BlockPos(sx, sy, sz);
        level.setBlock(pos.below(), Blocks.GLOWSTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(pos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(GojoJJKMod.REG_CURSED_SHARD.get(), 5 + RNG.nextInt(6)));
            chest.setItem(1, new ItemStack(Items.DIAMOND, 2 + RNG.nextInt(3)));
            chest.setItem(2, new ItemStack(Items.GOLDEN_APPLE, 2));
            if (RNG.nextFloat() < 0.50F) {
                chest.setItem(3, new ItemStack(GojoJJKMod.REG_SUKUNA_FINGER.get(), 1));
            }
            if (RNG.nextFloat() < 0.25F) {
                Item[] weapons = {
                        GojoJJKMod.REG_PLAYFUL_CLOUD.get(),
                        GojoJJKMod.REG_SPLIT_SOUL_KATANA.get(),
                        GojoJJKMod.REG_DRAGON_BONE.get(),
                        GojoJJKMod.REG_KAMUTOKE.get()
                };
                chest.setItem(4, new ItemStack(weapons[RNG.nextInt(weapons.length)], 1));
            }
        }
        GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_PILLAR, new Vec3(sx + 0.5, sy, sz + 0.5),
                Vec3.ZERO, 1.2F, 2.2F, 0xFFD84D, 0xFFFFFF, 160);
        level.playSound(null, sx, sy, sz, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.1F, 1.4F);
        player.sendSystemMessage(Component.literal(String.format(
                "§6§l✦ [Hòm Tiếp Tế] §eVừa rơi xuống tại §f(%d, %d, %d)§e! (Cột sáng vàng)", sx, sy, sz)));
    }

    public static void scanNearbyOres(ServerPlayer player) {
        int ce = GojoJJKMod.getCE(player);
        if (!player.isCreative() && ce < 20) {
            player.displayClientMessage(Component.literal("§cCần 20 CE để dùng Tầm Quặng Lục Nhãn!"), true);
            return;
        }
        if (!player.isCreative()) GojoJJKMod.setCE(player, ce - 20);

        ServerLevel lvl = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int found = 0;
        int radius = 20;
        for (int dx = -radius; dx <= radius && found < 12; dx++) {
            for (int dy = -12; dy <= 12 && found < 12; dy++) {
                for (int dz = -radius; dz <= radius && found < 12; dz++) {
                    BlockPos p = origin.offset(dx, dy, dz);
                    if (!lvl.isInWorldBounds(p)) continue;
                    Block b = lvl.getBlockState(p).getBlock();
                    int col = 0;
                    if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) col = 0x2CE8FF;
                    else if (b == Blocks.ANCIENT_DEBRIS) col = 0xFF385C;
                    else if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) col = 0x34D399;
                    else if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE) col = 0xFFD84D;
                    if (col != 0) {
                        GojoJJKMod.sendVfx(lvl, GojoVfxRenderer.VFX_ORE_PING,
                                Vec3.atCenterOf(p), Vec3.ZERO, 0.5F, 0.5F, col, 0xFFFFFF, 140);
                        found++;
                    }
                }
            }
        }
        lvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.65F);
        player.displayClientMessage(Component.literal(found > 0
                ? "§b👁 Lục Nhãn phát hiện §e" + found + " §bquặng quý xuyên tường (7s)!"
                : "§7Không thấy quặng quý trong bán kính 20 block."), true);
    }

    public static void castDayAndClearWeather(ServerPlayer player) {
        int ce = GojoJJKMod.getCE(player);
        if (!player.isCreative() && ce < 30) {
            player.displayClientMessage(Component.literal("§cCần 30 CE để đổi Trời Sáng & Quang Đãng!"), true);
            return;
        }
        if (!player.isCreative()) GojoJJKMod.setCE(player, ce - 30);
        ServerLevel ow = player.server.overworld();
        ow.setDayTime(1000L);
        ow.setWeatherParameters(6000, 0, false, false);
        ow.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.7F);
        player.displayClientMessage(Component.literal("§e☀ Chú Thuật Thời Tiết: §fĐã chuyển Bình Minh & tạnh mưa!"), true);
    }

    public static void saveWaypoint(ServerPlayer player, int slot) {
        String key = (slot == 2) ? "jjk_wp2_" : "jjk_wp1_";
        var d = GojoJJKMod.getSurvivalData(player);
        d.putDouble(key + "x", player.getX());
        d.putDouble(key + "y", player.getY());
        d.putDouble(key + "z", player.getZ());
        d.putBoolean(key + "set", true);
        player.displayClientMessage(Component.literal("§a✦ Đã lưu Điểm Dịch Chuyển #" + (slot == 2 ? 2 : 1) + "!"), true);
    }

    public static void warpWaypoint(ServerPlayer player, int slot) {
        String key = (slot == 2) ? "jjk_wp2_" : "jjk_wp1_";
        var d = GojoJJKMod.getSurvivalData(player);
        if (!d.getBoolean(key + "set")) {
            player.displayClientMessage(Component.literal("§eChưa lưu Điểm #" + (slot == 2 ? 2 : 1) + "! Hãy bấm Lưu trước."), true);
            return;
        }
        player.teleportTo(player.server.overworld(),
                d.getDouble(key + "x"), d.getDouble(key + "y") + 0.2, d.getDouble(key + "z"),
                player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.25F);
        player.displayClientMessage(Component.literal("§b✦ Đã dịch chuyển về Điểm #" + (slot == 2 ? 2 : 1) + "!"), true);
    }

    private static int countShards(ServerPlayer player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(GojoJJKMod.REG_CURSED_SHARD.get())) total += st.getCount();
        }
        return total;
    }

    private static void consumeShards(ServerPlayer player, int need) {
        int left = need;
        for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(GojoJJKMod.REG_CURSED_SHARD.get())) {
                int take = Math.min(left, st.getCount());
                st.shrink(take);
                left -= take;
            }
        }
    }

    public static void quickForge(ServerPlayer player, int idx) {
        int[] costs = {4, 5, 5, 6, 6, 6, 10, 10, 6, 2};
        if (idx < 0 || idx >= costs.length) return;
        int cost = costs[idx];
        if (!player.isCreative() && countShards(player) < cost) {
            player.displayClientMessage(Component.literal("§cCần §d" + cost + " Mảnh Chú Lực §c(Hiện có: " + countShards(player) + ")!"), true);
            return;
        }
        if (!player.isCreative()) consumeShards(player, cost);
        switch (idx) {
            case 0 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_PLAYFUL_CLOUD.get()));
            case 1 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_SPLIT_SOUL_KATANA.get()));
            case 2 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_DRAGON_BONE.get()));
            case 3 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_KAMUTOKE.get()));
            case 4 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_EXECUTIONER_SWORD.get()));
            case 5 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_INVERTED_SPEAR.get()));
            case 6 -> {
                giveOrDrop(player, GojoJJKMod.createGojoBlindfold());
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_GOJO_CHEST.get()));
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_GOJO_LEGS.get()));
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_GOJO_BOOTS.get()));
            }
            case 7 -> {
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_SUKUNA_CROWN.get()));
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_SUKUNA_ROBE.get()));
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_SUKUNA_HAKAMA.get()));
                giveOrDrop(player, new ItemStack(GojoJJKMod.REG_SUKUNA_SANDALS.get()));
            }
            case 8 -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_RIKA_RING.get()));
            default -> giveOrDrop(player, new ItemStack(GojoJJKMod.REG_CURSED_ELIXIR.get(), 2));
        }
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.25F);
        GojoJJKMod.sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_RING, player.position().add(0, 1.0, 0),
                Vec3.ZERO, 0.5F, 4.2F, 0xFFD84D, 0xFFFFFF, 16);
        player.displayClientMessage(Component.literal("§a✦ Rèn nhanh thành công (-" + (player.isCreative() ? 0 : cost) + " Mảnh Chú Lực)!"), true);
    }

    // ========================================================================
    // CÂY KỸ NĂNG VĨNH VIỄN (4 NHÁNH, TỐI ĐA LV 5) & TRIỆU HỒI ĐỒNG MINH SOLO
    // ========================================================================

    public static int getUpgradeLevel(net.minecraft.world.entity.player.Player player, int branch) {
        if (branch < 0 || branch > 3) return 0;
        return Math.max(0, Math.min(5, GojoJJKMod.getSurvivalData(player).getInt("jjk_upg_" + branch)));
    }

    public static int packUpgradeMask(net.minecraft.world.entity.player.Player player) {
        return getUpgradeLevel(player, 0)
                | (getUpgradeLevel(player, 1) << 4)
                | (getUpgradeLevel(player, 2) << 8)
                | (getUpgradeLevel(player, 3) << 12);
    }

    public static void applyHealthUpgrade(ServerPlayer player) {
        int lv = getUpgradeLevel(player, 3);
        var attr = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (attr != null) {
            double targetMax = 20.0 + lv * 4.0;
            attr.setBaseValue(targetMax);
            if (player.getHealth() > targetMax) {
                player.setHealth((float) targetMax);
            }
        }
    }

    public static void upgradeSkillTree(ServerPlayer player, int branch) {
        if (branch < 0 || branch > 3) return;
        int cur = getUpgradeLevel(player, branch);
        if (cur >= 5) {
            player.displayClientMessage(Component.literal("§eNhánh này đã đạt cấp tối đa (Lv 5/5)!"), true);
            return;
        }
        int cost = 2 + cur * 2;
        if (!player.isCreative() && countShards(player) < cost) {
            player.displayClientMessage(Component.literal("§cCần §d" + cost + " Mảnh Chú Lực §cđể nâng cấp!"), true);
            return;
        }
        if (!player.isCreative()) consumeShards(player, cost);
        int next = cur + 1;
        GojoJJKMod.getSurvivalData(player).putInt("jjk_upg_" + branch, next);
        if (branch == 3) {
            applyHealthUpgrade(player);
            player.heal(4.0F);
        } else if (branch == 0) {
            GojoJJKMod.setCE(player, GojoJJKMod.getCE(player) + 80);
        }
        String[] names = {"Max CE (+80)", "Sát Thương (+12%)", "Hồi Chiêu (-10%)", "Máu Tối Đa (+4 HP)"};
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.25F);
        GojoJJKMod.sendVfx(player.serverLevel(), GojoVfxRenderer.VFX_RING, player.position().add(0, 0.3, 0),
                Vec3.ZERO, 0.5F, 5.0F, 0xFFD84D, 0x2CE8FF, 18);
        player.displayClientMessage(Component.literal("§6§l✦ NÂNG CẤP! §f" + names[branch] + " → §aLv " + next + "/5!"), true);
    }

    private static final java.util.Map<UUID, List<UUID>> PLAYER_ALLIES = new ConcurrentHashMap<>();

    public static void summonAlly(ServerPlayer player, String rawCharId) {
        ServerLevel level = player.serverLevel();
        String charId = switch (rawCharId == null ? "" : rawCharId.toLowerCase()) {
            case "yuta" -> "yuta";
            case "maki" -> "maki";
            case "mahoraga" -> "mahoraga";
            case "toji" -> "toji";
            default -> "gojo";
        };
        if (!player.isCreative() && GojoJJKMod.getCE(player) < 80) {
            player.displayClientMessage(Component.literal("§cCần 80 CE để triệu hồi Đồng Minh!"), true);
            return;
        }
        if (!player.isCreative()) {
            GojoJJKMod.setCE(player, GojoJJKMod.getCE(player) - 80);
        }
        List<UUID> list = PLAYER_ALLIES.computeIfAbsent(player.getUUID(), k -> new ArrayList<>());
        list.removeIf(id -> {
            var e = level.getEntity(id);
            return e == null || !e.isAlive();
        });
        while (list.size() >= 2) {
            UUID oldId = list.remove(0);
            var oldEnt = level.getEntity(oldId);
            if (oldEnt != null) oldEnt.discard();
        }

        JjkEntities.JjkCharacterEntity ally = JjkEntities.JJK_CHARACTER.get().create(level);
        if (ally == null) return;
        ally.setCharId(charId);
        ally.setAlly(true);
        ally.setOwner(player.getUUID(), level.getGameTime() + 3600L);
        ally.setVisualScale("mahoraga".equals(charId) ? 1.38F : 1.04F);
        String label = switch (charId) {
            case "yuta" -> "§a[Đồng Minh] §dYUTA OKKOTSU";
            case "maki" -> "§a[Đồng Minh] §2MAKI ZENIN";
            case "mahoraga" -> "§a[Đồng Minh] §6MAHORAGA";
            case "toji" -> "§a[Đồng Minh] §2TOJI FUSHIGURO";
            default -> "§a[Đồng Minh] §bSATORU GOJO";
        };
        ally.setCustomName(Component.literal(label));
        ally.setCustomNameVisible(true);
        double maxHp = "mahoraga".equals(charId) ? 260.0 : ("gojo".equals(charId) ? 240.0 : ("toji".equals(charId) ? 230.0 : 200.0));
        double atk = "toji".equals(charId) ? 17.0 : ("mahoraga".equals(charId) ? 16.0 : 14.0);
        var hpAttr = ally.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(maxHp);
        var atkAttr = ally.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) atkAttr.setBaseValue(atk);
        ally.setHealth((float) maxHp);
        ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3600, 1, false, false));
        ally.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0, false, false));
        switch (charId) {
            case "yuta" -> {
                ally.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GojoJJKMod.REG_SPLIT_SOUL_KATANA.get()));
                ally.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(GojoJJKMod.REG_RIKA_RING.get()));
            }
            case "maki" -> ally.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GojoJJKMod.REG_DRAGON_BONE.get()));
            case "mahoraga" -> {
                ally.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GojoJJKMod.REG_EXECUTIONER_SWORD.get()));
                ally.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(GojoJJKMod.REG_MAHORAGA_WHEEL.get()));
            }
            case "toji" -> {
                ally.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GojoJJKMod.REG_INVERTED_SPEAR.get()));
                ally.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(GojoJJKMod.REG_PLAYFUL_CLOUD.get()));
            }
            default -> ally.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(GojoJJKMod.REG_INVERTED_SPEAR.get()));
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) ally.setDropChance(slot, 0.0F);
        ally.moveTo(player.getX() + 2.0, player.getY() + 0.1, player.getZ() + 2.0, player.getYRot(), 0.0F);
        level.addFreshEntity(ally);
        list.add(ally.getUUID());
        int col = "toji".equals(charId) ? 0x34D399 : ("yuta".equals(charId) ? 0xF472B6 : ("maki".equals(charId) ? 0x22C55E : ("mahoraga".equals(charId) ? 0xFFD84D : 0x2CE8FF)));
        GojoJJKMod.sendVfx(level, GojoVfxRenderer.VFX_RING, ally.position().add(0, 0.25, 0), Vec3.ZERO, 0.6F, 5.2F, col, 0xFFFFFF, 18);
        level.playSound(null, ally.getX(), ally.getY(), ally.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.3F);
        player.displayClientMessage(Component.literal("§a✦ Đã triệu hồi " + label + " §7(Tối đa 2 đồng minh, tồn tại 3 phút)!"), true);
    }
}
