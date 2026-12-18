package traveler.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import traveler.client.gui.CompassHudOverlay;
import traveler.client.screen.BackpackScreen;
import traveler.registry.ModMenus;

/**
 * Клиентская инициализация мода. Вызывается только на клиенте (см. TravelerMod).
 */
public final class TravelerClient {

    private TravelerClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(TravelerClient::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(CompassHudOverlay::onRenderOverlay);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(ModMenus.BACKPACK.get(), BackpackScreen::new));
    }
}
