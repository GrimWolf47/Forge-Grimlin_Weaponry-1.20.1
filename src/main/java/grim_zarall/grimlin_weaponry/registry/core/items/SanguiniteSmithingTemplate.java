package grim_zarall.grimlin_weaponry.registry.core.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SanguiniteSmithingTemplate extends Item {
    public SanguiniteSmithingTemplate() {
        super(new Item.Properties().stacksTo(64).fireResistant().rarity(Rarity.RARE));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, @Nullable Level level, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        list.add(Component.literal("Sanguinite Upgrade").withStyle(ChatFormatting.DARK_RED));
        list.add(Component.literal(" "));

        list.add(Component.translatable("item.minecraft.smithing_template.applies_to").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal(" Iron Weaponry").withStyle(ChatFormatting.WHITE));

        list.add(Component.translatable("item.minecraft.smithing_template.ingredients").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal(" Sanguinite Ingot").withStyle(ChatFormatting.RED));

        list.add(Component.literal(" "));
        list.add(Component.literal("A vessel for the essence of life.").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
    }
}