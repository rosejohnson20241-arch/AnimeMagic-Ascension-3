package com.animemagic.ascension.client;

import com.animemagic.ascension.network.CastAnimationPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Third-person Void casting choreography and client-side rift trails. */
public final class ArcaneCastRenderer {
    private static final class CastState {
        private final int technique;
        private final long startedAt;
        private int lastParticleTick = -1;

        private CastState(int technique, long startedAt) {
            this.technique = technique;
            this.startedAt = startedAt;
        }

        private boolean beginParticleTick(int ageTick) {
            if (lastParticleTick == ageTick) return false;
            lastParticleTick = ageTick;
            return true;
        }

        private int technique() { return technique; }
        private long startedAt() { return startedAt; }
    }
    private static final Map<Integer, CastState> ACTIVE_CASTS = new ConcurrentHashMap<>();
    private static final float TAU = (float) (Math.PI * 2.0F);

    private ArcaneCastRenderer() {}

    public static void receive(CastAnimationPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || payload.spell() != 1) return;
        ACTIVE_CASTS.put(payload.entityId(), new CastState(
                Math.floorMod(payload.technique(), 3), minecraft.level.getGameTime()));
    }

    public static void render(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        CastState state = ACTIVE_CASTS.get(player.getId());
        if (state == null) return;

        float age = (float) (player.level().getGameTime() - state.startedAt())
                + event.getPartialTick();
        if (age < 0.0F || age >= 24.0F) {
            ACTIVE_CASTS.remove(player.getId(), state);
            return;
        }

        float t = age / 24.0F;
        float smooth = t * t * (3.0F - 2.0F * t);
        float beat = (float) Math.sin(Math.PI * t);
        float pulse = (float) Math.sin(t * TAU * 2.0F);
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        PlayerModel<?> model = event.getRenderer().getModel();
        var staffArm = right ? model.rightArm : model.leftArm;
        var supportArm = right ? model.leftArm : model.rightArm;
        float sign = right ? 1.0F : -1.0F;

        // Rift Dash: draw the staff back, cut across the body, then recover.
        float draw = (float) Math.sin(Math.PI * Math.min(1.0F, t * 1.35F));
        staffArm.xRot += -1.15F + 0.95F * smooth - 0.38F * draw;
        staffArm.yRot += -sign * (0.22F + 0.28F * draw);
        staffArm.zRot += -sign * (0.18F + 0.48F * draw);
        supportArm.xRot -= 0.45F * (1.0F - smooth);
        model.body.yRot += sign * 0.18F * beat;

        Vec3 look = player.getLookAngle().normalize();
        Vec3 side = new Vec3(-look.z, 0.0D, look.x);
        if (side.lengthSqr() < 1.0E-5D) side = new Vec3(1.0D, 0.0D, 0.0D);
        side = side.normalize().scale(right ? 0.34D : -0.34D);
        Vec3 hand = player.position().add(0.0D, player.getBbHeight() * 0.73D, 0.0D)
                .add(look.scale(0.42D)).add(side);

        // RenderPlayerEvent fires every frame; keep every particle effect tick-rate bounded.
        if (state.beginParticleTick((int) (player.level().getGameTime() - state.startedAt()))) {
            double radius = 0.19D + 0.10D * beat;
            for (int i = 0; i < 5; i++) {
                double angle = age * (0.32D + i * 0.09D) + i * TAU / 5.0D;
                double y = Math.sin(angle * 1.7D) * 0.17D;
                player.level().addParticle(ParticleTypes.PORTAL,
                        hand.x + Math.cos(angle) * radius, hand.y + y,
                        hand.z + Math.sin(angle) * radius, 0.0D, 0.025D, 0.0D);
            }
            player.level().addParticle(ParticleTypes.END_ROD,
                    hand.x, hand.y + 0.04D * pulse, hand.z, 0.0D, 0.015D, 0.0D);

            // A curved rift blade sweeps outward during the dash release.
            if (age > 5.0F && age < 18.0F) {
                float progress = (age - 5.0F) / 13.0F;
                Vec3 forward = look.scale(0.65D);
                for (int i = 0; i < 11; i++) {
                    double a = -1.25D + (i / 10.0D) * 2.5D + progress * 0.35D;
                    Vec3 p = hand.add(forward).add(side.scale(Math.sin(a) * 0.9D))
                            .add(0.0D, Math.cos(a) * 0.48D, 0.0D);
                    player.level().addParticle(ParticleTypes.PORTAL, p.x, p.y, p.z,
                            -look.x * 0.025D, 0.01D, -look.z * 0.025D);
                }
            }
            if (age > 6.0F && age < 10.0F) {
                player.level().addParticle(ParticleTypes.FLASH,
                        hand.x + look.x * 0.7D, hand.y, hand.z + look.z * 0.7D,
                        0.0D, 0.0D, 0.0D);
            }
        }
    }
}
