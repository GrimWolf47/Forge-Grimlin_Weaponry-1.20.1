package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import grim_zarall.grimlin_weaponry.registry.items.type.WakizashiItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VioletDagger extends WakizashiItem {

    public VioletDagger(int attackDamage, float attackSpeed, Properties properties) {
        super(GWTiers.VOID_ACRITE, attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_PURPLE);
    }

    /**
     * Helper to check if both hands hold a Violet Reaver.
     * This is used by GWEventHandler to trigger the Harvest logic.
     */
    public static boolean isDualWielding(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof VioletDagger &&
                entity.getOffhandItem().getItem() instanceof VioletDagger;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("The two become one in the dance of the void.")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));

        tooltip.add(Component.empty());

        // Ability Descriptions
        tooltip.add(Component.literal("Dual Wielding Required:").withStyle(ChatFormatting.RED));

        tooltip.add(Component.literal(" - Essence Rent: ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Rapid strikes apply stacks of void energy.").withStyle(ChatFormatting.GRAY)));

        tooltip.add(Component.literal(" - Kinetic Reap: ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Every 5th hit detonates stacks for damage and speed.").withStyle(ChatFormatting.GRAY)));

        tooltip.add(Component.literal(" - Executioner's Cross: ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal("Deal massive damage to targets below 30% HP.").withStyle(ChatFormatting.GRAY)));

        super.appendHoverText(stack, level, tooltip, flag);
    }
}