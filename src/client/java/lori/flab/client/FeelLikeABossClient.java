package lori.flab.client;

import com.mojang.blaze3d.platform.InputConstants;
import lori.flab.client.gui.FlabScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class FeelLikeABossClient implements ClientModInitializer {

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category categoriaFlab = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("flab", "general")
        );

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.flab.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            categoriaFlab
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new FlabScreen());
                }
            }
        });
    }
}