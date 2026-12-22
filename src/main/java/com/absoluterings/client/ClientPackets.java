package com.absoluterings.client;

import com.absoluterings.net.Network;
import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class ClientPackets {
    public static void sync(Network.SyncRings msg) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(msg.entityId()) instanceof Player player) {
            RingInventory inv = RingCapability.get(player);
            if (inv != null) inv.deserializeNBT(msg.data());
        }
    }

    public static void cast(Network.CastAnim msg) {
        HandPose.startCast(msg.entityId());
    }
}
