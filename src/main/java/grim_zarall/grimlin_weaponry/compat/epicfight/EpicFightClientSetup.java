package grim_zarall.grimlin_weaponry.compat.epicfight;

import net.minecraftforge.eventbus.api.IEventBus;

public class EpicFightClientSetup {
    public static void register(IEventBus modBus) {
        modBus.addListener(PatchedRendererRegisterEvents::registerRenderer);
    }
}