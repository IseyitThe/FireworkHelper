package me.seyit.fireworkhelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class Fireworkhelper implements ClientModInitializer {

    private static KeyMapping useFireworkKey;
    private static boolean openConfigScreen;

    @Override
    public void onInitializeClient() {
        FireworkConfig.load();

        useFireworkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fireworkhelper.use_firework",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyMapping.Category.MISC
        ));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("fireworkhelper").executes(context -> {
                    openConfigScreen = true;
                    return 1;
                }))
        );

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        if (openConfigScreen) {
            openConfigScreen = false;
            client.gui.setScreen(new FireworkConfigScreen(null));
            return;
        }

        if (FireworkUtils.nullCheck()) {
            return;
        }

        if (useFireworkKey.consumeClick()) {
            FireworkUtils.requestUseFirework();
        }
    }
}
