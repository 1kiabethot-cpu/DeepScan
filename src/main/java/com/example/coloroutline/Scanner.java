package com.example.coloroutline;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Сканує завантажені чанки навколо гравця двічі на секунду. */
public final class Scanner {
	private static final int RANGE = 96;
	private static final int VERTICAL = 128;
	private static final int DARK_RADIUS = 14;
	private static final int MAX_FOUND = 6000;
	private static final int MAX_DARK = 800;
	/** Світло вважається ознакою бази, якщо небесне світло в цій точці не більше цього. */
	private static final int SKY_MAX = 8;

	public static volatile Map<BlockPos, Category> found = new HashMap<>();
	public static volatile List<BlockPos> dark = new ArrayList<>();
	private static int tick;

	public static boolean isLightSource(BlockState s) {
		return s.isOf(Blocks.TORCH) || s.isOf(Blocks.WALL_TORCH)
			|| s.isOf(Blocks.SOUL_TORCH) || s.isOf(Blocks.SOUL_WALL_TORCH)
			|| s.isOf(Blocks.REDSTONE_TORCH) || s.isOf(Blocks.REDSTONE_WALL_TORCH)
			|| s.isOf(Blocks.GLOWSTONE) || s.isOf(Blocks.SEA_LANTERN) || s.isOf(Blocks.SHROOMLIGHT)
			|| s.isOf(Blocks.OCHRE_FROGLIGHT) || s.isOf(Blocks.VERDANT_FROGLIGHT) || s.isOf(Blocks.PEARLESCENT_FROGLIGHT)
			|| s.isOf(Blocks.LANTERN) || s.isOf(Blocks.SOUL_LANTERN)
			|| s.isOf(Blocks.CAMPFIRE) || s.isOf(Blocks.SOUL_CAMPFIRE)
			|| s.isOf(Blocks.JACK_O_LANTERN) || s.isOf(Blocks.END_ROD) || s.isOf(Blocks.REDSTONE_LAMP);
	}

	public static boolean isBaseBlock(BlockState s) {
		return s.isOf(Blocks.CRAFTING_TABLE) || s.isOf(Blocks.SMITHING_TABLE)
			|| s.isOf(Blocks.GRINDSTONE) || s.isOf(Blocks.STONECUTTER) || s.isIn(BlockTags.ANVIL);
	}

	private static boolean interesting(BlockState s) {
		return (Category.LIGHT.enabled && isLightSource(s)) || (Category.BASE.enabled && isBaseBlock(s));
	}

	public static void tick(MinecraftClient mc) {
		ClientWorld w = mc.world;
		if (w == null || mc.player == null) {
			found = new HashMap<>();
			dark = new ArrayList<>();
			return;
		}
		if (++tick % 10 != 0) return;

		BlockPos pp = mc.player.getBlockPos();
		Map<BlockPos, Category> f = new HashMap<>();
		int pcx = pp.getX() >> 4, pcz = pp.getZ() >> 4;
		int cr = (RANGE >> 4) + 1;
		int count = 0;

		for (int cx = pcx - cr; cx <= pcx + cr; cx++) {
			for (int cz = pcz - cr; cz <= pcz + cr; cz++) {
				Chunk ch = w.getChunkManager().getChunk(cx, cz, ChunkStatus.FULL, false);
				if (!(ch instanceof WorldChunk wc)) continue;

				// 1) Контейнери, ліжка, зачарування, варильні стійки тощо
				for (BlockEntity be : wc.getBlockEntities().values()) {
					BlockPos p = be.getPos();
					if (Math.abs(p.getX() - pp.getX()) > RANGE || Math.abs(p.getZ() - pp.getZ()) > RANGE
						|| Math.abs(p.getY() - pp.getY()) > VERTICAL) continue;
					Category c = Category.of(be.getCachedState().getBlock());
					if (c != null && c.enabled) f.put(p, c);
				}

				// 2) Світло і верстаки: секції без потрібних блоків пропускаємо одразу
				if (!(Category.LIGHT.enabled || Category.BASE.enabled) || count >= MAX_FOUND) continue;
				ChunkSection[] secs = wc.getSectionArray();
				int bottom = wc.getBottomSectionCoord();
				for (int i = 0; i < secs.length; i++) {
					ChunkSection s = secs[i];
					if (s == null || s.isEmpty() || !s.hasAny(Scanner::interesting)) continue;
					int baseY = (bottom + i) << 4;
					if (Math.abs(baseY + 8 - pp.getY()) > VERTICAL) continue;
					for (int x = 0; x < 16; x++) {
						for (int y = 0; y < 16; y++) {
							for (int z = 0; z < 16; z++) {
								BlockState st = s.getBlockState(x, y, z);
								boolean light = Category.LIGHT.enabled && isLightSource(st);
								boolean base = !light && Category.BASE.enabled && isBaseBlock(st);
								if (!light && !base) continue;
								BlockPos p = new BlockPos((cx << 4) + x, baseY + y, (cz << 4) + z);
								if (Math.abs(p.getX() - pp.getX()) > RANGE || Math.abs(p.getZ() - pp.getZ()) > RANGE) continue;
								if (light && w.getLightLevel(LightType.SKY, p) > SKY_MAX) continue;
								f.put(p, light ? Category.LIGHT : Category.BASE);
								if (++count >= MAX_FOUND) break;
							}
						}
					}
				}
			}
		}
		found = f;
		dark = Category.DARK.enabled ? scanDark(w, pp) : new ArrayList<>();
	}

	private static List<BlockPos> scanDark(ClientWorld w, BlockPos c) {
		List<BlockPos> d = new ArrayList<>();
		BlockPos.Mutable m = new BlockPos.Mutable();
		BlockPos.Mutable below = new BlockPos.Mutable();
		for (int x = -DARK_RADIUS; x <= DARK_RADIUS; x++) {
			for (int z = -DARK_RADIUS; z <= DARK_RADIUS; z++) {
				for (int y = -10; y <= 10; y++) {
					if (d.size() >= MAX_DARK) return d;
					m.set(c.getX() + x, c.getY() + y, c.getZ() + z);
					if (!w.getBlockState(m).isAir()) continue;
					below.set(m.getX(), m.getY() - 1, m.getZ());
					BlockState floor = w.getBlockState(below);
					if (!floor.isSideSolidFullSquare(w, below, Direction.UP)) continue;
					if (w.getLightLevel(LightType.SKY, m) == 0 && w.getLightLevel(LightType.BLOCK, m) == 0) {
						d.add(m.toImmutable());
					}
				}
			}
		}
		return d;
	}

	private Scanner() {}
}
