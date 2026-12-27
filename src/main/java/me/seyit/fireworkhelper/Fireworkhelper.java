package me.seyit.fireworkhelper;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Fireworkhelper implements ModInitializer {

    private static KeyBinding useFireworkKey;
    private static boolean openConfigScreen;

    @Override
    public void onInitialize() {
        FireworkConfig.load();

        useFireworkKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fireworkhelper.use_firework",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.fireworkhelper.keys"
        ));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("fireworkhelper").executes(context -> {
                    openConfigScreen = true;
                    return 1;
                }))
        );

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (openConfigScreen) {
            openConfigScreen = false;
            client.setScreen(new FireworkConfigScreen(null));
            return;
        }

        if (FireworkUtils.nullCheck()) return;

        if (useFireworkKey.wasPressed()) {
            FireworkUtils.requestUseFirework();
        }
    }
}
