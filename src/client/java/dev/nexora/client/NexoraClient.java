package dev.nexora.client;

import dev.nexora.client.hud.NexoraHud;
import dev.nexora.client.module.ModuleManager;
import dev.nexora.client.ui.ClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexoraClient implements ClientModInitializer {
    public static final String MOD_ID = "nexora";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nexora.open_gui",
                InputConstants.Type.KEYSYM,
                InputConstants.getKey("key.keyboard.right.shift").getValue(),
                "category.nexora"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                Minecraft.getInstance().gui.setScreen(new ClickGuiScreen());
            }
        });

        NexoraHud.register();
        LOGGER.info("NEXORA Client initialized");
    }
}
