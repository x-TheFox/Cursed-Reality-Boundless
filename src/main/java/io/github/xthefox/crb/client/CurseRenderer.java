package io.github.xthefox.crb.client;

import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.curse.Curse;
import io.github.xthefox.crb.curse.Curses;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.List;

final class CurseRenderer extends GeoEntityRenderer<Curse> {
    CurseRenderer(EntityRendererProvider.Context context, Curses.Spec spec) {
        super(context, new Model(spec));
        withScale(spec.scale());
        shadowRadius = spec.width() * spec.scale() * .5f;
    }

    private static final class Model extends GeoModel<Curse> {
        private final ResourceLocation model;
        private final ResourceLocation animation;
        private final List<ResourceLocation> textures;

        Model(Curses.Spec spec) {
            model = ResourceLocation.parse(spec.model());
            textures = spec.textures().stream().map(ResourceLocation::parse).toList();
            animation = spec.animation().isEmpty() ? CRB.id("animations/empty.animation.json")
                    : ResourceLocation.parse(spec.animation());
        }

        @Override public ResourceLocation getModelResource(Curse c) { return model; }
        @Override public ResourceLocation getAnimationResource(Curse c) { return animation; }

        @Override public ResourceLocation getTextureResource(Curse c) {
            return textures.get(Math.floorMod(c.getUUID().hashCode(), textures.size()));
        }

        // Some RP controllers use built-in Bedrock biped or wing animations with no exported clip.
        @Override public void setCustomAnimations(Curse mob, long id, AnimationState<Curse> state) {
            if (!mob.spec().walk().isEmpty()) return;
            if (mob.spec().flying()) {
                float flap = Mth.sin((mob.tickCount + state.getPartialTick()) * .7f) * .6f;
                getBone("wing").ifPresent(b -> b.setRotZ(b.getInitialSnapshot().getRotZ() + flap));
                getBone("wing2").ifPresent(b -> b.setRotZ(b.getInitialSnapshot().getRotZ() - flap));
            } else {
                float step = Mth.cos(state.getLimbSwing() * .6662f) * 1.4f * state.getLimbSwingAmount();
                swing("leftLeg", step);
                swing("rightLeg", -step);
                swing("rightArm", mob.isAggressive() ? -1.3f : step);
                swing("leftArm", mob.isAggressive() ? -1.3f : -step);
            }
        }

        private void swing(String name, float angle) {
            getBone(name).ifPresent(b -> b.setRotX(b.getInitialSnapshot().getRotX() + angle));
        }
    }
}
