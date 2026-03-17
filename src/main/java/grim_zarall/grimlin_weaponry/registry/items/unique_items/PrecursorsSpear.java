package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import grim_zarall.grimlin_weaponry.registry.items.type.SpearItem;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PrecursorsSpear extends SpearItem {

    public PrecursorsSpear(int attackDamage, float attackSpeed, Properties properties) {
        super(GWTiers.VOID_ACRITE, attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.AQUA);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrCreateTag();
        int charges = tag.getInt("gw_sorrow_charges");

        // --- Decree of Failure (Shift + Right Click) ---
        if (player.isShiftKeyDown()) {
            if (charges >= 3) {
                if (!level.isClientSide) {
                    AABB area = player.getBoundingBox().inflate(8);
                    level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player).forEach(enemy -> {
                        enemy.addEffect(new MobEffectInstance(GWEffects.TEMPORAL_STASIS.get(), 100, 0));
                        ((ServerLevel)level).sendParticles(ParticleTypes.ENCHANTED_HIT, enemy.getX(), enemy.getY() + 1, enemy.getZ(), 10, 0.2, 0.2, 0.2, 0.1);
                    });

                    tag.putInt("gw_sorrow_charges", charges - 3);
                    playTemporalScream(player, level);
                }
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
            } else if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Not enough Sorrow...").withStyle(ChatFormatting.RED), true);
            }
        }

        // --- Forced Success (Regular Right Click) ---
        else if (charges >= 2) {
            if (!level.isClientSide) {
                tag.putBoolean("ForcingSuccess", true);
                tag.putInt("gw_sorrow_charges", charges - 2);

                player.displayClientMessage(Component.literal("Fate is sealed.").withStyle(ChatFormatting.AQUA), true);
                playTemporalScream(player, level);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        return super.use(level, player, hand);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide) {
            int charges = stack.getOrCreateTag().getInt("gw_sorrow_charges");
            if (charges < 10) {
                stack.getOrCreateTag().putInt("gw_sorrow_charges", charges + 1);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    private void playTemporalScream(Player player, Level level) {
        float pitch = 1.4F + (player.getRandom().nextFloat() * 0.4F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GHAST_SCREAM, SoundSource.PLAYERS, 0.8f, pitch);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, Level level, @NotNull Entity entity, int slot, boolean selected) {
        if (!level.isClientSide && !stack.getOrCreateTag().contains("gw_initialized")) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.putInt("gw_sorrow_charges", 5);
            tag.putBoolean("gw_initialized", true);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("Time is a fragile thread... and you are pulling it.")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));

        int charges = stack.getOrCreateTag().getInt("gw_sorrow_charges");
        ChatFormatting chargeColor = (charges > 0) ? ChatFormatting.GOLD : ChatFormatting.RED;

        tooltip.add(Component.literal("Sorrow Charges: ")
                .withStyle(ChatFormatting.DARK_PURPLE)
                .append(Component.literal(String.valueOf(charges)).withStyle(chargeColor))
                .append(Component.literal("/10").withStyle(ChatFormatting.DARK_PURPLE)));

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("Right-Click: ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("Force Success (2 Charges)").withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("Shift + Right-Click: ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("Decree of Failure (3 Charges)").withStyle(ChatFormatting.GRAY)));

        super.appendHoverText(stack, level, tooltip, flag);
    }
}