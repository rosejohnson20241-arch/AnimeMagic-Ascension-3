package com.animemagic.ascension;

import com.animemagic.ascension.item.ArcaneFocusItem;
import com.animemagic.ascension.item.LegendaryWeaponItem;
import com.animemagic.ascension.client.ArcaneControllerHud;
import com.animemagic.ascension.client.ArcaneKeyHandler;
import com.animemagic.ascension.client.ArcaneStaffColors;
import com.animemagic.ascension.client.ArcaneCastPose;
import com.animemagic.ascension.network.SelectSpellPayload;
import com.animemagic.ascension.network.SelectTechniquePayload;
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
import net.neoforged.neoforge.common.NeoForge;

@Mod(AnimeMagicAscension.MOD_ID)
public final class AnimeMagicAscension {
    public static final String MOD_ID = "animemagic";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<Item, ArcaneFocusItem> ARCANE_FOCUS =
            ITEMS.register("arcane_focus", () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item, ArcaneFocusItem> ASTRAL_STAFF = staff("astral_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> VOID_STAFF = staff("void_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> INFERNO_STAFF = staff("inferno_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> CELESTIAL_STAFF = staff("celestial_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> THUNDER_STAFF = staff("thunder_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> FROST_STAFF = staff("frost_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> NATURE_STAFF = staff("nature_staff");
    public static final DeferredHolder<Item, ArcaneFocusItem> BLOOD_STAFF = staff("blood_staff");
    public static final DeferredHolder<Item, LegendaryWeaponItem> INFERNO_BLADE = weapon("inferno_blade", LegendaryWeaponItem.Weapon.INFERNO_BLADE);
    public static final DeferredHolder<Item, LegendaryWeaponItem> VOID_REAPER = weapon("void_reaper", LegendaryWeaponItem.Weapon.VOID_REAPER);
    public static final DeferredHolder<Item, LegendaryWeaponItem> HEAVENS_WRATH = weapon("heavens_wrath", LegendaryWeaponItem.Weapon.HEAVENS_WRATH);
    public static final DeferredHolder<Item, LegendaryWeaponItem> THUNDER_SOVEREIGN = weapon("thunder_sovereign", LegendaryWeaponItem.Weapon.THUNDER_SOVEREIGN);
    public static final DeferredHolder<Item, LegendaryWeaponItem> ECLIPSE_DUAL_BLADES = weapon("eclipse_dual_blades", LegendaryWeaponItem.Weapon.ECLIPSE_DUAL_BLADES);
    public static final DeferredHolder<Item, LegendaryWeaponItem> WORLDBREAKER_GREATSWORD = weapon("worldbreaker_greatsword", LegendaryWeaponItem.Weapon.WORLDBREAKER_GREATSWORD);
    public static final DeferredHolder<Item, LegendaryWeaponItem> CHRONOS_DAGGERS = weapon("chronos_daggers", LegendaryWeaponItem.Weapon.CHRONOS_DAGGERS);
    public static final DeferredHolder<Item, LegendaryWeaponItem> PHOENIX_BOW = weapon("phoenix_bow", LegendaryWeaponItem.Weapon.PHOENIX_BOW);

    private static DeferredHolder<Item, ArcaneFocusItem> staff(String id) {
        return ITEMS.register(id, () -> new ArcaneFocusItem(new Item.Properties().stacksTo(1)));
    }

    private static DeferredHolder<Item, LegendaryWeaponItem> weapon(String id, LegendaryWeaponItem.Weapon type) {
        return ITEMS.register(id, () -> new LegendaryWeaponItem(type, new Item.Properties().stacksTo(1).fireResistant()));
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_TAB =
            TABS.register("magic", () -> CreativeModeTab.builder()
                    .title(Component.literal("Anime Magic"))
                    .icon(() -> new ItemStack(ARCANE_FOCUS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ARCANE_FOCUS.get());
                        output.accept(ASTRAL_STAFF.get());
                        output.accept(VOID_STAFF.get());
                        output.accept(INFERNO_STAFF.get());
                        output.accept(CELESTIAL_STAFF.get());
                        output.accept(THUNDER_STAFF.get());
                        output.accept(FROST_STAFF.get());
                        output.accept(NATURE_STAFF.get());
                        output.accept(BLOOD_STAFF.get());
                        output.accept(INFERNO_BLADE.get());
                        output.accept(VOID_REAPER.get());
                        output.accept(HEAVENS_WRATH.get());
                        output.accept(THUNDER_SOVEREIGN.get());
                        output.accept(ECLIPSE_DUAL_BLADES.get());
                        output.accept(WORLDBREAKER_GREATSWORD.get());
                        output.accept(CHRONOS_DAGGERS.get());
                        output.accept(PHOENIX_BOW.get());
                    }).build());

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(SelectSpellPayload.TYPE, SelectSpellPayload.STREAM_CODEC, SelectSpellPayload::handle)
                .playToServer(SelectTechniquePayload.TYPE, SelectTechniquePayload.STREAM_CODEC, SelectTechniquePayload::handle);
    }

    public AnimeMagicAscension(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(AnimeMagicAscension::registerPayloads);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcaneControllerHud.register(modBus);
            ArcaneKeyHandler.register(modBus);
            modBus.addListener(ArcaneStaffColors::register);
            NeoForge.EVENT_BUS.addListener(ArcaneCastPose::onRenderPlayer);
        }
    }
}
