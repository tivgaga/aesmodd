package com.aesmod.menu;

import com.aesmod.block.entity.BatteryStationBlockEntity;
import com.aesmod.registry.ModBlocks;
import com.aesmod.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class BatteryStationMenu extends AbstractContainerMenu {
    private static final int PLAYER_SLOTS = 36;
    private static final int BLOCK_SLOTS = 1;

    private final ContainerLevelAccess access;

    public BatteryStationMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory, (BatteryStationBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public BatteryStationMenu(int containerId, Inventory inventory, BatteryStationBlockEntity be) {
        super(ModMenus.BATTERY_STATION.get(), containerId);
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        // Слот батареи: 36
        addSlot(new SlotItemHandler(be.getItems(), BatteryStationBlockEntity.SLOT_BATTERY, 80, 35));
    }

    /** Батарея, лежащая в слоте (экран читает заряд прямо из неё - так не нужно слать лишние пакеты). */
    public ItemStack getBattery() {
        return slots.get(PLAYER_SLOTS).getItem();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (source == null || !source.hasItem()) return ItemStack.EMPTY;

        ItemStack sourceStack = source.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < PLAYER_SLOTS) {
            if (!moveItemStackTo(sourceStack, PLAYER_SLOTS, PLAYER_SLOTS + BLOCK_SLOTS, false)) return ItemStack.EMPTY;
        } else if (index < PLAYER_SLOTS + BLOCK_SLOTS) {
            if (!moveItemStackTo(sourceStack, 0, PLAYER_SLOTS, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.isEmpty()) {
            source.set(ItemStack.EMPTY);
        } else {
            source.setChanged();
        }
        source.onTake(player, sourceStack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.BATTERY_STATION.get());
    }
}
