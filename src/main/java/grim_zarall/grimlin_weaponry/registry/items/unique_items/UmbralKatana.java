package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.items.type.KatanaItem;
import grim_zarall.grimlin_weaponry.registry.procedures.UmbralStep;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Tier;
import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class UmbralKatana extends KatanaItem {

    // Constructor updated to match the standard unique weapon pattern
    public UmbralKatana(int attackDamage, float attackSpeed, Properties properties) {
        super(GWTiers.VOID_ACRITE, attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_RED);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level world, @NotNull Player entity, @NotNull InteractionHand hand) {
        InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        UmbralStep.execute(entity, ar.getObject());
        return ar;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("You feel an eerie presence watching you...")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));

        tooltip.add(Component.empty());

        tooltip.add(Component.literal("Eclipse Strike:").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.literal(" - Damage increases as light levels drop.").withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal("Blind Executioner:").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.literal(" - Massive damage boost to Blind or Darkened foes.").withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal("Umbral Veil:").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.literal(" - Chance to dodge attacks while in the shadows.").withStyle(ChatFormatting.GRAY));

        super.appendHoverText(stack, level, tooltip, flag);
    }
}