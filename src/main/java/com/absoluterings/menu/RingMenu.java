package com.absoluterings.menu;

import com.absoluterings.AbsoluteRings;
import com.absoluterings.ring.RingCapability;
import com.absoluterings.ring.RingInventory;
import com.absoluterings.ring.RingItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class RingMenu extends AbstractContainerMenu {
    public static final int WIDTH = 222, HEIGHT = 222;
    /** Posisi GUI tiap slot, urutan sama dengan RingInventory. */
    public static final int[][] POS = {
            {118, 86}, {138, 52}, {156, 46}, {174, 52}, {192, 64},   // kanan
            {88, 86}, {68, 52}, {50, 46}, {32, 52}, {14, 64},        // kiri
            {138, 24}, {174, 24}, {68, 24}, {32, 24}                 // tumpukan
    };

    public RingMenu(int id, Inventory playerInv) {
        super(AbsoluteRings.RING_MENU.get(), id);
        Player player = playerInv.player;
        RingInventory found = RingCapability.get(player);
        RingInventory rings = found != null ? found : new RingInventory(null);

        for (int i = 0; i < RingInventory.SIZE; i++) {
            addSlot(new SlotItemHandler(rings, i, POS[i][0], POS[i][1]));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInv, col + row * 9 + 9, 31 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInv, col, 31 + col * 18, 198));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem().copy();
        ItemStack original = stack.copy();

        if (index < RingInventory.SIZE) {
            if (!moveItemStackTo(stack, RingInventory.SIZE, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!(stack.getItem() instanceof RingItem)
                    || !moveItemStackTo(stack, 0, RingInventory.SIZE, false)) return ItemStack.EMPTY;
        }
        slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }
}
