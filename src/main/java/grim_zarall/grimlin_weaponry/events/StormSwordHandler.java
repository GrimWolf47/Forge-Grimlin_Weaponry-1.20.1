package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.type.StormSwordItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class StormSwordHandler {

    // ============================================================================================
    // STORM SWORD DASH MECHANICS
    // ============================================================================================

    @SubscribeEvent
    public static void onDashTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END) return; // Client MUST run this block for smooth movement

        CompoundTag data = player.getPersistentData();

        // Cooldown tick down (Server only)
        if (!player.level().isClientSide() && data.getInt("gw_dash_cooldown") > 0) {
            data.putInt("gw_dash_cooldown", data.getInt("gw_dash_cooldown") - 1);
        }

        if (data.getBoolean("gw_is_dashing")) {
            Level level = player.level();

            if (!isHoldingStormSwords(player)) {
                cancelDashImmediately(player);
                return;
            }

            StormSwordItem mainSword = (StormSwordItem) player.getMainHandItem().getItem();
            boolean isMaster = mainSword.isMaster(player, player.getMainHandItem()) ||
                    mainSword.isMaster(player, player.getOffhandItem());

            int dashTicks = data.getInt("gw_dash_ticks");

            // DYNAMIC DURATION & POWER
            int power = data.getInt("gw_dash_power");
            if (power <= 0) power = 1;

            // Max 5 charges = 33 Ticks of flying
            int maxDashTicks = 8 + (power * 5);

            if (dashTicks >= maxDashTicks) {
                endDash(player, level, isMaster);
                return;
            }

            data.putInt("gw_dash_ticks", dashTicks + 1);

            if (isMaster) {
                if (!level.isClientSide()) {
                    spawnMasterDashVisuals(player, (ServerLevel) level);
                }

                // Movement applied on BOTH sides for smooth prediction
                float decay = Math.max(0.1f, 1.0f - ((float)dashTicks / maxDashTicks));
                float speed = (1.5f + (power * 0.4f)) * decay;

                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.x * speed, look.y * 0.1, look.z * speed);
                player.hurtMarked = true;

                // SERVER-ONLY Damage
                if (!level.isClientSide()) {
                    AABB aura = player.getBoundingBox().inflate(5.0D);
                    level.getEntitiesOfClass(LivingEntity.class, aura, e -> e != player && e.isAlive()).forEach(target -> {
                        if (player.tickCount % 5 == 0) {
                            target.hurt(level.damageSources().lightningBolt(), 6.0f);
                            spawnVisualBolt(target, (ServerLevel)level);

                            double d0 = target.getX() - player.getX();
                            double d1 = target.getZ() - player.getZ();
                            target.knockback(0.3F, d0, d1);
                        }
                    });
                }
            } else {
                if (!level.isClientSide()) {
                    ((ServerLevel)level).sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 0.5, player.getZ(), 2, 0.1, 0.1, 0.1, 0.01);
                }
            }

            if (dashTicks > 3 && (player.onGround() || player.getDeltaMovement().length() < 0.2)) {
                endDash(player, level, isMaster);
            }
        }
    }

    // ============================================================================================
    // STORM SWORD ATTUNEMENT (Shift-Right-Click to Attune Players)
    // ============================================================================================

    @SubscribeEvent
    public static void onStormSwordAttunement(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        Entity target = event.getTarget();

        // Check if holding at least one Storm Sword and shifting
        boolean holdingStormSword = player.getMainHandItem().getItem() instanceof StormSwordItem ||
                player.getOffhandItem().getItem() instanceof StormSwordItem;

        if (!holdingStormSword || !player.isShiftKeyDown() || !(target instanceof Player targetPlayer)) {
            return;
        }

        // Only the master can attune other players
        if (!player.getUUID().equals(StormSwordItem.MASTER_UUID)) {
            if (!event.getLevel().isClientSide()) {
                player.displayClientMessage(Component.literal("Only the master of storms can attune others.").withStyle(ChatFormatting.DARK_RED), true);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        // Don't attune yourself
        if (targetPlayer.getUUID().equals(player.getUUID())) {
            if (!event.getLevel().isClientSide()) {
                player.displayClientMessage(Component.literal("You are already the master.").withStyle(ChatFormatting.GRAY), true);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        // === SERVER SIDE ONLY LOGIC ===
        if (!event.getLevel().isClientSide()) {
            boolean attunedAny = false;

            // BUG FIX: Attune the Main Hand if it is a Storm Sword
            if (player.getMainHandItem().getItem() instanceof StormSwordItem) {
                player.getMainHandItem().getOrCreateTag().putUUID("gw_attuned_user", targetPlayer.getUUID());
                attunedAny = true;
            }

            // BUG FIX: Attune the Offhand if it is a Storm Sword
            if (player.getOffhandItem().getItem() instanceof StormSwordItem) {
                player.getOffhandItem().getOrCreateTag().putUUID("gw_attuned_user", targetPlayer.getUUID());
                attunedAny = true;
            }

            if (attunedAny) {
                // Feedback messages
                player.displayClientMessage(Component.literal("You have attuned the Storm Swords to " + targetPlayer.getName().getString() + ".").withStyle(ChatFormatting.AQUA), true);
                targetPlayer.displayClientMessage(Component.literal("The Storm Swords now recognize you as their wielder.").withStyle(ChatFormatting.LIGHT_PURPLE), true);

                // Visual effects
                ServerLevel level = (ServerLevel) player.level();
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, targetPlayer.getX(), targetPlayer.getY() + 1, targetPlayer.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                level.playSound(null, targetPlayer.getX(), targetPlayer.getY(), targetPlayer.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.8f, 1.5f);
            }
        }

        // Cancel the event so the Item's use() method is entirely bypassed!
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
    }

    // ============================================================================================
    // SHARED HELPER METHODS
    // ============================================================================================

    private static boolean isHoldingStormSwords(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return (main.getItem() instanceof StormSwordItem && off.getItem() instanceof StormSwordItem);
    }

    private static void cancelDashImmediately(Player player) {
        player.getPersistentData().remove("gw_is_dashing");
        player.getPersistentData().remove("gw_dash_ticks");
        player.getPersistentData().remove("gw_dash_power");
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
    }

    private static void spawnMasterDashVisuals(Player player, ServerLevel level) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 0.5, player.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.2, player.getZ(), 3, 0.1, 0.1, 0.1, 0.02);
    }

    private static void spawnVisualBolt(LivingEntity entity, ServerLevel level) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(entity.position());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static void endDash(Player player, Level level, boolean isMaster) {
        player.getPersistentData().remove("gw_is_dashing");
        player.getPersistentData().remove("gw_dash_ticks");
        player.getPersistentData().remove("gw_dash_power");

        if (!level.isClientSide()) {
            player.getPersistentData().putInt("gw_dash_cooldown", 15);
            if (isMaster) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.2f, 1.5f);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, true, false));
            } else {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_SMALL_FALL, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }
        player.hurtMarked = true;
    }
}