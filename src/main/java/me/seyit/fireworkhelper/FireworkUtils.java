package me.seyit.fireworkhelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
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
            prevSlot = -1;
            if (FireworkConfig.get().useOnInventory) {
                useFromInventory();
            }
            return;
        }

        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

        mc.execute(() -> {
            if (prevSlot != -1 && mc.player != null) {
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

    private static void useFromInventory() {
        if (mc.currentScreen != null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return;
        }

        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.FIREWORK_ROCKET) {
                int held = mc.player.getInventory().getSelectedSlot();
                swap(i, held);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                swap(i, held);
                return;
            }
        }
    }

    private static void swap(int menuSlot, int hotbarSlot) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, menuSlot, hotbarSlot,
                SlotActionType.SWAP, mc.player);
    }

    public static boolean nullCheck() {
        return MinecraftClient.getInstance().world == null || MinecraftClient.getInstance().player == null;
    }
}
