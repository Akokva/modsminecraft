package traveler.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import traveler.TravelerMod;
import traveler.network.packet.AddMarkerPacket;
import traveler.network.packet.DeleteMarkerPacket;
import traveler.network.packet.SelectMarkerPacket;

/**
 * Канал сообщений мода. Все пакеты направлены от клиента к серверу.
 */
public final class ModNetworking {

    private ModNetworking() {
    }

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TravelerMod.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int nextId = 0;

    public static void register() {
        CHANNEL.registerMessage(nextId++, SelectMarkerPacket.class,
                SelectMarkerPacket::encode, SelectMarkerPacket::decode, SelectMarkerPacket::handle);
        CHANNEL.registerMessage(nextId++, DeleteMarkerPacket.class,
                DeleteMarkerPacket::encode, DeleteMarkerPacket::decode, DeleteMarkerPacket::handle);
        CHANNEL.registerMessage(nextId++, AddMarkerPacket.class,
                AddMarkerPacket::encode, AddMarkerPacket::decode, AddMarkerPacket::handle);
    }
}
