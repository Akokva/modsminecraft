package traveler.registry;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import traveler.TravelerMod;
import traveler.menu.BackpackMenu;

public final class ModMenus {
    private ModMenus() {
    }

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, TravelerMod.MODID);

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK =
            MENUS.register("backpack", () -> IForgeMenuType.create(BackpackMenu::new));
}
