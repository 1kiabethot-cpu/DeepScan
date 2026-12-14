package com.example.coloroutline;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Запам'ятовує блоки, які ТИ нещодавно поставив або відкрив. */
public final class Recent {
	public static final long LIFETIME_TICKS = 20L * 60 * 5; // 5 хвилин
	public static final Map<BlockPos, Long> entries = new ConcurrentHashMap<>();

	public static ActionResult onUse(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
		if (!world.isClient) return ActionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		BlockState state = world.getBlockState(pos);
		BlockEntity be = world.getBlockEntity(pos);
		boolean container = be instanceof LockableContainerBlockEntity
			|| be instanceof EnderChestBlockEntity || state.isOf(Blocks.ENDER_CHEST);

		if (container && !player.isSneaking()) {
			entries.put(pos.toImmutable(), world.getTime());
		} else if (player.getStackInHand(hand).getItem() instanceof BlockItem) {
			entries.put(pos.offset(hit.getSide()).toImmutable(), world.getTime());
		}
		return ActionResult.PASS;
	}

	public static void prune(long now) {
		entries.entrySet().removeIf(e -> now - e.getValue() > LIFETIME_TICKS);
	}

	private Recent() {}
}
