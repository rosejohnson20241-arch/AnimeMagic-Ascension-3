package com.animemagic.ascension.item;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * First playable implementation of the legendary weapon family.
 * Sprint + use cycles three techniques; sneak + use unleashes the weapon ultimate.
 */
public final class LegendaryWeaponItem extends Item {
    private static final String COOLDOWN_PREFIX = "AnimeMagicWeaponCooldown_";
    private static final String TECHNIQUE_PREFIX = "AnimeMagicWeaponTechnique_";
    private final Weapon weapon;

    public enum Weapon {
        INFERNO_BLADE("Inferno Blade", ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, 12.0F, 6.0, 1.2),
        VOID_REAPER("Void Reaper", ParticleTypes.PORTAL, ParticleTypes.DRAGON_BREATH, 11.0F, 7.0, 1.0),
        HEAVENS_WRATH("Heaven's Wrath", ParticleTypes.END_ROD, ParticleTypes.FIREWORK, 10.0F, 6.5, 1.0),
        THUNDER_SOVEREIGN("Thunder Sovereign", ParticleTypes.ELECTRIC_SPARK, ParticleTypes.FLASH, 10.0F, 5.5, 1.5),
        ECLIPSE_DUAL_BLADES("Eclipse Dual Blades", ParticleTypes.PORTAL, ParticleTypes.SQUID_INK, 9.0F, 5.0, 1.8),
        WORLDBREAKER_GREATSWORD("Worldbreaker Greatsword", ParticleTypes.CRIT, ParticleTypes.EXPLOSION, 16.0F, 7.0, 0.8),
        CHRONOS_DAGGERS("Chronos Daggers", ParticleTypes.END_ROD, ParticleTypes.WITCH, 8.0F, 5.0, 2.0),
        PHOENIX_BOW("Phoenix Bow", ParticleTypes.FLAME, ParticleTypes.LAVA, 10.0F, 12.0, 1.0);

        final String displayName;
        final ParticleOptions particle;
        final ParticleOptions ultimateParticle;
        final float damage;
        final double range;
        final double knockback;

        Weapon(String displayName, ParticleOptions particle, ParticleOptions ultimateParticle,
               float damage, double range, double knockback) {
            this.displayName = displayName;
            this.particle = particle;
            this.ultimateParticle = ultimateParticle;
            this.damage = damage;
            this.range = range;
            this.knockback = knockback;
        }
    }

    public LegendaryWeaponItem(Weapon weapon, Properties properties) {
        super(properties);
        this.weapon = weapon;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        tooltip.add(Component.literal("§6§l" + weapon.displayName));
        tooltip.add(Component.literal("§7A legendary weapon bound to elemental power."));
        tooltip.add(Component.literal("§bI. " + techniqueName(0)));
        tooltip.add(Component.literal("§bII. " + techniqueName(1)));
        tooltip.add(Component.literal("§bIII. " + techniqueName(2)));
        tooltip.add(Component.literal("§eSprint + right-click: Cycle technique"));
        tooltip.add(Component.literal("§eRight-click: Use current technique"));
        tooltip.add(Component.literal("§cSneak + right-click: Unleash ultimate"));
        tooltip.add(Component.literal("§8Ultimate cooldown: 45 seconds"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        ServerLevel server = (ServerLevel) level;
        String key = weapon.name();
        if (player.isSprinting() && !player.isShiftKeyDown()) {
            int next = (player.getPersistentData().getInt(TECHNIQUE_PREFIX + key) + 1) % 3;
            player.getPersistentData().putInt(TECHNIQUE_PREFIX + key, next);
            player.displayClientMessage(Component.literal("§b" + weapon.displayName + " §7technique: §f" + techniqueName(next)), true);
            server.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE,
                    SoundSource.PLAYERS, 0.8F, 1.0F + next * 0.2F);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        boolean ultimate = player.isShiftKeyDown();
        String cooldownKey = COOLDOWN_PREFIX + key + (ultimate ? "_ultimate" : "");
        long now = level.getGameTime();
        long readyAt = player.getPersistentData().getLong(cooldownKey);
        if (now < readyAt) {
            player.displayClientMessage(Component.literal("§c" + weapon.displayName + " recharging: "
                    + ((readyAt - now + 19) / 20) + "s"), true);
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        int technique = Math.floorMod(player.getPersistentData().getInt(TECHNIQUE_PREFIX + key), 3);
        strike(server, player, technique, ultimate);
        player.getPersistentData().putLong(cooldownKey, now + (ultimate ? 20L * 45 : 20L * 5));
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private String techniqueName(int index) {
        String[] names = switch (weapon) {
            case INFERNO_BLADE -> new String[]{"Ember Crescent", "Blazing Pierce", "Infernal Cyclone"};
            case VOID_REAPER -> new String[]{"Rift Cleave", "Abyssal Rend", "Eventide Spiral"};
            case HEAVENS_WRATH -> new String[]{"Radiant Judgment", "Heavenfall Lance", "Seraphic Halo"};
            case THUNDER_SOVEREIGN -> new String[]{"Volt Breaker", "Stormline Pierce", "Tempest Ring"};
            case ECLIPSE_DUAL_BLADES -> new String[]{"Twin Eclipse", "Shadow Cross", "Nightfall Dance"};
            case WORLDBREAKER_GREATSWORD -> new String[]{"Tectonic Sweep", "Worldsplitter", "Seismic Rupture"};
            case CHRONOS_DAGGERS -> new String[]{"Quickstep Flurry", "Time-Slice", "Chrono Spiral"};
            case PHOENIX_BOW -> new String[]{"Phoenix Volley", "Sunpiercer", "Rebirth Wings"};
        };
        return names[Math.floorMod(index, names.length)];
    }

    /**
     * Gives the three techniques different hit shapes instead of making them
     * three copies of the same square-area hit.
     */
    private boolean isInsideStrike(Player player, LivingEntity target, Vec3 look,
                                   double radius, int technique, boolean ultimate) {
        Vec3 offset = target.position().subtract(player.position());
        double horizontalDistance = Math.sqrt(offset.x * offset.x + offset.z * offset.z);
        if (Math.abs(offset.y) > (ultimate ? 5.0 : 3.0)) return false;
        if (ultimate) return horizontalDistance <= radius;

        // Technique 1: a focused piercing line.
        if (technique == 1) {
            Vec3 horizontalLook = new Vec3(look.x, 0, look.z);
            if (horizontalLook.lengthSqr() < 1.0E-6) return horizontalDistance <= radius;
            horizontalLook = horizontalLook.normalize();
            double forward = offset.x * horizontalLook.x + offset.z * horizontalLook.z;
            double side = Math.abs(offset.x * horizontalLook.z - offset.z * horizontalLook.x);
            return forward > 0.5 && forward <= radius && side <= 1.6;
        }

        // Technique 2: a close-range circular burst around the wielder.
        if (technique == 2) return horizontalDistance <= Math.min(radius, 4.5);

        // Technique 0: a wide forward-facing sweep.
        if (horizontalDistance > radius || horizontalDistance < 0.001) return horizontalDistance < 0.001;
        Vec3 direction = new Vec3(offset.x / horizontalDistance, 0, offset.z / horizontalDistance);
        Vec3 horizontalLook = new Vec3(look.x, 0, look.z);
        if (horizontalLook.lengthSqr() < 1.0E-6) return true;
        return direction.dot(horizontalLook.normalize()) >= 0.25;
    }

    /** Weapon-specific signature flourishes layered over the shared hit-shape visuals. */
    private void spawnWeaponSignature(ServerLevel level, Vec3 center, Vec3 forward, Vec3 side,
                                      double radius, boolean ultimate) {
        int count = ultimate ? 48 : 28;
        switch (weapon) {
            case INFERNO_BLADE -> {
                for (int i = 0; i <= count; i++) {
                    double t = i / (double) count;
                    double angle = Math.PI * t;
                    Vec3 p = center.add(side.scale(Math.cos(angle) * radius * 0.72))
                            .add(forward.scale(Math.sin(angle) * radius * 0.18))
                            .add(0, Math.sin(angle) * 0.7, 0);
                    level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 4, 0.08, 0.1, 0.08, 0.015);
                    if (i % 3 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            p.x, p.y + 0.12, p.z, 2, 0.04, 0.08, 0.04, 0.01);
                }
            }
            case VOID_REAPER -> {
                for (int i = 0; i < count; i++) {
                    double t = i / (double) count;
                    double angle = t * Math.PI * 2.0;
                    double r = 0.45 + t * radius * 0.48;
                    Vec3 p = center.add(side.scale(Math.cos(angle) * r))
                            .add(forward.scale(Math.sin(angle) * r * 0.55))
                            .add(0, t * (ultimate ? 2.8 : 1.5), 0);
                    level.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 3, 0.06, 0.08, 0.06, 0.02);
                    if (i % 4 == 0) level.sendParticles(ParticleTypes.DRAGON_BREATH,
                            p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.005);
                }
            }
            case HEAVENS_WRATH -> {
                for (int ring = 0; ring < 3; ring++) {
                    double r = radius * (0.34 + ring * 0.2);
                    for (int i = 0; i < count; i++) {
                        double a = Math.PI * 2.0 * i / count + ring * 0.22;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        level.sendParticles(ParticleTypes.END_ROD, x, center.y + ring * 0.28, z,
                                2, 0.025, 0.04, 0.025, 0.006);
                    }
                }
            }
            case THUNDER_SOVEREIGN -> {
                for (int branch = -1; branch <= 1; branch++) {
                    Vec3 previous = center.add(side.scale(branch * 0.55));
                    for (int i = 1; i <= 16; i++) {
                        double t = i / 16.0;
                        Vec3 p = center.add(forward.scale(t * radius * 0.95))
                                .add(side.scale(branch * (0.55 + Math.sin(i * 2.7) * 0.28)))
                                .add(0, Math.cos(i * 3.1) * 0.24, 0);
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z,
                                4, 0.045, 0.06, 0.045, 0.035);
                        if (i % 2 == 0) level.sendParticles(ParticleTypes.CRIT,
                                (previous.x + p.x) * 0.5, (previous.y + p.y) * 0.5,
                                (previous.z + p.z) * 0.5, 2, 0.03, 0.03, 0.03, 0.02);
                        previous = p;
                    }
                }
            }
            case ECLIPSE_DUAL_BLADES -> {
                for (int i = 0; i <= count; i++) {
                    double t = i / (double) count;
                    double d = (t - 0.5) * radius * 1.35;
                    for (int sign : new int[]{-1, 1}) {
                        Vec3 p = center.add(side.scale(d))
                                .add(forward.scale(sign * d * 0.62))
                                .add(0, 0.25 + Math.sin(t * Math.PI) * 0.45, 0);
                        level.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 3, 0.045, 0.06, 0.045, 0.015);
                        if (i % 4 == 0) level.sendParticles(ParticleTypes.SQUID_INK,
                                p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0.01);
                    }
                }
            }
            case WORLDBREAKER_GREATSWORD -> {
                for (int ring = 1; ring <= 3; ring++) {
                    double r = radius * 0.28 * ring;
                    for (int i = 0; i < count; i++) {
                        double a = Math.PI * 2.0 * i / count;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        level.sendParticles(ParticleTypes.CLOUD, x, center.y - 0.55 + ring * 0.08, z,
                                2, 0.08, 0.035, 0.08, 0.025);
                        if (i % 3 == 0) level.sendParticles(ParticleTypes.CRIT,
                                x, center.y - 0.35, z, 2, 0.06, 0.08, 0.06, 0.025);
                    }
                }
            }
            case CHRONOS_DAGGERS -> {
                for (int ring = 0; ring < 4; ring++) {
                    double r = radius * (0.2 + ring * 0.17);
                    for (int i = 0; i < count; i++) {
                        double a = Math.PI * 2.0 * i / count + ring * 0.38;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        double y = center.y + Math.sin(a * 2 + ring) * 0.28 + ring * 0.16;
                        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.02, 0.03, 0.02, 0.004);
                        if (i % 6 == 0) level.sendParticles(ParticleTypes.WITCH,
                                x, y, z, 1, 0.02, 0.02, 0.02, 0.005);
                    }
                }
            }
            case PHOENIX_BOW -> {
                for (int i = 0; i <= count; i++) {
                    double t = i / (double) count;
                    double x = (t - 0.5) * radius * 1.4;
                    double wing = Math.sin(t * Math.PI);
                    for (int sign : new int[]{-1, 1}) {
                        Vec3 p = center.add(side.scale(x))
                                .add(forward.scale(wing * radius * 0.28))
                                .add(0, wing * (ultimate ? 2.6 : 1.45) * sign, 0);
                        level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z,
                                3, 0.06, 0.07, 0.06, 0.012);
                        if (i % 3 == 0) level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                                p.x, p.y, p.z, 2, 0.04, 0.06, 0.04, 0.01);
                    }
                }
            }
        }
        if (ultimate) {
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 0.6, center.z,
                    1, 0, 0, 0, 0);
        }
    }

    /**
     * Draws a visible shape that matches the weapon's hit pattern:
     * a forward arc, a piercing trail, or a circular burst.
     */
    private void spawnAttackVisuals(ServerLevel level, Player player, ParticleOptions particles,
                                    Vec3 center, Vec3 look, double radius, int technique, boolean ultimate) {
        Vec3 forward = new Vec3(look.x, 0, look.z);
        if (forward.lengthSqr() < 1.0E-6) forward = new Vec3(0, 0, 1);
        forward = forward.normalize();
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        spawnWeaponSignature(level, center, forward, side, radius, ultimate);

        if (ultimate || technique == 2) {
            int points = ultimate ? 72 : 44;
            double ringRadius = ultimate ? radius : Math.min(radius, 4.5);
            for (int ring = 0; ring < (ultimate ? 3 : 2); ring++) {
                double r = ringRadius * (0.58 + ring * 0.22);
                for (int i = 0; i < points; i++) {
                    double angle = (Math.PI * 2.0 * i) / points + ring * 0.18;
                    double x = center.x + Math.cos(angle) * r;
                    double z = center.z + Math.sin(angle) * r;
                    double y = center.y + Math.sin(angle * 3.0 + ring) * (ultimate ? 0.7 : 0.3);
                    level.sendParticles(particles, x, y, z, 3, 0.06, 0.12, 0.06, 0.025);
                    if (i % 3 == 0) level.sendParticles(weapon.ultimateParticle, x, y + 0.35, z,
                            2, 0.045, 0.08, 0.045, 0.02);
                }
            }
            for (int step = 0; step < 56; step++) {
                double progress = step / 55.0;
                double angle = progress * Math.PI * 10.0;
                double r = 0.35 + progress * (ultimate ? 2.4 : 1.35);
                for (int strand = 0; strand < 2; strand++) {
                    double a = angle + strand * Math.PI;
                    double x = center.x + Math.cos(a) * r;
                    double z = center.z + Math.sin(a) * r;
                    double y = center.y + progress * (ultimate ? 4.8 : 2.8);
                    level.sendParticles(strand == 0 ? particles : weapon.ultimateParticle,
                            x, y, z, 3, 0.055, 0.07, 0.055, 0.025);
                }
            }
            if (ultimate) {
                level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1.2, center.z,
                        2, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                        center.x, center.y + 0.8, center.z, 1, 0, 0, 0, 0);
            }
            return;
        }

        if (technique == 1) {
            for (int step = 1; step <= 30; step++) {
                double progress = step / 30.0;
                Vec3 point = center.add(forward.scale(radius * progress));
                double twist = progress * Math.PI * 12.0;
                Vec3 offset = side.scale(Math.cos(twist) * 0.32)
                        .add(0, Math.sin(twist) * 0.32, 0);
                level.sendParticles(particles, point.x + offset.x, point.y + offset.y,
                        point.z + offset.z, 4, 0.05, 0.06, 0.05, 0.025);
                level.sendParticles(weapon.ultimateParticle,
                        point.x - offset.x, point.y - offset.y, point.z - offset.z,
                        2, 0.04, 0.05, 0.04, 0.018);
            }
            Vec3 impact = center.add(forward.scale(radius));
            level.sendParticles(ParticleTypes.FLASH, impact.x, impact.y, impact.z,
                    1, 0, 0, 0, 0);
            return;
        }

        for (int step = -16; step <= 16; step++) {
            double angle = Math.toRadians(step * 5.0);
            Vec3 direction = forward.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
            Vec3 outer = center.add(direction.scale(radius * 0.72));
            Vec3 inner = center.add(direction.scale(radius * 0.58)).add(0, 0.35, 0);
            level.sendParticles(particles, outer.x, outer.y, outer.z,
                    5, 0.07, 0.12, 0.07, 0.03);
            level.sendParticles(weapon.ultimateParticle, inner.x, inner.y, inner.z,
                    2, 0.05, 0.08, 0.05, 0.02);
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z,
                1, 0, 0, 0, 0);
    }

    private void strike(ServerLevel level, Player player, int technique, boolean ultimate) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 center = player.position().add(look.scale(ultimate ? 3.0 : 2.0)).add(0, 1.0, 0);
        double radius = ultimate ? weapon.range * 1.65 : weapon.range * (technique == 1 ? 1.2 : 0.85);
        float damage = weapon.damage * (ultimate ? 3.2F : technique == 2 ? 1.35F : 1.0F);
        ParticleOptions particles = ultimate ? weapon.ultimateParticle : weapon.particle;

        spawnAttackVisuals(level, player, particles, center, look, radius, technique, ultimate);
        if (ultimate) {
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 2, 0, 0, 0, 0);
            player.displayClientMessage(Component.literal("§6§l" + weapon.displayName + ": ULTIMATE!"), true);
        } else {
            player.displayClientMessage(Component.literal("§b" + weapon.displayName + ": " + techniqueName(technique)), true);
        }

        AABB area = player.getBoundingBox().inflate(radius).move(look.scale(ultimate ? 1.5 : 0.5));
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target != player && target.isAlive() && target.isAttackable()
                        && !target.isAlliedTo(player) && isInsideStrike(player, target, look, radius, technique, ultimate));
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().playerAttack(player), damage);
            Vec3 push = target.position().subtract(player.position()).normalize().scale(weapon.knockback);
            target.push(push.x, ultimate ? 0.8 : 0.35, push.z);
            target.hurtMarked = true;
            // Each legendary weapon leaves a different elemental or arcane mark.
            switch (weapon) {
                case INFERNO_BLADE, PHOENIX_BOW ->
                    target.igniteForSeconds(ultimate ? 8.0F : 3.0F);
                case VOID_REAPER -> {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ultimate ? 140 : 60, ultimate ? 3 : 1));
                    if (ultimate) target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                }
                case HEAVENS_WRATH ->
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ultimate ? 120 : 50, ultimate ? 1 : 0));
                case THUNDER_SOVEREIGN -> {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ultimate ? 120 : 45, 0));
                    if (technique == 2 || ultimate) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                }
                case ECLIPSE_DUAL_BLADES ->
                    target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, ultimate ? 100 : 35, 0));
                case WORLDBREAKER_GREATSWORD ->
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ultimate ? 160 : 60, ultimate ? 2 : 0));
                case CHRONOS_DAGGERS ->
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ultimate ? 180 : 55, ultimate ? 4 : 1));
            }
        }

        if (weapon == Weapon.HEAVENS_WRATH && ultimate) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        }
        if (weapon == Weapon.PHOENIX_BOW && ultimate) {
            player.heal(8.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
        }
        if (weapon == Weapon.ECLIPSE_DUAL_BLADES && technique == 2 && !ultimate) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 2));
        }
        if (weapon == Weapon.WORLDBREAKER_GREATSWORD && ultimate) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        }
        if (weapon == Weapon.THUNDER_SOVEREIGN && technique == 2 && !ultimate) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
        }
        if (weapon == Weapon.CHRONOS_DAGGERS && ultimate) {
            for (LivingEntity target : targets) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 4));
            }
        }
        level.playSound(null, player.blockPosition(), ultimate ? SoundEvents.WITHER_SPAWN : SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, ultimate ? 1.25F : 0.95F, ultimate ? 0.62F : 0.92F);
        if (ultimate) level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 0.75F, 0.8F);
    }
}
