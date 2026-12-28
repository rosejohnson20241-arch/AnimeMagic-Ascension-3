package com.animemagic.ascension.network;

import com.animemagic.ascension.AnimeMagicAscension;
import com.animemagic.ascension.item.ArcaneFocusItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SelectTechniquePayload(int technique) implements CustomPacketPayload {
    public static final Type<SelectTechniquePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AnimeMagicAscension.MOD_ID, "select_technique"));
    public static final StreamCodec<ByteBuf, SelectTechniquePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SelectTechniquePayload::technique, SelectTechniquePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectTechniquePayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (!(main.getItem() instanceof ArcaneFocusItem) && !(off.getItem() instanceof ArcaneFocusItem)) return;
        if (payload.technique() < 0 || payload.technique() > 2) return;
        player.getPersistentData().putInt(ArcaneFocusItem.TECHNIQUE_TAG, payload.technique());
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§bTechnique selected: §f" + (payload.technique() + 1)), true);
    }
}