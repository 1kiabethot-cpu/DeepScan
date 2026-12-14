package com.example.coloroutline;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.util.Map;

public final class Renderer {
	private static final float EPS = 0.002f;

	public static void render(WorldRenderContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ClientWorld w = mc.world;
		if (w == null || ctx.consumers() == null || ctx.matrixStack() == null) return;

		MatrixStack m = ctx.matrixStack();
		Vec3d cam = ctx.camera().getPos();
		m.push();
		m.translate(-cam.x, -cam.y, -cam.z);
		MatrixStack.Entry e = m.peek();
		RenderLayer layer = Config.xray ? OverlayLayers.LINES_NO_DEPTH : RenderLayer.getLines();
		VertexConsumer vc = ctx.consumers().getBuffer(layer);

		for (Map.Entry<BlockPos, Category> en : Scanner.found.entrySet()) {
			if (en.getValue().enabled) drawShape(w, e, vc, en.getKey(), en.getValue().color());
		}

		if (Category.RECENT.enabled) {
			Recent.prune(w.getTime());
			for (BlockPos p : Recent.entries.keySet()) {
				drawShape(w, e, vc, p, Category.RECENT.color());
			}
		}

		if (Category.DARK.enabled) {
			int col = Category.DARK.color();
			for (BlockPos p : Scanner.dark) {
				drawDarkMark(e, vc, p, col);
			}
		}
		m.pop();
		if (ctx.consumers() instanceof VertexConsumerProvider.Immediate imm) imm.draw(layer);
	}

	private static void drawShape(ClientWorld w, MatrixStack.Entry e, VertexConsumer vc, BlockPos pos, int color) {
		BlockState s = w.getBlockState(pos);
		if (s.isAir()) return;
		VoxelShape shape = s.getOutlineShape(w, pos);
		if (shape.isEmpty()) return;
		float px = pos.getX(), py = pos.getY(), pz = pos.getZ();
		shape.forEachBox((x1, y1, z1, x2, y2, z2) -> box(e, vc,
			(float) (px + x1) - EPS, (float) (py + y1) - EPS, (float) (pz + z1) - EPS,
			(float) (px + x2) + EPS, (float) (py + y2) + EPS, (float) (pz + z2) + EPS, color));
	}

	/** Хрестик на підлозі там, де можуть спавнитися вороги. */
	private static void drawDarkMark(MatrixStack.Entry e, VertexConsumer vc, BlockPos p, int color) {
		float x = p.getX(), y = p.getY() + 0.02f, z = p.getZ();
		float a = 0.1f, b = 0.9f;
		line(e, vc, x + a, y, z + a, x + b, y, z + b, color);
		line(e, vc, x + a, y, z + b, x + b, y, z + a, color);
	}

	private static void box(MatrixStack.Entry e, VertexConsumer vc,
							float x1, float y1, float z1, float x2, float y2, float z2, int c) {
		line(e, vc, x1, y1, z1, x2, y1, z1, c); line(e, vc, x2, y1, z1, x2, y1, z2, c);
		line(e, vc, x2, y1, z2, x1, y1, z2, c); line(e, vc, x1, y1, z2, x1, y1, z1, c);
		line(e, vc, x1, y2, z1, x2, y2, z1, c); line(e, vc, x2, y2, z1, x2, y2, z2, c);
		line(e, vc, x2, y2, z2, x1, y2, z2, c); line(e, vc, x1, y2, z2, x1, y2, z1, c);
		line(e, vc, x1, y1, z1, x1, y2, z1, c); line(e, vc, x2, y1, z1, x2, y2, z1, c);
		line(e, vc, x2, y1, z2, x2, y2, z2, c); line(e, vc, x1, y1, z2, x1, y2, z2, c);
	}

	private static void line(MatrixStack.Entry e, VertexConsumer vc,
							 float ax, float ay, float az, float bx, float by, float bz, int c) {
		float dx = bx - ax, dy = by - ay, dz = bz - az;
		float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (len == 0) return;
		dx /= len; dy /= len; dz /= len;
		vc.vertex(e, ax, ay, az).color(c).normal(e, dx, dy, dz);
		vc.vertex(e, bx, by, bz).color(c).normal(e, dx, dy, dz);
	}

	private Renderer() {}
}
