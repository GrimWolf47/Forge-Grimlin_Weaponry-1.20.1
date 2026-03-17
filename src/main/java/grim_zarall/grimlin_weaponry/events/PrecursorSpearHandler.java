package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PrecursorSpearHandler {

    @SubscribeEvent
    public static void onPrecursorCombat(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (event.getSource().getEntity() instanceof Player player && player.getMainHandItem().is(GWItems.PRECURSORS_SPEAR.get())) {
            int charges = player.getMainHandItem().getOrCreateTag().getInt("gw_sorrow_charges");
            if (charges > 0) {
                event.setAmount(event.getAmount() * 1.5f);
                player.getMainHandItem().getOrCreateTag().putInt("gw_sorrow_charges", charges - 1);
                playSorrowEffects(player, true);
            }
        }

        if (event.getEntity() instanceof Player player && player.getMainHandItem().is(GWItems.PRECURSORS_SPEAR.get())) {
            if (player.getRandom().nextFloat() < 0.15f) {
                event.setCanceled(true);
                playSorrowEffects(player, false);
            }
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity livingAttacker && livingAttacker.hasEffect(GWEffects.TEMPORAL_STASIS.get())) {
            event.setAmount(0);
            event.setCanceled(true);
            levelScreamForOwner(livingAttacker);
        }
    }

    @SubscribeEvent
    public static void onPrecursorCrit(CriticalHitEvent event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().is(GWItems.PRECURSORS_SPEAR.get())) {
            if (player.getMainHandItem().getOrCreateTag().getBoolean("ForcingSuccess")) {
                event.setResult(net.minecraftforge.eventbus.api.Event.Result.ALLOW);
                event.setDamageModifier(2.0F);
                player.getMainHandItem().getOrCreateTag().putBoolean("ForcingSuccess", false);
                playSorrowEffects(player, true);
            }
        }
    }

    @SubscribeEvent
    public static void onPrecursorKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (player.getMainHandItem().is(GWItems.PRECURSORS_SPEAR.get())) {
                int currentCharges = player.getMainHandItem().getOrCreateTag().getInt("gw_sorrow_charges");
                if (currentCharges < 10) {
                    player.getMainHandItem().getOrCreateTag().putInt("gw_sorrow_charges", currentCharges + 1);
                    ((ServerLevel) player.level()).sendParticles(ParticleTypes.GLOW, player.getX(), player.getY() + 1, player.getZ(), 5, 0.2, 0.2, 0.2, 0.05);
                }
            }
        }
    }

    private static void playSorrowEffects(Player player, boolean isHeavy) {
        ServerLevel level = (ServerLevel) player.level();
        level.sendParticles(ParticleTypes.WARPED_SPORE, player.getX(), player.getY() + 1, player.getZ(), 10, 0.5, 0.5, 0.5, 0.01);
        if (isHeavy) {
            float pitch = 1.4F + (player.getRandom().nextFloat() * 0.4F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 0.8f, pitch);
            level.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1, player.getZ(), 1, 0, 0, 0, 0);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 30, 0, false, false));
        } else {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 0.6f);
        }
    }

    private static void levelScreamForOwner(LivingEntity failingTarget) {
        failingTarget.level().playSound(null, failingTarget.getX(), failingTarget.getY(), failingTarget.getZ(), SoundEvents.GHAST_SCREAM, SoundSource.HOSTILE, 1.0f, 1.8f);
    }
}
