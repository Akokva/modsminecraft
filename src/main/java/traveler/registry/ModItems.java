package traveler.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import traveler.TravelerMod;
import traveler.item.BackpackItem;
import traveler.item.WaypointCompassItem;

public final class ModItems {
    private ModItems() {
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TravelerMod.MODID);

    public static final RegistryObject<Item> BACKPACK =
            ITEMS.register("backpack", () -> new BackpackItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WAYPOINT_COMPASS =
            ITEMS.register("waypoint_compass", () -> new WaypointCompassItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<BlockItem> TENT =
            ITEMS.register("tent", () -> new BlockItem(ModBlocks.TENT.get(), new Item.Properties()));

    public static final RegistryObject<BlockItem> TRAIL_CAMPFIRE =
            ITEMS.register("trail_campfire", () -> new BlockItem(ModBlocks.TRAIL_CAMPFIRE.get(), new Item.Properties()));
}
