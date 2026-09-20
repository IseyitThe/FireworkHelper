package me.seyit.fireworkhelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class Fireworkhelper implements ClientModInitializer {

    private static KeyMapping useFireworkKey;

    @Override
    public void onInitializeClient() {
        useFireworkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fireworkhelper.use_firework",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_R,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> onTick());
    }

    private void onTick() {
        if (FireworkUtils.nullCheck()) {
            return;
        }

        if (useFireworkKey.consumeClick()) {
            FireworkUtils.requestUseFirework();
        }
    }
}
