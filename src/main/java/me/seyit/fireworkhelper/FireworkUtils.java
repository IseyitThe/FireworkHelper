package me.seyit.fireworkhelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class FireworkUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static int prevSlot = -1;

    public static void requestUseFirework() {
        if (nullCheck()) return;

        if (!mc.player.isGliding()) {
            return;
        }

        prevSlot = mc.player.getInventory().getSelectedSlot();

        if (!selectFirework()) {
            return;
        }

        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

        mc.execute(() -> {
            if (prevSlot != -1) {
                mc.player.getInventory().setSelectedSlot(prevSlot);
                prevSlot = -1;
            }
        });
    }

    private static boolean selectFirework() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.FIREWORK_ROCKET) {
                mc.player.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    public static boolean nullCheck() {
        return MinecraftClient.getInstance().world == null || MinecraftClient.getInstance().player == null;
    }
} 