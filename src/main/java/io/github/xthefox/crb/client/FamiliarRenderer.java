package io.github.xthefox.crb.client;

import io.github.xthefox.crb.technique.shadows.Familiar;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

final class FamiliarRenderer extends GeoEntityRenderer<Familiar> {
    FamiliarRenderer(EntityRendererProvider.Context context, float scale) {
        super(context, new Model());
        withScale(scale);
    }

    private static final class Model extends GeoModel<Familiar> {
        @Override public ResourceLocation getModelResource(Familiar f) { return ResourceLocation.parse(f.spec().model()); }
        @Override public ResourceLocation getTextureResource(Familiar f) { return ResourceLocation.parse(f.spec().texture()); }
        @Override public ResourceLocation getAnimationResource(Familiar f) { return ResourceLocation.parse(f.spec().file()); }
    }
}
