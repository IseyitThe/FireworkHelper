package me.seyit.fireworkhelper;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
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
            if (FireworkConfig.get().useOnInventory) {
                useFromInventory();
            }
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

    // No rocket on the hotbar: swap one into the held slot, fire it, swap back.
    private static void useFromInventory() {
        // Only safe while no screen or container is open.
        if (MC.gui.screen() != null || MC.player.containerMenu != MC.player.inventoryMenu) {
            return;
        }

        // Main inventory: indexes 9-35 match the inventory menu slot numbers.
        for (int i = 9; i < 36; i++) {
            if (MC.player.getInventory().getItem(i).is(Items.FIREWORK_ROCKET)) {
                int held = MC.player.getInventory().getSelectedSlot();
                swap(i, held);
                MC.gameMode.useItem(MC.player, InteractionHand.MAIN_HAND);
                swap(i, held);
                return;
            }
        }
    }

    private static void swap(int menuSlot, int hotbarSlot) {
        MC.gameMode.handleContainerInput(MC.player.inventoryMenu.containerId, menuSlot, hotbarSlot,
                ContainerInput.SWAP, MC.player);
    }

    public static boolean nullCheck() {
        return Minecraft.getInstance().level == null || Minecraft.getInstance().player == null;
    }
}
