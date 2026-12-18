package traveler.registry;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import traveler.TravelerMod;
import traveler.block.TentBlock;
import traveler.block.TrailCampfireBlock;

public final class ModBlocks {
    private ModBlocks() {
    }

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TravelerMod.MODID);

    public static final RegistryObject<Block> TENT =
            BLOCKS.register("tent", TentBlock::new);

    public static final RegistryObject<Block> TRAIL_CAMPFIRE =
            BLOCKS.register("trail_campfire", TrailCampfireBlock::new);
}
