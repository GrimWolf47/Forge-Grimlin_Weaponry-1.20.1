package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.config.GWConfig;
import grim_zarall.grimlin_weaponry.network.GWPacketHandler;
import grim_zarall.grimlin_weaponry.network.UmbralSyncPacket;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import grim_zarall.grimlin_weaponry.registry.procedures.UmbralStep;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class UmbralEdgeHandler {

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        handleUmbralStepSystem();
    }

    @SubscribeEvent
    public static void onUmbralCombat(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        if (event.getSource().getEntity() instanceof Player player && player.getMainHandItem().is(GWItems.UMBRAL_KATANA.get())) {
            LivingEntity target = event.getEntity();
            Level level = player.level();
            BlockPos pos = target.blockPosition();

            int lightLevel = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);

            // NERFED: Reduced multiplier from 0.75 to 0.25 to accommodate the higher base damage (16)
            if (lightLevel < 8) {
                float darknessBonus = (8 - lightLevel) * 0.25f;
                event.setAmount(event.getAmount() + darknessBonus);

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SQUID_INK, target.getX(), target.getY() + 1, target.getZ(), 3, 0.1, 0.1, 0.1, 0.02);
                }
            }

            // Kept the 1.5x multiplier for Blinded foes, as it requires setup to trigger!
            if (target.hasEffect(MobEffects.BLINDNESS) || target.hasEffect(MobEffects.DARKNESS)) {
                event.setAmount(event.getAmount() * 1.5f);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.5f, 0.5f);
            }
        }

        if (event.getEntity() instanceof Player player && player.getMainHandItem().is(GWItems.UMBRAL_KATANA.get())) {
            Level level = player.level();
            int selfLight = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, player.blockPosition());

            if (selfLight < 7 && player.getRandom().nextFloat() < 0.15f) {
                event.setCanceled(true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.6f);

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1, player.getZ(), 10, 0.2, 0.5, 0.2, 0.05);
                }
            }
        }
    }

    private static void handleUmbralStepSystem() {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        Iterator<Map.Entry<UUID, Long>> iterator = UmbralStep.serverTimer.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());

            if (player != null) {
                ServerLevel level = player.serverLevel();
                long worldTime = level.getGameTime();
                level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 0.5, player.getZ(), 10, 0.2, 0.4, 0.2, 0.05);

                if (worldTime >= entry.getValue()) {
                    executeUmbralBurst(player, level);
                    iterator.remove();
                }
            } else {
                iterator.remove();
            }
        }
    }

    private static void executeUmbralBurst(ServerPlayer player, ServerLevel level) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 0.5F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 30, 1.0, 1.0, 1.0, 0.05);

        double range = GWConfig.UMBRAL_BURST_RANGE.get();
        float damage = GWConfig.UMBRAL_BURST_DAMAGE.get().floatValue();

        level.getEntities(player, player.getBoundingBox().inflate(range)).forEach(entity -> {
            if (entity instanceof LivingEntity target && target != player) {
                boolean canHurt = !(target instanceof Player) || GWConfig.UMBRAL_BURST_PVP.get();
                if (!(target instanceof Mob) && !(target instanceof Player) && !GWConfig.UMBRAL_BURST_FRIENDLIES.get())
                    canHurt = false;

                if (canHurt) {
                    target.hurt(player.damageSources().magic(), damage);
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    double d0 = target.getX() - player.getX();
                    double d1 = target.getZ() - player.getZ();
                    target.knockback(0.5F, d0, d1);
                }
            }
        });

        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));

        if (!player.isCreative() && !player.isSpectator()) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }

        player.removeEffect(MobEffects.INVISIBILITY);
        player.removeEffect(MobEffects.ABSORPTION);
        GWPacketHandler.sendToAll(new UmbralSyncPacket(player.getUUID(), false));
    }
}
