package com.animemagic.ascension.client;

import com.animemagic.ascension.network.CastAnimationPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** Client-only entry points, loaded only on the physical client distribution. */
public final class ClientSetup {
    private ClientSetup() {}

    public static void register(IEventBus modBus) {
        ArcaneControllerHud.register(modBus);
        NeoForge.EVENT_BUS.addListener(ArcaneCastRenderer::render);
        modBus.addListener(ArcaneStaffColors::register);
    }

    public static void receive(CastAnimationPayload payload) {
        ArcaneCastRenderer.receive(payload);
    }
}
