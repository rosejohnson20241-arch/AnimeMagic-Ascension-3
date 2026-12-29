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

        // Distinct wind-up, release and recovery for each Void technique.
        switch (state.technique()) {
            case 0 -> {
                float draw = (float) Math.sin(Math.PI * Math.min(1.0F, t * 1.35F));
                staffArm.xRot += -1.15F + 0.95F * smooth - 0.38F * draw;
                staffArm.yRot += -sign * (0.22F + 0.28F * draw);
                staffArm.zRot += -sign * (0.18F + 0.48F * draw);
                supportArm.xRot -= 0.45F * (1.0F - smooth);
                model.body.yRot += sign * 0.18F * beat;
            }
            case 1 -> {
                staffArm.xRot += -1.05F + 0.22F * pulse;
                staffArm.zRot += -sign * (0.30F + 0.22F * pulse);
                supportArm.xRot += -0.55F * smooth;
                supportArm.yRot += sign * 0.48F * beat;
                model.body.yRot += sign * 0.16F * pulse;
            }
            default -> {
                float charge = t < 0.72F ? t / 0.72F : 1.0F - (t - 0.72F) / 0.28F;
                float lift = Math.max(0.0F, charge);
                staffArm.xRot += -1.0F - 0.85F * lift + 0.18F * pulse;
                staffArm.zRot += -sign * 0.25F * beat;
                supportArm.xRot += -0.72F * lift;
                supportArm.yRot += sign * 0.20F * beat;
                model.body.xRot -= 0.13F * beat;
            }
        }

        // Orbiting portal filaments and a pulsing core follow the staff hand.
        Vec3 look = player.getLookAngle().normalize();
        Vec3 side = new Vec3(-look.z, 0.0D, look.x).normalize().scale(right ? 0.34D : -0.34D);
        Vec3 hand = player.position().add(0.0D, player.getBbHeight() * 0.73D, 0.0D)
                .add(look.scale(0.42D)).add(side);
        // RenderPlayerEvent fires every frame; emit particles at most once per game tick.
        if (state.beginParticleTick((int) (player.level().getGameTime() - state.startedAt()))) {
            double radius = 0.19D + 0.10D * beat;
            for (int i = 0; i < 3; i++) {
                double angle = age * (0.32D + i * 0.09D) + i * TAU / 3.0D;
                double y = Math.sin(angle * 1.7D) * 0.17D;
                player.level().addParticle(ParticleTypes.PORTAL,
                        hand.x + Math.cos(angle) * radius, hand.y + y,
                        hand.z + Math.sin(angle) * radius, 0.0D, 0.025D, 0.0D);
            }
            player.level().addParticle(ParticleTypes.END_ROD,
                    hand.x, hand.y + 0.04D * pulse, hand.z, 0.0D, 0.015D, 0.0D);
            if (state.technique() == 2 && age > 10.0F) {
                player.level().addParticle(ParticleTypes.REVERSE_PORTAL,
                        hand.x, hand.y, hand.z, 0.0D, 0.035D, 0.0D);
            }
        }

        // Technique-specific cinematic accents. These are client cosmetics; damage remains
        // server-authoritative in ArcaneFocusItem.
        Vec3 forward = look.scale(0.65D);
        if (state.technique() == 0 && age > 5.0F && age < 18.0F) {
            // A curved violet blade traces out from the staff during the rift-cut.
            float progress = (age - 5.0F) / 13.0F;
            for (int i = 0; i < 7; i++) {
                double a = -1.25D + (i / 6.0D) * 2.5D + progress * 0.35D;
                Vec3 p = hand.add(forward).add(side.scale(Math.sin(a) * 0.9D))
                        .add(0.0D, Math.cos(a) * 0.48D, 0.0D);
                player.level().addParticle(ParticleTypes.PORTAL, p.x, p.y, p.z,
                        -look.x * 0.025D, 0.01D, -look.z * 0.025D);
            }
        } else if (state.technique() == 1 && age > 3.0F && age < 22.0F) {
            // Two small gate-rings orbit the casting point in opposite directions.
            float phase = age * 0.19F;
            for (int gate = 0; gate < 2; gate++) {
                double direction = gate == 0 ? 1.0D : -1.0D;
                Vec3 center = hand.add(look.scale(0.75D)).add(side.scale(direction * 0.8D));
                for (int i = 0; i < 4; i++) {
                    double a = phase * direction + i * Math.PI / 2.0D;
                    Vec3 p = center.add(side.scale(Math.cos(a) * 0.32D))
                            .add(0.0D, Math.sin(a) * 0.52D, 0.0D);
                    player.level().addParticle(ParticleTypes.REVERSE_PORTAL,
                            p.x, p.y, p.z, 0.0D, 0.018D, 0.0D);
                }
            }
        } else if (state.technique() == 2 && age > 2.0F && age < 23.0F) {
            // Layered rings contract into the staff core before the implosion flash.
            float charge = Math.min(1.0F, age / 18.0F);
            for (int ring = 0; ring < 3; ring++) {
                double radius = (0.85D - charge * 0.48D) + ring * 0.16D;
                double a = age * (0.12D + ring * 0.035D) + ring * TAU / 3.0D;
                Vec3 p = hand.add(look.scale(0.45D))
                        .add(side.scale(Math.cos(a) * radius))
                        .add(0.0D, Math.sin(a) * radius, 0.0D);
                player.level().addParticle(ParticleTypes.REVERSE_PORTAL,
                        p.x, p.y, p.z, -side.x * 0.02D, -0.025D, -side.z * 0.02D);
            }
            if (age > 15.0F && age < 18.0F) {
                player.level().addParticle(ParticleTypes.FLASH,
                        hand.x, hand.y, hand.z, 0.0D, 0.0D, 0.0D);
            }
        }
    }
}
