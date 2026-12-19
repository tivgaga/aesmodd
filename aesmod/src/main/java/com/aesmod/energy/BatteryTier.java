package com.aesmod.energy;

/**
 * Все виды батарей. Чтобы поменять ёмкость или скорость зарядки - правь цифры здесь.
 * Единицы: FE (Forge Energy). maxTransfer - сколько FE батарея принимает/отдаёт за один тик.
 */
public enum BatteryTier {
    SMALL("battery_small", 50_000, 500),
    MEDIUM("battery_medium", 500_000, 5_000),
    LARGE("battery_large", 3_000_000, 30_000),
    // ВНИМАНИЕ: ты написал 2 000 000, но это меньше "большой". Поставил 20 000 000 - поменяй, если нужно другое число.
    HUGE("battery_huge", 20_000_000, 200_000);

    public final String id;
    public final int capacity;
    public final int maxTransfer;

    BatteryTier(String id, int capacity, int maxTransfer) {
        this.id = id;
        this.capacity = capacity;
        this.maxTransfer = maxTransfer;
    }
}
