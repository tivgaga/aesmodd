package com.aesmod.registry;

import java.util.function.Supplier;

import com.aesmod.AesMod;
import com.aesmod.menu.BatteryStationMenu;
import com.aesmod.menu.ElectricFurnaceMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AesMod.MODID);

    public static final Supplier<MenuType<ElectricFurnaceMenu>> ELECTRIC_FURNACE = MENUS.register("electric_furnace",
            () -> IMenuTypeExtension.create(ElectricFurnaceMenu::new));

    public static final Supplier<MenuType<BatteryStationMenu>> BATTERY_STATION = MENUS.register("battery_station",
            () -> IMenuTypeExtension.create(BatteryStationMenu::new));

    private ModMenus() {}
}
