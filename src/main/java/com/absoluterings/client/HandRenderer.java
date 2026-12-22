package com.absoluterings.client;

import com.absoluterings.AbsoluteRings;
import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import com.absoluterings.ring.RingItem;
import com.absoluterings.ring.RingType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

/**
 * Menggambar lengan + tangan 5 jari. PoseStack harus sudah berada di ruang lokal
 * part lengan (setelah ModelPart.translateAndRotate).
 */
public class HandRenderer {
    private static final ResourceLocation WHITE =
            new ResourceLocation(AbsoluteRings.ID, "textures/misc/white.png");

    private static final float PALM_TOP = 6.0F, KNUCKLE = 8.0F;
    /** Panjang jari: telunjuk, tengah, manis, kelingking. */
    private static final float[] LENGTH = {2.8F, 3.2F, 2.9F, 2.2F};

    private record Geo(boolean right, float x0, float x1, float outer) {
        float width() { return x1 - x0; }
        float centerX() { return (x0 + x1) / 2F; }
    }

    private static Geo geo(boolean right, boolean slim) {
        float x0 = right ? (slim ? -2 : -3) : -1;
        float x1 = right ? 1 : (slim ? 2 : 3);
        return new Geo(right, x0, x1, right ? -1 : 1);
    }

    public static void render(AbstractClientPlayer player, HumanoidArm arm, PoseStack pose,
                              MultiBufferSource buffers, int light, int overlay, float partialTick) {
        boolean right = arm == HumanoidArm.RIGHT;
        boolean slim = "slim".equals(player.getModelName());
        Geo g = geo(right, slim);

        // Semua bagian kulit digambar dulu, baru cincin (berbeda RenderType).
        VertexConsumer skin = buffers.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation()));
        renderSkin(player, g, slim, pose, skin, light, overlay, partialTick);

        RingInventory rings = RingCapability.get(player);
        if (rings == null) return;
        int base = right ? 0 : 5;
        for (int slot = 0; slot < RingInventory.SIZE; slot++) {
            ItemStack stack = rings.getStackInSlot(slot);
            int finger = RingInventory.fingerOf(slot) - base;
            if (finger < 0 || finger > 4 || !(stack.getItem() instanceof RingItem ring)) continue;
            renderRing(player, g, arm, finger, slot >= 10, ring.type, pose, buffers, light, partialTick);
        }
    }

    private static void renderSkin(AbstractClientPlayer player, Geo g, boolean slim, PoseStack pose,
                                   VertexConsumer vc, int light, int overlay, float pt) {
        int u = g.right ? 40 : 32;
        int v = g.right ? 16 : 48;
        float w = slim ? 3 : 4;
        HumanoidArm arm = g.right ? HumanoidArm.RIGHT : HumanoidArm.LEFT;

        // Lengan bawah (tanpa ujung kotak bawaan) lalu telapak.
        Boxes.textured(pose, vc, g.x0, -2, -2, g.x1, PALM_TOP, 2, armUv(u, v, w, 0, 8), 0xFFFFFF, 1, light, overlay);
        float px = g.width() / 2F * 0.7F;
        Boxes.textured(pose, vc, g.centerX() - px, PALM_TOP, -2, g.centerX() + px, KNUCKLE, 2,
                armUv(u, v, w, 8, 10), 0xFFFFFF, 1, light, overlay);

        PlayerModelPart sleevePart = g.right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE;
        if (player.isModelPartShown(sleevePart)) {
            int su = g.right ? 40 : 48;
            int sv = g.right ? 32 : 48;
            Boxes.textured(pose, vc, g.x0 - 0.25F, -2.25F, -2.25F, g.x1 + 0.25F, PALM_TOP, 2.25F,
                    armUv(su, sv, w, 0, 8), 0xFFFFFF, 1, light, overlay);
        }

        float[][] tip = armUv(u, v, w, 10, 12);
        for (int finger = 0; finger < 5; finger++) {
            float curl = HandPose.curl(player, arm, finger, pt);
            float len = fingerLength(finger);
            for (int seg = 0; seg < 2; seg++) {
                pose.pushPose();
                poseFinger(pose, g, finger, curl, seg);
                Boxes.textured(pose, vc, -0.5F, 0, -0.41F, 0.5F, len / 2F + 0.05F, 0.41F,
                        tip, 0xFFFFFF, 1, light, overlay);
                pose.popPose();
            }
        }
    }

    private static float fingerLength(int finger) {
        return finger == 0 ? 2.4F : LENGTH[finger - 1];
    }

    /** Memindahkan origin ke pangkal ruas (seg 0 = pangkal, 1 = ujung); ruas memanjang ke +Y. */
    private static void poseFinger(PoseStack pose, Geo g, int finger, float curl, int seg) {
        float toPalm = -g.outer; // arah telapak di sumbu X (ke arah badan)
        if (finger == 0) {
            // Ibu jari keluar dari sisi depan telapak.
            pose.translate((g.centerX() + toPalm * 0.5F) / 16F, (PALM_TOP + 0.3F) / 16F, -2.1F / 16F);
            pose.mulPose(Axis.XP.rotation(-0.35F));
        } else {
            float z = -1.5F + (finger - 1); // telunjuk di depan, kelingking di belakang
            pose.translate(g.centerX() / 16F, KNUCKLE / 16F, z / 16F);
        }
        // Rotasi Z negatif menggerakkan ujung jari ke +X.
        float bend = toPalm > 0 ? -curl : curl;
        pose.mulPose(Axis.ZP.rotation(bend * (finger == 0 ? 0.5F : 0.75F)));
        if (seg == 1) {
            pose.translate(0, fingerLength(finger) / 2F / 16F, 0);
            pose.mulPose(Axis.ZP.rotation(bend * 0.8F));
        }
    }

    private static void renderRing(AbstractClientPlayer player, Geo g, HumanoidArm arm, int finger,
                                   boolean stacked, RingType type, PoseStack pose,
                                   MultiBufferSource buffers, int light, float pt) {
        pose.pushPose();
        poseFinger(pose, g, finger, HandPose.curl(player, arm, finger, pt), stacked ? 1 : 0);
        float y = stacked ? 0.15F : 0.45F;

        // Pita logam: empat sisi mengelilingi ruas jari, dengan garis aksen.
        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        band(pose, solid, y, y + 0.55F, 0.66F, 0.57F, type.metal, light);
        band(pose, solid, y + 0.22F, y + 0.34F, 0.69F, 0.60F, type.accent, light);

        // Batu inti (emissive) di sisi punggung tangan.
        float gx = g.outer * 0.82F;
        Boxes.colored(pose, solid, gx - 0.18F, y, -0.28F, gx + 0.18F, y + 0.56F, 0.28F,
                type.gem, 1, LightTexture.FULL_BRIGHT);

        // Halo berdenyut; Void memakai selubung gelap yang "menyerap" cahaya.
        float pulse = 0.22F + 0.08F * Mth.sin((player.tickCount + pt) * 0.15F + type.ordinal());
        boolean dark = type == RingType.VOID;
        VertexConsumer halo = buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        Boxes.colored(pose, halo, gx - 0.3F, y - 0.14F, -0.42F, gx + 0.3F, y + 0.7F, 0.42F,
                dark ? 0x000000 : type.gem, dark ? 0.6F : pulse, dark ? 0 : LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static void band(PoseStack pose, VertexConsumer vc, float y0, float y1,
                             float hx, float hz, int color, int light) {
        float t = 0.16F;
        Boxes.colored(pose, vc, -hx, y0, -hz, -hx + t, y1, hz, color, 1, light);
        Boxes.colored(pose, vc, hx - t, y0, -hz, hx, y1, hz, color, 1, light);
        Boxes.colored(pose, vc, -hx + t, y0, -hz, hx - t, y1, -hz + t, color, 1, light);
        Boxes.colored(pose, vc, -hx + t, y0, hz - t, hx - t, y1, hz, color, 1, light);
    }

    /** UV potongan lengan dari baris a sampai b (0..12) pada skin. */
    private static float[][] armUv(int u, int v, float w, int a, int b) {
        float y0 = v + 4 + a, y1 = v + 4 + b;
        return new float[][]{
                {u + 4, v, u + 4 + w, v + 4},
                {u + 4 + w, v, u + 4 + 2 * w, v + 4},
                {u, y0, u + 4, y1},
                {u + 4, y0, u + 4 + w, y1},
                {u + 4 + w, y0, u + 8 + w, y1},
                {u + 8 + w, y0, u + 8 + 2 * w, y1}
        };
    }
}
