package dev.legacy;

import dev.legacy.core.ModuleManager;
import dev.legacy.core.ConfigManager;
import dev.legacy.gui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class LegacyClient implements ClientModInitializer {
    public static final Minecraft MC = Minecraft.getInstance();
    public static final ModuleManager MODULES = new ModuleManager();
    public static final ConfigManager CONFIG = new ConfigManager();
    private static KeyMapping gui, panic, bot;
    @Override public void onInitializeClient() {
        MODULES.registerDefaults();
        CONFIG.load();
        gui = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.legacy.gui", GLFW.GLFW_KEY_RIGHT_SHIFT, "category.legacy"));
        panic = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.legacy.panic", GLFW.GLFW_KEY_P, "category.legacy"));
        bot = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.legacy.pvpbot", GLFW.GLFW_KEY_R, "category.legacy"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(gui.consumeClick()) client.setScreen(new ClickGuiScreen());
            while(panic.consumeClick()) MODULES.disableAll();
            while(bot.consumeClick()) MODULES.toggle("PvPBot");
            MODULES.tick();
        });
    }
}
