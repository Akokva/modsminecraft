package traveler.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import traveler.block.TrailCampfireBlock;
import traveler.registry.ModBlockEntities;

/**
 * Хранит топливо костра и раз в секунду даёт находящимся рядом игрокам Сопротивление I.
 */
public class TrailCampfireBlockEntity extends BlockEntity {

    private static final int MAX_FUEL_TICKS = 7200;
    private static final int EFFECT_RADIUS = 8;

    private int fuelTicks = 0;

    public TrailCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRAIL_CAMPFIRE.get(), pos, state);
    }

    public void addFuel(int ticks) {
        this.fuelTicks = Math.min(this.fuelTicks + ticks, MAX_FUEL_TICKS);
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Fuel", this.fuelTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.fuelTicks = tag.getInt("Fuel");
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, TrailCampfireBlockEntity campfire) {
        if (campfire.fuelTicks <= 0) {
            if (state.getValue(TrailCampfireBlock.LIT)) {
                level.setBlock(pos, state.setValue(TrailCampfireBlock.LIT, false), 3);
            }
            return;
        }

        campfire.fuelTicks--;

        if (campfire.fuelTicks == 0) {
            level.setBlock(pos, state.setValue(TrailCampfireBlock.LIT, false), 3);
            campfire.setChanged();
            return;
        }

        if (campfire.fuelTicks % 20 == 0) {
            AABB area = new AABB(pos).inflate(EFFECT_RADIUS);
            for (Player player : level.getEntitiesOfClass(Player.class, area)) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0));
            }
            if (campfire.fuelTicks % 100 == 0) {
                campfire.setChanged();
            }
        }
    }
}
