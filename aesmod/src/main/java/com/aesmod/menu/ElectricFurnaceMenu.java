package com.aesmod.menu;

import com.aesmod.block.entity.ElectricFurnaceBlockEntity;
import com.aesmod.registry.ModBlocks;
import com.aesmod.registry.ModMenus;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class ElectricFurnaceMenu extends AbstractContainerMenu {
    private static final int PLAYER_SLOTS = 36;
    private static final int BLOCK_SLOTS = 2;

    private final ContainerData data;
    private final ContainerLevelAccess access;

    /** Конструктор для клиента: блок находим по позиции, которую прислал сервер. */
    public ElectricFurnaceMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory,
                (ElectricFurnaceBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()),
                new SimpleContainerData(4));
    }

    /** Конструктор для сервера. */
    public ElectricFurnaceMenu(int containerId, Inventory inventory, ElectricFurnaceBlockEntity be) {
        this(containerId, inventory, be, be.getData());
    }

    private ElectricFurnaceMenu(int containerId, Inventory inventory, ElectricFurnaceBlockEntity be, ContainerData data) {
        super(ModMenus.ELECTRIC_FURNACE.get(), containerId);
        this.data = data;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // Слоты игрока: 0..35
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        // Слоты печки: 36 (вход), 37 (выход)
        addSlot(new SlotItemHandler(be.getItems(), ElectricFurnaceBlockEntity.SLOT_INPUT, 56, 35));
        addSlot(new SlotItemHandler(be.getItems(), ElectricFurnaceBlockEntity.SLOT_OUTPUT, 116, 35));

        addDataSlots(data);
    }

    public int getProgress() {
        return data.get(0);
    }

    public int getTotalTime() {
        return data.get(1);
    }

    public int getEnergy() {
        return data.get(2);
    }

    public int getCapacity() {
        return data.get(3);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = slots.get(index);
        if (source == null || !source.hasItem()) return ItemStack.EMPTY;

        ItemStack sourceStack = source.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < PLAYER_SLOTS) {
            // из инвентаря игрока -> в печку
            if (!moveItemStackTo(sourceStack, PLAYER_SLOTS, PLAYER_SLOTS + BLOCK_SLOTS, false)) return ItemStack.EMPTY;
        } else if (index < PLAYER_SLOTS + BLOCK_SLOTS) {
            // из печки -> в инвентарь игрока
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
        return stillValid(access, player, ModBlocks.ELECTRIC_FURNACE.get());
    }
}
