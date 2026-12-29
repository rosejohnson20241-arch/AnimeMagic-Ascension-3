package com.animemagic.ascension.client;

import com.animemagic.ascension.network.CastAnimationPayload;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Short, spell-shaped third-person casting poses. The server broadcasts the cast packet,
 * so every tracking client renders the same motion for the caster.
 */
public final class ArcaneCastRenderer {
    private record CastState(int spell, int technique, long startedAt) {}
    private static final Map<Integer, CastState> ACTIVE_CASTS = new ConcurrentHashMap<>();

    private ArcaneCastRenderer() {}

    public static void receive(CastAnimationPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        ACTIVE_CASTS.put(payload.entityId(), new CastState(
                Math.floorMod(payload.spell(), 30),
                Math.floorMod(payload.technique(), 3),
                minecraft.level.getGameTime()));
    }

    public static void render(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        CastState state = ACTIVE_CASTS.get(player.getId());
        if (state == null) return;

        float age = (float) (player.level().getGameTime() - state.startedAt())
                + event.getPartialTick();
        if (age < 0 || age >= 18.0F) {
            ACTIVE_CASTS.remove(player.getId(), state);
            return;
        }

        float progress = age / 18.0F;
        float envelope = (float) Math.sin(Math.PI * progress);
        float pulse = (float) Math.sin(progress * Math.PI * 3.0F);
        float lean;
        float twist;
        switch (state.technique()) {
            case 1 -> {
                lean = 0.10F + 0.13F * pulse;
                twist = 0.18F * pulse;
            }
            case 2 -> {
                // A deliberate charge, release, and recovery silhouette for finishers.
                float charge = progress < 0.55F ? progress / 0.55F : (1.0F - progress) / 0.45F;
                lean = 0.22F * Math.max(0.0F, charge) * (progress < 0.55F ? -1.0F : 1.0F);
                twist = 0.12F * pulse;
            }
            default -> {
                lean = -0.17F * envelope;
                twist = 0.08F * pulse;
            }
        }

        var pose = event.getPoseStack();
        // The event shares the renderer's active pose stack; leave the transformed
        // pose in place for this player's render pass (the renderer owns its push/pop).
        pose.translate(0.0D, 0.95D, 0.0D);
        pose.mulPose(Axis.YP.rotation(twist));
        pose.mulPose(Axis.ZP.rotation(lean));
        pose.translate(0.0D, -0.95D, 0.0D);

        // Local client-side motes follow the synchronized cast, supplementing the
        // server-authored combat particles without changing gameplay or hit detection.
        if (((int) age) % 3 == 0) {
            Vec3 hand = player.position().add(0.0D, player.getBbHeight() * 0.68D, 0.0D)
                    .add(player.getLookAngle().scale(0.42D));
            ParticleOptions particle = particleFor(state.spell());
            double angle = age * 0.72D;
            double radius = 0.22D + 0.08D * envelope;
            player.level().addParticle(particle,
                    hand.x + Math.cos(angle) * radius,
                    hand.y + Math.sin(angle * 1.3D) * 0.12D,
                    hand.z + Math.sin(angle) * radius,
                    0.0D, 0.015D, 0.0D);
        }
    }

    private static ParticleOptions particleFor(int spell) {
        return switch (spell) {
            case 1, 11, 14, 23 -> ParticleTypes.PORTAL;
            case 2, 10, 27 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 4, 7, 24 -> ParticleTypes.FLAME;
            case 5, 19 -> ParticleTypes.SNOWFLAKE;
            case 6, 28 -> ParticleTypes.ELECTRIC_SPARK;
            case 8 -> ParticleTypes.WAX_ON;
            case 9, 18 -> ParticleTypes.SOUL;
            case 17 -> ParticleTypes.CLOUD;
            case 21 -> ParticleTypes.ENCHANT;
            case 25 -> ParticleTypes.FIREWORK;
            case 26 -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.END_ROD;
        };
    }
}
