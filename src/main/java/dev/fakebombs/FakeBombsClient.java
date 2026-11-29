package dev.fakebombs;

import com.mojang.blaze3d.platform.InputConstants;
import dev.fakebombs.client.FakeBombsScreen;
import dev.fakebombs.client.FakeBombsState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;\nimport net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class FakeBombsClient implements ClientModInitializer {
    public static final String MOD_ID = "fakebombs";
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.fakebombs.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.fakebombs"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new FakeBombsScreen());
                } else if (client.screen instanceof FakeBombsScreen) {
                    client.setScreen(null);
                }
            }
            FakeBombsState.tick();
        });
    }

    public static Minecraft mc() {
        return Minecraft.getInstance();
    }

    public static Component text(String value) {
        return Component.literal(value);
    }
}
