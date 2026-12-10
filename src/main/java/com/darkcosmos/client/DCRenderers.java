package com.darkcosmos.client;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.entity.Glyphmite;
import com.darkcosmos.entity.HollowWatcher;
import com.darkcosmos.entity.Tidebound;
import com.darkcosmos.registry.ModEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EndermiteModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Placeholder renderers on vanilla model shapes. GeckoLib models replace these in the art pass. */
@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DCRenderers {

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.HOLLOW_WATCHER.get(), WatcherRenderer::new);
        event.registerEntityRenderer(ModEntities.TIDEBOUND.get(), ctx -> new TideboundRenderer<>(ctx, "tidebound"));
        event.registerEntityRenderer(ModEntities.TIDEBOUND_CALLER.get(), ctx -> new TideboundRenderer<>(ctx, "tidebound_caller"));
        event.registerEntityRenderer(ModEntities.GLYPHMITE.get(), GlyphmiteRenderer::new);
    }

    static class WatcherRenderer extends HumanoidMobRenderer<HollowWatcher, HumanoidModel<HollowWatcher>> {
        private static final ResourceLocation TEX = DarkCosmos.id("textures/entity/hollow_watcher.png");

        WatcherRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.3f);
        }

        @Override
        protected void scale(HollowWatcher entity, PoseStack pose, float partialTick) {
            pose.scale(0.8f, 1.35f, 0.8f);
        }

        @Override
        public ResourceLocation getTextureLocation(HollowWatcher entity) {
            return TEX;
        }
    }

    static class TideboundRenderer<T extends Tidebound> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
        private final ResourceLocation tex;

        TideboundRenderer(EntityRendererProvider.Context ctx, String name) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
            this.tex = DarkCosmos.id("textures/entity/" + name + ".png");
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return tex;
        }
    }

    static class GlyphmiteRenderer extends MobRenderer<Glyphmite, EndermiteModel<Glyphmite>> {
        private static final ResourceLocation TEX = DarkCosmos.id("textures/entity/glyphmite.png");

        GlyphmiteRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new EndermiteModel<>(ctx.bakeLayer(ModelLayers.ENDERMITE)), 0.3f);
        }

        @Override
        protected float getFlipDegrees(Glyphmite entity) {
            return 180.0F;
        }

        @Override
        public ResourceLocation getTextureLocation(Glyphmite entity) {
            return TEX;
        }
    }

    private DCRenderers() {}
}
