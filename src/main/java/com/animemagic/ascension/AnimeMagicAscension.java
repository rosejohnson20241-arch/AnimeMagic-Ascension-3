package com.animemagic.ascension;

import com.animemagic.ascension.client.ArcaneCastRenderer;
import com.animemagic.ascension.client.ArcaneControllerHud;
import com.animemagic.ascension.client.ArcaneStaffColors;
import com.animemagic.ascension.item.ArcaneFocusItem;
import com.animemagic.ascension.network.CastAnimationPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(AnimeMagicAscension.MOD_ID)
public final class AnimeMagicAscension {
    public static final String MOD_ID = "animemagic";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    /** The sole playable power during the focused Void development phase. */
    public static final DeferredHolder<Item, ArcaneFocusItem> VOID_STAFF =
            ITEMS.register("void_staff", () ->
                    new ArcaneFocusItem(new Item.Properties().stacksTo(1), 1));

    public static boolean isMagicStaff(Item item) {
        return item == VOID_STAFF.get();
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_TAB =
            TABS.register("magic", () -> CreativeModeTab.builder()
                    .title(Component.literal("Anime Magic: Void"))
                    .icon(() -> new ItemStack(VOID_STAFF.get()))
                    .displayItems((parameters, output) -> output.accept(VOID_STAFF.get()))
                    .build());

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(CastAnimationPayload.TYPE,
                CastAnimationPayload.STREAM_CODEC, (payload, context) -> {
                    if (FMLEnvironment.dist == Dist.CLIENT) ArcaneCastRenderer.receive(payload);
                });
    }

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(AnimeMagicAscension::registerPayloads);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcaneControllerHud.register(modBus);
            NeoForge.EVENT_BUS.addListener(ArcaneCastRenderer::render);
            modBus.addListener(ArcaneStaffColors::register);
        }
    }
}