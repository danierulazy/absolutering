package com.absoluterings.ring;

import com.absoluterings.net.Network;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Slot 0-4: tangan kanan (ibu jari..kelingking), 5-9: tangan kiri,
 * 10/11: tumpukan telunjuk/manis kanan, 12/13: tumpukan telunjuk/manis kiri.
 */
public class RingInventory extends ItemStackHandler {
    public static final int SIZE = 14;
    private static final int[] STACK_FINGERS = {1, 3, 6, 8};

    @Nullable
    private final Player owner;

    public RingInventory(@Nullable Player owner) {
        super(SIZE);
        this.owner = owner;
    }

    public static int fingerOf(int slot) {
        return slot < 10 ? slot : STACK_FINGERS[slot - 10];
    }

    /** Satu jenis artefak hanya boleh dipakai sekali. */
    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof RingItem)) return false;
        for (int i = 0; i < getSlots(); i++) {
            if (i != slot && getStackInSlot(i).is(stack.getItem())) return false;
        }
        return true;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (owner instanceof ServerPlayer player && player.connection != null) {
            Network.syncToTracking(player);
        }
    }

    public boolean hasRingOnHand(boolean right) {
        for (int i = 0; i < SIZE; i++) {
            if (!getStackInSlot(i).isEmpty() && (fingerOf(i) < 5) == right) return true;
        }
        return false;
    }
}
