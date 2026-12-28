
package com.animemagic.ascension.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ArcaneFocusItem extends Item {
    private static final String SPELL_TAG = "AnimeMagicSpell";

    private static final String[] SPELLS = {
        "Astral Burst",
        "Void Step",
        "Crimson Arc",
        "Celestial Guard"
    };

    public ArcaneFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {

        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        int selected = player.getPersistentData().getInt(SPELL_TAG);

        if (player.isCrouching()) {
            selected = (selected + 1) % SPELLS.length;
            player.getPersistentData().putInt(SPELL_TAG, selected);

            player.displayClientMessage(
                Component.literal("§b✦ §f" + SPELLS[selected] + " selected"),
                true
            );

            level.playSound(null, player.blockPosition(),
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS, 0.7F, 1.25F);
        } else {
            cast((ServerLevel) level, player, selected);
        }

        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private void cast(ServerLevel level, Player player, int spell) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.position().add(
            0, player.getBbHeight() * 0.65, 0
        );

        switch (spell) {
            case 0 -> astralBurst(level, player, origin);
            case 1 -> voidStep(level, player, look);
            case 2 -> crimsonArc(level, player, origin, look);
            default -> celestialGuard(level, player, origin);
        }
    }

    private void astralBurst(
            ServerLevel level, Player player, Vec3 origin) {

        level.sendParticles(ParticleTypes.END_ROD,
            origin.x, origin.y, origin.z,
            90, 1.8, 1.2, 1.8, 0.12);

        level.sendParticles(ParticleTypes.FLASH,
            origin.x, origin.y, origin.z,
            1, 0, 0, 0, 0);

        damageRadius(level, player, 5.5, 9.0F, 1.1);
    }

    private void voidStep(
            ServerLevel level, Player player, Vec3 look) {

        Vec3 start = player.position();
        Vec3 destination = start;

        for (int i = 1; i <= 12; i++) {
            Vec3 candidate = start.add(look.scale(i * 0.65));
            AABB moved = player.getBoundingBox()
                .move(candidate.subtract(start));

            if (!level.noCollision(player, moved)) break;
            destination = candidate;
        }

        if (destination.distanceToSqr(start) > 0.25) {
            level.sendParticles(ParticleTypes.PORTAL,
                start.x, start.y + 1, start.z,
                55, 0.5, 0.8, 0.5, 0.8);

            player.teleportTo(
                destination.x, destination.y, destination.z
            );

            level.sendParticles(ParticleTypes.PORTAL,
                destination.x, destination.y + 1, destination.z,
                65, 0.6, 0.9, 0.6, 0.9);

            level.playSound(null, player.blockPosition(),
                SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.9F, 1.2F);
        }
    }

    private void crimsonArc(
            ServerLevel level, Player player,
            Vec3 origin, Vec3 look) {

        for (int step = 1; step <= 14; step++) {
            Vec3 point = origin.add(look.scale(step * 0.65));

            level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                point.x, point.y, point.z,
                2, 0.25, 0.25, 0.25, 0);

            level.sendParticles(ParticleTypes.FLAME,
                point.x, point.y, point.z,
                8, 0.35, 0.25, 0.35, 0.025);
        }

        AABB path = player.getBoundingBox()
            .expandTowards(look.scale(9)).inflate(1.5);

        List<LivingEntity> targets =
            level.getEntitiesOfClass(LivingEntity.class, path,
                entity -> entity != player && entity.isAlive());

        for (LivingEntity target : targets) {
            Vec3 direction =
                target.position().subtract(origin).normalize();

            if (direction.dot(look) > 0.45) {
                target.hurt(level.damageSources().magic(), 7.0F);
                target.knockback(0.9, -look.x, -look.z);
            }
        }
    }

    private void celestialGuard(
            ServerLevel level, Player player, Vec3 origin) {

        player.addEffect(new MobEffectInstance(
            MobEffects.DAMAGE_RESISTANCE, 180, 1));

        player.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SPEED, 180, 1));

        player.addEffect(new MobEffectInstance(
            MobEffects.REGENERATION, 100, 0));

        level.sendParticles(ParticleTypes.END_ROD,
            origin.x, origin.y, origin.z,
            100, 0.9, 1.0, 0.9, 0.08);

        level.sendParticles(ParticleTypes.ENCHANT,
            origin.x, origin.y, origin.z,
            80, 1.0, 1.0, 1.0, 1.0);
    }

    private void damageRadius(
            ServerLevel level, Player player,
            double radius, float damage, double knockback) {

        AABB area = player.getBoundingBox().inflate(radius);

        for (LivingEntity target :
                level.getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != player && entity.isAlive())) {

            target.hurt(level.damageSources().magic(), damage);

            Vec3 away = target.position()
                .subtract(player.position()).normalize();

            target.knockback(knockback, -away.x, -away.z);
        }
    }
}
