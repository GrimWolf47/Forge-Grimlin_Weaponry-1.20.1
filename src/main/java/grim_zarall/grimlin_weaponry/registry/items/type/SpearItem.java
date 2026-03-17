package grim_zarall.grimlin_weaponry.registry.items.type;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SpearItem extends SwordItem {

    public SpearItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        Level level = attacker.level();

        // Calculate the distance between the attacker and the target
        float distance = attacker.distanceTo(target);

        // Vanilla melee reach caps at 3.0 blocks.
        // 2.2 to 3.0 blocks is the perfect "Sweet Spot" range for a spear thrust.
        if (distance >= 2.2f) {

            if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
                // The Sweet Spot is hit! We calculate bonus damage based on the weapon's tier.
                float piercingDamage = this.getDamage() * 0.5f;

                // Magic damage ignores standard armor values (Armor Piercing)
                DamageSource piercingSource = attacker.damageSources().magic();
                target.hurt(piercingSource, piercingDamage);

                // --- THE CAN-OPENER MECHANIC ---
                // Iterate through the target's equipment and heavily damage their armor
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                        ItemStack armorPiece = target.getItemBySlot(slot);
                        if (!armorPiece.isEmpty()) {
                            // Inflicts 3 flat durability damage to every piece of armor they are wearing
                            armorPiece.hurtAndBreak(3, target, (entity) -> entity.broadcastBreakEvent(slot));
                        }
                    }
                }

                // Visual & Audio feedback
                serverLevel.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 7, 0.2, 0.2, 0.2, 0.1);
                level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 1.3f);

                // Extra metallic crunch sound to signal armor damage
                level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.4f, 1.8f);
            }
        }

        return super.hurtEnemy(stack, target, attacker);
    }
}