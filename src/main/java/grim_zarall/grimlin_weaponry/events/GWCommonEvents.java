package grim_zarall.grimlin_weaponry.events;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.core.fluids.GCFluids;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = GW.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class GWCommonEvents {

    // --- TOOLTIP LOGIC ---
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        String registryName = stack.getItem().toString();

        if (registryName.contains("sanguinite_")) {
            tooltip.add(Component.translatable("tooltip.grimlin_weaponry.sanguinite_weapon"));
        }

        if (registryName.contains("void_acrite_")) {
            if (Screen.hasShiftDown()) {
                tooltip.add(Component.translatable("tooltip.grimlin_weaponry.void_weapon"));
            } else {
                tooltip.add(Component.literal("Hold ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal("Shift").withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(" for details").withStyle(ChatFormatting.GRAY)));
            }
        }
    }

    // --- FLUID INTERACTION LOGIC ---
    @SubscribeEvent
    public static void onFluidInteraction(BlockEvent.FluidPlaceBlockEvent event) {
        var level = event.getLevel();
        var fluidState = level.getFluidState(event.getLiquidPos());

        if (fluidState.getType().isSame(GCFluids.SOURCE_ABYSSAL_ICHOR.get()) ||
                fluidState.getType().isSame(GCFluids.FLOWING_ABYSSAL_ICHOR.get())) {

            var stateAtPos = level.getBlockState(event.getPos());
            var fluidAtPos = stateAtPos.getFluidState();

            boolean isWater = fluidAtPos.getType().isSame(Fluids.WATER) || fluidAtPos.getType().isSame(Fluids.FLOWING_WATER);
            boolean isLava = fluidAtPos.getType().isSame(Fluids.LAVA) || fluidAtPos.getType().isSame(Fluids.FLOWING_LAVA);

            if (isWater || isLava) {
                event.setNewState(isWater ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState());

                level.playSound(null, event.getPos(),
                        SoundEvents.LAVA_EXTINGUISH,
                        SoundSource.BLOCKS,
                        0.5F, 2.6F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.8F);
            }
        }
    }
}