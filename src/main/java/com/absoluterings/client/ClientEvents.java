package com.absoluterings.client;

import com.absoluterings.AbsoluteRings;
import com.absoluterings.net.Network;
import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import com.absoluterings.ring.RingItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class ClientEvents {
    private static final KeyMapping OPEN = key("open_rings", GLFW.GLFW_KEY_R);
    private static final KeyMapping CAST = key("cast", GLFW.GLFW_KEY_V);

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.absoluterings." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, code, "key.categories.absoluterings");
    }

    @Mod.EventBusSubscriber(modid = AbsoluteRings.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> MenuScreens.register(AbsoluteRings.RING_MENU.get(), RingScreen::new));
        }

        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(OPEN);
            event.register(CAST);
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                PlayerRenderer renderer = event.getSkin(skin);
                if (renderer != null) renderer.addLayer(new HandLayer(renderer));
            }
        }
    }

    @Mod.EventBusSubscriber(modid = AbsoluteRings.ID, value = Dist.CLIENT)
    public static class GameBus {
        /** First-person dengan tangan kosong. */
        @SubscribeEvent
        public static void renderArm(RenderArmEvent event) {
            AbstractClientPlayer player = event.getPlayer();
            var renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                    .<AbstractClientPlayer>getRenderer(player);
            var model = renderer.getModel();
            model.attackTime = 0;
            model.crouching = false;
            model.swimAmount = 0;
            model.setupAnim(player, 0, 0, 0, 0, 0);
            var part = event.getArm() == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
            part.xRot = 0;

            var pose = event.getPoseStack();
            pose.pushPose();
            part.translateAndRotate(pose);
            HandRenderer.render(player, event.getArm(), pose, event.getMultiBufferSource(),
                    event.getPackedLight(), OverlayTexture.NO_OVERLAY,
                    Minecraft.getInstance().getFrameTime());
            pose.popPose();
            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) {
                HandPose.clear();
                return;
            }
            while (OPEN.consumeClick()) Network.CHANNEL.sendToServer(new Network.OpenMenu());
            while (CAST.consumeClick()) Network.CHANNEL.sendToServer(new Network.Cast());
            if (!mc.isPaused()) auraParticles(mc);
        }

        private static void auraParticles(Minecraft mc) {
            for (AbstractClientPlayer player : mc.level.players()) {
                if (player.isInvisible() || player.isSpectator()) continue;
                // Jangan menutupi layar pemain sendiri di first-person.
                if (player == mc.player && mc.options.getCameraType().isFirstPerson()) continue;
                RingInventory rings = RingCapability.get(player);
                if (rings == null) continue;

                float yaw = player.yBodyRot * ((float) Math.PI / 180F);
                for (int slot = 0; slot < RingInventory.SIZE; slot++) {
                    if (!(rings.getStackInSlot(slot).getItem() instanceof RingItem ring)) continue;
                    if (player.getRandom().nextInt(30) != 0) continue;
                    // Sisi kanan tubuh = (-cos yaw, -sin yaw).
                    double side = RingInventory.fingerOf(slot) < 5 ? 0.38 : -0.38;
                    int c = ring.type.gem;
                    var dust = new DustParticleOptions(new Vector3f(
                            (c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F), 0.5F);
                    mc.level.addParticle(dust,
                            player.getX() - Math.cos(yaw) * side + (player.getRandom().nextDouble() - 0.5) * 0.15,
                            player.getY() + (player.isCrouching() ? 0.55 : 0.75),
                            player.getZ() - Math.sin(yaw) * side + (player.getRandom().nextDouble() - 0.5) * 0.15,
                            0, 0.01, 0);
                }
            }
        }
    }
}
