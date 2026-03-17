package grim_zarall.grimlin_weaponry.registry.items.unique_items;

import grim_zarall.grimlin_weaponry.registry.items.type.StormSwordItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TempestCutlass extends StormSwordItem {

    // Constructor updated: Tier removed, passed to parent StormSwordItem internally
    public TempestCutlass(int attackDamage, float attackSpeed, Properties properties) {
        super(attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.DARK_BLUE);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("Forged in the eye of the abyss, it carries the weight of a thousand tsunamis.")
                .withStyle(ChatFormatting.DARK_BLUE, ChatFormatting.ITALIC));

        super.appendHoverText(stack, level, tooltip, flag);
    }
}