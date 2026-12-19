package com.aesmod.registry;

import java.util.function.Supplier;

import com.aesmod.AesMod;
import com.aesmod.energy.BatteryTier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AesMod.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aesmod"))
            .icon(() -> new ItemStack(ModItems.battery(BatteryTier.LARGE)))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.SOLAR_PANEL.get());
                output.accept(ModItems.BATTERY_STATION.get());
                output.accept(ModItems.ENERGY_LAMP.get());
                output.accept(ModItems.ELECTRIC_FURNACE.get());

                for (BatteryTier tier : BatteryTier.values()) {
                    Item battery = ModItems.battery(tier);
                    output.accept(new ItemStack(battery)); // пустая

                    ItemStack full = new ItemStack(battery); // полностью заряженная
                    full.set(ModDataComponents.ENERGY.get(), tier.capacity);
                    output.accept(full);
                }
            }).build());

    private ModCreativeTabs() {}
}
