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
import net.minecraft.world.InteractionHand;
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
        if (!AnimeMagicAscension.isMagicStaff(main.getItem()) && !AnimeMagicAscension.isMagicStaff(off.getItem())) return;
        int selected = Math.floorMod(payload.spell(), ArcaneFocusItem.spellCount());
        player.getPersistentData().putInt(ArcaneFocusItem.SPELL_TAG, selected);

        // Selecting a power equips its matching dedicated staff in the hand used to open
        // the menu. Keep the previous staff in inventory instead of silently deleting it.
        InteractionHand staffHand = AnimeMagicAscension.isMagicStaff(main.getItem())
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack previousStaff = player.getItemInHand(staffHand);
        ItemStack replacement = new ItemStack(AnimeMagicAscension.ELEMENTAL_STAVES.get(selected).get());
        if (previousStaff.getItem() != replacement.getItem()) {
            ItemStack previousCopy = previousStaff.copy();
            if (!player.getInventory().add(previousCopy)) {
                player.drop(previousCopy, false);
            }
            player.setItemInHand(staffHand, replacement);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                "§b✦ §f" + ArcaneFocusItem.spellName(selected) + " §7(" + (selected + 1) + "/30)"), true);
        player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.25F);
    }
}