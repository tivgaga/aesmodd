package com.aesmod.energy;

import com.aesmod.item.BatteryItem;
import com.aesmod.registry.ModDataComponents;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Энергия внутри предмета-батареи. Заряд хранится в компоненте предмета "aesmod:energy".
 */
public class ItemEnergyStorage implements IEnergyStorage {
    private final ItemStack stack;
    private final BatteryTier tier;

    public ItemEnergyStorage(ItemStack stack, BatteryTier tier) {
        this.stack = stack;
        this.tier = tier;
    }

    private int get() {
        return Math.min(BatteryItem.getEnergy(stack), tier.capacity);
    }

    private void set(int value) {
        if (value <= 0) {
            // пустая батарея = предмет без компонента (чтобы совпадала со свежесделанной)
            stack.remove(ModDataComponents.ENERGY.get());
        } else {
            stack.set(ModDataComponents.ENERGY.get(), value);
        }
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (toReceive <= 0) return 0;
        int energy = get();
        int received = Math.min(tier.capacity - energy, Math.min(tier.maxTransfer, toReceive));
        if (received > 0 && !simulate) set(energy + received);
        return Math.max(received, 0);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        if (toExtract <= 0) return 0;
        int energy = get();
        int extracted = Math.min(energy, Math.min(tier.maxTransfer, toExtract));
        if (extracted > 0 && !simulate) set(energy - extracted);
        return Math.max(extracted, 0);
    }

    @Override
    public int getEnergyStored() {
        return get();
    }

    @Override
    public int getMaxEnergyStored() {
        return tier.capacity;
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
