package dev.customcrosshair;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class CrosshairMod implements ClientModInitializer {
    public static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Edytor celownika", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "Custom Crosshair"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Wlacz/wylacz celownik", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "Custom Crosshair"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new EditorScreen());
            while (toggle.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
            }
        });
    }
}
