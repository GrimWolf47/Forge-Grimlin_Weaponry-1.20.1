package grim_zarall.grimlin_weaponry.registry.core.items;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;

import grim_zarall.grimlin_weaponry.registry.effects.GWEffects;

public class AbyssalIchorBottle extends Item {
    public AbyssalIchorBottle(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        
        if (!level.isClientSide) {
            // Apply abyssal necrosis effect
            player.addEffect(new MobEffectInstance(GWEffects.ABYSSAL_NECROSIS.get(), 460, 1, false, true));
            
            // Random additional effects
            double r1 = Math.random();
            double r2 = Math.random();
            if (r1 > 0.8) {
                player.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
                if (r2 > 0.4) {
                    player.hurt(level.damageSources().generic(), 2);
                }
            }
        }
        
        // Return empty bottle after drinking
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (stack.isEmpty()) {
                return InteractionResultHolder.sidedSuccess(new ItemStack(Items.GLASS_BOTTLE), level.isClientSide);
            } else {
                player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
