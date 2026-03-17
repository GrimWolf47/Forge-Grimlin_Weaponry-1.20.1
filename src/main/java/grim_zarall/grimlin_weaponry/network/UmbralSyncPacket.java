package grim_zarall.grimlin_weaponry.network;

import grim_zarall.grimlin_weaponry.registry.procedures.UmbralStep;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;

public class UmbralSyncPacket {
    private final UUID playerUUID;
    private final boolean isActive;

    public UmbralSyncPacket(UUID playerUUID, boolean isActive) {
        this.playerUUID = playerUUID;
        this.isActive = isActive;
    }

    public static void encode(UmbralSyncPacket msg, FriendlyByteBuf buffer) {
        buffer.writeUUID(msg.playerUUID);
        buffer.writeBoolean(msg.isActive);
    }

    public static UmbralSyncPacket decode(FriendlyByteBuf buffer) {
        return new UmbralSyncPacket(buffer.readUUID(), buffer.readBoolean());
    }

    public static void handle(UmbralSyncPacket msg, Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            if (msg.isActive) {
                // We use the HashSet here so we don't touch the Server's timer map
                UmbralStep.clientVisuals.add(msg.playerUUID);
            } else {
                UmbralStep.clientVisuals.remove(msg.playerUUID);
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }
}
