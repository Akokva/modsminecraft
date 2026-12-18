package traveler.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import traveler.TravelerMod;
import traveler.block.entity.TrailCampfireBlockEntity;

public final class ModBlockEntities {
    private ModBlockEntities() {
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TravelerMod.MODID);

    public static final RegistryObject<BlockEntityType<TrailCampfireBlockEntity>> TRAIL_CAMPFIRE =
            BLOCK_ENTITIES.register("trail_campfire",
                    () -> BlockEntityType.Builder.of(TrailCampfireBlockEntity::new, ModBlocks.TRAIL_CAMPFIRE.get()).build(null));
}
