package ru.tirro.galda.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.tirro.galda.GaldaMod;
import ru.tirro.galda.GaldaEntity;

@Mod.EventBusSubscriber(modid = GaldaMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public class GaldaClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GaldaMod.GALDA.get(), GaldaRenderer::new);
        event.registerEntityRenderer(GaldaMod.GOLD_INGOT_PROJECTILE.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context));
    }
    private static class GaldaRenderer extends HumanoidMobRenderer<GaldaEntity, HumanoidModel<GaldaEntity>> {
        private static final ResourceLocation TEXTURE =
                new ResourceLocation(GaldaMod.MODID, "textures/entity/galda.png");
        GaldaRenderer(EntityRendererProvider.Context context) {
            super(context, new HumanoidModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.ZOMBIE)), 0.5F);
        }
        @Override public ResourceLocation getTextureLocation(GaldaEntity entity) { return TEXTURE; }
    }
}
