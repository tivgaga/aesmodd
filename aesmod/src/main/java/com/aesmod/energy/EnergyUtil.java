package com.aesmod.energy;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class EnergyUtil {
    private EnergyUtil() {}

    /** 3000000 -> "3,000,000" (без пробелов-неразрывных, чтобы шрифт Minecraft не ломался). */
    public static String format(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    /**
     * Отдаёт энергию из source во все соседние блоки, которые умеют её принимать.
     * Это и есть "провода": блоки просто должны стоять рядом.
     */
    public static void pushToNeighbors(Level level, BlockPos pos, IEnergyStorage source) {
        int budget = source.extractEnergy(Integer.MAX_VALUE, true);
        if (budget <= 0) return;

        for (Direction dir : Direction.values()) {
            if (budget <= 0) return;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(dir), dir.getOpposite());
            if (target == null || !target.canReceive()) continue;

            int accepted = target.receiveEnergy(budget, false);
            if (accepted > 0) {
                source.extractEnergy(accepted, false);
                budget -= accepted;
            }
        }
    }
}
