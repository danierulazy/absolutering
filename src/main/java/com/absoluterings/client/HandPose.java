package com.absoluterings.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

import java.util.HashMap;
import java.util.Map;

/** Menghitung tekukan jari: 0 = lurus, ~1.4 = mengepal. */
public class HandPose {
    private static final int CAST_TICKS = 16;
    private static final Map<Integer, Long> CAST_UNTIL = new HashMap<>();

    public static void startCast(int entityId) {
        var level = Minecraft.getInstance().level;
        if (level != null) CAST_UNTIL.put(entityId, level.getGameTime() + CAST_TICKS);
    }

    public static void clear() {
        CAST_UNTIL.clear();
    }

    /** finger: 0 ibu jari .. 4 kelingking. */
    public static float curl(AbstractClientPlayer player, HumanoidArm arm, int finger, float partialTick) {
        long now = player.level().getGameTime();
        float left = CAST_UNTIL.getOrDefault(player.getId(), 0L) - (now + partialTick);
        float idle = 0.16F + 0.09F * Mth.sin((player.tickCount + partialTick) * 0.08F + finger * 0.7F);
        float base = isHolding(player, arm) ? (finger == 0 ? 0.8F : 1.35F) : idle;

        // Sihir dirapal dengan tangan utama: telunjuk menunjuk.
        if (arm == player.getMainArm() && left > 0 && left <= CAST_TICKS) {
            float blend = Mth.clamp(Math.min(left, CAST_TICKS - left) / 3F, 0F, 1F);
            float target = finger == 1 ? 0F : finger == 0 ? 0.3F : 1.4F;
            return Mth.lerp(blend, base, target);
        }
        return base;
    }

    private static boolean isHolding(AbstractClientPlayer player, HumanoidArm arm) {
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return !player.getItemInHand(hand).isEmpty();
    }
}
