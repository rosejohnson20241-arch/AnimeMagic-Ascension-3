
package com.animemagic.ascension;

import com.animemagic.ascension.item.ArcaneFocusItem;
import java.util.ArrayList;
import java.util.List;
import com.animemagic.ascension.client.ArcaneControllerHud;
import com.animemagic.ascension.client.ArcaneKeyHandler;
import com.animemagic.ascension.client.ArcaneStaffColors;
import com.animemagic.ascension.network.SelectSpellPayload;
import com.animemagic.ascension.network.CastAnimationPayload;
import com.animemagic.ascension.client.ArcaneCastRenderer;
import net.neoforged.neoforge.common.NeoForge;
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
            ITEMS.register("arcane_focus", () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1)));
    public static final List<DeferredHolder<Item, ArcaneFocusItem>> ELEMENTAL_STAVES = new ArrayList<>();
    private static final String[] STAFF_IDS = {
            "astral", "void", "crimson", "celestial", "solar", "frost", "thunder", "dragon",
            "lunar", "spirit", "inferno", "phantom", "aether", "starfall", "shadow", "radiant",
            "comet", "wind", "soul", "glacial", "meteor", "arcane", "phoenix", "gravity",
            "eclipse", "prismatic", "verdant", "dragon_nova", "judgement", "ascension"
    };
    static {
        for (int i = 0; i < STAFF_IDS.length; i++) {
            final int spell = i;
            ELEMENTAL_STAVES.add(ITEMS.register(STAFF_IDS[i] + "_staff",
                    () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1), spell)));
        }
    }
    public static boolean isMagicStaff(Item item) {
        if (item == ARCANE_FOCUS.get()) return true;
        for (DeferredHolder<Item, ArcaneFocusItem> staff : ELEMENTAL_STAVES) {
            if (item == staff.get()) return true;
        }
        return false;
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_TAB =
            TABS.register("magic", () -> CreativeModeTab.builder()
                    .title(Component.literal("Anime Magic"))
                    .icon(() -> new ItemStack(ARCANE_FOCUS.get()))
                    .displayItems((parameters, output) ->
                            {
                                output.accept(ARCANE_FOCUS.get());
                                ELEMENTAL_STAVES.forEach(staff -> output.accept(staff.get()));
                            })
                    .build());

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(SelectSpellPayload.TYPE, SelectSpellPayload.STREAM_CODEC, SelectSpellPayload::handle)
                .playToClient(CastAnimationPayload.TYPE, CastAnimationPayload.STREAM_CODEC,
                        (payload, context) -> {
                            if (FMLEnvironment.dist == Dist.CLIENT) {
                                ArcaneCastRenderer.receive(payload);
                            }
                        });
    }

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(AnimeMagicAscension::registerPayloads);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcaneControllerHud.register(modBus);
            NeoForge.EVENT_BUS.addListener(ArcaneCastRenderer::render);
            ArcaneKeyHandler.register(modBus);
            modBus.addListener(ArcaneStaffColors::register);
        }
    }
}
