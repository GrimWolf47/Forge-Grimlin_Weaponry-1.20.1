package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.ClaymoreItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DawnClaymore extends ClaymoreItem {

    public DawnClaymore(int attackDamage, float attackSpeed, Properties properties) {
        super(GWTiers.VOID_ACRITE, attackDamage, attackSpeed, properties.rarity(Rarity.EPIC));
    }

    private boolean isUnderSun(Level level, BlockPos pos) {
        if (!level.isDay() || !level.dimensionType().hasSkyLight()) return false;
        if (level.canSeeSky(pos)) return true;
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
        return surfaceY <= pos.getY() + 1;
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        Level level = attacker.level();

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            boolean hasSun = isUnderSun(level, target.blockPosition());

            if (hasSun) {
                target.getPersistentData().putInt("gw_solar_fire", 200);
                serverLevel.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.2, 0.4, 0.2, 0.05);

                // Solar Cleave logic
                level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.5, 1.0, 3.5),
                        e -> e != attacker && e != target && e.isAlive()).forEach(nearby -> {
                    if (isUnderSun(level, nearby.blockPosition())) {
                        nearby.getPersistentData().putInt("gw_solar_fire", 80);
                    }
                });
            } else {
                serverLevel.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
            }

            // Stagger effect
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        // Solar Flare Crit
        if (player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable()) {
            if (entity instanceof LivingEntity target) {
                Level level = player.level();
                boolean hasSun = isUnderSun(level, target.blockPosition());

                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));

                if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0, 0, 0, 0);

                    if (hasSun) {
                        int currentFire = target.getPersistentData().getInt("gw_solar_fire");
                        target.getPersistentData().putInt("gw_solar_fire", currentFire + 100);
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
                    } else {
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slot, boolean isSelected) {
        if (isSelected && entity instanceof LivingEntity living && !level.isClientSide()) {
            if (level.getGameTime() % 100 == 0) {
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.POISON);
            }

            if (isUnderSun(level, living.blockPosition())) {
                living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, false, true));
                if (level.getGameTime() % 20 == 0) {
                    ((ServerLevel)level).sendParticles(ParticleTypes.GLOW, living.getX(), living.getY() + 1.5, living.getZ(), 1, 0.1, 0.1, 0.1, 0.0);
                }
            }
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("The sun's reach is long, and its judgment is absolute.")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());
        tooltip.add(Component.literal("Solar Strike:").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal(" - Inflicts unquenchable Solar Fire that boils water.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(" - Damage peaks at Noon; explodes on death.").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}