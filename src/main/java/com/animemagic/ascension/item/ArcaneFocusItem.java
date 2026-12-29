package com.animemagic.ascension.item;

import net.minecraft.core.particles.ParticleOptions;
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
import com.animemagic.ascension.network.CastAnimationPayload;
import net.neoforged.neoforge.network.PacketDistributor;

public class ArcaneFocusItem extends Item {
    public static final String SPELL_TAG = "AnimeMagicSpell";
    private static final String COOLDOWN_TAG = "AnimeMagicCooldown";
    private static final String TECHNIQUE_TAG = "AnimeMagicTechnique";
    private static int clientSelectedSpell = 0;
    private final int fixedSpell;
    private static int clientSelectedTechnique = 0;
    private static final String[][] TECHNIQUES = {
        {"Starburst", "Astral Rain", "Cosmic Detonation"},
        {"Rift Dash", "Shadow Swap", "Abyssal Hunt"},
        {"Crimson Slice", "Bloodstorm", "Scarlet Execution"},
        {"Guardian Aura", "Sanctuary Dome", "Divine Bastion"},
        {"Solar Shot", "Sunflare Volley", "Daybreak Judgment"},
        {"Frost Ring", "Glacier Shards", "Absolute Zero"},
        {"Static Strike", "Chain Lightning", "Storm God's Wrath"},
        {"Dragon Flame", "Inferno Breath", "Wyrm King's Cataclysm"},
        {"Lunar Shockwave", "Crescent Rain", "Falling Moon"},
        {"Soul Drops", "Spirit Downpour", "Phantom Deluge"},
        {"Flame Wheel", "Blazing Orbit", "Worldfire"},
        {"Phantom Dash", "Afterimage Assault", "Spectral Onslaught"},
        {"Aether Ward", "Prism Barrier", "Eternal Aegis"},
        {"Star Shower", "Comet Barrage", "Supernova"},
        {"Shadow Bind", "Nightmare Field", "Eternal Prison"},
        {"Radiant Burst", "Healing Light", "Dawn Rebirth"},
        {"Comet Pierce", "Meteor Drill", "Impact Singularity"},
        {"Gale Slash", "Cyclone Blades", "Tempest Requiem"},
        {"Soul Touch", "Essence Wave", "Reaper's Harvest"},
        {"Ice Spear", "Crystal Lance", "Winter's Judgment"},
        {"Meteor Drop", "Asteroid Rain", "Extinction Event"},
        {"Arcane Beam", "Runic Barrage", "Grand Arcanum"},
        {"Phoenix Guard", "Rebirth Flame", "Eternal Phoenix"},
        {"Gravity Crush", "Orbit Prison", "Event Horizon"},
        {"Eclipse Ray", "Twilight Wave", "Total Eclipse"},
        {"Prismatic Burst", "Rainbow Tempest", "Spectrum Collapse"},
        {"Spirit Garden", "Blooming Renewal", "Verdant Ascension"},
        {"Dragon Pulse", "Draconic Maelstrom", "Ancient Dragon's Wrath"},
        {"Judgment Bolt", "Heavenly Rain", "Final Verdict"},
        {"Ascendant Aura", "Celestial Nova", "Limit Break"}
    };
    public static int getClientSelectedSpell() { return clientSelectedSpell; }
    public static void setClientSelectedSpell(int spell) { clientSelectedSpell = Math.floorMod(spell, SPELLS.length); }
    public static int getClientSelectedTechnique() { return clientSelectedTechnique; }
    public static void cycleClientTechnique() { clientSelectedTechnique = (clientSelectedTechnique + 1) % 3; }
    public static String techniqueName(int spell, int technique) {
        return TECHNIQUES[Math.floorMod(spell, SPELLS.length)][Math.floorMod(technique, 3)];
    }
    public static int spellCount() { return SPELLS.length; }
    public static String spellName(int spell) { return SPELLS[Math.floorMod(spell, SPELLS.length)]; }
    private static final String[] SPELLS = {
        "Astral Burst", "Void Step", "Crimson Arc", "Celestial Guard",
        "Solar Lance", "Frost Nova", "Thunderclap", "Dragon's Breath",
        "Moonfall", "Spirit Rain", "Inferno Wheel", "Phantom Rush",
        "Aether Shield", "Starfall", "Shadow Snare", "Radiant Pulse",
        "Comet Breaker", "Wind Cutter", "Soul Siphon", "Glacial Spear",
        "Meteor Crash", "Arcane Torrent", "Phoenix Rise", "Gravity Well",
        "Eclipse Wave", "Prismatic Storm", "Spirit Bloom", "Dragon Nova",
        "Heaven's Judgement", "Ascension"
    };

    public ArcaneFocusItem(Properties properties) { this(properties, -1); }

    public ArcaneFocusItem(Properties properties, int fixedSpell) {
        super(properties);
        this.fixedSpell = fixedSpell;
    }

    public int getFixedSpell() { return fixedSpell; }

    /** Dedicated elemental staffs always cast their own spell. The basic Arcane Focus
     * remains a flexible catalyst controlled by the V-key ability menu. */
    public int spellFor(ItemStack stack) {
        return fixedSpell >= 0 ? Math.floorMod(fixedSpell, SPELLS.length) : getClientSelectedSpell();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSprinting()) {
            if (level.isClientSide()) {
                cycleClientTechnique();
            } else {
                int next = (player.getPersistentData().getInt(TECHNIQUE_TAG) + 1) % 3;
                player.getPersistentData().putInt(TECHNIQUE_TAG, next);
                int spell = fixedSpell >= 0 ? Math.floorMod(fixedSpell, SPELLS.length)
                        : Math.floorMod(player.getPersistentData().getInt(SPELL_TAG), SPELLS.length);
                player.displayClientMessage(Component.literal("§bTechnique: §f" + techniqueName(spell, next) + " §7(" + (next + 1) + "/3)"), true);
                level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7F, 1.2F + next * 0.15F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        int selected = fixedSpell >= 0 ? Math.floorMod(fixedSpell, SPELLS.length)
                : Math.floorMod(player.getPersistentData().getInt(SPELL_TAG), SPELLS.length);
        long now = level.getGameTime();
        long readyAt = player.getPersistentData().getLong(COOLDOWN_TAG + selected);
        if (now < readyAt) {
            player.displayClientMessage(Component.literal("§c" + SPELLS[selected] + " is recharging: " + ((readyAt - now + 19) / 20) + "s"), true);
        } else {
            int technique = Math.floorMod(player.getPersistentData().getInt(TECHNIQUE_TAG), 3);
            // Broadcast the casting motion to tracking players as well as the caster.
            player.swing(hand, true);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                    new CastAnimationPayload(player.getId(), selected, technique));
            cast((ServerLevel) level, player, selected, technique);
            player.getPersistentData().putLong(COOLDOWN_TAG + selected, now + cooldown(selected));
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private long cooldown(int spell) {
        return switch (spell) {
            case 1, 11, 17 -> 100;
            case 3, 12, 22 -> 180;
            case 26, 27, 28, 29 -> 240;
            default -> 80;
        };
    }

    private void cast(ServerLevel level, Player player, int spell, int technique) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.position().add(0, player.getBbHeight() * 0.65, 0);
        if (spell == 1) {
            castVoid(level, player, origin, look, technique);
            return;
        }
        ParticleOptions theme = spellParticle(spell);
        // Each technique is a different combat shape: focused strike, multi-lane barrage,
        // or a high-cost area finisher. The spell determines its own visual language.
        switch (technique) {
            case 0 -> {
                if (spell == 1 || spell == 11) {
                    voidStep(level, player, look);
                    beam(level, player, player.position().add(0, player.getBbHeight() * 0.65, 0),
                            look, theme, 9 + spell % 5, 6.0F + spell % 4);
                } else {
                    beam(level, player, origin, look, theme, 8 + spell % 7, 5.0F + spell % 6);
                }
                if (spell == 18 || spell == 26) player.heal(2.0F);
            }
            case 1 -> {
                fanBarrage(level, player, origin, look, theme, 3 + spell % 3,
                        7.0F + spell % 5, 4.0F + spell % 5);
                if (spell == 3 || spell == 12 || spell == 22 || spell == 29)
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
                if (spell == 18 || spell == 26) player.heal(4.0F);
            }
            case 2 -> {
                ultimateRing(level, player, theme, 6.0 + spell % 5,
                        10.0F + spell % 8, 1.0 + (spell % 4) * 0.35);
                if (spell == 3 || spell == 12 || spell == 22 || spell == 29) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 180, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
                }
                if (spell == 18 || spell == 26) {
                    player.heal(8.0F);
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                }
            }
            default -> beam(level, player, origin, look, theme, 10, 7.0F);
        }
        applyElementalSignature(level, player, spell, technique);
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 0.9F, 0.72F + spell * 0.012F + technique * 0.18F);
        level.playSound(null, player.blockPosition(), technique == 2
                ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, technique == 2 ? 0.75F : 0.55F, 0.8F + (spell % 6) * 0.12F);
    }

    /** Three bespoke Void techniques: a blink-cut, paired rifts, and a collapsing singularity. */
    private void castVoid(ServerLevel level, Player player, Vec3 origin, Vec3 look, int technique) {
        switch (technique) {
            case 0 -> voidRiftSlash(level, player, origin, look);
            case 1 -> voidGatePair(level, player, origin, look);
            case 2 -> voidAbyssalCollapse(level, player, origin, look);
            default -> voidRiftSlash(level, player, origin, look);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.9F, technique == 2 ? 0.55F : 1.25F);
        level.playSound(null, player.blockPosition(), technique == 2
                ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, technique == 2 ? 0.8F : 0.65F,
                technique == 1 ? 0.72F : 1.0F);
    }

    /** A short collision-safe blink followed by a wide, dark-energy crescent. */
    private void voidRiftSlash(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        Vec3 start = player.position();
        Vec3 destination = start;
        for (int i = 1; i <= 6; i++) {
            Vec3 candidate = start.add(look.scale(i * 0.55D));
            if (!level.noCollision(player, player.getBoundingBox().move(candidate.subtract(start)))) break;
            destination = candidate;
        }
        if (destination.distanceToSqr(start) > 0.2D) {
            level.sendParticles(ParticleTypes.PORTAL, start.x, start.y + 1.0D, start.z,
                    70, 0.35D, 0.8D, 0.35D, 0.45D);
            player.teleportTo(destination.x, destination.y, destination.z);
            level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0D,
                    destination.z, 85, 0.45D, 0.9D, 0.45D, 0.5D);
        }

        Vec3 slashOrigin = player.position().add(0.0D, player.getBbHeight() * 0.62D, 0.0D);
        Vec3 side = new Vec3(-look.z, 0.0D, look.x).normalize();
        for (int step = 0; step <= 20; step++) {
            double angle = -1.15D + step * (2.3D / 20.0D);
            Vec3 point = slashOrigin.add(look.scale(2.5D * Math.cos(angle)))
                    .add(side.scale(2.5D * Math.sin(angle)));
            level.sendParticles(ParticleTypes.PORTAL, point.x, point.y, point.z,
                    4, 0.08D, 0.08D, 0.08D, 0.025D);
            if (step % 2 == 0) {
                level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                        1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
        }
        AABB sweep = player.getBoundingBox().expandTowards(look.scale(5.5D)).inflate(2.0D, 1.2D, 2.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sweep,
                e -> e != player && e.isAlive())) {
            Vec3 delta = target.position().subtract(slashOrigin);
            if (delta.dot(look) > 0.0D && delta.dot(look) < 6.0D
                    && Math.abs(delta.dot(side)) < 2.3D) {
                target.hurt(level.damageSources().magic(), 9.0F);
                target.knockback(0.9D, -look.x, -look.z);
            }
        }
    }

    /** Opens two linked-looking rifts which drag nearby enemies into their shared line. */
    private void voidGatePair(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        Vec3 side = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 midpoint = player.position().add(look.scale(5.0D)).add(0.0D, 1.0D, 0.0D);
        Vec3 first = midpoint.add(side.scale(2.2D));
        Vec3 second = midpoint.subtract(side.scale(2.2D));
        for (int ring = 0; ring < 2; ring++) {
            for (int i = 0; i < 32; i++) {
                double angle = Math.PI * 2.0D * i / 32.0D;
                double y = Math.sin(angle) * (1.2D + ring * 0.35D);
                double forward = Math.cos(angle) * (0.7D + ring * 0.25D);
                for (Vec3 gate : List.of(first, second)) {
                    Vec3 point = gate.add(look.scale(forward)).add(0.0D, y, 0.0D);
                    level.sendParticles(ParticleTypes.PORTAL, point.x, point.y, point.z,
                            2, 0.025D, 0.025D, 0.025D, 0.04D);
                }
            }
        }
        level.sendParticles(ParticleTypes.PORTAL, midpoint.x, midpoint.y, midpoint.z,
                90, 2.0D, 1.2D, 2.0D, 0.16D);
        AABB field = new AABB(midpoint, midpoint).inflate(5.0D, 2.8D, 5.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, field,
                e -> e != player && e.isAlive())) {
            Vec3 pull = midpoint.subtract(target.position());
            double distance = Math.max(0.5D, pull.length());
            target.knockback(1.35D, -pull.x / distance, -pull.z / distance);
            target.hurt(level.damageSources().magic(), 6.5F);
        }
        for (int i = 0; i < 18; i++) {
            double t = i / 17.0D;
            Vec3 point = first.lerp(second, t);
            level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                    3, 0.12D, 0.25D, 0.12D, 0.015D);
        }
    }

    /** Charges a dense rift at range, then collapses it in a radial implosion. */
    private void voidAbyssalCollapse(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        Vec3 center = player.position().add(look.scale(7.0D)).add(0.0D, 1.0D, 0.0D);
        for (int layer = 0; layer < 4; layer++) {
            double radius = 2.8D - layer * 0.48D;
            for (int i = 0; i < 44; i++) {
                double angle = Math.PI * 2.0D * i / 44.0D + layer * 0.35D;
                double y = Math.sin(angle * 2.0D + layer) * 0.75D;
                Vec3 point = center.add(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
                level.sendParticles(ParticleTypes.PORTAL, point.x, point.y, point.z,
                        3, 0.06D, 0.06D, 0.06D, 0.025D);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                70, 1.5D, 1.3D, 1.5D, 0.025D);
        AABB collapse = new AABB(center, center).inflate(5.0D, 3.0D, 5.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, collapse,
                e -> e != player && e.isAlive())) {
            Vec3 pull = center.subtract(target.position());
            double distance = Math.max(0.5D, pull.length());
            target.knockback(2.0D, -pull.x / distance, -pull.z / distance);
            target.hurt(level.damageSources().magic(), 15.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        }
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.PORTAL, center.x, center.y, center.z,
                150, 0.2D, 0.2D, 0.2D, 0.65D);
    }

    private void applyElementalSignature(ServerLevel level, Player player, int spell, int technique) {
        double radius = technique == 2 ? 7.0 : technique == 1 ? 4.5 : 3.0;
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive());
        switch (spell) {
            case 5, 19 -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                            technique == 2 ? 180 : 90, technique == 2 ? 2 : 1));
                    if (technique == 2) target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1,
                        player.getZ(), 110, radius * 0.45, 1.1, radius * 0.45, 0.08);
            }
            case 6, 28 -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    target.hurt(level.damageSources().magic(), technique == 2 ? 4.0F : 1.5F);
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1,
                        player.getZ(), 95, radius * 0.5, 1.0, radius * 0.5, 0.18);
            }
            case 7, 10, 27 -> {
                for (LivingEntity target : targets) target.setRemainingFireTicks((technique == 2 ? 8 : 4) * 20);
                level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1,
                        player.getZ(), 100, radius * 0.4, 0.9, radius * 0.4, 0.06);
            }
            case 14, 23 -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                }
                level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1,
                        player.getZ(), 90, radius * 0.45, 0.8, radius * 0.45, 0.12);
            }
            case 17 -> {
                for (LivingEntity target : targets) {
                    Vec3 away = target.position().subtract(player.position()).normalize();
                    target.knockback(technique == 2 ? 1.8 : 0.9, -away.x, -away.z);
                }
                level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1,
                        player.getZ(), 100, radius * 0.45, 0.4, radius * 0.45, 0.12);
            }
            case 18, 26 -> {
                player.heal(technique == 2 ? 6.0F : 2.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, technique == 2 ? 200 : 80, 0));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1,
                        player.getZ(), 80, 1.0, 1.0, 1.0, 0.1);
            }
            default -> { }
        }
    }

    private ParticleOptions spellParticle(int spell) {
        return switch (spell) {
            case 0, 13, 16, 20 -> ParticleTypes.END_ROD;
            case 1, 11, 14, 23 -> ParticleTypes.PORTAL;
            case 2, 10, 27 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 3, 12, 15, 22, 29 -> ParticleTypes.GLOW;
            case 4, 7, 24 -> ParticleTypes.FLAME;
            case 5, 19 -> ParticleTypes.SNOWFLAKE;
            case 6, 28 -> ParticleTypes.ELECTRIC_SPARK;
            case 8 -> ParticleTypes.WAX_ON;
            case 9, 18 -> ParticleTypes.SOUL;
            case 17 -> ParticleTypes.CLOUD;
            case 21 -> ParticleTypes.ENCHANT;
            case 25 -> ParticleTypes.FIREWORK;
            case 26 -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.ENCHANT;
        };
    }

    private void fanBarrage(ServerLevel level, Player player, Vec3 origin, Vec3 look,
                            ParticleOptions particle, int lanes, double range, float damage) {
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        for (int lane = 0; lane < lanes; lane++) {
            double offset = (lane - (lanes - 1) / 2.0) * 0.22;
            Vec3 direction = look.add(side.scale(offset)).normalize();
            for (int step = 1; step <= (int)(range * 2); step++) {
                Vec3 point = origin.add(direction.scale(step * 0.5));
                level.sendParticles(particle, point.x, point.y, point.z, 5, 0.12, 0.12, 0.12, 0.015);
            }
            AABB path = player.getBoundingBox().expandTowards(direction.scale(range)).inflate(0.8);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path,
                    e -> e != player && e.isAlive())) {
                Vec3 delta = target.position().subtract(origin).normalize();
                if (delta.dot(direction) > 0.88) target.hurt(level.damageSources().magic(), damage);
            }
        }
        level.sendParticles(ParticleTypes.CRIT, origin.x, origin.y, origin.z, 24, 0.4, 0.4, 0.4, 0.2);
    }

    private void ultimateRing(ServerLevel level, Player player, ParticleOptions particle,
                              double radius, float damage, double knockback) {
        Vec3 center = player.position().add(0, 0.15, 0);
        for (int ring = 1; ring <= 3; ring++) {
            double r = radius * ring / 3.0;
            for (int i = 0; i < 48; i++) {
                double angle = Math.PI * 2.0 * i / 48.0;
                double x = center.x + Math.cos(angle) * r;
                double z = center.z + Math.sin(angle) * r;
                level.sendParticles(particle, x, center.y + 0.25 * ring, z, 3, 0.08, 0.18, 0.08, 0.025);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1, center.z, 1, 0, 0, 0, 0);
        damageRadius(level, player, radius, damage, knockback);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius), e -> e != player && e.isAlive())) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }
    }

    private void astralBurst(ServerLevel level, Player player, Vec3 origin) {
        level.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y, origin.z, 90, 1.8, 1.2, 1.8, 0.12);
        level.sendParticles(ParticleTypes.FLASH, origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);
        damageRadius(level, player, 5.5, 9.0F, 1.1);
    }

    private void voidStep(ServerLevel level, Player player, Vec3 look) {
        Vec3 start = player.position();
        Vec3 destination = start;
        for (int i = 1; i <= 12; i++) {
            Vec3 candidate = start.add(look.scale(i * 0.65));
            AABB moved = player.getBoundingBox().move(candidate.subtract(start));
            if (!level.noCollision(player, moved)) break;
            destination = candidate;
        }
        if (destination.distanceToSqr(start) > 0.25) {
            level.sendParticles(ParticleTypes.PORTAL, start.x, start.y + 1, start.z, 55, 0.5, 0.8, 0.5, 0.8);
            player.teleportTo(destination.x, destination.y, destination.z);
            level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1, destination.z, 65, 0.6, 0.9, 0.6, 0.9);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.2F);
        }
    }

    private void crimsonArc(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        beam(level, player, origin, look, ParticleTypes.FLAME, 14, 7.0F);
    }

    private void celestialGuard(ServerLevel level, Player player, Vec3 origin) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 180, 1));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 180, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
        level.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y, origin.z, 100, 0.9, 1.0, 0.9, 0.08);
        level.sendParticles(ParticleTypes.ENCHANT, origin.x, origin.y, origin.z, 80, 1.0, 1.0, 1.0, 1.0);
    }

    private void pulse(ServerLevel level, Player player, ParticleOptions particle, double radius, float damage, double knockback, boolean debuff) {
        Vec3 p = player.position().add(0, 1, 0);
        level.sendParticles(particle, p.x, p.y, p.z, 150, radius * 0.45, 1.2, radius * 0.45, 0.12);
        level.sendParticles(ParticleTypes.FLASH, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), e -> e != player && e.isAlive())) {
            if (damage > 0) target.hurt(level.damageSources().magic(), damage);
            if (knockback > 0) {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.knockback(knockback, -away.x, -away.z);
            }
            if (debuff) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    private void beam(ServerLevel level, Player player, Vec3 origin, Vec3 look, ParticleOptions particle, int length, float damage) {
        for (int step = 1; step <= length * 2; step++) {
            Vec3 point = origin.add(look.scale(step * 0.5));
            level.sendParticles(particle, point.x, point.y, point.z, 7, 0.22, 0.22, 0.22, 0.025);
        }
        AABB path = player.getBoundingBox().expandTowards(look.scale(length)).inflate(1.35);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path, e -> e != player && e.isAlive())) {
            Vec3 direction = target.position().subtract(origin).normalize();
            if (direction.dot(look) > 0.55) {
                target.hurt(level.damageSources().magic(), damage);
                target.knockback(0.65, -look.x, -look.z);
            }
        }
    }

    private void rain(ServerLevel level, Player player, ParticleOptions particle, int radius, float damage) {
        Vec3 center = player.position();
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2 * i) / 24.0;
            double x = center.x + Math.cos(angle) * radius * 0.55;
            double z = center.z + Math.sin(angle) * radius * 0.55;
            level.sendParticles(particle, x, center.y + 2.5, z, 10, 0.35, 1.8, 0.35, 0.06);
        }
        damageRadius(level, player, radius, damage, 0.9);
    }

    private void damageRadius(ServerLevel level, Player player, double radius, float damage, double knockback) {
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().magic(), damage);
            Vec3 away = target.position().subtract(player.position()).normalize();
            target.knockback(knockback, -away.x, -away.z);
        }
    }
}
