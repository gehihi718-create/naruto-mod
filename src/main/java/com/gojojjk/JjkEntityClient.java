package com.gojojjk;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-only humanoid renderer with 20 real JJK character skins & per-boss scale.
 */
@Mod.EventBusSubscriber(modid = GojoJJKMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class JjkEntityClient {

    private static final Set<String> VALID_SKINS = Set.of(
            "gojo", "sukuna", "sukuna_heian", "toji", "mahoraga", "jogo", "hanami", "mahito",
            "kenjaku", "uraume", "choso", "kashimo", "naoya", "agito", "yuta", "maki",
            "finger_bearer", "fly_head", "transfigured_human", "blood_curse", "cursed_womb"
    );

    private static final Map<String, ResourceLocation> TEX_CACHE = new ConcurrentHashMap<>();
    private static final ResourceLocation FALLBACK_TEX =
            new ResourceLocation(GojoJJKMod.MODID, "textures/entity/cursed_womb.png");

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(JjkEntities.JJK_CHARACTER.get(), JjkCharacterRenderer::new);
    }

    public static class JjkCharacterRenderer extends HumanoidMobRenderer<JjkEntities.JjkCharacterEntity, PlayerModel<JjkEntities.JjkCharacterEntity>> {
        public JjkCharacterRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
            this.addLayer(new HumanoidArmorLayer<>(
                    this,
                    new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                    ctx.getModelManager()
            ));
        }

        @Override
        protected void scale(JjkEntities.JjkCharacterEntity entity, PoseStack poseStack, float partialTick) {
            float s = entity.getVisualScale();
            poseStack.scale(s, s, s);
        }

        @Override
        public ResourceLocation getTextureLocation(JjkEntities.JjkCharacterEntity entity) {
            String id = entity.getCharId();
            if (!VALID_SKINS.contains(id)) {
                return FALLBACK_TEX;
            }
            return TEX_CACHE.computeIfAbsent(id,
                    k -> new ResourceLocation(GojoJJKMod.MODID, "textures/entity/" + k + ".png"));
        }
    }
}
