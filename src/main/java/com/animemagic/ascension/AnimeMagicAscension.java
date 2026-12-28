
package com.animemagic.ascension;

import com.animemagic.ascension.item.ArcaneFocusItem;\nimport com.animemagic.ascension.client.ArcaneControllerHud;\nimport net.neoforged.fml.loading.FMLEnvironment;\nimport net.neoforged.api.distmarker.Dist;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(AnimeMagicAscension.MOD_ID)
public final class AnimeMagicAscension {

    public static final String MOD_ID = "animemagic";

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MOD_ID);

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<Item, ArcaneFocusItem> ARCANE_FOCUS =
            ITEMS.register("arcane_focus",
                    () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_TAB =
            TABS.register("magic", () -> CreativeModeTab.builder()
                    .title(Component.literal("Anime Magic"))
                    .icon(() -> new ItemStack(ARCANE_FOCUS.get()))
                    .displayItems((parameters, output) ->
                            output.accept(ARCANE_FOCUS.get()))
                    .build());

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);\n        if (FMLEnvironment.dist == Dist.CLIENT) {\n            ArcaneControllerHud.register(modBus);\n        }
    }
}
