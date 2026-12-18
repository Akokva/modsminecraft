package traveler.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import traveler.TravelerMod;

public final class ModCreativeTabs {
    private ModCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TravelerMod.MODID);

    public static final RegistryObject<CreativeModeTab> TRAVELER =
            CREATIVE_MODE_TABS.register("traveler", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.traveler"))
                    .icon(() -> new ItemStack(ModItems.BACKPACK.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.BACKPACK.get());
                        output.accept(ModItems.WAYPOINT_COMPASS.get());
                        output.accept(ModItems.TENT.get());
                        output.accept(ModItems.TRAIL_CAMPFIRE.get());
                    })
                    .build());
}
