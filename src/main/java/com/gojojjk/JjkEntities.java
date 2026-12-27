package com.gojojjk;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Real custom humanoid JJK character entity replacing vanilla zombies/skeletons.
 */
@Mod.EventBusSubscriber(modid = GojoJJKMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class JjkEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GojoJJKMod.MODID);

    public static final RegistryObject<EntityType<JjkCharacterEntity>> JJK_CHARACTER =
            ENTITIES.register("jjk_character", () -> EntityType.Builder
                    .of(JjkCharacterEntity::new, MobCategory.MONSTER)
                    .sized(0.65F, 1.95F)
                    .clientTrackingRange(10)
                    .build("jjk_character"));

    @SubscribeEvent
    public static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(JJK_CHARACTER.get(), JjkCharacterEntity.createAttributes().build());
    }

    public static class JjkCharacterEntity extends Monster {
        private static final EntityDataAccessor<String> DATA_CHAR_ID =
                SynchedEntityData.defineId(JjkCharacterEntity.class, EntityDataSerializers.STRING);
        private static final EntityDataAccessor<Float> DATA_SCALE =
                SynchedEntityData.defineId(JjkCharacterEntity.class, EntityDataSerializers.FLOAT);

        public JjkCharacterEntity(EntityType<? extends Monster> type, Level level) {
            super(type, level);
            this.xpReward = 15;
        }

        public static AttributeSupplier.Builder createAttributes() {
            return Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 80.0D)
                    .add(Attributes.MOVEMENT_SPEED, 0.30D)
                    .add(Attributes.ATTACK_DAMAGE, 8.0D)
                    .add(Attributes.FOLLOW_RANGE, 40.0D)
                    .add(Attributes.ARMOR, 4.0D);
        }

        @Override
        protected void defineSynchedData() {
            super.defineSynchedData();
            this.entityData.define(DATA_CHAR_ID, "sukuna");
            this.entityData.define(DATA_SCALE, 1.0F);
        }

        @Override
        protected void registerGoals() {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25D, true));
            this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
            this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 18.0F));
            this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }

        public String getCharId() {
            String id = this.entityData.get(DATA_CHAR_ID);
            return (id == null || id.isEmpty()) ? "cursed_womb" : id;
        }

        public void setCharId(String id) {
            this.entityData.set(DATA_CHAR_ID, (id == null || id.isEmpty()) ? "cursed_womb" : id);
        }

        public float getVisualScale() {
            return Math.max(0.75F, Math.min(1.85F, this.entityData.get(DATA_SCALE)));
        }

        public void setVisualScale(float scale) {
            this.entityData.set(DATA_SCALE, Math.max(0.75F, Math.min(1.85F, scale)));
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putString("jjk_char_id", getCharId());
            tag.putFloat("jjk_visual_scale", getVisualScale());
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            if (tag.contains("jjk_char_id")) {
                setCharId(tag.getString("jjk_char_id"));
            }
            if (tag.contains("jjk_visual_scale")) {
                setVisualScale(tag.getFloat("jjk_visual_scale"));
            }
        }
    }
}
