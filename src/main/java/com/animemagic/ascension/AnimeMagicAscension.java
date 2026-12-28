
package com.animemagic.ascension;

import com.animemagic.ascension.item.ArcaneFocusItem;
import com.animemagic.ascension.client.ArcaneControllerHud;
import com.animemagic.ascension.client.ArcaneKeyHandler;
import com.animemagic.ascension.client.ArcaneStaffColors;
import com.animemagic.ascension.network.SelectSpellPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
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

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(SelectSpellPayload.TYPE, SelectSpellPayload.STREAM_CODEC, SelectSpellPayload::handle);
    }

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(AnimeMagicAscension::registerPayloads);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcaneControllerHud.register(modBus);
            ArcaneKeyHandler.register(modBus);
            modBus.addListener(ArcaneStaffColors::register);
        }
    }
}
