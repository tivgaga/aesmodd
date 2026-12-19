package com.aesmod;

import com.aesmod.registry.ModBlockEntities;
import com.aesmod.registry.ModBlocks;
import com.aesmod.registry.ModCapabilities;
import com.aesmod.registry.ModCreativeTabs;
import com.aesmod.registry.ModDataComponents;
import com.aesmod.registry.ModItems;
import com.aesmod.registry.ModMenus;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Главный класс мода. Здесь мы просто подключаем все регистры к шине событий.
 */
@Mod(AesMod.MODID)
public class AesMod {
    public static final String MODID = "aesmod";

    public AesMod(IEventBus modEventBus) {
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        // Говорим игре, какие блоки и предметы умеют хранить энергию
        modEventBus.addListener(ModCapabilities::register);
    }
}
