package com.absoluterings;

import com.absoluterings.menu.RingMenu;
import com.absoluterings.net.Network;
import com.absoluterings.ring.RingItem;
import com.absoluterings.ring.RingType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.GeckoLib;

import java.util.EnumMap;
import java.util.Map;

@Mod(AbsoluteRings.ID)
public class AbsoluteRings {
    public static final String ID = "absoluterings";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final Map<RingType, RegistryObject<Item>> RINGS = new EnumMap<>(RingType.class);

    static {
        for (RingType type : RingType.values()) {
            RINGS.put(type, ITEMS.register(type.itemName(), () -> new RingItem(type)));
        }
    }

    public static final RegistryObject<MenuType<RingMenu>> RING_MENU =
            MENUS.register("ring_menu", () -> IForgeMenuType.create((id, inv, buf) -> new RingMenu(id, inv)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("rings", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.absoluterings"))
            .icon(() -> new ItemStack(RINGS.get(RingType.TIME).get()))
            .displayItems((params, out) -> RINGS.values().forEach(r -> out.accept(r.get())))
            .build());

    public AbsoluteRings() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        GeckoLib.initialize();
        Network.register();
    }
}
