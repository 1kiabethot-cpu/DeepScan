package com.example.coloroutline;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ColorMenuScreen extends Screen {
	private static final int W = 300, ROW = 18, SW = 22, GAP = 4;
	private int selected = 0;
	private int left, top;

	public ColorMenuScreen() {
		super(Text.literal("Color Outline"));
	}

	private int panelHeight() {
		return 96 + Category.values().length * ROW + SW;
	}

	@Override
	protected void init() {
		left = (width - W) / 2;
		top = Math.max(4, (height - panelHeight()) / 2);
	}

	private int paletteY() {
		return top + 24 + Category.values().length * ROW + 18;
	}

	private int xrayY() { return paletteY() + SW + 6; }
	private int camY() { return xrayY() + 18; }

	@Override
	public void render(DrawContext g, int mx, int my, float delta) {
		super.render(g, mx, my, delta);
		g.fill(left, top, left + W, top + panelHeight(), 0xE0101018);
		g.drawBorder(left, top, W, panelHeight(), 0xFF5A5A6E);
		g.drawText(textRenderer, "Color Outline — меню кольорів", left + 8, top + 8, 0xFFFFFFFF, true);

		Category[] cats = Category.values();
		for (int i = 0; i < cats.length; i++) {
			Category c = cats[i];
			int y = top + 24 + i * ROW;
			if (i == selected) g.fill(left + 4, y, left + W - 4, y + ROW - 2, 0x66FFFFFF);
			g.drawBorder(left + 8, y + 2, 12, 12, 0xFFAAAAAA);
			if (c.enabled) g.fill(left + 10, y + 4, left + 18, y + 12, 0xFF34C759);
			g.drawText(textRenderer, c.label, left + 28, y + 5, 0xFFFFFFFF, false);
			g.fill(left + W - 28, y + 2, left + W - 10, y + 14, c.color());
			g.drawBorder(left + W - 28, y + 2, 18, 12, 0xFF000000);
		}

		int py = paletteY();
		g.drawText(textRenderer, "Колір для: " + cats[selected].label, left + 8, py - 12, 0xFFCCCCCC, false);
		for (int i = 0; i < Palette.COLORS.length; i++) {
			int x = left + 8 + i * (SW + GAP);
			g.fill(x, py, x + SW, py + SW, Palette.COLORS[i]);
			g.drawBorder(x, py, SW, SW, cats[selected].colorIndex == i ? 0xFFFFFFFF : 0xFF000000);
		}

		int xy = xrayY();
		g.fill(left + 8, xy, left + W - 8, xy + 14, 0x44FFFFFF);
		g.drawText(textRenderer, "Контури крізь стіни: " + (Config.xray ? "УВІМК." : "ВИМК."), left + 12, xy + 3, Config.xray ? 0xFF34C759 : 0xFFFF6B6B, false);

		int cy = camY();
		g.fill(left + 8, cy, left + W - 8, cy + 14, 0x44FFFFFF);
		g.drawText(textRenderer, "Камера крізь блоки: " + (Config.camClip ? "УВІМК." : "ВИМК.") + "  (" + (int) Config.camDistance + ")",
			left + 12, cy + 3, Config.camClip ? 0xFF34C759 : 0xFFFF6B6B, false);
		g.fill(left + W - 50, cy + 1, left + W - 30, cy + 13, 0xFF444455);
		g.fill(left + W - 26, cy + 1, left + W - 10, cy + 13, 0xFF444455);
		g.drawText(textRenderer, "-", left + W - 42, cy + 3, 0xFFFFFFFF, false);
		g.drawText(textRenderer, "+", left + W - 20, cy + 3, 0xFFFFFFFF, false);

		g.drawText(textRenderer, "Галочка — вкл/викл, рядок — вибрати, K — закрити", left + 8, cy + 20, 0xFF888888, false);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		Category[] cats = Category.values();
		for (int i = 0; i < cats.length; i++) {
			int y = top + 24 + i * ROW;
			if (my >= y && my < y + ROW - 2 && mx >= left + 4 && mx < left + W - 4) {
				selected = i;
				if (mx < left + 24) cats[i].enabled = !cats[i].enabled;
				return true;
			}
		}
		int py = paletteY();
		int xy = xrayY();
		int cy = camY();
		if (my >= xy && my < xy + 14 && mx >= left + 8 && mx < left + W - 8) {
			Config.xray = !Config.xray;
			return true;
		}
		if (my >= cy && my < cy + 14 && mx >= left + 8 && mx < left + W - 8) {
			if (mx >= left + W - 50 && mx < left + W - 30) {
				Config.camDistance = Math.max(1f, Config.camDistance - 1f);
			} else if (mx >= left + W - 26 && mx < left + W - 10) {
				Config.camDistance = Math.min(20f, Config.camDistance + 1f);
			} else {
				Config.camClip = !Config.camClip;
			}
			return true;
		}
		if (my >= py && my < py + SW) {
			for (int i = 0; i < Palette.COLORS.length; i++) {
				int x = left + 8 + i * (SW + GAP);
				if (mx >= x && mx < x + SW) {
					cats[selected].colorIndex = i;
					return true;
				}
			}
		}
		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (ColorOutlineClient.OPEN.matchesKey(key, scan)) {
			close();
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
