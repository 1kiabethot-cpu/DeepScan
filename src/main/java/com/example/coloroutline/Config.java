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

	public static boolean xray = true;

	public static void load() {
		if (!Files.exists(FILE)) return;
		try (Reader r = Files.newBufferedReader(FILE)) {
			Properties p = new Properties();
			p.load(r);
			xray = Boolean.parseBoolean(p.getProperty("xray", "true"));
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
