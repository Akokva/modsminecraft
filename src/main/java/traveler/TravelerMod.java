package traveler;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.dist.Dist;
import traveler.client.TravelerClient;
import traveler.network.ModNetworking;
import traveler.registry.ModBlockEntities;
import traveler.registry.ModBlocks;
import traveler.registry.ModCreativeTabs;
import traveler.registry.ModItems;
import traveler.registry.ModMenus;

/**
 * «Путешественник» — утилитарный мод: рюкзак, походный костёр, шатёр и компас-метка.
 */
@Mod(TravelerMod.MODID)
public class TravelerMod {
    public static final String MODID = "traveler";

    public TravelerMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modBus);

        ModNetworking.register();

        // Клиентская инициализация (экраны, HUD) — выполняется только на клиенте.
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TravelerClient.init(modBus));
    }
}
