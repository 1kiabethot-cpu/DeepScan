package com.example.coloroutline;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;

import java.util.OptionalDouble;

/** Шар для ліній без перевірки глибини, тобто видно крізь стіни. */
public final class OverlayLayers extends RenderPhase {
	private OverlayLayers() {
		super("coloroutline", () -> {}, () -> {});
	}

	public static final RenderLayer LINES_NO_DEPTH = RenderLayer.of(
		"coloroutline_lines_no_depth",
		VertexFormats.LINES,
		VertexFormat.DrawMode.LINES,
		1536,
		false,
		false,
		RenderLayer.MultiPhaseParameters.builder()
			.program(LINES_PROGRAM)
			.lineWidth(new RenderPhase.LineWidth(OptionalDouble.of(2.0)))
			.transparency(TRANSLUCENT_TRANSPARENCY)
			.writeMaskState(COLOR_MASK)
			.cull(DISABLE_CULLING)
			.depthTest(ALWAYS_DEPTH_TEST)
			.build(false)
	);
}
