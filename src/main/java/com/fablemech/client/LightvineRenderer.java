package com.fablemech.client;

import com.fablemech.Fablemech;
import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders sagging magical Lightvine wires between linked anchors (IE-style), using crossed
 * alpha-cutout ribbons with a vanilla-vine-like texture and glowing inclusions, full-bright.
 */
public class LightvineRenderer implements BlockEntityRenderer<LightvineBlockEntity> {
    private static final ResourceLocation VINE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "textures/block/lightvine_vine.png");
    private static final int SEGMENTS = 28;
    private static final double HALF_WIDTH = 0.13;
    /** One 64x32 tile spans ~0.52 blocks so texels stay square (no stretching along the vine). */
    private static final double U_SCALE = 1.9;

    public LightvineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LightvineBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        List<BlockPos> links = new ArrayList<>(be.getLinks());
        if (links.isEmpty()) {
            return;
        }
        BlockPos origin = be.getBlockPos();
        VertexConsumer vc = buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(VINE_TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        double time = (level.getGameTime() + partialTick) * 0.05;

        for (int i = 0; i < links.size(); i++) {
            BlockPos target = links.get(i);
            // Render each link once, from the lower endpoint.
            if (target.asLong() <= origin.asLong()) {
                continue;
            }
            if (!level.getBlockState(target).is(ModBlocks.LIGHTVINE.get())) {
                continue;
            }
            if (!(level.getBlockEntity(target) instanceof LightvineBlockEntity)) {
                continue;
            }
            int dupIndex = 0;
            int dupTotal = 0;
            for (int k = 0; k < links.size(); k++) {
                if (links.get(k).equals(target)) {
                    if (k < i) {
                        dupIndex++;
                    }
                    dupTotal++;
                }
            }
            double dx = target.getX() - origin.getX();
            double dy = target.getY() - origin.getY();
            double dz = target.getZ() - origin.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.6) {
                continue;
            }
            // Perpendicular horizontal direction for bundle separation
            double hlen = Math.sqrt(dx * dx + dz * dz);
            double px, pz;
            if (hlen < 1e-4) {
                px = 1.0;
                pz = 0.0;
            } else {
                px = -dz / hlen;
                pz = dx / hlen;
            }
            double offset = (dupIndex - (dupTotal - 1) / 2.0) * 0.075;
            double sag = 0.09 * dist + 0.20 + dupIndex * 0.06;
            sag = Math.min(sag, 2.4);
            double sx = 0.5 + px * offset;
            double sz = 0.5 + pz * offset;
            double sy = 0.52;
            double ex = dx + 0.5 + px * offset;
            double ez = dz + 0.5 + pz * offset;
            double ey = dy + 0.52;

            double[][] pts = new double[SEGMENTS + 1][3];
            for (int s = 0; s <= SEGMENTS; s++) {
                double t = s / (double) SEGMENTS;
                double x = sx + (ex - sx) * t;
                double z = sz + (ez - sz) * t;
                double y = sy + (ey - sy) * t - 4.0 * sag * t * (1.0 - t);
                // very gentle magical sway
                double sway = Math.sin(time + t * 7.0 + (origin.asLong() & 255)) * 0.012 * Math.sin(Math.PI * t);
                pts[s][0] = x + px * sway;
                pts[s][1] = y;
                pts[s][2] = z + pz * sway;
            }
            // arc length for U coordinate
            double[] arc = new double[SEGMENTS + 1];
            for (int s = 1; s <= SEGMENTS; s++) {
                double ddx = pts[s][0] - pts[s - 1][0];
                double ddy = pts[s][1] - pts[s - 1][1];
                double ddz = pts[s][2] - pts[s - 1][2];
                arc[s] = arc[s - 1] + Math.sqrt(ddx * ddx + ddy * ddy + ddz * ddz);
            }
            // Two crossed ribbons (horizontal and vertical) around the curve
            for (int plane = 0; plane < 2; plane++) {
                double[] prevA = null, prevB = null;
                double prevU = 0;
                for (int s = 0; s <= SEGMENTS; s++) {
                    // tangent
                    int a = Math.max(0, s - 1);
                    int b = Math.min(SEGMENTS, s + 1);
                    double tx = pts[b][0] - pts[a][0];
                    double ty = pts[b][1] - pts[a][1];
                    double tz = pts[b][2] - pts[a][2];
                    double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
                    if (tl < 1e-6) {
                        tl = 1.0;
                    }
                    tx /= tl; ty /= tl; tz /= tl;
                    // side vector
                    double ux, uy, uz;
                    if (plane == 0) {
                        // horizontal ribbon: side = tangent x up
                        ux = ty * 0.0 - tz * 1.0;
                        uy = 0.0;
                        uz = tx * 1.0 - ty * 0.0;
                    } else {
                        // vertical ribbon: side = tangent x horizontal-perp
                        double hx = -tz, hz = tx;
                        double hl = Math.sqrt(hx * hx + hz * hz);
                        if (hl < 1e-5) {
                            hx = 1.0; hz = 0.0; hl = 1.0;
                        }
                        hx /= hl; hz /= hl;
                        ux = ty * hz - tz * 0.0;
                        uy = tz * hx - tx * hz;
                        uz = tx * 0.0 - ty * hx;
                    }
                    double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
                    if (ul < 1e-6) {
                        ux = 1.0; uy = 0.0; uz = 0.0; ul = 1.0;
                    }
                    ux = ux / ul * HALF_WIDTH;
                    uy = uy / ul * HALF_WIDTH;
                    uz = uz / ul * HALF_WIDTH;
                    double[] ptA = {pts[s][0] - ux, pts[s][1] - uy, pts[s][2] - uz};
                    double[] ptB = {pts[s][0] + ux, pts[s][1] + uy, pts[s][2] + uz};
                    double u = arc[s] * U_SCALE;
                    if (s > 0 && prevA != null) {
                        double nx = -pz, ny = 0.4, nz = px;
                        vertex(vc, pose, prevA, prevU, 0.0, nx, ny, nz);
                        vertex(vc, pose, prevB, prevU, 1.0, nx, ny, nz);
                        vertex(vc, pose, ptB, u, 1.0, nx, ny, nz);
                        vertex(vc, pose, ptA, u, 0.0, nx, ny, nz);
                    }
                    prevA = ptA;
                    prevB = ptB;
                    prevU = u;
                }
            }
        }
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, double[] p, double u, double v,
                               double nx, double ny, double nz) {
        vc.addVertex(pose, (float) p[0], (float) p[1], (float) p[2])
                .setColor(255, 255, 255, 255)
                .setUv((float) u, (float) v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, (float) nx, (float) ny, (float) nz);
    }
}
