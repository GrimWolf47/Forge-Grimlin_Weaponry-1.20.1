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

public class StormCutlass extends StormSwordItem {

    // Constructor updated: Tier removed, passed to parent StormSwordItem internally
    public StormCutlass(int attackDamage, float attackSpeed, Properties properties) {
        super(attackDamage, attackSpeed, properties);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.AQUA);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.literal("The sky cracks at its command, and the silence follows the strike.")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));

        super.appendHoverText(stack, level, tooltip, flag);
    }
}