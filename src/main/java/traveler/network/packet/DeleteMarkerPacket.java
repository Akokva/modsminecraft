package traveler.network.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import traveler.registry.ModItems;
import traveler.util.WaypointMarker;

import java.util.List;
import java.util.function.Supplier;

/** Клиент удалил метку в экране компаса. */
public record DeleteMarkerPacket(int index) {

    public static void encode(DeleteMarkerPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.index);
    }

    public static DeleteMarkerPacket decode(FriendlyByteBuf buffer) {
        return new DeleteMarkerPacket(buffer.readVarInt());
    }

    public static void handle(DeleteMarkerPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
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

            markers.remove(message.index);
            int selected = WaypointMarker.readSelected(stack);
            if (selected == message.index) {
                selected = -1;
            } else if (selected > message.index) {
                selected--;
            }
            WaypointMarker.write(stack, markers, selected);
        });
        context.setPacketHandled(true);
    }
}
