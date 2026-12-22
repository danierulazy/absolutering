package com.absoluterings.ring;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class RingItem extends Item {
    public final RingType type;

    public RingItem(RingType type) {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
        this.type = type;
    }
}
