package com.absoluterings.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;

/** Third-person: menggambar tangan berjari menggantikan lengan vanilla. */
public class HandLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public HandLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float headYaw, float headPitch) {
        if (player.isInvisible() || player.isSpectator()) return;
        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0);
        for (HumanoidArm arm : HumanoidArm.values()) {
            pose.pushPose();
            var part = arm == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;
            part.translateAndRotate(pose);
            HandRenderer.render(player, arm, pose, buffers, light, overlay, partialTick);
            pose.popPose();
        }
    }
}
