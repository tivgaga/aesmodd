package com.aesmod.registry;

import java.util.function.Supplier;

import com.aesmod.AesMod;
import com.aesmod.block.entity.BatteryStationBlockEntity;
import com.aesmod.block.entity.ElectricFurnaceBlockEntity;
import com.aesmod.block.entity.EnergyLampBlockEntity;
import com.aesmod.block.entity.SolarPanelBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AesMod.MODID);

    public static final Supplier<BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL = BLOCK_ENTITIES.register("solar_panel",
            () -> BlockEntityType.Builder.of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL.get()).build(null));

    public static final Supplier<BlockEntityType<EnergyLampBlockEntity>> ENERGY_LAMP = BLOCK_ENTITIES.register("energy_lamp",
            () -> BlockEntityType.Builder.of(EnergyLampBlockEntity::new, ModBlocks.ENERGY_LAMP.get()).build(null));

    public static final Supplier<BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE = BLOCK_ENTITIES.register("electric_furnace",
            () -> BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new, ModBlocks.ELECTRIC_FURNACE.get()).build(null));

    public static final Supplier<BlockEntityType<BatteryStationBlockEntity>> BATTERY_STATION = BLOCK_ENTITIES.register("battery_station",
            () -> BlockEntityType.Builder.of(BatteryStationBlockEntity::new, ModBlocks.BATTERY_STATION.get()).build(null));

    private ModBlockEntities() {}
}
