package traveler.item;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import traveler.client.screen.CompassScreen;
import traveler.registry.ModItems;
import traveler.util.WaypointMarker;

import java.util.List;

/**
 * Компас-метка: хранит до 8 точек. Без Shift — открывает экран со списком меток,
 * с Shift (ПКМ) — сохраняет текущую позицию. Стрелка на HUD указывает выбранную метку.
 */
public class WaypointCompassItem extends Item {

    public WaypointCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide) {
            if (!player.isSecondaryUseActive()) {
                Minecraft.getInstance().setScreen(new CompassScreen());
            }
        } else if (player.isSecondaryUseActive()) {
            tryAddMarker(player);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Добавляет метку с текущей позицией игрока (вызывается на сервере). */
    public static void tryAddMarker(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() != ModItems.WAYPOINT_COMPASS.get()) {
            return;
        }

        List<WaypointMarker> markers = WaypointMarker.readList(stack);
        if (markers.size() >= WaypointMarker.MAX_MARKERS) {
            player.displayClientMessage(Component.translatable("message.traveler.compass.full"), true);
            return;
        }

        var pos = player.blockPosition();
        markers.add(new WaypointMarker(pos.getX(), pos.getY(), pos.getZ()));
        WaypointMarker.write(stack, markers, WaypointMarker.readSelected(stack));
        player.displayClientMessage(
                Component.translatable("message.traveler.compass.marker_added", pos.getX(), pos.getZ()), true);
    }
}
