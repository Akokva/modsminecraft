package traveler.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import traveler.network.ModNetworking;
import traveler.network.packet.AddMarkerPacket;
import traveler.network.packet.DeleteMarkerPacket;
import traveler.network.packet.SelectMarkerPacket;
import traveler.registry.ModItems;
import traveler.util.WaypointMarker;

import java.util.List;

/**
 * Экран управления метками компаса: список меток, выбор, удаление и сохранение позиции.
 * Данные читаются из NBT компаса в левой руке; изменения отправляются на сервер пакетами.
 */
public class CompassScreen extends Screen {

    private static final int PANEL_WIDTH = 240;
    private static final int ROW_HEIGHT = 20;
    private static final int ROWS_TOP = 30;

    private final Button[] selectButtons = new Button[WaypointMarker.MAX_MARKERS];
    private final Button[] deleteButtons = new Button[WaypointMarker.MAX_MARKERS];

    public CompassScreen() {
        super(Component.translatable("screen.traveler.compass"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;

        for (int i = 0; i < WaypointMarker.MAX_MARKERS; i++) {
            final int index = i;
            int y = ROWS_TOP + i * ROW_HEIGHT;
            this.selectButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable("screen.traveler.select"),
                                    button -> ModNetworking.CHANNEL.sendToServer(new SelectMarkerPacket(index)))
                            .bounds(left + PANEL_WIDTH - 136, y, 76, 16)
                            .build());
            this.deleteButtons[i] = this.addRenderableWidget(
                    Button.builder(Component.translatable("screen.traveler.delete"),
                                    button -> ModNetworking.CHANNEL.sendToServer(new DeleteMarkerPacket(index)))
                            .bounds(left + PANEL_WIDTH - 56, y, 56, 16)
                            .build());
        }

        int addButtonY = ROWS_TOP + WaypointMarker.MAX_MARKERS * ROW_HEIGHT + 6;
        this.addRenderableWidget(
                Button.builder(Component.translatable("screen.traveler.add_marker"),
                                button -> ModNetworking.CHANNEL.sendToServer(new AddMarkerPacket()))
                        .bounds(left + (PANEL_WIDTH - 170) / 2, addButtonY, 170, 18)
                        .build());

        this.tick();
    }

    private ItemStack compassStack() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = minecraft.player.getMainHandItem();
        return stack.getItem() == ModItems.WAYPOINT_COMPASS.get() ? stack : ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        ItemStack stack = compassStack();
        if (stack.isEmpty()) {
            this.onClose();
            return;
        }
        List<WaypointMarker> markers = WaypointMarker.readList(stack);
        for (int i = 0; i < WaypointMarker.MAX_MARKERS; i++) {
            boolean visible = i < markers.size();
            this.selectButtons[i].visible = visible;
            this.deleteButtons[i].visible = visible;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        int left = (this.width - PANEL_WIDTH) / 2;
        int panelBottom = ROWS_TOP + WaypointMarker.MAX_MARKERS * ROW_HEIGHT + 30;

        // Панель фона.
        guiGraphics.fill(left - 10, 2, left + PANEL_WIDTH + 10, panelBottom, 0xD0181210);
        String titleText = this.title.getString();
        guiGraphics.drawString(this.font, titleText,
                (this.width - this.font.width(titleText)) / 2, 6, 0xFFE8C46A, false);

        ItemStack stack = compassStack();
        if (!stack.isEmpty()) {
            List<WaypointMarker> markers = WaypointMarker.readList(stack);
            int selected = WaypointMarker.readSelected(stack);

            for (int i = 0; i < markers.size() && i < WaypointMarker.MAX_MARKERS; i++) {
                WaypointMarker marker = markers.get(i);
                int y = ROWS_TOP + i * ROW_HEIGHT;
                if (i == selected) {
                    guiGraphics.fill(left - 6, y - 2, left + PANEL_WIDTH + 6, y + 18, 0x60E8C46A);
                }
                Component name = Component.translatable("text.traveler.marker", marker.x(), marker.z());
                guiGraphics.drawString(this.font, name.getString(), left + 4, y + 4, 0xFFF2E6D0, false);
            }

            if (markers.isEmpty()) {
                String hint = Component.translatable("screen.traveler.no_markers").getString();
                guiGraphics.drawString(this.font, hint,
                        (this.width - this.font.width(hint)) / 2, ROWS_TOP + 4, 0xFF9A8F80, false);
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
