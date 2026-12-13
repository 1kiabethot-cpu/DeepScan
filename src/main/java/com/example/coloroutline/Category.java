package com.example.coloroutline;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;

import java.util.HashMap;
import java.util.Map;

public enum Category {
	CHEST("Сундуки", 0, true),
	SHULKER("Шалкери", 7, true),
	BARREL("Бочки", 2, true),
	ENDER_CHEST("Ендер-скриня", 6, true),
	FURNACE("Печі", 1, true),
	SPAWNER("Спавнери", 5, true),
	DISPENSER("Роздавачі", 4, true),
	HOPPER("Воронки", 8, true),
	LIGHT("Світло під землею (факели, світлокамінь)", 2, true),
	RECENT("Недавні дії (мої)", 3, true),
	DARK("Темні місця (спавн мобів)", 1, false);

	public final String label;
	public boolean enabled;
	public int colorIndex;

	Category(String label, int colorIndex, boolean enabled) {
		this.label = label;
		this.colorIndex = colorIndex;
		this.enabled = enabled;
	}

	public int color() {
		return Palette.COLORS[colorIndex];
	}

	private static final Map<Block, Category> BLOCKS = new HashMap<>();
	static {
		BLOCKS.put(Blocks.CHEST, CHEST);
		BLOCKS.put(Blocks.TRAPPED_CHEST, CHEST);
		BLOCKS.put(Blocks.FURNACE, FURNACE);
		BLOCKS.put(Blocks.BLAST_FURNACE, FURNACE);
		BLOCKS.put(Blocks.SMOKER, FURNACE);
		BLOCKS.put(Blocks.ENDER_CHEST, ENDER_CHEST);
		BLOCKS.put(Blocks.SPAWNER, SPAWNER);
		BLOCKS.put(Blocks.BARREL, BARREL);
		BLOCKS.put(Blocks.DISPENSER, DISPENSER);
		BLOCKS.put(Blocks.DROPPER, DISPENSER);
		BLOCKS.put(Blocks.HOPPER, HOPPER);
	}

	public static Category of(Block block) {
		if (block instanceof ShulkerBoxBlock) return SHULKER;
		return BLOCKS.get(block);
	}
}
