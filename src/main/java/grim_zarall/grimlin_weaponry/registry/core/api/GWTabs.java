package grim_zarall.grimlin_weaponry.registry.core.api;

import grim_zarall.grimlin_weaponry.GW;
import grim_zarall.grimlin_weaponry.registry.items.GWItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class GWTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GW.MOD_ID);

    public static final RegistryObject<CreativeModeTab> WEAPONRY = CREATIVE_MODE_TABS.register("weaponry",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(GWItems.IRON_CLAYMORE.get()))
                    .title(Component.translatable("creativetab.weaponry"))
                    .displayItems((parameters, output) -> {

                    })
                    .build());

    public static final RegistryObject<CreativeModeTab> UNIQUE = CREATIVE_MODE_TABS.register("unique",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(GWItems.DAWN_CLAYMORE.get()))
                    .title(Component.translatable("creativetab.unique"))
                    .displayItems((parameters, output) -> {

                    })
                    .build());

    public static void init() {}
}