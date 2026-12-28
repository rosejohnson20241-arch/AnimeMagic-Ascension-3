package com.animemagic.ascension.client;

import com.animemagic.ascension.AnimeMagicAscension;
import com.animemagic.ascension.item.ArcaneFocusItem;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

public final class ArcaneStaffColors {
    private static final int[] SPELL_COLORS = {
        0x75D7FF, 0x8D5CFF, 0xE63255, 0x8FE8FF, 0xFFB52E,
        0x8BEAFF, 0xFFF04A, 0xFF7138, 0xB8A4FF, 0x65E6D0,
        0xFF5A21, 0xA45BFF, 0x6FE8FF, 0xFFE58A, 0x6B3C9C,
        0xFFF2A6, 0xFF9B55, 0x9AE8FF, 0xA98BFF, 0xB8F5FF,
        0xFF754A, 0xB99CFF, 0xFF9B38, 0xA78BFA, 0x6D4B9E,
        0xFF8DEB, 0x7DFFB2, 0xFF704A, 0xFFF5C4, 0xFFFFFF
    };

    private ArcaneStaffColors() {}

    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 1
                ? SPELL_COLORS[Math.floorMod(ArcaneFocusItem.getClientSelectedSpell(), SPELL_COLORS.length)]
                : 0xFFFFFF, AnimeMagicAscension.ARCANE_FOCUS.get(),
                AnimeMagicAscension.ASTRAL_STAFF.get(), AnimeMagicAscension.VOID_STAFF.get(),
                AnimeMagicAscension.INFERNO_STAFF.get(), AnimeMagicAscension.CELESTIAL_STAFF.get(),
                AnimeMagicAscension.THUNDER_STAFF.get(), AnimeMagicAscension.FROST_STAFF.get(),
                AnimeMagicAscension.NATURE_STAFF.get(), AnimeMagicAscension.BLOOD_STAFF.get());
    }
}
