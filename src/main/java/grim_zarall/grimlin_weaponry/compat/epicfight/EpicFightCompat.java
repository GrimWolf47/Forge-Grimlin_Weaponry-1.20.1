package grim_zarall.grimlin_weaponry.compat.epicfight;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;

public class EpicFightCompat {
    public static void init(IEventBus modBus) {
        if (ModList.get().isLoaded("epicfight")) {
            if (FMLEnvironment.dist.isClient()) {
                EpicFightClientSetup.register(modBus);
            }
        }
    }
}