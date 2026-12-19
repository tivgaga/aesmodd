package com.aesmod.registry;

import java.util.EnumMap;
import java.util.Map;

import com.aesmod.AesMod;
import com.aesmod.energy.BatteryTier;
import com.aesmod.item.BatteryItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AesMod.MODID);

    // Предметы-блоки
    public static final DeferredItem<BlockItem> SOLAR_PANEL = ITEMS.registerSimpleBlockItem("solar_panel", ModBlocks.SOLAR_PANEL);
    public static final DeferredItem<BlockItem> ENERGY_LAMP = ITEMS.registerSimpleBlockItem("energy_lamp", ModBlocks.ENERGY_LAMP);
    public static final DeferredItem<BlockItem> ELECTRIC_FURNACE = ITEMS.registerSimpleBlockItem("electric_furnace", ModBlocks.ELECTRIC_FURNACE);
    public static final DeferredItem<BlockItem> BATTERY_STATION = ITEMS.registerSimpleBlockItem("battery_station", ModBlocks.BATTERY_STATION);

    // Батареи: по одной на каждый BatteryTier
    public static final Map<BatteryTier, DeferredItem<BatteryItem>> BATTERIES = new EnumMap<>(BatteryTier.class);

    static {
        for (BatteryTier tier : BatteryTier.values()) {
            BATTERIES.put(tier, ITEMS.register(tier.id, () -> new BatteryItem(new Item.Properties(), tier)));
        }
    }

    public static BatteryItem battery(BatteryTier tier) {
        return BATTERIES.get(tier).get();
    }

    private ModItems() {}
}
