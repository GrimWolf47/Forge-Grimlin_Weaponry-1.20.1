package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DawnBreakerHandler {

    public static final ResourceKey<DamageType> SOLAR_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(GW.MOD_ID, "solar_fire"));

    private static boolean isUnderSun(Level level, BlockPos pos) {
        if (!level.isDay() || !level.dimensionType().hasSkyLight()) return false;
        if (level.canSeeSky(pos)) return true;
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
        return surfaceY <= pos.getY() + 1;
    }

    private static DamageSource getSolarSource(ServerLevel level) {
        // Safe check for the custom damage type
        return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(SOLAR_FIRE)
                .map(holder -> new DamageSource(holder))
                .orElse(level.damageSources().onFire()); // Fallback to standard fire if JSON is missing
    }

    @SubscribeEvent
    public static void onSolarFireTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        CompoundTag data = entity.getPersistentData();
        if (data.contains("gw_solar_fire") && data.getInt("gw_solar_fire") > 0) {
            ServerLevel level = (ServerLevel) entity.level();
            int remainingTicks = data.getInt("gw_solar_fire");
            boolean isExposed = isUnderSun(level, entity.blockPosition());
            boolean inWater = entity.isInWater();

            // Deal Damage every 1 second (20 ticks)
            if (entity.tickCount % 20 == 0) {
                float damageAmount = 4.0f; // Base Solar Burn

                if (isExposed) {
                    long time = level.getDayTime() % 24000;
                    float noonDiff = Math.abs(time - 6000);
                    float solarMultiplier = Math.max(0.3f, 1.0f - (noonDiff / 6000.0f));
                    damageAmount += (8.0f * solarMultiplier); // Peak Noon bonus
                }

                if (inWater) damageAmount += 3.0f; // Boiling effect

                entity.hurt(getSolarSource(level), damageAmount);
            }

            // Visuals
            if (entity.tickCount % 4 == 0) {
                double x = entity.getX() + (level.random.nextDouble() - 0.5) * 1.3;
                double y = entity.getY() + level.random.nextDouble() * entity.getBbHeight();
                double z = entity.getZ() + (level.random.nextDouble() - 0.5) * 1.3;

                if (inWater) {
                    level.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 1, 0, 0.1, 0, 0.02);
                    if (entity.tickCount % 12 == 0)
                        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.2F, 1.8F);
                } else if (isExposed) {
                    level.sendParticles(ParticleTypes.FLAME, x, y, z, 2, 0.05, 0.05, 0.05, 0.02);
                } else {
                    level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0, 0.05, 0, 0.01);
                }
            }
            data.putInt("gw_solar_fire", remainingTicks - 1);
        }
    }

    @SubscribeEvent
    public static void onSolarDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;

        CompoundTag data = victim.getPersistentData();
        if (data.contains("gw_solar_fire") && data.getInt("gw_solar_fire") > 0) {
            ServerLevel level = (ServerLevel) victim.level();

            if (isUnderSun(level, victim.blockPosition())) {
                long time = level.getDayTime() % 24000;
                float noonDiff = Math.abs(time - 6000);
                float solarMultiplier = Math.max(0.3f, 1.0f - (noonDiff / 6000.0f));

                float explosionRadius = 3.0f + (3.0f * solarMultiplier);
                float explosionDamage = 8.0f + (12.0f * solarMultiplier);

                // High Noon Burst Visuals
                level.sendParticles(ParticleTypes.FLASH, victim.getX(), victim.getY() + 1, victim.getZ(), 1, 0, 0, 0, 0);
                level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY() + 1, victim.getZ(), 40, 0.5, 0.5, 0.5, 0.2);
                level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.2f);

                AABB area = victim.getBoundingBox().inflate(explosionRadius);
                level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != victim).forEach(nearby -> {
                    nearby.getPersistentData().putInt("gw_solar_fire", 120); // Spread the fire
                    nearby.hurt(getSolarSource(level), explosionDamage);

                    // Knockback away from epicenter
                    Vec3 vec = nearby.position().subtract(victim.position()).normalize().scale(0.8);
                    nearby.setDeltaMovement(nearby.getDeltaMovement().add(vec.x, 0.3, vec.z));
                    nearby.hurtMarked = true;
                });
            }
            data.remove("gw_solar_fire");
        }
    }
}