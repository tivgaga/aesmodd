package com.aesmod.block.entity;

import com.aesmod.energy.EnergyUtil;
import com.aesmod.energy.ModEnergyStorage;
import com.aesmod.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SolarPanelBlockEntity extends BlockEntity {
    /** FE в тик при ясном дне. */
    public static final int GENERATION = 30;
    public static final int CAPACITY = 5_000;
    /** Максимум FE в тик, который панель отдаёт соседям. */
    public static final int MAX_OUTPUT = 500;

    // maxReceive = 0 -> панель сама не принимает энергию, только отдаёт
    private final ModEnergyStorage energy = new ModEnergyStorage(CAPACITY, 0, MAX_OUTPUT, this::setChanged);

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state);
    }

    public ModEnergyStorage getEnergyStorage() {
        return energy;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SolarPanelBlockEntity be) {
        // Днём и если над панелью открытое небо. В дождь вырабатывает в 3 раза меньше.
        if (level.canSeeSky(pos.above()) && level.isDay()) {
            be.energy.generate(level.isRaining() ? GENERATION / 3 : GENERATION);
        }
        EnergyUtil.pushToNeighbors(level, pos, be.energy);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergy(tag.getInt("Energy"));
    }
}
