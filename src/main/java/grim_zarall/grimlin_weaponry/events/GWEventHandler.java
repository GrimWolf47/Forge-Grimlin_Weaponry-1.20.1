package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import grim_zarall.grimlin_weaponry.registry.items.type.ClaymoreItem;
import grim_zarall.grimlin_weaponry.registry.items.type.HalberdItem;
import grim_zarall.grimlin_weaponry.registry.items.type.ScytheItem;
import grim_zarall.grimlin_weaponry.registry.items.type.WakizashiItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class GWEventHandler {

    public static final ResourceKey<DamageType> DASH_REJECTION_TYPE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(GW.MOD_ID, "dash_rejection"));
    public static final ResourceKey<DamageType> SOLAR_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(GW.MOD_ID, "solar_fire"));

    // ============================================================================================
    // WEAPON TYPE MECHANICS
    // ============================================================================================

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (event.getDamageSource().getDirectEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            LivingEntity defender = event.getEntity();

            // SCYTHE: Complete Shield Bypass
            if (weapon.getItem() instanceof ScytheItem) {
                event.setCanceled(true);
                if (!defender.level().isClientSide()) {
                    defender.level().playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                            SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.5f, 1.5f);
                }
            }

            // HALBERD: Shield Hook (Pulling the enemy in)
            if (weapon.getItem() instanceof HalberdItem) {
                // Vector math to pull defender toward the attacker
                Vec3 pullDirection = attacker.position().subtract(defender.position()).normalize().scale(0.6);
                defender.setDeltaMovement(pullDirection.x, 0.2, pullDirection.z);
                defender.hurtMarked = true;

                if (!defender.level().isClientSide()) {
                    defender.level().playSound(null, defender.getX(), defender.getY(), defender.getZ(),
                            SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1.0f, 0.6f);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onWeaponHurt(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof LivingEntity attacker) {
            ItemStack weapon = attacker.getMainHandItem();
            LivingEntity target = event.getEntity();
            Level level = attacker.level();

            // WAKIZASHI: Hidden Blade (+50% Sneak/Invis Damage)
            if (weapon.getItem() instanceof WakizashiItem) {
                if (attacker.isCrouching() || attacker.isInvisible()) {
                    event.setAmount(event.getAmount() * 1.5f);
                    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                        level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.8f);
                        level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.7f, 1.2f);
                        serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
                        serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 5, 0.2, 0.2, 0.2, 0.1);
                    }
                }
            }

            // CLAYMORE: True Cleave (Full damage sweep)
            if (attacker instanceof Player player && weapon.getItem() instanceof ClaymoreItem) {
                if (event.getSource().getMsgId().equals("player_sweep")) {
                    float trueDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    event.setAmount(trueDamage);
                    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 1, 0.5, 0.1, 0.5, 0.0);
                    }
                }
            }

            // HALBERD: Rider's Bane & Armor Sunder
            if (weapon.getItem() instanceof HalberdItem) {
                // 1. Rider's Bane
                if (target.isPassenger()) {
                    event.setAmount(event.getAmount() * 1.5f);
                    Entity vehicle = target.getVehicle();
                    target.stopRiding();
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    if (vehicle instanceof LivingEntity mount) {
                        mount.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    }
                    level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ARMOR_EQUIP_CHAIN, SoundSource.PLAYERS, 1.0f, 0.5f);
                }

                // 2. Armor Sunder (15% Bonus damage to Sundered targets)
                if (target.getArmorValue() >= 10 && attacker.getRandom().nextFloat() < 0.30f) {
                    target.getPersistentData().putInt("gw_sundered_ticks", 100); // 5 Seconds
                    if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1, target.getZ(), 10, 0.2, 0.2, 0.2, 0.1);
                        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.3f, 1.8f);
                    }
                }

                if (target.getPersistentData().getInt("gw_sundered_ticks") > 0) {
                    event.setAmount(event.getAmount() * 1.15f);
                }
            }
        }
    }

    // ============================================================================================
    // PIGLIN INTERACTIONS
    // ============================================================================================

    @SubscribeEvent
    public static void onPiglinGoldBarter(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof Piglin piglin && !piglin.level().isClientSide()) {
            ItemStack stack = event.getTo();

            if (isGWGoldWeapon(stack)) {
                ServerLevel level = (ServerLevel) piglin.level();
                level.playSound(null, piglin.getX(), piglin.getY(), piglin.getZ(),
                        SoundEvents.PIGLIN_ADMIRING_ITEM, SoundSource.NEUTRAL, 1.0f, 1.0f);

                LootTable lootTable = level.getServer().getLootData().getLootTable(new ResourceLocation("minecraft", "gameplay/piglin_bartering"));
                LootParams params = new LootParams.Builder(level)
                        .withParameter(LootContextParams.THIS_ENTITY, piglin)
                        .withParameter(LootContextParams.ORIGIN, piglin.position())
                        .create(LootContextParamSets.PIGLIN_BARTER);

                stack.setCount(0);
                for (int i = 0; i < 3; i++) {
                    List<ItemStack> items = lootTable.getRandomItems(params);
                    for (ItemStack loot : items) {
                        piglin.spawnAtLocation(loot);
                    }
                }
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, piglin.getX(), piglin.getY() + 1, piglin.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    // ============================================================================================
    // SHARED UTILITIES
    // ============================================================================================

    private static boolean isGWGoldWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item == GWItems.GOLD_CLAYMORE.get() ||
                item == GWItems.GOLD_SCYTHE.get() ||
                item == GWItems.GOLD_SPEAR.get() ||
                item == GWItems.GOLD_MACE.get() ||
                item == GWItems.GOLD_SWORD.get() ||
                item == GWItems.GOLD_KATANA.get() ||
                item == GWItems.GOLD_WAKIZASHI.get() ||
                item == GWItems.GOLD_BOW.get();
    }
}