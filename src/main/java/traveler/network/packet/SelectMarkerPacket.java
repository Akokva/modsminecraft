package traveler.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import traveler.registry.ModItems;
import traveler.util.WaypointMarker;

import java.util.List;
import java.util.function.Supplier;

/** Клиент выбрал метку в экране компаса. */
public record SelectMarkerPacket(int index) {

    public static void encode(SelectMarkerPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.index);
    }

    public static SelectMarkerPacket decode(FriendlyByteBuf buffer) {
        return new SelectMarkerPacket(buffer.readVarInt());
    }

    public static void handle(SelectMarkerPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            ItemStack stack = player.getMainHandItem();
            if (stack.getItem() != ModItems.WAYPOINT_COMPASS.get()) {
                return;
            }
            List<WaypointMarker> markers = WaypointMarker.readList(stack);
            if (message.index < 0 || message.index >= markers.size()) {
                return;
            }
            WaypointMarker.write(stack, markers, message.index);
        });
        context.setPacketHandled(true);
    }
}
