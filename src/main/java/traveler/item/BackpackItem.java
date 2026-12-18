package traveler.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import traveler.menu.BackpackMenu;

/**
 * Рюкзак: 27 слотов, хранящихся в NBT предмета.
 * Открывается правым кликом (воздух или блок); с Shift — обычное взаимодействие с блоком.
 */
public class BackpackItem extends Item {

    public BackpackItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            openBackpack(player, hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide) {
            openBackpack(player, context.getHand());
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    private static void openBackpack(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        // Индекс слота в инвентаре игрока: 0..8 — хотбар, 40 — левая рука.
        int slot = hand == InteractionHand.MAIN_HAND
                ? serverPlayer.getInventory().selected
                : 40;

        NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                (windowId, inventory) -> new BackpackMenu(windowId, inventory, slot),
                Component.translatable("container.traveler.backpack")
        ), buf -> buf.writeVarInt(slot));
    }
}
