package com.aesmod.item;

import java.util.List;

import com.aesmod.energy.BatteryTier;
import com.aesmod.energy.EnergyUtil;
import com.aesmod.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class BatteryItem extends Item {
    private final BatteryTier tier;

    public BatteryItem(Properties properties, BatteryTier tier) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public BatteryTier getTier() {
        return tier;
    }

    public int getCapacity() {
        return tier.capacity;
    }

    public static int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ENERGY.get(), 0);
    }

    // Полоска заряда под иконкой (как прочность у инструментов)
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getEnergy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / (float) tier.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x00C8FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aesmod.charge",
                EnergyUtil.format(getEnergy(stack)), EnergyUtil.format(tier.capacity)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.aesmod.transfer",
                EnergyUtil.format(tier.maxTransfer)).withStyle(ChatFormatting.GRAY));
    }
}
