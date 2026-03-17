package grim_zarall.grimlin_weaponry.registry.items.type;

import grim_zarall.grimlin_weaponry.config.GWConfig;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StormSwordItem extends SwordItem {

    public static final UUID MASTER_UUID = UUID.fromString("a7b5b7ee-0baf-4496-8b5d-1d9ce6e17c7b");

    public StormSwordItem(int attackDamage, float attackSpeed, Properties properties) {
        super(GWTiers.VOID_ACRITE, attackDamage, attackSpeed, properties);
    }

    public boolean isMaster(Player player, ItemStack stack) {
        if (player.getUUID().equals(MASTER_UUID)) return true;
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return false;
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.hasUUID("gw_attuned_user") && nbt.getUUID("gw_attuned_user").equals(player.getUUID());
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        return stack.getOrCreateTag().getInt("gw_static_charge") > 0 || super.isFoil(stack);
    }

    // ============================================================================================
    // DASH MECHANICS (Shift-Click for Max Power)
    // ============================================================================================

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getPersistentData().getInt("gw_dash_cooldown") > 0) return InteractionResultHolder.fail(stack);

        if (isDualWielding(player) && !player.getCooldowns().isOnCooldown(this)) {
            boolean hasMasterPower = isMaster(player, player.getMainHandItem()) || isMaster(player, player.getOffhandItem());

            // BUG FIX: Pool charges from both swords so it doesn't matter which hand holds the attuned sword
            int mainCharge = player.getMainHandItem().getOrCreateTag().getInt("gw_static_charge");
            int offCharge = player.getOffhandItem().getOrCreateTag().getInt("gw_static_charge");
            int trueCharge = Math.max(mainCharge, offCharge);

            int currentCharge = (level.isClientSide() && trueCharge == 0) ? 1 : trueCharge;

            if (hasMasterPower && currentCharge > 0) {
                // DYNAMIC SPENDING: Shift spends ALL charges. Normal click spends 1.
                int chargesToSpend = 1;
                if (player.isShiftKeyDown()) {
                    chargesToSpend = Math.min(currentCharge, 5);
                }

                player.getPersistentData().putInt("gw_dash_power", chargesToSpend);
                player.getPersistentData().putInt("gw_dash_ticks", 0);
                player.getPersistentData().putBoolean("gw_is_dashing", true);

                Vec3 look = player.getLookAngle();
                float initialSpeed = GWConfig.STORM_DASH_BASE_SPEED.get().floatValue() + (chargesToSpend * GWConfig.STORM_DASH_SPEED_PER_CHARGE.get().floatValue());
                player.setDeltaMovement(look.x * initialSpeed, 0.2, look.z * initialSpeed);
                player.hurtMarked = true;

                // SERVER ONLY LOGIC
                if (!level.isClientSide()) {
                    ServerLevel serverLevel = (ServerLevel) level;
                    int newCharge = Math.max(0, trueCharge - chargesToSpend);

                    updateCharge(player, player.getMainHandItem(), newCharge);
                    updateCharge(player, player.getOffhandItem(), newCharge);
                    handleDashChain(player, serverLevel);

                    float dashLightningDamage = GWConfig.STORM_DASH_BASE_DAMAGE.get().floatValue() + (chargesToSpend * GWConfig.STORM_DASH_DAMAGE_PER_CHARGE.get().floatValue());
                    level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(GWConfig.STORM_DASH_RANGE.get().floatValue()), e -> e != player).forEach(target -> {
                        summonVisualLightning(level, target.position());
                        target.hurt(level.damageSources().lightningBolt(), dashLightningDamage);
                    });

                    float pitch = Math.max(0.5f, 1.5f - (chargesToSpend * 0.2f));
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0f, pitch);

                    if (newCharge == 0) {
                        applyGlobalCooldown(player, GWConfig.STORM_DASH_COOLDOWN_EMPTY.get());
                        player.displayClientMessage(Component.literal("The storm has dissipated...").withStyle(ChatFormatting.DARK_AQUA), true);
                    } else {
                        applyGlobalCooldown(player, GWConfig.STORM_DASH_COOLDOWN_NORMAL.get());
                    }
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());

            } else {
                // BUG FIX: Non-master Lunge (Also triggers for Masters who have 0 charge instead of locking them out!)
                player.getPersistentData().putInt("gw_dash_power", 1);
                player.getPersistentData().putInt("gw_dash_ticks", 0);
                player.getPersistentData().putBoolean("gw_is_dashing", true);

                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(look.x * GWConfig.STORM_LUNGE_SPEED.get().floatValue(), 0.1, look.z * GWConfig.STORM_LUNGE_SPEED.get().floatValue());
                player.hurtMarked = true;

                if (!level.isClientSide()) {
                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.2f);
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, GWConfig.STORM_LUNGE_SLOW_DURATION.get(), 1));
                    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, GWConfig.STORM_LUNGE_WEAK_DURATION.get(), 1));
                    applyGlobalCooldown(player, GWConfig.STORM_LUNGE_COOLDOWN.get());

                    // Let the attuned player know why they didn't do a lightning dash
                    if (hasMasterPower) {
                        player.displayClientMessage(Component.literal("The blades are depleted... performing basic lunge.").withStyle(ChatFormatting.DARK_AQUA), true);
                    }
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    // ============================================================================================
    // COMBAT & TICKING (Enhanced Storm Effects)
    // ============================================================================================

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean isSelected) {
        if (entity instanceof Player player && isMaster(player, stack)) {
            if ((isSelected || player.getOffhandItem() == stack) && isDualWielding(player)) {
                CompoundTag persistent = player.getPersistentData();
                if (persistent.getInt("gw_combat_charge_cooldown") > 0) {
                    persistent.putInt("gw_combat_charge_cooldown", persistent.getInt("gw_combat_charge_cooldown") - 1);
                }

                if (level.isThundering() && !level.isClientSide) {
                    int stormDuration = GWConfig.STORM_EFFECT_DURATION.get();
                    int stormAmplifier = GWConfig.STORM_EFFECT_AMPLIFIER.get();

                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, stormDuration, stormAmplifier, true, false, true));
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, stormDuration, stormAmplifier, true, false, true));

                    if (level.getGameTime() % GWConfig.STORM_VISUAL_INTERVAL.get() == 0) {
                        ServerLevel serverLevel = (ServerLevel) level;
                        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1, player.getZ(),
                                GWConfig.STORM_PARTICLE_COUNT.get(), 0.5, 0.5, 0.5, 0.1);
                        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 0.5, player.getZ(),
                                GWConfig.STORM_PARTICLE_COUNT.get() / 2, 0.3, 0.3, 0.3, 0.05);
                    }

                    int chargeInterval = GWConfig.STORM_CHARGE_INTERVAL.get();
                    if (level.getGameTime() % chargeInterval == 0) {
                        int currentCharge = stack.getOrCreateTag().getInt("gw_static_charge");
                        if (currentCharge < GWConfig.MAX_STATIC_CHARGE.get()) {
                            updateCharge(player, stack, currentCharge + 1);
                            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.1f, 2.0f);

                            if (level instanceof ServerLevel serverLevel) {
                                serverLevel.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1, player.getZ(),
                                        GWConfig.STORM_CHARGE_PARTICLES.get(), 0.4, 0.4, 0.4, 0.1);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide() && isDualWielding(player)) {
            if (isMaster(player, player.getMainHandItem()) || isMaster(player, player.getOffhandItem())) {
                int mainCharge = player.getMainHandItem().getOrCreateTag().getInt("gw_static_charge");
                int offCharge = player.getOffhandItem().getOrCreateTag().getInt("gw_static_charge");
                int currentCharge = Math.max(mainCharge, offCharge);
                int maxCharge = GWConfig.MAX_STATIC_CHARGE.get();

                float chainChance = GWConfig.STORM_LIGHTNING_CHANCE.get().floatValue();
                if (player.level().isThundering()) chainChance = GWConfig.STORM_LIGHTNING_CHANCE_THUNDER.get().floatValue();
                else if (player.level().isRaining()) chainChance = GWConfig.STORM_LIGHTNING_CHANCE_RAIN.get().floatValue();

                if (player.getRandom().nextFloat() < chainChance) {
                    float damage = GWConfig.STORM_CHAIN_BASE_DAMAGE.get().floatValue() + (currentCharge * GWConfig.STORM_CHAIN_DAMAGE_PER_CHARGE.get().floatValue());
                    chainLightning(player.level(), player, target, damage);
                }

                if (currentCharge < maxCharge && player.getPersistentData().getInt("gw_combat_charge_cooldown") <= 0) {
                    if (player.getRandom().nextFloat() < GWConfig.STORM_CHARGE_CHANCE.get().floatValue()) {
                        updateCharge(player, player.getMainHandItem(), currentCharge + 1);
                        updateCharge(player, player.getOffhandItem(), currentCharge + 1);

                        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 0.5f + (currentCharge * 0.1f));

                        player.getPersistentData().putInt("gw_combat_charge_cooldown", GWConfig.STORM_CHARGE_COOLDOWN.get());
                    }
                }
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    // ============================================================================================
    // TOOLTIPS
    // ============================================================================================

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        int charge = stack.getOrCreateTag().getInt("gw_static_charge");
        ChatFormatting color = (charge > 0) ? ChatFormatting.AQUA : ChatFormatting.GRAY;

        tooltip.add(Component.literal("Static Charges: ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.literal(String.valueOf(charge)).withStyle(color))
                .append(Component.literal("/" + GWConfig.MAX_STATIC_CHARGE.get())));

        tooltip.add(Component.empty());

        boolean isLocalMaster = false;
        if (level != null && level.isClientSide()) {
            Player localPlayer = Minecraft.getInstance().player;
            if (localPlayer != null && isMaster(localPlayer, stack)) {
                isLocalMaster = true;
            }
        }

        if (isLocalMaster) {
            tooltip.add(Component.literal("The storm recognizes its true master")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));

            tooltip.add(Component.literal("Right-Click: ").withStyle(ChatFormatting.BLUE)
                    .append(Component.literal("Quick Dash (1 Charge)").withStyle(ChatFormatting.GRAY)));
            tooltip.add(Component.literal("Shift + Right-Click: ").withStyle(ChatFormatting.DARK_PURPLE)
                    .append(Component.literal("Storm Rush (Spend All Charges)").withStyle(ChatFormatting.GRAY)));

            tooltip.add(Component.empty());
            tooltip.add(Component.literal("⚡ Stormborn: ")
                    .withStyle(ChatFormatting.AQUA)
                    .append(Component.literal("Enhanced Speed and Haste during Thunderstorms.").withStyle(ChatFormatting.WHITE)));
            tooltip.add(Component.literal("⚡ Syphon: ")
                    .withStyle(ChatFormatting.AQUA)
                    .append(Component.literal("Passive charge gain during Thunderstorms.").withStyle(ChatFormatting.WHITE)));
            tooltip.add(Component.literal("⚡ Conductor: ")
                    .withStyle(ChatFormatting.AQUA)
                    .append(Component.literal("Increased Chain Lightning chance in Rain/Storms.").withStyle(ChatFormatting.WHITE)));
        } else {
            tooltip.add(Component.literal("The blades hum with a power meant for another...")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.OBFUSCATED)
                    .append(Component.literal(" GRIM ").withStyle(ChatFormatting.GRAY, ChatFormatting.RESET))
                    .append(Component.literal("...").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.OBFUSCATED)));

            tooltip.add(Component.literal("Right-click to lunge forward (Costs Stamina).")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }

        super.appendHoverText(stack, level, tooltip, flag);
    }

    // ============================================================================================
    // UTILITIES & HELPERS
    // ============================================================================================

    private void handleDashChain(Player player, ServerLevel serverLevel) {
        CompoundTag persistentData = player.getPersistentData();
        long currentTime = serverLevel.getGameTime();
        long lastDashTime = persistentData.getLong("gw_last_dash_tick");
        int dashCount = persistentData.getInt("gw_dash_chain_count");

        if (currentTime - lastDashTime < GWConfig.STORM_CHAIN_WINDOW.get()) {
            dashCount++;
        } else {
            dashCount = 1;
        }

        persistentData.putLong("gw_last_dash_tick", currentTime);
        persistentData.putInt("gw_dash_chain_count", dashCount);

        if (dashCount >= GWConfig.STORM_CHAIN_REQUIRED_HITS.get()) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.2f, 2.0f);
            persistentData.putInt("gw_dash_chain_count", 0);
        }
    }

    private void updateCharge(Player player, ItemStack stack, int amount) {
        if (stack.getItem() instanceof StormSwordItem) {
            CompoundTag nbt = stack.getOrCreateTag();
            int oldCharge = nbt.getInt("gw_static_charge");
            int maxCharge = GWConfig.MAX_STATIC_CHARGE.get();
            nbt.putInt("gw_static_charge", amount);
            if (amount >= maxCharge && oldCharge < maxCharge) {
                player.displayClientMessage(Component.literal("THE STORM IS READY").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            }
        }
    }

    private void chainLightning(Level level, Player player, LivingEntity source, float damage) {
        List<Entity> hitEntities = new ArrayList<>();
        hitEntities.add(player); hitEntities.add(source);
        summonLightning(level, source.position(), 1.0f);
        Entity currentTarget = source;
        for (int i = 0; i < GWConfig.STORM_CHAIN_COUNT.get(); i++) {
            List<LivingEntity> nearby = level.getEntitiesOfClass(LivingEntity.class, currentTarget.getBoundingBox().inflate(GWConfig.STORM_CHAIN_RANGE.get().floatValue()), e -> e != player && !hitEntities.contains(e) && e.isAlive());
            if (!nearby.isEmpty()) {
                LivingEntity nextTarget = nearby.get(0);
                summonLightning(level, nextTarget.position(), 1.0f + (i * 0.2f));
                nextTarget.hurt(level.damageSources().lightningBolt(), damage);
                hitEntities.add(nextTarget);
                currentTarget = nextTarget;
            } else break;
        }
    }

    private void summonLightning(Level level, Vec3 pos, float pitch) {
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(pos.x, pos.y, pos.z); lightning.setVisualOnly(true);
            level.addFreshEntity(lightning);
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.5f, pitch);
        }
    }

    private void summonVisualLightning(Level level, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) { bolt.setPos(pos.x, pos.y, pos.z); bolt.setVisualOnly(true); level.addFreshEntity(bolt); }
    }

    private void applyGlobalCooldown(Player player, int ticks) {
        player.getCooldowns().addCooldown(GWItems.TEMPEST_CUTLASS.get(), ticks);
        player.getCooldowns().addCooldown(GWItems.STORM_CUTLASS.get(), ticks);
    }

    private boolean isDualWielding(Player player) {
        ItemStack main = player.getMainHandItem(); ItemStack off = player.getOffhandItem();
        return (main.getItem() instanceof StormSwordItem && off.getItem() instanceof StormSwordItem);
    }
}