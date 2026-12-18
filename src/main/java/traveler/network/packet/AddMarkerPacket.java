package traveler.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import traveler.item.WaypointCompassItem;

import java.util.function.Supplier;

/** Клиент нажал «Сохранить текущую позицию» в экране компаса. */
public record AddMarkerPacket() {

    public static void encode(AddMarkerPacket message, FriendlyByteBuf buffer) {
        // Данных нет.
    }

    public static AddMarkerPacket decode(FriendlyByteBuf buffer) {
        return new AddMarkerPacket();
    }

    public static void handle(AddMarkerPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                WaypointCompassItem.tryAddMarker(player);
            }
        });
        context.setPacketHandled(true);
    }
}
