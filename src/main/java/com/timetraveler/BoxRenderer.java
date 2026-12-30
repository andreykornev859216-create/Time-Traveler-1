package com.timetraveler;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class BoxRenderer<T extends Mob> extends MobRenderer<T, BoxModel<T>> {
    private final ResourceLocation texture;

    public BoxRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name) {
        super(context, new BoxModel<>(context.bakeLayer(layer)), 0.9F);
        this.texture = ResourceLocation.fromNamespaceAndPath(TimeTraveler.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
