package dev.sonara.arcanecombat.client;

import dev.sonara.arcanecombat.registry.ArcaneItems;
import dev.sonara.arcanecombat.registry.ArcaneMenus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleContainer;

public final class RuneBeltMenu extends AbstractContainerMenu {
    private static final String ROOT = "arcanecombat";
    private final Player owner;
    private final SimpleContainer runeSlots;
    private boolean loading = true;

    // Client constructor used by the registered MenuType.
    public RuneBeltMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, null);
    }

    // Server constructor used by SimpleMenuProvider.
    public RuneBeltMenu(int id, Inventory playerInventory, Player owner) {
        super(ArcaneMenus.RUNE_BELT.get(), id);
        this.owner = owner;
        this.runeSlots = new SimpleContainer(3) {
            @Override public void setChanged() {
                super.setChanged();
                if (!RuneBeltMenu.this.loading && RuneBeltMenu.this.owner instanceof ServerPlayer serverPlayer) save(serverPlayer);
            }
        };

        if (owner instanceof ServerPlayer serverPlayer) load(serverPlayer);
        this.loading = false;

        for (int i = 0; i < 3; i++) {
            addSlot(new Slot(runeSlots, i, 62 + i * 18, 18) {
                @Override public boolean mayPlace(ItemStack stack) {
                    return stack.is(ArcaneItems.EMBER_RUNE.get())
                        || stack.is(ArcaneItems.FROST_RUNE.get())
                        || stack.is(ArcaneItems.GALE_RUNE.get());
                }
                @Override public int getMaxStackSize() { return 1; }
            });
        }

        // Standard vanilla player inventory and hotbar.
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 50 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 108));
        }
    }

    private void load(ServerPlayer player) {
        CompoundTag root = player.getPersistentData().getCompound(ROOT);
        for (int i = 0; i < 3; i++) {
            String key = "runeStack" + i;
            if (root.contains(key, Tag.TAG_COMPOUND)) {
                ItemStack stack = ItemStack.parseOptional(player.registryAccess(), root.getCompound(key));
                if (!stack.isEmpty() && isRune(stack)) runeSlots.setItem(i, stack.copyWithCount(1));
            } else {
                // Older equip paths stored the rune id but not the complete stack.
                Item legacyRune = ArcaneItems.runeItem(root.getString("rune" + i));
                if (legacyRune != null) runeSlots.setItem(i, new ItemStack(legacyRune));
            }
        }
    }

    private void save(ServerPlayer player) {
        CompoundTag root = player.getPersistentData().getCompound(ROOT);
        for (int i = 0; i < 3; i++) {
            ItemStack stack = runeSlots.getItem(i);
            String key = "runeStack" + i;
            if (stack.isEmpty()) {
                root.remove(key);
                root.putString("rune" + i, "");
            } else {
                root.put(key, stack.save(player.registryAccess()));
                String runeId = stack.is(ArcaneItems.EMBER_RUNE.get()) ? "ember"
                    : stack.is(ArcaneItems.FROST_RUNE.get()) ? "frost"
                    : stack.is(ArcaneItems.GALE_RUNE.get()) ? "gale" : "";
                root.putString("rune" + i, runeId);
            }
        }
        player.getPersistentData().put(ROOT, root);
        dev.sonara.arcanecombat.service.ArcaneService.sync(player);
    }

    private static boolean isRune(ItemStack stack) {
        return stack.is(ArcaneItems.EMBER_RUNE.get())
            || stack.is(ArcaneItems.FROST_RUNE.get())
            || stack.is(ArcaneItems.GALE_RUNE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            moved = stack.copy();
            if (index < 3) {
                if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
            } else {
                if (!isRune(stack) || !moveItemStackTo(stack, 0, 3, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            slot.onTake(player, stack);
        }
        return moved;
    }

    @Override public boolean stillValid(Player player) { return true; }

    @Override
    public void removed(Player player) {
        super.removed(player);
        runeSlots.stopOpen(player);
        if (owner instanceof ServerPlayer serverPlayer) save(serverPlayer);
    }
}
