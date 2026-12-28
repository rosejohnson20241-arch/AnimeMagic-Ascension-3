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

public record SelectSpellPayload(int spell) implements CustomPacketPayload {
    public static final Type<SelectSpellPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AnimeMagicAscension.MOD_ID, "select_spell"));
    public static final StreamCodec<ByteBuf, SelectSpellPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SelectSpellPayload::spell, SelectSpellPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SelectSpellPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean mainStaff = main.getItem() instanceof ArcaneFocusItem;
        boolean offStaff = off.getItem() instanceof ArcaneFocusItem;
        if (!mainStaff && !offStaff) return;
        int selected = Math.floorMod(payload.spell(), ArcaneFocusItem.spellCount());
        boolean allowed = (mainStaff && ArcaneFocusItem.canUseSpell(main, selected))
                || (offStaff && ArcaneFocusItem.canUseSpell(off, selected));
        if (!allowed) return;
        player.getPersistentData().putInt(ArcaneFocusItem.SPELL_TAG, selected);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§b✦ §f" + ArcaneFocusItem.spellName(selected) + " §7(" + (selected + 1) + "/30)"), true);
        player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.25F);
    }
}