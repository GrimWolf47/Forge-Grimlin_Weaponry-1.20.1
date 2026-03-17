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

public class AbyssSmithingTemplate extends Item {
    public AbyssSmithingTemplate() {
        // Kept EPIC rarity for the purple name, as this is an end-game material
        super(new Item.Properties().stacksTo(64).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, @Nullable Level level, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        // Heading: Void Acrite Upgrade (Light Purple/Magenta)
        list.add(Component.literal("Void Acrite Upgrade").withStyle(ChatFormatting.LIGHT_PURPLE));
        list.add(Component.literal(" "));

        // "Applies to:" Section
        list.add(Component.translatable("item.minecraft.smithing_template.applies_to").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal(" Netherite Equipment").withStyle(ChatFormatting.DARK_PURPLE));

        // "Ingredients:" Section
        list.add(Component.translatable("item.minecraft.smithing_template.ingredients").withStyle(ChatFormatting.GRAY));
        list.add(Component.literal(" Void Acrite Ingot").withStyle(ChatFormatting.AQUA)); // Or LIGHT_PURPLE to match the theme

        list.add(Component.literal(" "));
        // Flavor text: The thematic counterpart to Sanguinite
        list.add(Component.literal("A fragment of the silent, weightless deep.").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
    }
}