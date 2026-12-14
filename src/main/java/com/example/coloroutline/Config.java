package com.example.coloroutline;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("coloroutline.properties");

	/** Показувати контури крізь стіни. */
	public static boolean xray = true;
	/** Камера від 3-ї особи проходить крізь блоки. */
	public static boolean camClip = false;
	public static float camDistance = 4.0f;

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			Properties p = new Properties();
			p.load(r);
			xray = Boolean.parseBoolean(p.getProperty("xray", "true"));
			camClip = Boolean.parseBoolean(p.getProperty("camClip", "false"));
			try { camDistance = Math.max(1f, Math.min(20f, Float.parseFloat(p.getProperty("camDistance", "4.0")))); } catch (NumberFormatException ignored) {}
			for (Category c : Category.values()) {
				c.enabled = Boolean.parseBoolean(p.getProperty(c.name() + ".enabled", String.valueOf(c.enabled)));
				try {
					int i = Integer.parseInt(p.getProperty(c.name() + ".color", String.valueOf(c.colorIndex)));
					if (i >= 0 && i < Palette.COLORS.length) c.colorIndex = i;
				} catch (NumberFormatException ignored) {}
			}
		} catch (IOException ignored) {}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("xray", String.valueOf(xray));
		p.setProperty("camClip", String.valueOf(camClip));
		p.setProperty("camDistance", String.valueOf(camDistance));
		for (Category c : Category.values()) {
			p.setProperty(c.name() + ".enabled", String.valueOf(c.enabled));
			p.setProperty(c.name() + ".color", String.valueOf(c.colorIndex));
		}
		try (Writer w = Files.newBufferedWriter(FILE)) {
			p.store(w, "Color Outline");
		} catch (IOException ignored) {}
	}

	private Config() {}
}
