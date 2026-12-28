package com.animemagic.ascension;

import com.animemagic.ascension.item.ArcaneFocusItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryObject;

@Mod(AnimeMagicAscension.MOD_ID)
public final class AnimeMagicAscension {
    public static final String MOD_ID = "animemagic";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final RegistryObject<Item> ARCANE_FOCUS = ITEMS.register(
            "arcane_focus", () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<CreativeModeTab> MAGIC_TAB = TABS.register("magic",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Anime Magic"))
                    .icon(() -> new ItemStack(ARCANE_FOCUS.get()))
                    .displayItems((parameters, output) -> output.accept(ARCANE_FOCUS.get()))
                    .build());

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
