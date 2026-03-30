package me.seyit.fireworkhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FireworkUtils {
    private static final Minecraft MC = Minecraft.getInstance();
    private static int previousSlot = -1;

    private FireworkUtils() {
    }

    public static void requestUseFirework() {
        if (nullCheck() || !MC.player.isFallFlying()) {
            return;
        }

        previousSlot = MC.player.getInventory().getSelectedSlot();

        if (!selectFirework()) {
            previousSlot = -1;
            return;
        }

        MC.gameMode.useItem(MC.player, InteractionHand.MAIN_HAND);

        MC.execute(() -> {
            if (previousSlot != -1 && MC.player != null) {
                MC.player.getInventory().setSelectedSlot(previousSlot);
                previousSlot = -1;
            }
        });
    }

    private static boolean selectFirework() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = MC.player.getInventory().getItem(i);
            if (stack.is(Items.FIREWORK_ROCKET)) {
                MC.player.getInventory().setSelectedSlot(i);
                return true;
            }
        }

        return false;
    }

    public static boolean nullCheck() {
        return Minecraft.getInstance().level == null || Minecraft.getInstance().player == null;
    }
}
