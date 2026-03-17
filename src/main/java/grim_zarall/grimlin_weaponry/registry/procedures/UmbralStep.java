package grim_zarall.grimlin_weaponry.registry.procedures;

import grim_zarall.grimlin_weaponry.config.GWConfig;
import grim_zarall.grimlin_weaponry.network.GWPacketHandler;
import grim_zarall.grimlin_weaponry.network.UmbralSyncPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class UmbralStep {
    public static final HashMap<UUID, Long> serverTimer = new HashMap<>();
    public static final HashSet<UUID> clientVisuals = new HashSet<>();

    public static void execute(Entity entity, ItemStack itemstack) {
        if (entity instanceof ServerPlayer player) {
            int duration = GWConfig.UMBRAL_DURATION.get();
            long endTime = player.level().getGameTime() + duration;

            serverTimer.put(player.getUUID(), endTime);

            // 1. Play Activation Sound
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 0.7F);

            // 2. SHADOW DASH BURST
            player.serverLevel().sendParticles(ParticleTypes.SQUID_INK,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    40, 0.4, 0.5, 0.4, 0.1);

            // 3. Enable Flight
            player.getAbilities().mayfly = true;
            player.getAbilities().flying = true;
            player.onUpdateAbilities();

            // 4. Apply Invisibility
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration + 10, 0, true, false));

            // 5. SHADOW BARRIER: Now pulling Absorption level from Config
            int absorptionLevel = GWConfig.UMBRAL_ABSORPTION.get();
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duration, absorptionLevel, false, false));

            // 6. Sync to Client
            GWPacketHandler.sendToAll(new UmbralSyncPacket(player.getUUID(), true));

            if (itemstack != null && !itemstack.isEmpty()) {
                player.getCooldowns().addCooldown(itemstack.getItem(), GWConfig.UMBRAL_COOLDOWN.get());
            }
        }
    }
}
