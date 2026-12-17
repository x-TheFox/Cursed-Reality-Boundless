package io.github.xthefox.crb.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.xthefox.crb.CRB;
import io.github.xthefox.crb.domain.DomainField;
import io.github.xthefox.crb.domain.DomainSpec;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Original RP set pieces, a winding horizon and an expanding seal. All geometry is local to the field. */
public final class DomainRenderer extends GeoEntityRenderer<DomainField> {
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private static final int STEPS = 64;
    private static final double TURN = Math.PI * 2;

    public DomainRenderer(EntityRendererProvider.Context context) {
        super(context, new Projection());
    }

    @Override public void render(DomainField field, float yaw, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light) {
        DomainSpec s = field.spec();
        if (s == null) return; // entity arrived before synchronized data
        float time = field.tickCount + partial;
        float fade = Math.min(1, time / 14);
        double radius = s.radius() * (1 - Math.pow(1 - fade, 3));
        VertexConsumer mesh = buffers.getBuffer(RenderType.entityTranslucentEmissive(WHITE));
        Matrix4f mat = poses.last().pose();
        int tint = s.color();
        if (s.closed() || s.brief() || field.clashing()) {
            int alpha = (int) ((field.clashing() ? 100 : 255) * fade);
            for (int j = -6; j < 6; j++) {
                for (int i = 0; i < STEPS; i++) {
                    sky(mesh, mat, radius, i, j, tint, time, alpha);
                    sky(mesh, mat, radius, i + 1, j, tint, time, alpha);
                    sky(mesh, mat, radius, i + 1, j + 1, tint, time, alpha);
                    sky(mesh, mat, radius, i, j + 1, tint, time, alpha);
                }
            }
            if (s.projection().equals("void_eye")) {
                stars(mesh, mat, radius, time);
                singularity(mesh, mat, radius, time);
            }
            // A translucent surface leaves changes in elevation visible.
            for (int i = 0; i < STEPS; i++) {
                double a = i * TURN / STEPS, b = (i + 1) * TURN / STEPS;
                point(mesh, mat, 0, .012, 0, tint(tint, .025), 140);
                point(mesh, mat, radius * Math.cos(a), .012, radius * Math.sin(a), tint(tint, .14), 240);
                point(mesh, mat, radius * Math.cos(b), .012, radius * Math.sin(b), tint(tint, .14), 240);
                point(mesh, mat, 0, .012, 0, tint(tint, .025), 140);
            }
        }
        ring(mesh, mat, radius - .12, .14, 0, tint, 225);
        ring(mesh, mat, radius * .94, .045, 0, tint, 160);
        double pulse = (time % 90) / 90;
        ring(mesh, mat, radius * pulse, .08, 0, tint, (int) (175 * (1 - pulse)));
        for (int i = 0; i < 8; i++) {
            double angle = i * TURN / 8 + time * .006;
            for (int k = 0; k < 4; k++)
                arc(mesh, mat, 3.2 + k * .18, .06, angle, angle + .5 - k * .1, tint, 210);
        }
        if (field.clashing() || s.projection().equals("shadowgarden") || s.projection().equals("domain_barrier_inside")) return;
        poses.pushPose();
        Vec3 front = Vec3.directionFromRotation(0, field.getYRot());
        switch (s.projection()) {
            case "void_eye" -> {
                poses.translate(front.x * 20, 6 + Math.sin(time * .04), front.z * 20);
                poses.scale(5, 5, 5);
            }
            case "malevolent_shrine1", "malevolent_kitchen", "incomplete_shrine" ->
                    poses.translate(-front.x * 15, 0, -front.z * 15);
            case "perfection_domain", "perfection_domain2" -> poses.scale(.43f, .43f, .43f);
            case "resonant_chamber" -> poses.scale(.22f, .22f, .22f);
        }
        poses.scale(fade, fade, fade);
        super.render(field, yaw, partial, poses, buffers, LightTexture.FULL_BRIGHT);
        poses.popPose();
    }

    private static void sky(VertexConsumer v, Matrix4f m, double r, int i, int j, int color, float t, int alpha) {
        double a = TURN * i / STEPS, b = j * Math.PI / 12;
        double wave = Math.sin(a * 3 + t * .014 + b * 4) + .5 * Math.cos(7 * a - t * .03);
        double glow = Math.exp(-Math.abs(b - .12 - .15 * wave) * 4.8);
        int rgb = tint(color, .04 + .73 * glow);
        point(v, m, r * Math.cos(a) * Math.cos(b), r * Math.sin(b), r * Math.sin(a) * Math.cos(b), rgb, alpha);
    }

    /** Concentric luminous arcs in the distance, visible from both sides of the field. */
    private static void singularity(VertexConsumer v, Matrix4f m, double r, float t) {
        for (int side : new int[] {-1, 1}) {
            for (int i = 0; i < STEPS; i++) {
                double a = TURN * i / STEPS, b = TURN * (i + 1) / STEPS;
                double wave = Math.sin(9 * a + t * .04) * .3 + .7;
                double z = r * side * .79;
                for (int k = 0; k < 4; k++) {
                    double inner = r * switch (k) { case 0 -> 0; case 1 -> .142; case 2 -> .15; default -> .17; };
                    double outer = r * switch (k) { case 0 -> .142; case 1 -> .15; case 2 -> .17; default -> .17 + wave * .10; };
                    int c = switch (k) { case 0 -> 0x01020b; case 1 -> 0xffffff; case 2 -> 0x71dbff; default -> 0x3877ff; };
                    int alpha = k == 0 ? 255 : k == 3 ? 100 : 250;
                    point(v, m, inner * Math.cos(a), r * .32 + inner * Math.sin(a), z, c, alpha);
                    point(v, m, inner * Math.cos(b), r * .32 + inner * Math.sin(b), z, c, alpha);
                    point(v, m, outer * Math.cos(b), r * .32 + outer * Math.sin(b), z, c, k == 3 ? 0 : alpha);
                    point(v, m, outer * Math.cos(a), r * .32 + outer * Math.sin(a), z, c, k == 3 ? 0 : alpha);
                }
            }
        }
    }

    private static void stars(VertexConsumer v, Matrix4f m, double r, float t) {
        for (int i = 0; i < 480; i++) {
            double a = i * 2.39996323 + .0015 * t, b = (i / 480.0 - .22) * 1.9;
            double x = r * .94 * Math.cos(a) * Math.cos(b), z = r * .94 * Math.sin(a) * Math.cos(b);
            double y = r * .94 * Math.sin(b), size = i % 11 == 0 ? .16 : .048;
            double dx = size * Math.sin(a), dz = size * Math.cos(a);
            int c = i % 3 == 0 ? 0x66eeff : 0xe5f7ff;
            point(v, m, x - dx, y, z + dz, c, 200);
            point(v, m, x, y + size * 2, z, c, 255);
            point(v, m, x + dx, y, z - dz, c, 200);
            point(v, m, x, y - size * 2, z, c, 255);
        }
    }

    private static void ring(VertexConsumer v, Matrix4f m, double r, double w, double phase, int c, int alpha) {
        for (int i = 0; i < STEPS; i++)
            arc(v, m, r, w, phase + i * TURN / STEPS, phase + (i + 1) * TURN / STEPS, c, alpha);
    }

    private static void arc(VertexConsumer v, Matrix4f m, double r, double w, double a, double b, int c, int alpha) {
        point(v, m, r * Math.cos(a), .05, r * Math.sin(a), c, alpha);
        point(v, m, r * Math.cos(b), .05, r * Math.sin(b), c, alpha);
        point(v, m, (r + w) * Math.cos(b), .05, (r + w) * Math.sin(b), c, alpha);
        point(v, m, (r + w) * Math.cos(a), .05, (r + w) * Math.sin(a), c, alpha);
    }

    private static int tint(int c, double k) {
        return (int) ((c >> 16) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    private static void point(VertexConsumer v, Matrix4f m, double x, double y, double z, int c, int alpha) {
        v.addVertex(m, (float) x, (float) y, (float) z).setColor(c | alpha << 24).setUv(.5f, .5f)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    private static final class Projection extends GeoModel<DomainField> {
        @Override public ResourceLocation getModelResource(DomainField f) { return ResourceLocation.parse(f.spec().model()); }
        @Override public ResourceLocation getTextureResource(DomainField f) { return ResourceLocation.parse(f.spec().texture()); }
        @Override public ResourceLocation getAnimationResource(DomainField f) {
            return f.spec().file().isEmpty() ? CRB.id("animations/limitless.animation.json") : ResourceLocation.parse(f.spec().file());
        }
    }
}
