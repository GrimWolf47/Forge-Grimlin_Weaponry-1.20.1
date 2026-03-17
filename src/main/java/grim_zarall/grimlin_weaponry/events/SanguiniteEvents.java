package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.config.GWConfig;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.TieredBowItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class SanguiniteEvents {

    private static final Random RANDOM = new Random();

    // ============================================================================================
    // BOW SUPPORT: STAMPING THE ARROW
    // ============================================================================================

    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof Player player) {
            // Check what the player is currently using to fire the arrow
            ItemStack bow = player.getUseItem();

            if (bow.getItem() instanceof TieredBowItem tieredBow) {
                if (tieredBow.getTier() == GWTiers.SANGUINITE) {
                    // We stamp the arrow so the damage event knows it's a Sanguinite projectile
                    arrow.getPersistentData().putBoolean("gw_is_sanguinite", true);
                }
            }
        }
    }

    // ============================================================================================
    // ON HIT: LIFESTEAL & BLEED (Melee + Ranged)
    // ============================================================================================

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = null;
        boolean isSanguiniteHit = false;

        // --- 1. Identify the Source ---
        if (event.getSource().getEntity() instanceof LivingEntity source) {
            attacker = source;

            // Check Melee
            if (attacker.getMainHandItem().getItem() instanceof TieredItem tieredItem && tieredItem.getTier() == GWTiers.SANGUINITE) {
                isSanguiniteHit = true;
            }
            // Check Ranged (Checks the direct projectile for our NBT stamp)
            else if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
                if (arrow.getPersistentData().getBoolean("gw_is_sanguinite")) {
                    isSanguiniteHit = true;
                }
            }
        }

        // --- 2. Execute Sanguinite Abilities ---
        if (isSanguiniteHit && attacker != null) {
            float damageDealt = event.getAmount();

            // LIFESTEAL
            float healRate = GWConfig.SANGUINITE_LIFESTEAL_RATE.get().floatValue();
            float healAmount = Math.min(damageDealt * healRate, GWConfig.SANGUINITE_MAX_HEAL_PER_HIT.get().floatValue());

            if (attacker.getHealth() < attacker.getMaxHealth()) {
                attacker.heal(healAmount);
                if (attacker.level() instanceof ServerLevel serverLevel) {
                    spawnLifestealParticles(serverLevel, attacker, damageDealt);
                    playHealingSound(serverLevel, attacker);
                }
            }

            // BLEED APPLICATION
            if (RANDOM.nextFloat() < 0.25f && !target.level().isClientSide()) {
                target.getPersistentData().putInt("gw_sanguinite_bleed", 100);

                if (target.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 5, 0.2, 0.2, 0.2, 0.1);
                    serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0f, 0.5f);
                }
            }
        }
    }

    // ============================================================================================
    // TICK: PROCESSING THE BLEED EFFECT
    // ============================================================================================

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;

        CompoundTag data = entity.getPersistentData();
        int bleedTicks = data.getInt("gw_sanguinite_bleed");

        if (bleedTicks > 0) {
            data.putInt("gw_sanguinite_bleed", bleedTicks - 1);

            if (bleedTicks % 20 == 0) {
                entity.hurt(entity.damageSources().magic(), 2.0f);

                ServerLevel serverLevel = (ServerLevel) entity.level();
                serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR,
                        entity.getX(), entity.getY() + entity.getBbHeight() / 2.0, entity.getZ(),
                        2, 0.2, 0.2, 0.2, 0.05);
            }
        }
    }

    // ==========================================
    //            HELPERS
    // ==========================================

    private static void spawnLifestealParticles(ServerLevel level, LivingEntity entity, float damageDealt) {
        int particleCount = Math.min(3 + (int)(damageDealt / 2), 12);
        for (int i = 0; i < particleCount; i++) {
            double x = entity.getX() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth();
            double y = entity.getY() + RANDOM.nextDouble() * entity.getBbHeight();
            double z = entity.getZ() + (RANDOM.nextDouble() - 0.5) * entity.getBbWidth();
            if (i % 3 == 0) level.sendParticles(ParticleTypes.HEART, x, y, z, 1, 0, 0.1, 0, 0.05);
            else level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, x, y, z, 1, 0, 0, 0, 0.1);
        }
    }

    private static void playHealingSound(ServerLevel level, LivingEntity entity) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS,
                0.3F, 1.2F + (RANDOM.nextFloat() * 0.4F));
    }
}