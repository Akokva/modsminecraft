package traveler.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Точка-метка для компаса и работа с NBT компаса.
 *
 * Формат NBT компаса:
 *   Markers: [ {X: int, Y: int, Z: int}, ... ]  (не более {@link #MAX_MARKERS})
 *   Selected: int                               (индекс выбранной метки или -1)
 */
public record WaypointMarker(int x, int y, int z) {

    public static final int MAX_MARKERS = 8;

    private static final String TAG_MARKERS = "Markers";
    private static final String TAG_SELECTED = "Selected";

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("X", this.x);
        tag.putInt("Y", this.y);
        tag.putInt("Z", this.z);
        return tag;
    }

    public static WaypointMarker load(CompoundTag tag) {
        return new WaypointMarker(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
    }

    public static List<WaypointMarker> readList(ItemStack stack) {
        List<WaypointMarker> result = new ArrayList<>();
        CompoundTag stackTag = stack.getTag();
        if (stackTag != null && stackTag.contains(TAG_MARKERS, 9)) {
            ListTag listTag = stackTag.getList(TAG_MARKERS, 10);
            for (int i = 0; i < listTag.size(); i++) {
                result.add(load(listTag.getCompound(i)));
            }
        }
        return result;
    }

    public static int readSelected(ItemStack stack) {
        CompoundTag stackTag = stack.getTag();
        if (stackTag != null && stackTag.contains(TAG_SELECTED, 3)) {
            return stackTag.getInt(TAG_SELECTED);
        }
        return -1;
    }

    /** Записывает список меток и выбранную метку в NBT предмета. */
    public static void write(ItemStack stack, List<WaypointMarker> markers, int selected) {
        CompoundTag stackTag = stack.getOrCreateTag();
        ListTag listTag = new ListTag();
        for (WaypointMarker marker : markers) {
            listTag.add(marker.save());
        }
        stackTag.put(TAG_MARKERS, listTag);
        stackTag.putInt(TAG_SELECTED, selected);
    }
}
