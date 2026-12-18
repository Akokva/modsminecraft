package traveler.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import traveler.block.entity.TrailCampfireBlockEntity;
import traveler.registry.ModBlockEntities;

import java.util.Map;

/**
 * Походный костёр: горит на угле, готовит еду и даёт защиту находящимся рядом.
 */
public class TrailCampfireBlock extends Block implements EntityBlock {

    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    private static final Map<Item, Item> COOKING = Map.of(
            Items.RAW_BEEF, Items.COOKED_BEEF,
            Items.RAW_PORKCHOP, Items.COOKED_PORKCHOP,
            Items.RAW_CHICKEN, Items.COOKED_CHICKEN,
            Items.RAW_MUTTON, Items.COOKED_MUTTON,
            Items.RAW_RABBIT, Items.COOKED_RABBIT,
            Items.RAW_COD, Items.COOKED_COD,
            Items.RAW_SALMON, Items.COOKED_SALMON,
            Items.POTATO, Items.BAKED_POTATO,
            Items.KELP, Items.DRIED_KELP
    );

    public TrailCampfireBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(2.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(LIT) ? 13 : 0));
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return InteractionResult.PASS;
        }

        boolean isFuel = stack.getItem() == Items.COAL || stack.getItem() == Items.CHARCOAL;
        Item cooked = COOKING.get(stack.getItem());
        if (!isFuel && cooked == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (isFuel) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof TrailCampfireBlockEntity campfire) {
                campfire.addFuel(600);
                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                level.setBlock(pos, state.setValue(LIT, true), 3);
            }
            return InteractionResult.CONSUME;
        }

        if (!state.getValue(LIT)) {
            player.displayClientMessage(Component.translatable("message.traveler.campfire.unlit"), true);
            return InteractionResult.CONSUME;
        }

        if (!player.isCreative()) {
            stack.shrink(1);
        }
        ItemStack output = new ItemStack(cooked);
        if (!player.getInventory().add(output)) {
            player.drop(output, false);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrailCampfireBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(BlockState state, BlockGetter level,
                                                                 BlockEntityType<T> blockEntityType) {
        if (blockEntityType == ModBlockEntities.TRAIL_CAMPFIRE.get() && level instanceof ServerLevel) {
            return (tickerLevel, tickerPos, tickerState, blockEntity) ->
                    TrailCampfireBlockEntity.serverTick((ServerLevel) tickerLevel, tickerPos, tickerState,
                            (TrailCampfireBlockEntity) blockEntity);
        }
        return null;
    }
}
