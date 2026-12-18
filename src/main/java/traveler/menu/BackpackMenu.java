package traveler.menu;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import traveler.registry.ModItems;
import traveler.registry.ModMenus;

/**
 * Меню рюкзака: 27 слотов содержимого + обычный инвентарь игрока.
 * Содержимое синхронизируется с NBT рюкзака на сервере.
 */
public class BackpackMenu extends AbstractContainerMenu {

    public static final int BACKPACK_SLOTS = 27;

    private final SimpleContainer contents = new SimpleContainer(BACKPACK_SLOTS);
    private final ItemStack backpackStack;
    private final boolean validBackpack;
    private final NonNullList<ItemStack> snapshot = NonNullList.withSize(BACKPACK_SLOTS, ItemStack.EMPTY);

    /** Серверная и клиентская сборка: слот рюкзака в инвентаре приходит через буфер. */
    public BackpackMenu(int windowId, Inventory playerInv, FriendlyByteBuf buf) {
        this(windowId, playerInv, buf != null ? buf.readVarInt() : -1);
    }

    public BackpackMenu(int windowId, Inventory playerInv, int backpackSlot) {
        super(ModMenus.BACKPACK.get(), windowId);

        this.backpackStack = backpackSlot >= 0 && backpackSlot <= 40
                ? playerInv.getItem(backpackSlot)
                : ItemStack.EMPTY;
        this.validBackpack = !this.backpackStack.isEmpty()
                && this.backpackStack.getItem() == ModItems.BACKPACK.get();

        if (this.validBackpack) {
            loadContents();
        }
        refreshSnapshot();

        // 27 слотов рюкзака.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(this.contents, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }
        // Основная часть инвентаря игрока (9..35).
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, 9 + col + row * 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Хотбар (0..8).
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    private void loadContents() {
        CompoundTag tag = this.backpackStack.getTag();
        if (tag != null && tag.contains("Items", 9)) {
            ListTag listTag = tag.getList("Items", 10);
            for (int i = 0; i < listTag.size() && i < BACKPACK_SLOTS; i++) {
                this.contents.setItem(i, ItemStack.of(listTag.getCompound(i)));
            }
        }
    }

    private void saveToStack() {
        CompoundTag tag = this.backpackStack.getOrCreateTag();
        ListTag listTag = new ListTag();
        for (int i = 0; i < BACKPACK_SLOTS; i++) {
            ItemStack stack = this.contents.getItem(i);
            if (!stack.isEmpty()) {
                listTag.add(stack.save(new CompoundTag()));
            }
        }
        tag.put("Items", listTag);
    }

    private void refreshSnapshot() {
        for (int i = 0; i < BACKPACK_SLOTS; i++) {
            this.snapshot.set(i, this.contents.getItem(i).copy());
        }
    }

    private boolean contentsChanged() {
        for (int i = 0; i < BACKPACK_SLOTS; i++) {
            if (!ItemStack.matches(this.snapshot.get(i), this.contents.getItem(i))) {
                return true;
            }
        }
        return false;
    }

    private void saveIfChanged() {
        if (this.validBackpack && contentsChanged()) {
            saveToStack();
            refreshSnapshot();
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        saveIfChanged();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        saveIfChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        if (!this.validBackpack) {
            return false;
        }
        Inventory inventory = player.getInventory();
        return inventory.items.contains(this.backpackStack)
                || inventory.offhand.contains(this.backpackStack);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index < BACKPACK_SLOTS) {
                if (!this.moveItemStackTo(current, BACKPACK_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(current, 0, BACKPACK_SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (current.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (current.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, current);
        }
        return result;
    }
}
