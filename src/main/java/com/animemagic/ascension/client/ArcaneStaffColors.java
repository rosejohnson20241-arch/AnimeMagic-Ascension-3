package com.animemagic.ascension.client;

import com.animemagic.ascension.AnimeMagicAscension;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

public final class ArcaneStaffColors {
    private ArcaneStaffColors() {}

    public static void register(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 1 ? 0x8D5CFF : 0xFFFFFF,
                AnimeMagicAscension.VOID_STAFF.get());
    }
}