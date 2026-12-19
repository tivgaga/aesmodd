package com.aesmod.block.entity;

import com.aesmod.energy.ModEnergyStorage;
import com.aesmod.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class EnergyLampBlockEntity extends BlockEntity {
    public static final int CAPACITY = 2_000;
    public static final int MAX_RECEIVE = 200;
    /** Расход FE в тик, пока лампа горит. */
    public static final int USE_PER_TICK = 10;

    private final ModEnergyStorage energy = new ModEnergyStorage(CAPACITY, MAX_RECEIVE, 0, this::setChanged);

    public EnergyLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_LAMP.get(), pos, state);
    }

    public ModEnergyStorage getEnergyStorage() {
        return energy;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnergyLampBlockEntity be) {
        boolean shouldBeLit = be.energy.consume(USE_PER_TICK);
        if (shouldBeLit != state.getValue(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, shouldBeLit), 3);
        }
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
