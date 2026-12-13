package com.example.coloroutline;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ColorOutlineClient implements ClientModInitializer {
	public static KeyBinding OPEN;

	@Override
	public void onInitializeClient() {
		Config.load();
		OPEN = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.coloroutline.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.coloroutline"));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (OPEN.wasPressed()) mc.setScreen(new ColorMenuScreen());
			Scanner.tick(mc);
		});
		UseBlockCallback.EVENT.register(Recent::onUse);
		WorldRenderEvents.AFTER_TRANSLUCENT.register(Renderer::render);
	}
}
