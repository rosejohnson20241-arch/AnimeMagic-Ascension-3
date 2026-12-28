package com.animemagic.ascension.item;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Arrays;

public class ArcaneFocusItem extends Item {
    public static final String SPELL_TAG = "AnimeMagicSpell";
    private static final String COOLDOWN_TAG = "AnimeMagicCooldown";
    public static final String TECHNIQUE_TAG = "AnimeMagicTechnique";
    private static int clientSelectedSpell = 0;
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
    public static void setClientSelectedTechnique(int technique) { clientSelectedTechnique = Math.floorMod(technique, 3); }
    public static void cycleClientTechnique() { clientSelectedTechnique = (clientSelectedTechnique + 1) % 3; }
    public static String techniqueName(int spell, int technique) {
        return TECHNIQUES[Math.floorMod(spell, SPELLS.length)][Math.floorMod(technique, 3)];
    }
    private static final Map<String, int[]> STAFF_SPELLS = Map.of(
        "astral_staff", new int[]{0, 8, 13, 16, 20},
        "void_staff", new int[]{1, 11, 14, 23, 24},
        "inferno_staff", new int[]{4, 7, 10, 20, 27},
        "celestial_staff", new int[]{3, 12, 15, 22, 28},
        "thunder_staff", new int[]{6, 17, 16, 28, 29},
        "frost_staff", new int[]{5, 19, 9, 14, 23},
        "nature_staff", new int[]{26, 15, 18, 22, 9},
        "blood_staff", new int[]{2, 18, 14, 24, 29}
    );

    public static int[] spellIndices(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return STAFF_SPELLS.getOrDefault(id, java.util.stream.IntStream.range(0, SPELLS.length).toArray());
    }

    public static String staffDisplayName(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (id.equals("arcane_focus")) return "Arcane Focus";
        String[] parts = id.replace("_staff", "").split("_");
        StringBuilder name = new StringBuilder();
        for (String part : parts) {
            if (!name.isEmpty()) name.append(' ');
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return name + " Staff";
    }

    public static boolean canUseSpell(ItemStack stack, int spell) {
        return Arrays.stream(spellIndices(stack)).anyMatch(value -> value == spell);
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

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§d§l" + staffDisplayName(stack)));
        tooltip.add(Component.literal("§7Five elemental spells • Three techniques each"));
        tooltip.add(Component.literal("§bYour spells:"));
        for (int spell : spellIndices(stack)) {
            tooltip.add(Component.literal("§f • " + spellName(spell)));
            tooltip.add(Component.literal("§8   I: " + techniqueName(spell, 0)
                    + "  §7II: " + techniqueName(spell, 1)
                    + "  §dIII: " + techniqueName(spell, 2)));
        }
        tooltip.add(Component.literal("§eRight-click: Cast selected spell"));
        tooltip.add(Component.literal("§eV: Open ability menu"));
        tooltip.add(Component.literal("§eSprint + right-click: Cycle technique"));
    }

    public ArcaneFocusItem(Properties properties) {
        super(properties);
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
                int spell = Math.floorMod(player.getPersistentData().getInt(SPELL_TAG), SPELLS.length);
                player.displayClientMessage(Component.literal("§bTechnique: §f" + techniqueName(spell, next) + " §7(" + (next + 1) + "/3)"), true);
                level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7F, 1.2F + next * 0.15F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }

        int selected = Math.floorMod(player.getPersistentData().getInt(SPELL_TAG), SPELLS.length);
        if (!canUseSpell(stack, selected)) {
            selected = spellIndices(stack)[0];
            player.getPersistentData().putInt(SPELL_TAG, selected);
        }
        long now = level.getGameTime();
        long readyAt = player.getPersistentData().getLong(COOLDOWN_TAG + selected);
        if (now < readyAt) {
            player.displayClientMessage(Component.literal("§c" + SPELLS[selected] + " is recharging: " + ((readyAt - now + 19) / 20) + "s"), true);
        } else {
            int technique = Math.floorMod(player.getPersistentData().getInt(TECHNIQUE_TAG), 3);
            cast((ServerLevel) level, player, selected, technique, stack);
            player.swing(hand, true);
            staffCastingVisual((ServerLevel) level, player, stack);
            player.getPersistentData().putLong(COOLDOWN_TAG + selected, now + cooldown(selected));
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    /**
     * God-Wand-inspired release flourish: layered orbital rings, a rising helix,
     * a bright core flash and elemental motes. Uses original Anime Magic particles
     * and geometry rather than importing God Wand's proprietary textures or audio.
     */
    private void staffCastingVisual(ServerLevel level, Player player, ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        ParticleOptions primary;
        ParticleOptions secondary;
        switch (id) {
            case "astral_staff" -> { primary = ParticleTypes.END_ROD; secondary = ParticleTypes.WITCH; }
            case "void_staff" -> { primary = ParticleTypes.PORTAL; secondary = ParticleTypes.REVERSE_PORTAL; }
            case "inferno_staff" -> { primary = ParticleTypes.FLAME; secondary = ParticleTypes.SOUL_FIRE_FLAME; }
            case "celestial_staff" -> { primary = ParticleTypes.END_ROD; secondary = ParticleTypes.ENCHANT; }
            case "thunder_staff" -> { primary = ParticleTypes.ELECTRIC_SPARK; secondary = ParticleTypes.CRIT; }
            case "frost_staff" -> { primary = ParticleTypes.SNOWFLAKE; secondary = ParticleTypes.CLOUD; }
            case "nature_staff" -> { primary = ParticleTypes.HAPPY_VILLAGER; secondary = ParticleTypes.COMPOSTER; }
            case "blood_staff" -> { primary = ParticleTypes.DAMAGE_INDICATOR; secondary = ParticleTypes.SOUL; }
            default -> { primary = ParticleTypes.ENCHANT; secondary = ParticleTypes.END_ROD; }
        }

        Vec3 center = player.position().add(0, 1.0, 0);
        // Three concentric, offset rings create the rotating reactor silhouette.
        for (int ring = 0; ring < 3; ring++) {
            double radius = 0.48 + ring * 0.28;
            double height = 0.22 + ring * 0.24;
            int count = 24 + ring * 8;
            double phase = ring * Math.PI / 5.0;
            for (int i = 0; i < count; i++) {
                double angle = (Math.PI * 2.0 * i) / count + phase;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + Math.sin(angle * 2.0 + phase) * height;
                level.sendParticles(primary, x, y, z, 1, 0.015, 0.025, 0.015, 0.005);
            }
        }

        // Twin counter-rotating helices rise through the core, like God Wand's
        // orbiting crystal assembly, but are rendered with this mod's own VFX.
        for (int i = 0; i < 18; i++) {
            double progress = i / 17.0;
            double angle = progress * Math.PI * 4.0;
            double radius = 0.16 + progress * 0.34;
            double y = center.y - 0.55 + progress * 1.45;
            for (int strand = 0; strand < 2; strand++) {
                double a = angle + strand * Math.PI;
                level.sendParticles(secondary,
                        center.x + Math.cos(a) * radius, y,
                        center.z + Math.sin(a) * radius,
                        1, 0.01, 0.015, 0.01, 0.01);
            }
        }

        // A compact bright core and outward release motes finish the cast.
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(primary, center.x, center.y, center.z, 28, 0.38, 0.48, 0.38, 0.09);
        level.sendParticles(secondary, center.x, center.y, center.z, 20, 0.26, 0.35, 0.26, 0.055);
    }

    private long cooldown(int spell) {
        return switch (spell) {
            case 1, 11, 17 -> 100;
            case 3, 12, 22 -> 180;
            case 26, 27, 28, 29 -> 240;
            default -> 80;
        };
    }

    private void cast(ServerLevel level, Player player, int spell, int technique, ItemStack staff) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 origin = player.position().add(0, player.getBbHeight() * 0.65, 0);
        switch (spell) {
            case 0 -> astralBurst(level, player, origin);
            case 1 -> voidStep(level, player, look);
            case 2 -> crimsonArc(level, player, origin, look);
            case 3 -> celestialGuard(level, player, origin);
            case 4 -> beam(level, player, origin, look, ParticleTypes.FLAME, 11, 8.0F);
            case 5 -> frostNova(level, player);
            case 6 -> thunderLance(level, player, origin, look);
            case 7 -> beam(level, player, origin, look, ParticleTypes.SOUL_FIRE_FLAME, 9, 10.0F);
            case 8 -> pulse(level, player, ParticleTypes.END_ROD, 7, 8.0F, 1.8, false);
            case 9 -> rain(level, player, ParticleTypes.SOUL, 8, 6.0F);
            case 10 -> pulse(level, player, ParticleTypes.FLAME, 4, 9.0F, 1.1, false);
            case 11 -> {
                voidStep(level, player, look);
                beam(level, player, origin, look, ParticleTypes.SWEEP_ATTACK, 5, 5.0F);
            }
            case 12 -> celestialGuard(level, player, origin);
            case 13 -> rain(level, player, ParticleTypes.FIREWORK, 10, 9.0F);
            case 14 -> pulse(level, player, ParticleTypes.PORTAL, 6, 4.0F, 0.4, true);
            case 15 -> pulse(level, player, ParticleTypes.GLOW, 5, 6.0F, 0.6, false);
            case 16 -> beam(level, player, origin, look, ParticleTypes.CRIT, 13, 13.0F);
            case 17 -> beam(level, player, origin, look, ParticleTypes.SWEEP_ATTACK, 12, 6.0F);
            case 18 -> bloodSiphon(level, player);
            case 19 -> beam(level, player, origin, look, ParticleTypes.SNOWFLAKE, 10, 8.0F);
            case 20 -> rain(level, player, ParticleTypes.FLAME, 12, 12.0F);
            case 21 -> beam(level, player, origin, look, ParticleTypes.ENCHANT, 14, 7.0F);
            case 22 -> {
                celestialGuard(level, player, origin);
                player.heal(6.0F);
            }
            case 23 -> pulse(level, player, ParticleTypes.PORTAL, 8, 7.0F, 2.2, true);
            case 24 -> beam(level, player, origin, look, ParticleTypes.DRAGON_BREATH, 12, 9.0F);
            case 25 -> rain(level, player, ParticleTypes.END_ROD, 11, 8.0F);
            case 26 -> natureBloom(level, player);
            case 27 -> pulse(level, player, ParticleTypes.DRAGON_BREATH, 7, 11.0F, 1.5, false);
            case 28 -> rain(level, player, ParticleTypes.FLASH, 14, 15.0F);
            case 29 -> {
                pulse(level, player, ParticleTypes.END_ROD, 10, 14.0F, 2.0, false);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 2));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 2));
            }
            default -> astralBurst(level, player, origin);
        }
        applyStaffAffinity(level, player, staff);
        staffTechniqueVisual(level, player, staff, technique, origin, look);
        if (technique == 1) {
            pulse(level, player, ParticleTypes.ENCHANT, 4.5, 3.5F, 0.9, false);
            damageRadius(level, player, 4.5, 5.0F, 0.8);
        } else if (technique == 2) {
            pulse(level, player, ParticleTypes.FLASH, 7.0, 8.0F, 1.5, false);
            pulse(level, player, ParticleTypes.END_ROD, 6.0, 5.0F, 1.1, true);
            damageRadius(level, player, 7.0, 12.0F, 1.4);
            applyStaffUltimate(level, player, staff);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.85F, 0.8F + spell * 0.015F + technique * 0.12F);
    }


    /**
     * Adds a technique-specific shape around the staff's elemental particle style.
     * Technique 1 draws a piercing beam; technique 2 draws a rising spiral ring.
     */
    private void staffTechniqueVisual(ServerLevel level, Player player, ItemStack staff,
                                      int technique, Vec3 origin, Vec3 look) {
        String id = BuiltInRegistries.ITEM.getKey(staff.getItem()).getPath();
        ParticleOptions particle = switch (id) {
            case "astral_staff", "celestial_staff" -> ParticleTypes.END_ROD;
            case "void_staff" -> ParticleTypes.REVERSE_PORTAL;
            case "inferno_staff" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "thunder_staff" -> ParticleTypes.ELECTRIC_SPARK;
            case "frost_staff" -> ParticleTypes.SNOWFLAKE;
            case "nature_staff" -> ParticleTypes.HAPPY_VILLAGER;
            case "blood_staff" -> ParticleTypes.DAMAGE_INDICATOR;
            default -> ParticleTypes.ENCHANT;
        };

        Vec3 center = player.position().add(0, 0.12, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, technique == 2 ? 1.0F : 0.72F,
                technique == 2 ? 0.78F : 1.18F);
        staffSignatureVisual(level, id, center, technique);

        // Elemental casting seal: a precise ring with alternating rune sparks.
        int runePoints = technique == 2 ? 56 : 40;
        double sealRadius = technique == 2 ? 2.0 : 1.25;
        for (int point = 0; point < runePoints; point++) {
            double angle = Math.PI * 2.0 * point / runePoints;
            double radius = sealRadius + (point % 4 == 0 ? 0.12 : 0.0);
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, x, center.y, z, 2,
                    0.025, 0.025, 0.025, 0.006);
            if (point % 5 == 0) {
                level.sendParticles(ParticleTypes.ENCHANT, x, center.y + 0.08, z, 2,
                        0.04, 0.06, 0.04, 0.025);
            }
        }

        if (technique == 0) {
            // A short twin-helix of magic surges from the staff before the main spell.
            Vec3 direction = look.normalize();
            Vec3 side = direction.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
            side = side.normalize();
            for (int step = 1; step <= 18; step++) {
                double progress = step / 18.0;
                Vec3 point = origin.add(direction.scale(progress * 3.2));
                double twist = progress * Math.PI * 6.0;
                Vec3 offset = side.scale(Math.cos(twist) * 0.28)
                        .add(0, Math.sin(twist) * 0.28, 0);
                level.sendParticles(particle, point.x + offset.x, point.y + offset.y,
                        point.z + offset.z, 3, 0.035, 0.035, 0.035, 0.012);
                level.sendParticles(ParticleTypes.ENCHANT,
                        point.x - offset.x, point.y - offset.y, point.z - offset.z,
                        1, 0.025, 0.025, 0.025, 0.01);
            }
            return;
        }

        if (technique == 1) {
            Vec3 direction = look.normalize();
            Vec3 side = direction.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
            side = side.normalize();
            for (int step = 1; step <= 28; step++) {
                double progress = step / 28.0;
                Vec3 point = origin.add(direction.scale(progress * 11.8));
                double twist = progress * Math.PI * 10.0;
                Vec3 offset = side.scale(Math.cos(twist) * 0.22)
                        .add(0, Math.sin(twist) * 0.22, 0);
                level.sendParticles(particle, point.x + offset.x, point.y + offset.y,
                        point.z + offset.z, 4, 0.04, 0.04, 0.04, 0.016);
                if (step % 3 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD,
                            point.x - offset.x, point.y - offset.y, point.z - offset.z,
                            1, 0.025, 0.025, 0.025, 0.01);
                }
            }
            Vec3 impact = origin.add(direction.scale(11.8));
            level.sendParticles(ParticleTypes.FLASH, impact.x, impact.y, impact.z,
                    1, 0, 0, 0, 0);
            return;
        }

        if (technique == 2) {
            // A rising double helix climbs through a wide, expanding elemental seal.
            for (int step = 0; step < 64; step++) {
                double progress = step / 63.0;
                double angle = progress * Math.PI * 12.0;
                double radius = 0.7 + progress * 1.65;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + progress * 3.6;
                level.sendParticles(particle, x, y, z, 3,
                        0.055, 0.065, 0.055, 0.014);
                double otherAngle = angle + Math.PI;
                level.sendParticles(particle,
                        center.x + Math.cos(otherAngle) * radius, y,
                        center.z + Math.sin(otherAngle) * radius, 2,
                        0.045, 0.055, 0.045, 0.012);
            }
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 3.4, center.z,
                    1, 0, 0, 0, 0);
        }
    }

    /** Adds a recognizable elemental seal for each staff, growing for the ultimate technique. */
    private void staffSignatureVisual(ServerLevel level, String id, Vec3 center, int technique) {
        double scale = technique == 2 ? 1.65 : technique == 1 ? 1.2 : 0.85;
        int points = technique == 2 ? 64 : 40;
        double radius = 1.05 * scale;
        switch (id) {
            case "astral_staff" -> {
                for (int spoke = 0; spoke < 8; spoke++) {
                    double angle = Math.PI * 2.0 * spoke / 8.0;
                    for (int step = 1; step <= 8; step++) {
                        double r = radius * step / 8.0;
                        double x = center.x + Math.cos(angle) * r;
                        double z = center.z + Math.sin(angle) * r;
                        level.sendParticles(ParticleTypes.END_ROD, x, center.y + 0.15, z,
                                2, 0.025, 0.035, 0.025, 0.006);
                    }
                }
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2.0 * i / points;
                    double r = radius * 0.55;
                    level.sendParticles(ParticleTypes.ENCHANT,
                            center.x + Math.cos(a) * r, center.y + 0.5, center.z + Math.sin(a) * r,
                            2, 0.04, 0.06, 0.04, 0.02);
                }
            }
            case "void_staff" -> {
                for (int strand = 0; strand < 2; strand++) {
                    for (int i = 0; i < points; i++) {
                        double t = i / (double) (points - 1);
                        double a = t * Math.PI * 5.0 + strand * Math.PI;
                        double r = 0.35 + t * radius;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        double y = center.y + t * (technique == 2 ? 3.0 : 1.65);
                        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z,
                                3, 0.045, 0.06, 0.045, 0.012);
                    }
                }
                for (int i = 0; i < 3; i++) {
                    double y = center.y + i * 0.7;
                    for (int p = 0; p < 28; p++) {
                        double a = Math.PI * 2.0 * p / 28.0;
                        level.sendParticles(ParticleTypes.PORTAL,
                                center.x + Math.cos(a) * radius * (0.55 + i * 0.18), y,
                                center.z + Math.sin(a) * radius * (0.55 + i * 0.18),
                                2, 0.035, 0.04, 0.035, 0.015);
                    }
                }
            }
            case "inferno_staff" -> {
                for (int i = 0; i < points; i++) {
                    double t = i / (double) points;
                    double a = t * Math.PI * 2.0 * 2.5;
                    double r = 0.25 + t * radius;
                    double x = center.x + Math.cos(a) * r;
                    double z = center.z + Math.sin(a) * r;
                    double y = center.y + t * (technique == 2 ? 2.8 : 1.2);
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z,
                            3, 0.06, 0.08, 0.06, 0.012);
                    if (i % 3 == 0) level.sendParticles(ParticleTypes.FLAME,
                            x, y + 0.12, z, 2, 0.05, 0.08, 0.05, 0.018);
                }
                level.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.2, center.z,
                        technique == 2 ? 18 : 8, 0.35, 0.15, 0.35, 0.02);
            }
            case "celestial_staff" -> {
                for (int ring = 0; ring < 3; ring++) {
                    for (int i = 0; i < points; i++) {
                        double a = Math.PI * 2.0 * i / points;
                        double r = radius * (0.55 + ring * 0.27);
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        double y = center.y + ring * 0.48 + Math.sin(a * 2 + ring) * 0.12;
                        level.sendParticles(ParticleTypes.END_ROD, x, y, z,
                                2, 0.025, 0.035, 0.025, 0.006);
                    }
                }
                for (int i = 0; i < 20; i++) {
                    double a = Math.PI * 2.0 * i / 20.0;
                    level.sendParticles(ParticleTypes.FIREWORK,
                            center.x + Math.cos(a) * radius * 0.45, center.y + 0.9,
                            center.z + Math.sin(a) * radius * 0.45, 1, 0.02, 0.02, 0.02, 0.005);
                }
            }
            case "thunder_staff" -> {
                for (int branch = 0; branch < 6; branch++) {
                    double base = Math.PI * 2.0 * branch / 6.0;
                    for (int step = 1; step <= 9; step++) {
                        double t = step / 9.0;
                        double jitter = Math.sin(step * 4.7 + branch) * 0.16;
                        double x = center.x + Math.cos(base) * radius * t + Math.cos(base + 1.57) * jitter;
                        double z = center.z + Math.sin(base) * radius * t + Math.sin(base + 1.57) * jitter;
                        double y = center.y + t * (technique == 2 ? 2.6 : 1.1);
                        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z,
                                4, 0.035, 0.05, 0.035, 0.035);
                    }
                }
                level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 0.7, center.z,
                        1, 0, 0, 0, 0);
            }
            case "frost_staff" -> {
                for (int spoke = 0; spoke < 6; spoke++) {
                    double a = Math.PI * 2.0 * spoke / 6.0;
                    for (int step = 1; step <= 9; step++) {
                        double r = radius * step / 9.0;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        level.sendParticles(ParticleTypes.SNOWFLAKE, x, center.y + 0.12, z,
                                3, 0.025, 0.04, 0.025, 0.004);
                        if (step % 3 == 0) level.sendParticles(ParticleTypes.ITEM_SNOWBALL,
                                x, center.y + 0.2, z, 1, 0.02, 0.02, 0.02, 0.01);
                    }
                }
                for (int i = 0; i < 32; i++) {
                    double a = Math.PI * 2.0 * i / 32.0;
                    level.sendParticles(ParticleTypes.SNOWFLAKE,
                            center.x + Math.cos(a) * radius * 0.45, center.y + 0.8,
                            center.z + Math.sin(a) * radius * 0.45, 2, 0.03, 0.04, 0.03, 0.004);
                }
            }
            case "nature_staff" -> {
                for (int petal = 0; petal < 8; petal++) {
                    double a = Math.PI * 2.0 * petal / 8.0;
                    for (int step = 1; step <= 8; step++) {
                        double t = step / 8.0;
                        double r = radius * t;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        double y = center.y + Math.sin(t * Math.PI) * 0.55;
                        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z,
                                2, 0.035, 0.05, 0.035, 0.012);
                        if (step % 2 == 0) level.sendParticles(ParticleTypes.COMPOSTER,
                                x, y + 0.12, z, 1, 0.025, 0.035, 0.025, 0.008);
                    }
                }
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI * 2.0 * i / 16.0;
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            center.x + Math.cos(a) * radius * 0.5, center.y + 1.0,
                            center.z + Math.sin(a) * radius * 0.5, 2, 0.04, 0.06, 0.04, 0.015);
                }
            }
            case "blood_staff" -> {
                for (int strand = 0; strand < 3; strand++) {
                    for (int i = 0; i < points; i++) {
                        double t = i / (double) (points - 1);
                        double a = t * Math.PI * 5.0 + strand * Math.PI * 2.0 / 3.0;
                        double r = 0.25 + t * radius;
                        double x = center.x + Math.cos(a) * r;
                        double z = center.z + Math.sin(a) * r;
                        double y = center.y + t * (technique == 2 ? 2.2 : 0.85);
                        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y, z,
                                2, 0.035, 0.05, 0.035, 0.012);
                        if (i % 4 == 0) level.sendParticles(ParticleTypes.CRIMSON_SPORE,
                                x, y + 0.08, z, 2, 0.04, 0.05, 0.04, 0.008);
                    }
                }
                level.sendParticles(ParticleTypes.SOUL, center.x, center.y + 0.4, center.z,
                        technique == 2 ? 24 : 10, 0.25, 0.35, 0.25, 0.025);
            }
            default -> {
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2.0 * i / points;
                    level.sendParticles(ParticleTypes.ENCHANT,
                            center.x + Math.cos(a) * radius, center.y + 0.1,
                            center.z + Math.sin(a) * radius, 2, 0.03, 0.04, 0.03, 0.01);
                }
            }
        }
    }

    /** Applies a small elemental signature to each staff cast, not just its ultimate. */
    private void applyStaffAffinity(ServerLevel level, Player player, ItemStack staff) {
        String id = BuiltInRegistries.ITEM.getKey(staff.getItem()).getPath();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
            player.getBoundingBox().inflate(4.5), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player));
        switch (id) {
            case "astral_staff" -> {
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 28, 1.5, 1.0, 1.5, 0.04);
            }
            case "void_staff" -> {
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 32, 1.4, 0.9, 1.4, 0.08);
            }
            case "inferno_staff" -> {
                for (LivingEntity target : targets) target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 60));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 36, 1.4, 0.9, 1.4, 0.03);
            }
            case "celestial_staff" -> {
                player.heal(1.0F);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 30, 1.3, 1.0, 1.3, 0.05);
            }
            case "thunder_staff" -> {
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 42, 1.5, 1.0, 1.5, 0.12);
            }
            case "frost_staff" -> {
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(), 38, 1.5, 1.0, 1.5, 0.03);
            }
            case "nature_staff" -> {
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.POISON, 50, 0));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0));
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 26, 1.4, 0.9, 1.4, 0.04);
            }
            case "blood_staff" -> {
                if (!targets.isEmpty()) player.heal(Math.min(4.0F, targets.size() * 0.5F));
                for (LivingEntity target : targets) target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0));
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0, player.getZ(), 24, 1.3, 0.9, 1.3, 0.04);
            }
            default -> { }
        }
    }

    /** Adds a staff-specific ultimate effect so the third technique feels different for each legendary staff. */
    private void applyStaffUltimate(ServerLevel level, Player player, ItemStack staff) {
        String id = BuiltInRegistries.ITEM.getKey(staff.getItem()).getPath();
        AABB area = player.getBoundingBox().inflate(7.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
            entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player));
        switch (id) {
            case "astral_staff" -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                }
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 180, 3.5, 2.0, 3.5, 0.12);
            }
            case "void_staff" -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 2));
                }
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 150, 3.0, 1.8, 3.0, 0.25);
            }
            case "inferno_staff" -> {
                // Minecraft 1.21.1 uses remaining fire ticks rather than the older seconds-based method.
                for (LivingEntity target : targets) target.setRemainingFireTicks(160);
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 170, 3.0, 1.5, 3.0, 0.08);
            }
            case "celestial_staff" -> {
                player.heal(8.0F);
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2));
                List<LivingEntity> allies = level.getEntitiesOfClass(LivingEntity.class, area,
                    entity -> entity != player && entity.isAlive() && entity.isAlliedTo(player));
                for (LivingEntity ally : allies) {
                    ally.heal(6.0F);
                    ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                }
                level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 160, 3.0, 2.0, 3.0, 0.1);
            }
            case "thunder_staff" -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
                }
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 180, 3.5, 2.0, 3.5, 0.16);
            }
            case "frost_staff" -> {
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 3));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 1.0, player.getZ(), 180, 3.0, 1.8, 3.0, 0.05);
            }
            case "nature_staff" -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, 2));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1));
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1));
                }
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 140, 3.0, 1.8, 3.0, 0.08);
            }
            case "blood_staff" -> {
                player.heal(12.0F);
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                }
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0, player.getZ(), 130, 2.8, 1.5, 2.8, 0.08);
            }
            default -> { }
        }
    }

    private void astralBurst(ServerLevel level, Player player, Vec3 origin) {
        // Eight radiant spokes with a smaller inner star ring.
        for (int spoke = 0; spoke < 8; spoke++) {
            double angle = Math.PI * 2.0 * spoke / 8.0;
            Vec3 direction = new Vec3(Math.cos(angle), 0.18 * (spoke % 2 == 0 ? 1 : -1), Math.sin(angle));
            for (int step = 1; step <= 12; step++) {
                Vec3 point = origin.add(direction.scale(step * 0.42));
                level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                        3, 0.06, 0.08, 0.06, 0.012);
            }
        }
        for (int i = 0; i < 40; i++) {
            double angle = Math.PI * 2.0 * i / 40.0;
            double radius = 2.0 + (i % 2) * 0.35;
            double x = origin.x + Math.cos(angle) * radius;
            double z = origin.z + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.WITCH, x, origin.y, z, 2, 0.04, 0.08, 0.04, 0.01);
        }
        level.sendParticles(ParticleTypes.END_ROD, origin.x, origin.y, origin.z, 55, 1.0, 0.8, 1.0, 0.09);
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
            Vec3 travel = destination.subtract(start);
            Vec3 direction = travel.normalize();
            Vec3 side = direction.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
            side = side.normalize();
            Vec3 vertical = direction.cross(side).normalize();

            // A pair of rotating rift gates frame the departure and arrival.
            for (int gate = 0; gate < 2; gate++) {
                Vec3 center = (gate == 0 ? start : destination).add(0, 1.0, 0);
                for (int point = 0; point < 32; point++) {
                    double angle = Math.PI * 2.0 * point / 32.0;
                    Vec3 offset = side.scale(Math.cos(angle) * 0.9)
                            .add(vertical.scale(Math.sin(angle) * 1.35));
                    Vec3 position = center.add(offset);
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, position.x, position.y, position.z,
                            3, 0.035, 0.035, 0.035, 0.025);
                }
                level.sendParticles(ParticleTypes.PORTAL, center.x, center.y, center.z,
                        28, 0.35, 0.55, 0.35, 0.22);
            }

            // A twisting trail connects both gates to sell the rift dash.
            for (int step = 1; step < 16; step++) {
                double progress = step / 16.0;
                Vec3 center = start.add(travel.scale(progress)).add(0, 1.0, 0);
                double angle = progress * Math.PI * 10.0;
                Vec3 offset = side.scale(Math.cos(angle) * 0.32)
                        .add(vertical.scale(Math.sin(angle) * 0.32));
                Vec3 position = center.add(offset);
                level.sendParticles(ParticleTypes.PORTAL, position.x, position.y, position.z,
                        5, 0.08, 0.08, 0.08, 0.04);
            }

            player.teleportTo(destination.x, destination.y, destination.z);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, destination.x, destination.y + 1.0, destination.z,
                    55, 0.55, 0.8, 0.55, 0.18);
            level.sendParticles(ParticleTypes.FLASH, destination.x, destination.y + 1.0, destination.z,
                    1, 0, 0, 0, 0);
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.2F);
        }
    }

    private void natureBloom(ServerLevel level, Player player) {
        Vec3 center = player.position();
        player.level().playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 1.15F, 0.72F);
        // Three expanding ground sigils establish the spell's casting circle.
        for (int ring = 0; ring < 3; ring++) {
            double radius = 1.35 + ring * 1.05;
            int points = 48;
            for (int point = 0; point < points; point++) {
                double angle = Math.PI * 2.0 * point / points;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, center.y + 0.12, z,
                        1, 0.025, 0.025, 0.025, 0.005);
                if (point % 3 == 0) {
                    level.sendParticles(ParticleTypes.COMPOSTER, x, center.y + 0.18, z,
                            2, 0.04, 0.04, 0.04, 0.01);
                }
            }
        }
        // Twisting root columns climb from the circle like animated vines.
        for (int root = 0; root < 16; root++) {
            double baseAngle = Math.PI * 2.0 * root / 16.0;
            double radius = 2.7 + 0.25 * Math.sin(root * 1.7);
            for (int segment = 0; segment < 22; segment++) {
                double progress = segment / 21.0;
                double angle = baseAngle + progress * Math.PI * 1.8;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + progress * 3.0;
                level.sendParticles(ParticleTypes.COMPOSTER, x, y, z, 3,
                        0.07, 0.08, 0.07, 0.012);
                if (segment % 3 == 0) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 2,
                            0.1, 0.1, 0.1, 0.018);
                }
            }
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                center.x, center.y + 1.1, center.z, 80, 2.1, 1.3, 2.1, 0.08);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1.0, center.z,
                1, 0, 0, 0, 0);
        player.heal(3.0F);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));

        AABB area = player.getBoundingBox().inflate(4.8, 2.5, 4.8);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            if (target.distanceToSqr(player) <= 30.0) {
                target.hurt(level.damageSources().magic(), 5.0F);
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                level.sendParticles(ParticleTypes.COMPOSTER,
                        target.getX(), target.getY() + 0.4, target.getZ(),
                        16, 0.25, 0.3, 0.25, 0.025);
            }
        }
    }

    private void bloodSiphon(ServerLevel level, Player player) {
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.55, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN,
                SoundSource.PLAYERS, 0.7F, 1.25F);
        // A layered crimson-looking vortex gathers around the caster.
        for (int ring = 0; ring < 4; ring++) {
            double radius = 0.65 + ring * 0.48;
            for (int point = 0; point < 40; point++) {
                double angle = Math.PI * 2.0 * point / 40.0 + ring * 0.35;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + Math.sin(angle * 2.0 + ring) * 0.28;
                level.sendParticles(ParticleTypes.SOUL, x, y, z, 2,
                        0.025, 0.04, 0.025, 0.01);
                if (point % 4 == 0) {
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y, z, 1,
                            0.02, 0.02, 0.02, 0.005);
                }
            }
        }
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z,
                1, 0, 0, 0, 0);
        AABB area = player.getBoundingBox().inflate(8.0, 4.0, 8.0);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player)
                        && entity.distanceToSqr(player) <= 64.0);
        int drained = 0;
        for (LivingEntity target : targets) {
            Vec3 end = target.position().add(0, target.getBbHeight() * 0.5, 0);
            Vec3 delta = center.subtract(end);
            // Multiple interwoven strands make each life-drain link read as a spell beam.
            for (int step = 0; step <= 24; step++) {
                double progress = step / 24.0;
                Vec3 point = end.add(delta.scale(progress));
                level.sendParticles(ParticleTypes.SOUL, point.x, point.y, point.z,
                        3, 0.07, 0.07, 0.07, 0.02);
                if (step % 2 == 0) {
                    Vec3 swirl = new Vec3(Math.cos(progress * Math.PI * 8.0) * 0.18,
                            Math.sin(progress * Math.PI * 8.0) * 0.18,
                            Math.sin(progress * Math.PI * 8.0) * 0.18);
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                            point.x + swirl.x, point.y + swirl.y, point.z + swirl.z,
                            2, 0.035, 0.035, 0.035, 0.012);
                    level.sendParticles(ParticleTypes.SOUL,
                            point.x - swirl.x, point.y - swirl.y, point.z - swirl.z,
                            2, 0.035, 0.035, 0.035, 0.012);
                }
            }
            if (target.hurt(level.damageSources().magic(), 5.0F)) {
                drained++;
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            }
            level.sendParticles(ParticleTypes.SOUL,
                    end.x, end.y, end.z, 10, 0.18, 0.22, 0.18, 0.025);
        }
        player.heal(Math.min(10.0F, drained * 2.0F));
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                center.x, center.y, center.z, 36, 1.0, 0.8, 1.0, 0.035);
        level.sendParticles(ParticleTypes.SOUL,
                center.x, center.y, center.z, 50, 1.2, 1.0, 1.2, 0.04);
    }

    private void frostNova(ServerLevel level, Player player) {
        Vec3 center = player.position().add(0, 0.15, 0);
        for (int ring = 0; ring < 3; ring++) {
            double radius = 1.8 + ring * 1.25;
            int points = 32 + ring * 8;
            for (int step = 0; step < points; step++) {
                double angle = Math.PI * 2.0 * step / points;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                double y = center.y + 0.08 * Math.sin(angle * 4.0 + ring);
                level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 3,
                        0.08, 0.12, 0.08, 0.015);
                if (step % 4 == 0) {
                    level.sendParticles(ParticleTypes.CLOUD, x, y + 0.25, z, 2,
                            0.12, 0.2, 0.12, 0.01);
                }
            }
        }
        for (int shard = 0; shard < 12; shard++) {
            double angle = Math.PI * 2.0 * shard / 12.0;
            double x = center.x + Math.cos(angle) * 4.8;
            double z = center.z + Math.sin(angle) * 4.8;
            for (int height = 0; height < 5; height++) {
                level.sendParticles(ParticleTypes.SNOWFLAKE, x, center.y + height * 0.32, z,
                        5, 0.1, 0.12, 0.1, 0.02);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 0.8, center.z,
                1, 0, 0, 0, 0);

        AABB area = player.getBoundingBox().inflate(5.8, 3.0, 5.8);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            if (target.distanceToSqr(player) <= 34.0) {
                target.hurt(level.damageSources().magic(), 6.0F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 2));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                Vec3 push = target.position().subtract(player.position());
                if (push.lengthSqr() > 1.0E-5) {
                    push = push.normalize().scale(0.7);
                    target.push(push.x, 0.25, push.z);
                }
                level.sendParticles(ParticleTypes.SNOWFLAKE,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        22, 0.3, 0.4, 0.3, 0.035);
            }
        }
    }

    private void thunderLance(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        Vec3 direction = look.normalize();
        Vec3 side = direction.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 previous = origin;
        for (int step = 1; step <= 28; step++) {
            double distance = step * 0.42;
            double jitter = Math.sin(step * 2.35) * 0.24;
            Vec3 point = origin.add(direction.scale(distance)).add(side.scale(jitter));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z,
                    5, 0.07, 0.07, 0.07, 0.04);
            if (step % 2 == 0) {
                Vec3 midpoint = previous.add(point).scale(0.5);
                level.sendParticles(ParticleTypes.CRIT, midpoint.x, midpoint.y, midpoint.z,
                        2, 0.04, 0.04, 0.04, 0.02);
            }
            previous = point;
        }
        Vec3 end = origin.add(direction.scale(11.8));
        level.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        AABB area = player.getBoundingBox().expandTowards(direction.scale(12.0)).inflate(1.35, 1.5, 1.35);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 offset = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double forward = offset.dot(direction);
            double lateral = offset.subtract(direction.scale(forward)).length();
            if (forward >= 0.0 && forward <= 12.0 && lateral <= 1.45) {
                target.hurt(level.damageSources().magic(), 8.0F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        18, 0.3, 0.35, 0.3, 0.08);
            }
        }
    }

    private void crimsonArc(ServerLevel level, Player player, Vec3 origin, Vec3 look) {
        Vec3 direction = look.normalize();
        Vec3 side = direction.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 arcCenter = origin.add(direction.scale(4.2));

        // A broad, forward-facing crescent of flame rather than a straight beam.
        for (int point = 0; point <= 32; point++) {
            double angle = Math.PI * point / 32.0;
            double lateral = Math.cos(angle) * 2.8;
            double depth = Math.sin(angle) * 1.35;
            Vec3 position = arcCenter.add(side.scale(lateral)).subtract(direction.scale(depth));
            level.sendParticles(ParticleTypes.FLAME, position.x, position.y, position.z,
                    4, 0.08, 0.12, 0.08, 0.018);
            if (point % 4 == 0) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, position.x, position.y, position.z,
                        3, 0.12, 0.16, 0.12, 0.025);
            }
        }
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, arcCenter.x, arcCenter.y, arcCenter.z,
                1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.FLASH, arcCenter.x, arcCenter.y, arcCenter.z,
                1, 0, 0, 0, 0);

        AABB area = player.getBoundingBox().expandTowards(direction.scale(7.0)).inflate(3.2, 2.0, 3.2);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 offset = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double forward = offset.dot(direction);
            double lateral = Math.abs(offset.dot(side));
            if (forward >= 0.0 && forward <= 8.0 && lateral <= 3.1
                    && Math.abs(offset.y) <= 2.4) {
                target.hurt(level.damageSources().magic(), 7.0F);
                target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 60));
                target.knockback(0.55, -direction.x, -direction.z);
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                        8, 0.22, 0.25, 0.22, 0.04);
            }
        }
    }

    private void celestialGuard(ServerLevel level, Player player, Vec3 origin) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 180, 1));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 180, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
        // Two intersecting luminous hoops form a visible protective ward.
        for (int ring = 0; ring < 2; ring++) {
            for (int i = 0; i < 48; i++) {
                double angle = Math.PI * 2.0 * i / 48.0;
                double radius = 1.15;
                double xOffset = Math.cos(angle) * radius;
                double zOffset = Math.sin(angle) * radius;
                double yOffset = ring == 0 ? Math.sin(angle) * 0.8 : Math.cos(angle) * 0.8;
                level.sendParticles(ParticleTypes.END_ROD,
                        origin.x + xOffset, origin.y + yOffset, origin.z + zOffset,
                        2, 0.025, 0.035, 0.025, 0.006);
            }
        }
        level.sendParticles(ParticleTypes.ENCHANT, origin.x, origin.y, origin.z, 65, 0.75, 0.9, 0.75, 0.65);
        level.sendParticles(ParticleTypes.FLASH, origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);
    }

    private void pulse(ServerLevel level, Player player, ParticleOptions particle, double radius, float damage, double knockback, boolean debuff) {
        Vec3 center = player.position().add(0, 0.9, 0);
        // Layered expanding rings make the shockwave read as a deliberate spell shape.
        for (int ring = 1; ring <= 3; ring++) {
            double ringRadius = radius * ring / 3.0;
            int points = Math.max(16, (int) (ringRadius * 14));
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2.0 * i / points;
                double x = center.x + Math.cos(angle) * ringRadius;
                double z = center.z + Math.sin(angle) * ringRadius;
                double y = center.y + Math.sin(angle * 3 + ring) * 0.18;
                level.sendParticles(particle, x, y, z, 2, 0.04, 0.08, 0.04, 0.012);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(particle, center.x, center.y, center.z, 36, 0.35, 0.5, 0.35, 0.035);

        AABB area = player.getBoundingBox().inflate(radius, 2.5, radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player))) {
            double dx = target.getX() - center.x;
            double dz = target.getZ() - center.z;
            double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
            if (horizontalDistance > radius + target.getBbWidth() * 0.5
                    || Math.abs(target.getY() + target.getBbHeight() * 0.5 - center.y) > 2.5) continue;
            if (damage > 0) target.hurt(level.damageSources().magic(), damage);
            if (knockback > 0) {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.knockback(knockback, -away.x, -away.z);
            }
            if (debuff) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    private void beam(ServerLevel level, Player player, Vec3 origin, Vec3 look, ParticleOptions particle, int length, float damage) {
        Vec3 direction = look.normalize();
        Vec3 side = direction.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1.0E-5) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 vertical = direction.cross(side).normalize();

        // A bright central beam with two twisting outer strands.
        for (int step = 1; step <= length * 4; step++) {
            double distance = step * 0.25;
            Vec3 point = origin.add(direction.scale(distance));
            level.sendParticles(particle, point.x, point.y, point.z,
                    5, 0.10, 0.10, 0.10, 0.012);
            double angle = distance * 2.8;
            for (int strand = -1; strand <= 1; strand += 2) {
                Vec3 offset = side.scale(Math.cos(angle) * 0.38 * strand)
                        .add(vertical.scale(Math.sin(angle) * 0.38));
                Vec3 ribbon = point.add(offset);
                level.sendParticles(particle, ribbon.x, ribbon.y, ribbon.z,
                        2, 0.035, 0.035, 0.035, 0.006);
            }
        }

        Vec3 endpoint = origin.add(direction.scale(length));
        level.sendParticles(ParticleTypes.FLASH, endpoint.x, endpoint.y, endpoint.z, 1, 0, 0, 0, 0);
        level.sendParticles(particle, endpoint.x, endpoint.y, endpoint.z,
                32, 0.55, 0.55, 0.55, 0.045);

        AABB path = player.getBoundingBox().expandTowards(direction.scale(length)).inflate(1.6);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, path,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player))) {
            Vec3 offset = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double along = offset.dot(direction);
            if (along >= 0.0 && along <= length) {
                double distanceFromBeam = offset.subtract(direction.scale(along)).length();
                if (distanceFromBeam <= 1.15 + target.getBbWidth() * 0.5) {
                    target.hurt(level.damageSources().magic(), damage);
                    target.knockback(0.65, -direction.x, -direction.z);
                    level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.5,
                            target.getZ(), 12, 0.3, 0.35, 0.3, 0.08);
                }
            }
        }
    }

    private void rain(ServerLevel level, Player player, ParticleOptions particle, int radius, float damage) {
        Vec3 center = player.position();
        // Falling spell columns spiral inward instead of appearing as one scattered burst.
        for (int column = 0; column < 28; column++) {
            double angle = column * 2.399963229728653;
            double distance = radius * (0.28 + 0.68 * ((column % 7) / 6.0));
            double x = center.x + Math.cos(angle) * distance;
            double z = center.z + Math.sin(angle) * distance;
            double startY = center.y + 5.0 + (column % 4) * 0.65;
            for (int segment = 0; segment < 5; segment++) {
                double y = startY - segment * 0.85;
                level.sendParticles(particle, x, y, z, 3, 0.12, 0.18, 0.12, 0.018);
            }
            if (column % 4 == 0) {
                level.sendParticles(ParticleTypes.FLASH, x, center.y + 0.15, z, 1, 0, 0, 0, 0);
            }
        }

        // A ground-level rune ring marks the spell's actual damage area.
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2.0 * i / 48.0;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            level.sendParticles(particle, x, center.y + 0.12, z, 2, 0.04, 0.05, 0.04, 0.008);
        }
        damageRadius(level, player, radius, damage, 0.9);
    }

    private void damageRadius(ServerLevel level, Player player, double radius, float damage, double knockback) {
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive() && !e.isAlliedTo(player));
        for (LivingEntity target : targets) {
            target.hurt(level.damageSources().magic(), damage);
            Vec3 away = target.position().subtract(player.position()).normalize();
            target.knockback(knockback, -away.x, -away.z);
        }
    }
}
