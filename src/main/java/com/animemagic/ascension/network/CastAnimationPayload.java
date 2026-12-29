package com.animemagic.ascension.network;

import com.animemagic.ascension.AnimeMagicAscension;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CastAnimationPayload(int entityId, int spell, int technique) implements CustomPacketPayload {
    public static final Type<CastAnimationPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AnimeMagicAscension.MOD_ID, "cast_animation"));
    public static final StreamCodec<ByteBuf, CastAnimationPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CastAnimationPayload::entityId,
            ByteBufCodecs.VAR_INT, CastAnimationPayload::spell,
            ByteBufCodecs.VAR_INT, CastAnimationPayload::technique,
            CastAnimationPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
