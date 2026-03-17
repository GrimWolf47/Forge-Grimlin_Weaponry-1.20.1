package grim_zarall.grimlin_weaponry.network;

import grim_zarall.grimlin_weaponry.GW;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class GWPacketHandler {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GW.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        INSTANCE.registerMessage(
                id,
                UmbralSyncPacket.class,
                UmbralSyncPacket::encode,
                UmbralSyncPacket::decode,
                UmbralSyncPacket::handle
        );
    }

    public static void sendToAll(UmbralSyncPacket packet) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), packet);
    }
}
