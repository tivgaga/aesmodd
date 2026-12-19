package com.aesmod.block.entity;

import com.aesmod.energy.EnergyUtil;
import com.aesmod.item.BatteryItem;
import com.aesmod.menu.BatteryStationMenu;
import com.aesmod.registry.ModBlockEntities;
import com.aesmod.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Зарядная станция. Сама энергию не хранит - она "прозрачно" работает с батареей в слоте:
 * всё, что приходит от панелей, идёт в батарею; а батарея при этом отдаёт энергию соседним потребителям.
 */
public class BatteryStationBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_BATTERY = 0;

    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof BatteryItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    /** Вид "энергохранилища", который видят соседние блоки: это батарея из слота. */
    private final IEnergyStorage energyView = new IEnergyStorage() {
        private IEnergyStorage battery() {
            ItemStack stack = items.getStackInSlot(SLOT_BATTERY);
            return stack.isEmpty() ? null : stack.getCapability(Capabilities.EnergyStorage.ITEM);
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            IEnergyStorage b = battery();
            if (b == null) return 0;
            int received = b.receiveEnergy(toReceive, simulate);
            if (received > 0 && !simulate) setChanged();
            return received;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            IEnergyStorage b = battery();
            if (b == null) return 0;
            int extracted = b.extractEnergy(toExtract, simulate);
            if (extracted > 0 && !simulate) setChanged();
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            IEnergyStorage b = battery();
            return b == null ? 0 : b.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            IEnergyStorage b = battery();
            return b == null ? 0 : b.getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return battery() != null;
        }

        @Override
        public boolean canReceive() {
            return battery() != null;
        }
    };

    public BatteryStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BATTERY_STATION.get(), pos, state);
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public IEnergyStorage getEnergyView() {
        return energyView;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BatteryStationBlockEntity be) {
        // Отдаём энергию из батареи соседям (лампам, печкам и т.д.)
        EnergyUtil.pushToNeighbors(level, pos, be.energyView);
    }

    public void dropContents() {
        if (level == null) return;
        SimpleContainer container = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            container.setItem(i, items.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, container);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(ModBlocks.BATTERY_STATION.get().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new BatteryStationMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("Inventory"));
    }
}
