package grim_zarall.grimlin_weaponry.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class GWConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // ============================================================================================
    // UMBRAL EDGE CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Integer> UMBRAL_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Integer> UMBRAL_COOLDOWN;
    public static final ForgeConfigSpec.ConfigValue<Integer> UMBRAL_ABSORPTION;
    public static final ForgeConfigSpec.ConfigValue<Double> UMBRAL_BURST_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> UMBRAL_BURST_RANGE;
    public static final ForgeConfigSpec.BooleanValue UMBRAL_BURST_PVP;
    public static final ForgeConfigSpec.BooleanValue UMBRAL_BURST_FRIENDLIES;

    // ============================================================================================
    // STORM SWORD CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Integer> MAX_STATIC_CHARGE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_LIGHTNING_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_LIGHTNING_CHANCE_THUNDER;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_LIGHTNING_CHANCE_RAIN;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_EFFECT_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_EFFECT_AMPLIFIER;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHARGE_INTERVAL;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_VISUAL_INTERVAL;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_PARTICLE_COUNT;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHARGE_PARTICLES;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_DASH_BASE_SPEED;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_DASH_SPEED_PER_CHARGE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_DASH_BASE_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_DASH_DAMAGE_PER_CHARGE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_DASH_RANGE;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_DASH_COOLDOWN_NORMAL;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_DASH_COOLDOWN_EMPTY;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_LUNGE_SPEED;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_LUNGE_COOLDOWN;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_LUNGE_SLOW_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_LUNGE_WEAK_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_CHAIN_BASE_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_CHAIN_DAMAGE_PER_CHARGE;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHAIN_COUNT;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_CHAIN_RANGE;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHAIN_WINDOW;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHAIN_REQUIRED_HITS;
    public static final ForgeConfigSpec.ConfigValue<Double> STORM_CHARGE_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<Integer> STORM_CHARGE_COOLDOWN;

    // ============================================================================================
    // DAWN BREAKER CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Integer> DAWN_SOLAR_FIRE_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_FIRE_BASE_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_FIRE_NOON_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_FIRE_WATER_BONUS;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_EXPLOSION_BASE_RADIUS;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_EXPLOSION_NOON_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_EXPLOSION_BASE_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> DAWN_SOLAR_EXPLOSION_DAMAGE;

    // ============================================================================================
    // PLAGUE MACE CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Integer> PLAGUE_RAT_COUNT;
    public static final ForgeConfigSpec.ConfigValue<Integer> PLAGUE_RAT_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Double> PLAGUE_RAT_DAMAGE;
    public static final ForgeConfigSpec.ConfigValue<Double> PLAGUE_HEAL_AMOUNT;
    public static final ForgeConfigSpec.ConfigValue<Double> PLAGUE_HEAL_SATURATION;

    // ============================================================================================
    // PRECURSOR'S SPEAR CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Integer> PRECURSOR_MAX_SORROW_CHARGES;
    public static final ForgeConfigSpec.ConfigValue<Double> PRECURSOR_SORROW_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> PRECURSOR_DODGE_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<Integer> PRECURSOR_STASIS_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Double> PRECURSOR_CRIT_FORCE_CHANCE;

    // ============================================================================================
    // VIOLET REAVERS CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Double> VIOLET_LOW_HEALTH_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> VIOLET_LOW_HEALTH_THRESHOLD;
    public static final ForgeConfigSpec.ConfigValue<Integer> VIOLET_RENT_STACKS_REQUIRED;
    public static final ForgeConfigSpec.ConfigValue<Integer> VIOLET_RENT_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Double> VIOLET_RENT_BONUS_DAMAGE_MIN;
    public static final ForgeConfigSpec.ConfigValue<Double> VIOLET_RENT_BONUS_DAMAGE_MAX;
    public static final ForgeConfigSpec.ConfigValue<Integer> VIOLET_SPEED_DURATION;
    public static final ForgeConfigSpec.ConfigValue<Integer> VIOLET_SPEED_AMPLIFIER;

    // ============================================================================================
    // SANGUINITE CONFIGURATION
    // ============================================================================================
    
    public static final ForgeConfigSpec.ConfigValue<Double> SANGUINITE_LIFESTEAL_RATE;
    public static final ForgeConfigSpec.ConfigValue<Double> SANGUINITE_MAX_HEAL_PER_HIT;

    static {
        BUILDER.push("Grimlin Weaponry Settings");

        // ============================================================================================
        // UMBRAL EDGE SETTINGS
        // ============================================================================================
        
        BUILDER.push("Umbral Edge");
        UMBRAL_DURATION = BUILDER.comment("How long Umbral Step lasts (in ticks). 20 ticks = 1 second.")
                .defineInRange("umbralDuration", 80, 20, 1200);

        UMBRAL_COOLDOWN = BUILDER.comment("Cooldown for the Umbral Step item (in ticks).")
                .defineInRange("umbralCooldown", 600, 0, 72000);

        UMBRAL_ABSORPTION = BUILDER.comment("The level of Absorption granted (Shadow Barrier). Level 0 = 2 hearts, Level 1 = 4 hearts.")
                .defineInRange("umbralAbsorptionLevel", 1, 0, 10);

        UMBRAL_BURST_DAMAGE = BUILDER.comment("Damage dealt by the Shadow Burst when Umbral Step ends.")
                .defineInRange("umbralBurstDamage", 6.0, 0.0, 100.0);

        UMBRAL_BURST_RANGE = BUILDER.comment("The radius of the Shadow Burst.")
                .defineInRange("umbralBurstRange", 5.0, 1.0, 20.0);

        UMBRAL_BURST_PVP = BUILDER.comment("Should the Shadow Burst hurt other players?")
                .define("umbralBurstPvP", true);

        UMBRAL_BURST_FRIENDLIES = BUILDER.comment("Should the Shadow Burst hurt animals and passive mobs?")
                .define("umbralBurstFriendlies", true);
        BUILDER.pop();

        // ============================================================================================
        // STORM SWORD SETTINGS
        // ============================================================================================
        
        BUILDER.push("Storm Sword");
        MAX_STATIC_CHARGE = BUILDER.comment("Maximum charge level for Static Charge. Each level adds 1 damage.")
                .defineInRange("maxStaticCharge", 5, 1, 20);

        STORM_LIGHTNING_CHANCE = BUILDER.comment("Chance (0.0 - 1.0) for lightning on hit in clear weather.")
                .defineInRange("stormLightningChance", 0.15, 0.0, 1.0);

        STORM_LIGHTNING_CHANCE_THUNDER = BUILDER.comment("Chance (0.0 - 1.0) for lightning on hit during thunderstorms.")
                .defineInRange("stormLightningChanceThunder", 1.0, 0.0, 1.0);

        STORM_LIGHTNING_CHANCE_RAIN = BUILDER.comment("Chance (0.0 - 1.0) for lightning on hit during rain.")
                .defineInRange("stormLightningChanceRain", 0.4, 0.0, 1.0);

        STORM_EFFECT_DURATION = BUILDER.comment("Duration of storm effects (speed/haste) during thunderstorms (in ticks).")
                .defineInRange("stormEffectDuration", 60, 20, 600);

        STORM_EFFECT_AMPLIFIER = BUILDER.comment("Amplifier of storm effects during thunderstorms (0 = Level I, 1 = Level II, etc.).")
                .defineInRange("stormEffectAmplifier", 1, 0, 5);

        STORM_CHARGE_INTERVAL = BUILDER.comment("How often to gain charges during thunderstorms (in ticks).")
                .defineInRange("stormChargeInterval", 120, 20, 1200);

        STORM_VISUAL_INTERVAL = BUILDER.comment("How often to show visual effects during thunderstorms (in ticks).")
                .defineInRange("stormVisualInterval", 60, 20, 600);

        STORM_PARTICLE_COUNT = BUILDER.comment("Number of particles to show during storm effects.")
                .defineInRange("stormParticleCount", 3, 1, 10);

        STORM_CHARGE_PARTICLES = BUILDER.comment("Number of particles to show when gaining charges.")
                .defineInRange("stormChargeParticles", 5, 1, 20);

        STORM_DASH_BASE_SPEED = BUILDER.comment("Base speed multiplier for storm dash.")
                .defineInRange("stormDashBaseSpeed", 1.2, 0.5, 5.0);

        STORM_DASH_SPEED_PER_CHARGE = BUILDER.comment("Additional speed per charge spent.")
                .defineInRange("stormDashSpeedPerCharge", 0.6, 0.1, 2.0);

        STORM_DASH_BASE_DAMAGE = BUILDER.comment("Base damage for storm dash.")
                .defineInRange("stormDashBaseDamage", 4.0, 0.0, 50.0);

        STORM_DASH_DAMAGE_PER_CHARGE = BUILDER.comment("Additional damage per charge spent.")
                .defineInRange("stormDashDamagePerCharge", 4.0, 0.0, 20.0);

        STORM_DASH_RANGE = BUILDER.comment("Range of storm dash damage.")
                .defineInRange("stormDashRange", 5.0, 1.0, 20.0);

        STORM_DASH_COOLDOWN_NORMAL = BUILDER.comment("Cooldown for dash when charges remain (in ticks).")
                .defineInRange("stormDashCooldownNormal", 10, 0, 200);

        STORM_DASH_COOLDOWN_EMPTY = BUILDER.comment("Cooldown for dash when out of charges (in ticks).")
                .defineInRange("stormDashCooldownEmpty", 400, 0, 2000);

        STORM_LUNGE_SPEED = BUILDER.comment("Speed multiplier for non-master lunge.")
                .defineInRange("stormLungeSpeed", 1.5, 0.5, 5.0);

        STORM_LUNGE_COOLDOWN = BUILDER.comment("Cooldown for non-master lunge (in ticks).")
                .defineInRange("stormLungeCooldown", 750, 100, 2000);

        STORM_LUNGE_SLOW_DURATION = BUILDER.comment("Slowness duration for non-master lunge (in ticks).")
                .defineInRange("stormLungeSlowDuration", 60, 0, 600);

        STORM_LUNGE_WEAK_DURATION = BUILDER.comment("Weakness duration for non-master lunge (in ticks).")
                .defineInRange("stormLungeWeakDuration", 60, 0, 600);

        STORM_CHAIN_BASE_DAMAGE = BUILDER.comment("Base damage for chain lightning.")
                .defineInRange("stormChainBaseDamage", 4.0, 0.0, 50.0);

        STORM_CHAIN_DAMAGE_PER_CHARGE = BUILDER.comment("Additional chain lightning damage per charge.")
                .defineInRange("stormChainDamagePerCharge", 1.5, 0.0, 10.0);

        STORM_CHAIN_COUNT = BUILDER.comment("Maximum number of chain lightning targets.")
                .defineInRange("stormChainCount", 3, 1, 10);

        STORM_CHAIN_RANGE = BUILDER.comment("Range for chain lightning jumps.")
                .defineInRange("stormChainRange", 6.0, 1.0, 20.0);

        STORM_CHAIN_WINDOW = BUILDER.comment("Time window for dash chain combos (in ticks).")
                .defineInRange("stormChainWindow", 40, 10, 200);

        STORM_CHAIN_REQUIRED_HITS = BUILDER.comment("Number of dashes required for chain combo.")
                .defineInRange("stormChainRequiredHits", 3, 2, 10);

        STORM_CHARGE_CHANCE = BUILDER.comment("Chance (0.0 - 1.0) to gain charge on hit.")
                .defineInRange("stormChargeChance", 0.40, 0.0, 1.0);

        STORM_CHARGE_COOLDOWN = BUILDER.comment("Cooldown between charge gains (in ticks).")
                .defineInRange("stormChargeCooldown", 40, 10, 200);
        BUILDER.pop();

        // ============================================================================================
        // DAWN BREAKER SETTINGS
        // ============================================================================================
        
        BUILDER.push("Dawn Breaker");
        DAWN_SOLAR_FIRE_DURATION = BUILDER.comment("Duration of solar fire effect (in ticks).")
                .defineInRange("dawnSolarFireDuration", 120, 20, 600);

        DAWN_SOLAR_FIRE_BASE_DAMAGE = BUILDER.comment("Base damage per second from solar fire.")
                .defineInRange("dawnSolarFireBaseDamage", 5.0, 0.0, 20.0);

        DAWN_SOLAR_FIRE_NOON_MULTIPLIER = BUILDER.comment("Damage multiplier at noon (peak sun).")
                .defineInRange("dawnSolarFireNoonMultiplier", 7.0, 0.0, 20.0);

        DAWN_SOLAR_FIRE_WATER_BONUS = BUILDER.comment("Additional damage when target is in water.")
                .defineInRange("dawnSolarFireWaterBonus", 2.0, 0.0, 10.0);

        DAWN_SOLAR_EXPLOSION_BASE_RADIUS = BUILDER.comment("Base explosion radius on solar fire death.")
                .defineInRange("dawnSolarExplosionBaseRadius", 2.5, 0.5, 10.0);

        DAWN_SOLAR_EXPLOSION_NOON_MULTIPLIER = BUILDER.comment("Explosion radius multiplier at noon.")
                .defineInRange("dawnSolarExplosionNoonMultiplier", 2.5, 0.0, 5.0);

        DAWN_SOLAR_EXPLOSION_BASE_DAMAGE = BUILDER.comment("Base explosion damage.")
                .defineInRange("dawnSolarExplosionBaseDamage", 6.0, 0.0, 50.0);

        DAWN_SOLAR_EXPLOSION_DAMAGE = BUILDER.comment("Damage dealt by solar explosion to nearby entities.")
                .defineInRange("dawnSolarExplosionDamage", 6.0, 0.0, 50.0);
        BUILDER.pop();

        // ============================================================================================
        // PLAGUE MACE SETTINGS
        // ============================================================================================
        
        BUILDER.push("Plague Mace");
        PLAGUE_RAT_COUNT = BUILDER.comment("Number of rats summoned on hit.")
                .defineInRange("plagueRatCount", 3, 1, 10);

        PLAGUE_RAT_DURATION = BUILDER.comment("How long summoned rats last (in ticks).")
                .defineInRange("plagueRatDuration", 600, 100, 2400);

        PLAGUE_RAT_DAMAGE = BUILDER.comment("Damage dealt by summoned rats.")
                .defineInRange("plagueRatDamage", 2.0, 0.5, 10.0);

        PLAGUE_HEAL_AMOUNT = BUILDER.comment("Health restored when killing poisoned enemies.")
                .defineInRange("plagueHealAmount", 2.0, 0.0, 10.0);

        PLAGUE_HEAL_SATURATION = BUILDER.comment("Saturation restored when killing poisoned enemies.")
                .defineInRange("plagueHealSaturation", 0.2, 0.0, 2.0);
        BUILDER.pop();

        // ============================================================================================
        // PRECURSOR'S SPEAR SETTINGS
        // ============================================================================================
        
        BUILDER.push("Precursor's Spear");
        PRECURSOR_MAX_SORROW_CHARGES = BUILDER.comment("Maximum sorrow charges.")
                .defineInRange("precursorMaxSorrowCharges", 10, 1, 20);

        PRECURSOR_SORROW_DAMAGE_MULTIPLIER = BUILDER.comment("Damage multiplier when spending sorrow charges.")
                .defineInRange("precursorSorrowDamageMultiplier", 1.5, 1.0, 3.0);

        PRECURSOR_DODGE_CHANCE = BUILDER.comment("Chance (0.0 - 1.0) to dodge incoming attacks.")
                .defineInRange("precursorDodgeChance", 0.15, 0.0, 1.0);

        PRECURSOR_STASIS_DURATION = BUILDER.comment("Duration of temporal stasis effect (in ticks).")
                .defineInRange("precursorStasisDuration", 60, 20, 600);

        PRECURSOR_CRIT_FORCE_CHANCE = BUILDER.comment("Chance (0.0 - 1.0) to force critical hit with sorrow charge.")
                .defineInRange("precursorCritForceChance", 0.25, 0.0, 1.0);
        BUILDER.pop();

        // ============================================================================================
        // VIOLET REAVERS SETTINGS
        // ============================================================================================
        
        BUILDER.push("Violet Reavers");
        VIOLET_LOW_HEALTH_MULTIPLIER = BUILDER.comment("Damage multiplier against low health targets.")
                .defineInRange("violetLowHealthMultiplier", 1.35, 1.0, 3.0);

        VIOLET_LOW_HEALTH_THRESHOLD = BUILDER.comment("Health threshold for bonus damage (0.0 - 1.0 = percentage).")
                .defineInRange("violetLowHealthThreshold", 0.3, 0.1, 0.8);

        VIOLET_RENT_STACKS_REQUIRED = BUILDER.comment("Rent stacks required for bonus damage.")
                .defineInRange("violetRentStacksRequired", 4, 2, 10);

        VIOLET_RENT_DURATION = BUILDER.comment("How long rent stacks last (in ticks).")
                .defineInRange("violetRentDuration", 30, 10, 120);

        VIOLET_RENT_BONUS_DAMAGE_MIN = BUILDER.comment("Minimum bonus damage from rent explosion.")
                .defineInRange("violetRentBonusDamageMin", 4.0, 1.0, 20.0);

        VIOLET_RENT_BONUS_DAMAGE_MAX = BUILDER.comment("Maximum bonus damage from rent explosion.")
                .defineInRange("violetRentBonusDamageMax", 6.0, 2.0, 30.0);

        VIOLET_SPEED_DURATION = BUILDER.comment("Duration of speed boost from rent explosion (in ticks).")
                .defineInRange("violetSpeedDuration", 30, 10, 120);

        VIOLET_SPEED_AMPLIFIER = BUILDER.comment("Amplifier of speed boost from rent explosion.")
                .defineInRange("violetSpeedAmplifier", 1, 0, 3);
        BUILDER.pop();

        // ============================================================================================
        // SANGUINITE SETTINGS
        // ============================================================================================
        
        BUILDER.push("Sanguinite");
        SANGUINITE_LIFESTEAL_RATE = BUILDER.comment("Percentage of damage dealt as healing (0.0 - 1.0). Default 0.10 = 10%.")
                .defineInRange("sanguiniteLifestealRate", 0.10, 0.0, 1.0);

        SANGUINITE_MAX_HEAL_PER_HIT = BUILDER.comment("Maximum amount of health healed per hit to prevent overpowered healing.")
                .defineInRange("sanguiniteMaxHealPerHit", 1.0, 0.0, 10.0);
        BUILDER.pop();

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
