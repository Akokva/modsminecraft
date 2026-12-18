package traveler.client.gui;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import traveler.registry.ModItems;
import traveler.util.WaypointMarker;

import java.util.List;

/**
 * Отрисовка указателя на выбранную метку под прицелом:
 * стрелка поворачивается к цели, рядом — название и дистанция.
 */
public final class CompassHudOverlay {

    private CompassHudOverlay() {
    }

    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.id())) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() != ModItems.WAYPOINT_COMPASS.get()) {
            return;
        }

        List<WaypointMarker> markers = WaypointMarker.readList(stack);
        int selected = WaypointMarker.readSelected(stack);
        if (selected < 0 || selected >= markers.size()) {
            return;
        }

        WaypointMarker marker = markers.get(selected);
        double dx = marker.x() + 0.5D - player.getX();
        double dz = marker.z() + 0.5D - player.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);

        // Направление в системе координат майнкрафта (yaw: 0 — на юг, 90 — на запад).
        double bearing = Math.toDegrees(Math.atan2(-dx, dz));
        double delta = bearing - player.getYRot();
        while (delta > 180.0D) {
            delta -= 360.0D;
        }
        while (delta < -180.0D) {
            delta += 360.0D;
        }

        GuiGraphics guiGraphics = event.getGuiGraphics();
        int centerX = event.getWindow().getGuiScaledWidth() / 2;
        int y = event.getWindow().getGuiScaledHeight() / 2 + 16;

        // Стрелка.
        int arrowWidth = minecraft.font.width("▲");
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(centerX, y + 4.0D, 0.0D);
        guiGraphics.pose().mulPose(Axis.ZP.rotationDegrees((float) (-delta)));
        guiGraphics.drawString(minecraft.font, "▲", -arrowWidth / 2, -4, 0xFFE8C46A, false);
        guiGraphics.pose().popPose();

        // Подпись: название метки и дистанция.
        Component name = Component.translatable("text.traveler.marker", marker.x(), marker.z());
        Component line = Component.translatable("text.traveler.hud", name, (int) Math.round(distance));
        String lineText = line.getString();
        int textWidth = minecraft.font.width(lineText);
        guiGraphics.drawString(minecraft.font, lineText, centerX - textWidth / 2, y, 0xFFF5E6C8, true);
    }
}
