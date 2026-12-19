package com.aesmod.energy;

import net.minecraft.util.Mth;
import net.neoforged.neoforge.energy.EnergyStorage;

/**
 * Буфер энергии для блоков. Умеет сообщать блоку "я изменился" (чтобы мир сохранил данные),
 * а также генерировать и тратить энергию изнутри (без ограничений на скорость приёма/отдачи).
 */
public class ModEnergyStorage extends EnergyStorage {
    private final Runnable onChanged;

    public ModEnergyStorage(int capacity, int maxReceive, int maxExtract, Runnable onChanged) {
        super(capacity, maxReceive, maxExtract, 0);
        this.onChanged = onChanged;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        int received = super.receiveEnergy(toReceive, simulate);
        if (received > 0 && !simulate) onChanged.run();
        return received;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        int extracted = super.extractEnergy(toExtract, simulate);
        if (extracted > 0 && !simulate) onChanged.run();
        return extracted;
    }

    /** Используется при загрузке из NBT. */
    public void setEnergy(int value) {
        this.energy = Mth.clamp(value, 0, this.capacity);
    }

    /** Выработать энергию внутри блока (например, солнечная панель). */
    public int generate(int amount) {
        int added = Math.min(amount, this.capacity - this.energy);
        if (added > 0) {
            this.energy += added;
            onChanged.run();
        }
        return added;
    }

    /** Потратить энергию внутри блока (лампа, печка). Возвращает false, если энергии не хватило. */
    public boolean consume(int amount) {
        if (this.energy < amount) return false;
        this.energy -= amount;
        onChanged.run();
        return true;
    }
}
