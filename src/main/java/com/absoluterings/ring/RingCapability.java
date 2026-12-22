package com.absoluterings.ring;

import com.absoluterings.AbsoluteRings;
import com.absoluterings.net.Network;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = AbsoluteRings.ID)
public class RingCapability {
    public static final Capability<RingInventory> RINGS = CapabilityManager.get(new CapabilityToken<>() {});

    @Nullable
    public static RingInventory get(Player player) {
        return player.getCapability(RINGS).orElse(null);
    }

    private static class Provider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
        private final RingInventory inventory;
        private final LazyOptional<RingInventory> optional;

        Provider(Player player) {
            inventory = new RingInventory(player);
            optional = LazyOptional.of(() -> inventory);
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return RINGS.orEmpty(cap, optional);
        }

        @Override
        public CompoundTag serializeNBT() {
            return inventory.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            inventory.deserializeNBT(tag);
        }
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player player) {
            event.addCapability(new ResourceLocation(AbsoluteRings.ID, "rings"), new Provider(player));
        }
    }

    /** Cincin tetap terpasang setelah mati atau kembali dari The End. */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        RingInventory old = get(event.getOriginal());
        RingInventory now = get(event.getEntity());
        if (old != null && now != null) now.deserializeNBT(old.serializeNBT());
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getEntity());
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            Network.syncTo(target, viewer);
        }
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer sp) Network.syncToTracking(sp);
    }

    @Mod.EventBusSubscriber(modid = AbsoluteRings.ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void register(RegisterCapabilitiesEvent event) {
            event.register(RingInventory.class);
        }
    }
}
