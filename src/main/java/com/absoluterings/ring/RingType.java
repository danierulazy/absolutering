package com.absoluterings.ring;

import java.util.Locale;

/** Warna: logam utama, logam aksen, batu inti (RGB). */
public enum RingType {
    TIME(0xC9CED6, 0xD9B44A, 0x2456D6),
    SPACE(0x1C1A24, 0xB9BEC9, 0x9B59E0),
    SUN(0xE8B62C, 0xE8701A, 0xE0242A),
    MOON(0xCDD4E0, 0xF4F6FA, 0xA9CBEF),
    FORTUNE(0x17874A, 0xE5BD45, 0x35E07A),
    CALAMITY(0x1A1717, 0x6E6A6A, 0x8E1420),
    EVIL(0x141018, 0x4B1B5E, 0x5A1040),
    CREATION(0xF5F3EC, 0xE6C35A, 0xBFE6FF),
    DESTRUCTION(0x1B1919, 0x6B1111, 0x3A3A44),
    LIFE(0x2E9E48, 0xE3C255, 0xB6E64A),
    DEATH(0x18181B, 0xAEB3BA, 0x2B2B31),
    FATE(0xE3BC4E, 0xC6CBD4, 0xA46BFF),
    VOID(0x07060A, 0x23113B, 0x3B1470),
    CAUSALITY(0xE0B64C, 0xC8CCD4, 0x8E5FB8);

    public final int metal, accent, gem;

    RingType(int metal, int accent, int gem) {
        this.metal = metal;
        this.accent = accent;
        this.gem = gem;
    }

    public String itemName() {
        return name().toLowerCase(Locale.ROOT) + "_ring";
    }
}
