package com.animemagic.ascension.client;

import com.animemagic.ascension.network.CastAnimationPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side third-person staff casting animation. Cast state is sent by the server
 * to the caster and tracking clients, so other players see the same arm choreography.
 */
public final class ArcaneCastRenderer {
    private record CastState(int spell, int technique, long startedAt) {}
    private static final Map<Integer, CastState> ACTIVE_CASTS = new ConcurrentHashMap<>();
    private static final float TAU = (float) (Math.PI * 2.0);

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
        if (age < 0.0F || age >= 22.0F) {
            ACTIVE_CASTS.remove(player.getId(), state);
            return;
        }

        // The model is prepared before this event. Animate its actual arm joints rather
        // than rotating the whole player, which previously produced a barely visible lean.
        PlayerModel<?> model = event.getRenderer().getModel();
        float t = age / 22.0F;
        float smooth = t * t * (3.0F - 2.0F * t);
        float beat = (float) Math.sin(Math.PI * t);
        float fastBeat = (float) Math.sin(TAU * t * 1.5F);
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        var staffArm = right ? model.rightArm : model.leftArm;
        var supportArm = right ? model.leftArm : model.rightArm;

        float castReach = switch (state.technique()) {
            case 1 -> 0.82F + 0.28F * fastBeat;
            case 2 -> t < 0.58F ? -0.95F * (t / 0.58F) : 1.25F * ((t - 0.58F) / 0.42F);
            default -> -0.65F + 1.65F * smooth;
        };
        float spellAccent = switch (state.spell()) {
            case 1, 11, 14, 23 -> -0.28F; // void / shadow: sharp, inward motion
            case 5, 19 -> 0.22F;          // frost: lifted, precise gesture
            case 6, 28 -> 0.38F;          // lightning: abrupt raised strike
            case 7, 10, 27 -> -0.18F;     // fire: forceful forward drive
            case 3, 12, 22, 29 -> 0.12F;  // barriers / ascension: open stance
            default -> 0.0F;
        };

        staffArm.xRot += -1.05F + castReach + spellAccent * beat;
        staffArm.yRot += (right ? -1.0F : 1.0F) * (0.16F + 0.22F * fastBeat);
        staffArm.zRot += (right ? -1.0F : 1.0F) * (0.12F + 0.18F * beat);
        supportArm.xRot += -0.62F - 0.42F * beat;
        supportArm.yRot += (right ? 1.0F : -1.0F) * (0.25F + 0.16F * fastBeat);
        supportArm.zRot += (right ? 1.0F : -1.0F) * (0.18F + 0.10F * beat);

        // Void has its own compact, sharp choreography: gather, tear open, collapse.
        if (state.spell() == 1) {
            if (state.technique() == 0) {
                staffArm.xRot -= 0.42F * beat;
                staffArm.zRot += (right ? -1.0F : 1.0F) * 0.48F * beat;
                supportArm.xRot -= 0.35F * (1.0F - smooth);
                model.body.yRot += (right ? 1.0F : -1.0F) * 0.16F * beat;
            } else if (state.technique() == 1) {
                staffArm.xRot -= 0.55F * (1.0F - smooth);
                supportArm.xRot -= 0.52F * smooth;
                supportArm.yRot += (right ? -1.0F : 1.0F) * 0.42F * beat;
                model.body.xRot += 0.08F * fastBeat;
            } else {
                float gather = t < 0.68F ? t / 0.68F : 1.0F - (t - 0.68F) / 0.32F;
                staffArm.xRot -= 0.88F * Math.max(0.0F, gather);
                supportArm.xRot -= 0.72F * Math.max(0.0F, gather);
                staffArm.zRot += (right ? -1.0F : 1.0F) * 0.22F * beat;
                model.body.xRot -= 0.12F * beat;
            }
        }

        // Finisher gestures lift both arms into a readable charge, then snap them down.
        if (state.technique() == 2) {
            float charge = t < 0.58F ? t / 0.58F : 1.0F - (t - 0.58F) / 0.42F;
            float lift = Math.max(0.0F, charge);
            staffArm.xRot -= 0.72F * lift;
            supportArm.xRot -= 0.88F * lift;
            model.body.xRot += 0.10F * beat;
        } else if (state.technique() == 1) {
            model.body.yRot += 0.12F * fastBeat;
            staffArm.zRot += 0.20F * fastBeat;
        } else {
            model.body.xRot -= 0.08F * beat;
        }

        // Elemental motes orbit the staff hand on every tracking client.
        if (((int) age) % 2 == 0) {
            Vec3 forward = player.getLookAngle().normalize();
            Vec3 side = new Vec3(-forward.z, 0.0D, forward.x).normalize()
                    .scale(right ? 0.28D : -0.28D);
            Vec3 hand = player.position().add(0.0D, player.getBbHeight() * 0.72D, 0.0D)
                    .add(forward.scale(0.38D)).add(side);
            double angle = age * 0.82D;
            double radius = 0.16D + 0.14D * beat;
            ParticleOptions particle = particleFor(state.spell());
            player.level().addParticle(particle,
                    hand.x + Math.cos(angle) * radius,
                    hand.y + Math.sin(angle * 1.4D) * 0.16D,
                    hand.z + Math.sin(angle) * radius,
                    0.0D, 0.018D, 0.0D);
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
