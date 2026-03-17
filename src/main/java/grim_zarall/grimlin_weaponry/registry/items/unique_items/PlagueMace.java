package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.items.type.MaceItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers; // Imported Vanilla Tiers
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class PlagueMace extends MaceItem {

    // Constructor updated to 3 arguments, hardcoding IRON tier
    public PlagueMace(int attackDamage, float attackSpeed, Properties properties) {
        super(Tiers.IRON, attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_GREEN);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        Level level = attacker.level();
        boolean hasRats = ModList.get().isLoaded("rats");
        MobEffect ratsPlague = hasRats ? ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("rats", "plague")) : null;

        boolean isSick = target.hasEffect(MobEffects.POISON) || (ratsPlague != null && target.hasEffect(ratsPlague));

        if (isSick) {
            // SEPTIC SHOCK: Extra magic damage if already infected
            target.hurt(attacker.damageSources().magic(), 4.0F);

            if (!level.isClientSide()) {
                ((ServerLevel) level).sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        target.getX(), target.getY() + 1, target.getZ(), 15, 0.5, 0.5, 0.5, 0.05);

                // Spread the plague to nearby entities
                level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(5.0),
                        e -> e != attacker).forEach(nearby -> {
                    applyPlague(nearby, hasRats, ratsPlague);
                    nearby.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                });
            }
        } else {
            applyPlague(target, hasRats, ratsPlague);
        }

        // SWARM CALLER: Chance to summon a rat helper
        if (hasRats && !level.isClientSide() && attacker.getRandom().nextFloat() < 0.15f) {
            summonPlagueRat(level, target);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    private void summonPlagueRat(Level level, LivingEntity target) {
        EntityType<?> ratType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("rats", "rat"));
        if (ratType != null && Objects.requireNonNull(ForgeRegistries.ENTITY_TYPES.getKey(ratType)).getNamespace().equals("rats")) {
            Entity rat = ratType.create(level);
            if (rat instanceof Mob mobRat) {
                mobRat.addTag("gw_summoned_rat");
                mobRat.getPersistentData().putLong("gw_despawn_time", level.getGameTime() + 1200);
                mobRat.setPersistenceRequired();
                mobRat.moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0, 0);
                mobRat.setTarget(target);
                level.addFreshEntity(mobRat);

                if (!level.isClientSide()) {
                    ((ServerLevel) level).sendParticles(ParticleTypes.SNEEZE,
                            mobRat.getX(), mobRat.getY(), mobRat.getZ(), 5, 0.1, 0.1, 0.1, 0.01);
                }
            }
        }
    }

    private void applyPlague(LivingEntity target, boolean hasRats, MobEffect ratsPlague) {
        if (hasRats && ratsPlague != null) {
            target.addEffect(new MobEffectInstance(ratsPlague, 200, 0));
        } else {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
        }
    }
}