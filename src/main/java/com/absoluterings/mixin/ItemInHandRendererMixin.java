package com.absoluterings.mixin;

import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla tidak menggambar tangan saat memegang item atau untuk off-hand kosong. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow
    private void renderPlayerArm(PoseStack pose, MultiBufferSource buffers, int light,
                                 float equip, float swing, HumanoidArm arm) {
        throw new AssertionError();
    }

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void absoluterings$extraHand(AbstractClientPlayer player, float partialTick, float pitch,
                                         InteractionHand hand, float swing, ItemStack stack, float equip,
                                         PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (player.isScoping() || player.isInvisible() || stack.is(Items.FILLED_MAP)) return;
        RingInventory rings = RingCapability.get(player);
        if (rings == null) return;

        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean needed = rings.hasRingOnHand(arm == HumanoidArm.RIGHT)
                && (!stack.isEmpty() || hand == InteractionHand.OFF_HAND);
        if (!needed) return;

        pose.pushPose();
        pose.translate(0, -0.18F, 0); // sedikit di bawah item agar tidak menutupinya
        renderPlayerArm(pose, buffers, light, equip, swing, arm);
        pose.popPose();
    }
}
