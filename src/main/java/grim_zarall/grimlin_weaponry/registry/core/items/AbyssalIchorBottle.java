package grim_zarall.grimlin_weaponry.registry.core.items;

import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class AbyssalIchorBottle extends Item {
    public AbyssalIchorBottle(Properties properties) {
        super(properties.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (!level.isClientSide) {
            // 1. Apply the signature effect
            entity.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 460, 1, false, true));

            // 2. Random additional internal damage/stagger
            double r1 = level.random.nextDouble();
            if (r1 > 0.8) {
                entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
                if (level.random.nextDouble() > 0.4) {
                    entity.hurt(level.damageSources().generic(), 2);
                }
            }
        }

        // 3. Advancement & Stats trigger
        if (entity instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
        }

        // 4. Handle item consumption and returning the empty bottle
        if (entity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
            if (stack.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }
            player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
        }

        return stack;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return 32; // Standard drinking time
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public @NotNull SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public @NotNull SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        // This makes the player actually start the drinking animation/cooldown
        return ItemUtils.startUsingInstantly(level, player, hand);
    }
}