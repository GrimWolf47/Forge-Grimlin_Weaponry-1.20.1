package grim_zarall.grimlin_weaponry.registry.items.type;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.NotNull;

public class MaceItem extends SwordItem {

    public MaceItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    // Maces are Blunt weapons that would have Concussive Force
    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        if (!attacker.level().isClientSide() && attacker.level().random.nextFloat() < 0.15f) {
            // Slowness III (Amplifier 2) for 2 seconds (40 ticks)
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, false, true));
            // Nausea/Confusion for 3 seconds (60 ticks)
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0, false, true));

            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.5, target.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    // Maces should disable shields
    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return true;
    }

    // No Sweeping edge for Maces
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        // Prevent Sweeping Edge from being applied
        if (enchantment == Enchantments.SWEEPING_EDGE) {
            return false;
        }
        // Allow all other standard weapon enchantments (Sharpness, Smite, etc.)
        return super.canApplyAtEnchantingTable(stack, enchantment);
    }
}