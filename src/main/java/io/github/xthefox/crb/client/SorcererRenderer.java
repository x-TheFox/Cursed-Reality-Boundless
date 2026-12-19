package io.github.xthefox.crb.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.encounter.Sorcerer;
import io.github.xthefox.crb.encounter.Sorcerers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.List;

/** RP controller.render.skincolour, eyes, outfit, hair and belt all use different UVs. */
final class SorcererRenderer extends GeoEntityRenderer<Sorcerer> {
    SorcererRenderer(EntityRendererProvider.Context context, Sorcerers.Spec spec) {
        super(context, new Skin(new Part(spec.layers().getFirst(), 0)));
        withScale(spec.scale());
        shadowRadius = spec.width() * spec.scale() * .5f;
        for (int i = 1; i < spec.layers().size(); i++)
            addRenderLayer(new Outfit(this, new Part(spec.layers().get(i), i)));
    }

    private record Part(ResourceLocation model, List<ResourceLocation> textures, int index) {
        Part(Sorcerers.Layer layer, int index) {
            this(ResourceLocation.parse(layer.model()), layer.textures().stream().map(ResourceLocation::parse).toList(), index);
        }

        ResourceLocation texture(Sorcerer mob) {
            int seed = Integer.rotateRight(mob.getUUID().hashCode(), 5 * index);
            return textures.get(Math.floorMod(seed, textures.size()));
        }
    }

    private static final class Skin extends GeoModel<Sorcerer> {
        private final Part part;
        Skin(Part part) { this.part = part; }
        @Override public ResourceLocation getModelResource(Sorcerer s) { return part.model(); }
        @Override public ResourceLocation getTextureResource(Sorcerer s) { return part.texture(s); }
        @Override public ResourceLocation getAnimationResource(Sorcerer s) { return CRB.id("animations/empty.animation.json"); }

        @Override public void setCustomAnimations(Sorcerer s, long id, AnimationState<Sorcerer> state) {
            float partial = state.getPartialTick();
            float step = Mth.cos(state.getLimbSwing() * .6662f) * 1.4f * state.getLimbSwingAmount();
            float attack = Mth.sin(Mth.sqrt(s.getAttackAnim(partial)) * Mth.PI);
            float yaw = Mth.wrapDegrees(Mth.rotLerp(partial, s.yHeadRotO, s.yHeadRot)
                    - Mth.rotLerp(partial, s.yBodyRotO, s.yBodyRot));
            getBone("head").ifPresent(b -> {
                b.setRotX(-s.getViewXRot(partial) * Mth.DEG_TO_RAD);
                b.setRotY(-yaw * Mth.DEG_TO_RAD);
            });
            getBone("leftLeg").ifPresent(b -> b.setRotX(step));
            getBone("rightLeg").ifPresent(b -> b.setRotX(-step));
            getBone("leftArm").ifPresent(b -> b.setRotX(-step));
            getBone("rightArm").ifPresent(b -> b.setRotX(step + 2.1f * attack));
        }
    }

    private static final class Outfit extends GeoRenderLayer<Sorcerer> {
        private static final List<String> JOINTS = List.of("head", "leftArm", "rightArm", "leftLeg", "rightLeg");
        private final Part part;
        Outfit(SorcererRenderer renderer, Part part) {
            super(renderer);
            this.part = part;
        }

        @Override public void render(PoseStack pose, Sorcerer mob, BakedGeoModel skin, RenderType type,
                                     MultiBufferSource buffers, VertexConsumer buffer, float partial, int light, int overlay) {
            if (mob.isInvisible()) return;
            // Fetch the overlay directly so the animation processor keeps its skin skeleton.
            var layer = GeckoLibCache.getBakedModels().get(part.model());
            if (layer == null) return;
            for (String name : JOINTS) {
                var joint = layer.getBone(name).orElse(null);
                var base = skin.getBone(name).orElse(null);
                if (joint == null || base == null) continue;
                joint.setRotX(base.getRotX());
                joint.setRotY(base.getRotY());
                joint.setRotZ(base.getRotZ());
            }
            RenderType pass = RenderType.entityCutoutNoCull(part.texture(mob));
            getRenderer().reRender(layer, pose, buffers, mob, pass, buffers.getBuffer(pass), partial, light, overlay, -1);
        }
    }
}
