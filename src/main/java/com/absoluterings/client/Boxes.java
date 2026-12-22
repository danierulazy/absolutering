package com.absoluterings.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Menggambar kotak dalam satuan piksel model (1/16 blok). */
public class Boxes {
    /**
     * uv: 6 persegi {u0,v0,u1,v1} dalam piksel tekstur 64x64,
     * urutan: atas(-Y), bawah(+Y), -X, depan(-Z), +X, belakang(+Z).
     */
    public static void textured(PoseStack pose, VertexConsumer vc, float x0, float y0, float z0,
                                float x1, float y1, float z1, float[][] uv,
                                int color, float alpha, int light, int overlay) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        x0 /= 16F; y0 /= 16F; z0 /= 16F;
        x1 /= 16F; y1 /= 16F; z1 /= 16F;

        quad(vc, m, n, new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, uv[0], 0, -1, 0, color, alpha, light, overlay);
        quad(vc, m, n, new float[][]{{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}, uv[1], 0, 1, 0, color, alpha, light, overlay);
        quad(vc, m, n, new float[][]{{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}}, uv[2], -1, 0, 0, color, alpha, light, overlay);
        quad(vc, m, n, new float[][]{{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}}, uv[3], 0, 0, -1, color, alpha, light, overlay);
        quad(vc, m, n, new float[][]{{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}}, uv[4], 1, 0, 0, color, alpha, light, overlay);
        quad(vc, m, n, new float[][]{{x1, y0, z1}, {x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}}, uv[5], 0, 0, 1, color, alpha, light, overlay);
    }

    public static void colored(PoseStack pose, VertexConsumer vc, float x0, float y0, float z0,
                               float x1, float y1, float z1, int color, float alpha, int light) {
        float[] all = {0, 0, 64, 64};
        textured(pose, vc, x0, y0, z0, x1, y1, z1, new float[][]{all, all, all, all, all, all},
                color, alpha, light, OverlayTexture.NO_OVERLAY);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n, float[][] p, float[] uv,
                             float nx, float ny, float nz, int color, float alpha, int light, int overlay) {
        float[][] t = {{uv[0], uv[1]}, {uv[2], uv[1]}, {uv[2], uv[3]}, {uv[0], uv[3]}};
        for (int i = 0; i < 4; i++) {
            vc.vertex(m, p[i][0], p[i][1], p[i][2])
              .color((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, alpha)
              .uv(t[i][0] / 64F, t[i][1] / 64F)
              .overlayCoords(overlay)
              .uv2(light)
              .normal(n, nx, ny, nz)
              .endVertex();
        }
    }
}
