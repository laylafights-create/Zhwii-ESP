package myesp;

import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;

enum Target {
    CHEST("Rương", ChestBlock.class, 0xFFAA00, true),
    ENDER_CHEST("Rương Ender", EnderChestBlock.class, 0xAA00FF, true),
    PISTON("Piston", PistonBaseBlock.class, 0x55FF55, true),
    HOPPER("Phễu", HopperBlock.class, 0x55FFFF, true),
    BARREL("Thùng", BarrelBlock.class, 0xFFFF55, false),
    SHULKER("Hộp shulker", ShulkerBoxBlock.class, 0xFF55FF, false),
    FURNACE("Lò nung", AbstractFurnaceBlock.class, 0xAAAAAA, false),
    DISPENSER("Dispenser/Dropper", DispenserBlock.class, 0x5555FF, false),
    SPAWNER("Lồng quái", SpawnerBlock.class, 0xFF5555, false);

    final String label;
    final Class<? extends Block> type;
    final int defaultColor; // RGB
    final boolean defaultOn;

    Target(String label, Class<? extends Block> type, int defaultColor, boolean defaultOn) {
        this.label = label;
        this.type = type;
        this.defaultColor = defaultColor;
        this.defaultOn = defaultOn;
    }
}
