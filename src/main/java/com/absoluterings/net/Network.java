package com.absoluterings.net;

import com.absoluterings.AbsoluteRings;
import com.absoluterings.client.ClientPackets;
import com.absoluterings.menu.RingMenu;
import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class Network {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AbsoluteRings.ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    /** Client -> server: buka GUI cincin. */
    public record OpenMenu() {}
    /** Client -> server: gestur merapal. */
    public record Cast() {}
    /** Server -> client: isi cincin seorang pemain. */
    public record SyncRings(int entityId, CompoundTag data) {}
    /** Server -> client: mainkan animasi merapal. */
    public record CastAnim(int entityId) {}

    public static void register() {
        CHANNEL.registerMessage(0, OpenMenu.class, (m, b) -> {}, b -> new OpenMenu(), Network::openMenu);
        CHANNEL.registerMessage(1, Cast.class, (m, b) -> {}, b -> new Cast(), Network::cast);
        CHANNEL.registerMessage(2, SyncRings.class,
                (m, b) -> { b.writeVarInt(m.entityId()); b.writeNbt(m.data()); },
                b -> new SyncRings(b.readVarInt(), b.readNbt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() ->
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.sync(m)));
                    ctx.get().setPacketHandled(true);
                });
        CHANNEL.registerMessage(3, CastAnim.class,
                (m, b) -> b.writeVarInt(m.entityId()),
                b -> new CastAnim(b.readVarInt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() ->
                            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.cast(m)));
                    ctx.get().setPacketHandled(true);
                });
    }

    private static void openMenu(OpenMenu msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null || player.isSpectator()) return;
            NetworkHooks.openScreen(player, new SimpleMenuProvider(
                    (id, inv, p) -> new RingMenu(id, inv),
                    Component.translatable("gui.absoluterings.rings")));
        });
        ctx.get().setPacketHandled(true);
    }

    private static void cast(Cast msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                        new CastAnim(player.getId()));
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void syncToTracking(ServerPlayer player) {
        RingInventory inv = RingCapability.get(player);
        if (inv != null) {
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new SyncRings(player.getId(), inv.serializeNBT()));
        }
    }

    public static void syncTo(ServerPlayer target, ServerPlayer viewer) {
        RingInventory inv = RingCapability.get(target);
        if (inv != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer),
                    new SyncRings(target.getId(), inv.serializeNBT()));
        }
    }
}
