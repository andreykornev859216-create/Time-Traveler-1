package com.timetraveler;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Пока Хранитель выглядит как скелет-иссушитель. */
@Mod.EventBusSubscriber(modid = TimeTraveler.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ModelLayerLocation TREX = layer("tyrannosaur");
    private static final ModelLayerLocation BRONTO = layer("brontosaurus");
    private static final ModelLayerLocation CAR = layer("car");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TimeTraveler.MODID, name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TREX, BoxModel::tyrannosaur);
        event.registerLayerDefinition(BRONTO, BoxModel::brontosaurus);
        event.registerLayerDefinition(CAR, BoxModel::car);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TimeTraveler.TIME_KEEPER.get(), WitherSkeletonRenderer::new);
        event.registerEntityRenderer(TimeTraveler.TYRANNOSAUR.get(),
                context -> new BoxRenderer<TyrannosaurEntity>(context, TREX, "tyrannosaur"));
        event.registerEntityRenderer(TimeTraveler.BRONTOSAURUS.get(),
                context -> new BoxRenderer<BrontosaurusEntity>(context, BRONTO, "brontosaurus"));
        event.registerEntityRenderer(TimeTraveler.CAR.get(),
                context -> new BoxRenderer<VehicleEntity>(context, CAR, "car"));
        event.registerEntityRenderer(TimeTraveler.FLYING_CAR.get(),
                context -> new BoxRenderer<VehicleEntity>(context, CAR, "flying_car"));
    }
}
