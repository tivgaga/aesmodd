package com.aesmod.registry;

import com.aesmod.energy.BatteryTier;
import com.aesmod.energy.ItemEnergyStorage;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * "Capability" - это способ сказать игре (и другим модам): "этот блок/предмет умеет хранить энергию / предметы".
 */
public final class ModCapabilities {
    private ModCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        // Батареи-предметы
        for (BatteryTier tier : BatteryTier.values()) {
            event.registerItem(Capabilities.EnergyStorage.ITEM,
                    (stack, context) -> new ItemEnergyStorage(stack, tier),
                    ModItems.battery(tier));
        }

        // Блоки с энергией
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.SOLAR_PANEL.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.ENERGY_LAMP.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.ELECTRIC_FURNACE.get(),
                (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.BATTERY_STATION.get(),
                (be, side) -> be.getEnergyView());

        // Инвентари (чтобы воронки могли класть/доставать предметы)
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ELECTRIC_FURNACE.get(),
                (be, side) -> be.getItems());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.BATTERY_STATION.get(),
                (be, side) -> be.getItems());
    }
}
