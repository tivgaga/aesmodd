package com.aesmod.block.entity;

import com.aesmod.energy.ModEnergyStorage;
import com.aesmod.menu.ElectricFurnaceMenu;
import com.aesmod.registry.ModBlockEntities;
import com.aesmod.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ElectricFurnaceBlockEntity extends BlockEntity implements MenuProvider {
    public static final int CAPACITY = 20_000;      // ёмкость буфера (влезает в short - важно для GUI)
    public static final int MAX_RECEIVE = 400;      // сколько FE/тик принимает
    public static final int USE_PER_TICK = 40;      // расход FE/тик во время плавки
    public static final int TOTAL_TIME = 100;       // тиков на один предмет (в ванильной печи - 200)

    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == SLOT_INPUT; // в выходной слот вручную/воронкой ничего не положишь
        }
    };

    private final ModEnergyStorage energy = new ModEnergyStorage(CAPACITY, MAX_RECEIVE, 0, this::setChanged);
    private int progress = 0;

    // Данные, которые сервер синхронизирует с GUI клиента
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> TOTAL_TIME;
                case 2 -> energy.getEnergyStored();
                case 3 -> CAPACITY;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) progress = value;
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public ElectricFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_FURNACE.get(), pos, state);
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public ModEnergyStorage getEnergyStorage() {
        return energy;
    }

    public ContainerData getData() {
        return data;
    }

    // ----- Логика плавки -----
    public static void serverTick(Level level, BlockPos pos, BlockState state, ElectricFurnaceBlockEntity be) {
        boolean wasLit = state.getValue(BlockStateProperties.LIT);
        boolean lit = false;

        ItemStack input = be.items.getStackInSlot(SLOT_INPUT);
        ItemStack result = be.getResult(level, input);

        if (!result.isEmpty() && be.canOutput(result)) {
            if (be.energy.consume(USE_PER_TICK)) {
                lit = true;
                be.progress++;
                if (be.progress >= TOTAL_TIME) {
                    be.progress = 0;
                    be.smelt(result);
                }
                be.setChanged();
            }
        } else if (be.progress != 0) {
            be.progress = 0;
            be.setChanged();
        }

        if (lit != wasLit) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, lit), 3);
        }
    }

    private ItemStack getResult(Level level, ItemStack input) {
        if (input.isEmpty()) return ItemStack.EMPTY;
        return level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level)
                .map(holder -> holder.value().getResultItem(level.registryAccess()).copy())
                .orElse(ItemStack.EMPTY);
    }

    private boolean canOutput(ItemStack result) {
        ItemStack out = items.getStackInSlot(SLOT_OUTPUT);
        if (out.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    private void smelt(ItemStack result) {
        ItemStack out = items.getStackInSlot(SLOT_OUTPUT);
        if (out.isEmpty()) {
            items.setStackInSlot(SLOT_OUTPUT, result.copy());
        } else {
            ItemStack bigger = out.copy();
            bigger.grow(result.getCount());
            items.setStackInSlot(SLOT_OUTPUT, bigger);
        }
        items.extractItem(SLOT_INPUT, 1, false);
    }

    public void dropContents() {
        if (level == null) return;
        SimpleContainer container = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            container.setItem(i, items.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, container);
    }

    // ----- GUI -----
    @Override
    public Component getDisplayName() {
        return Component.translatable(ModBlocks.ELECTRIC_FURNACE.get().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ElectricFurnaceMenu(containerId, inventory, this);
    }

    // ----- Сохранение -----
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", items.serializeNBT(registries));
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("Inventory"));
        energy.setEnergy(tag.getInt("Energy"));
        progress = tag.getInt("Progress");
    }
}
