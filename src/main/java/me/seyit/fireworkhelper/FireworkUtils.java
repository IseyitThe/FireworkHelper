package me.seyit.fireworkhelper;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

import java.lang.reflect.Field;

public class FireworkUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static int prevSlot = -1;
    private static Field selectedSlotField;

    public static void requestUseFirework() {
        if (nullCheck()) return;

        if (!mc.player.isFallFlying()) {
            return;
        }

        PlayerInventory inventory = mc.player.getInventory();
        prevSlot = getSelectedSlot(inventory);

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
                setSelectedSlot(mc.player.getInventory(), prevSlot);
                prevSlot = -1;
            }
        });
    }

    private static boolean selectFirework() {
        PlayerInventory inventory = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.getItem() == Items.FIREWORK_ROCKET) {
                setSelectedSlot(inventory, i);
                return true;
            }
        }
        return false;
    }

    private static void useFromInventory() {
        if (mc.currentScreen != null || mc.player.currentScreenHandler != mc.player.playerScreenHandler) {
            return;
        }

        PlayerInventory inventory = mc.player.getInventory();
        for (int i = 9; i < 36; i++) {
            if (inventory.getStack(i).getItem() == Items.FIREWORK_ROCKET) {
                int held = getSelectedSlot(inventory);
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

    private static int getSelectedSlot(PlayerInventory inventory) {
        try {
            return inventory.selectedSlot;
        } catch (IllegalAccessError e) {
            try {
                return resolveSelectedSlotField().getInt(inventory);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Failed to read selectedSlot", ex);
            }
        }
    }

    private static void setSelectedSlot(PlayerInventory inventory, int slot) {
        try {
            inventory.selectedSlot = slot;
        } catch (IllegalAccessError e) {
            try {
                resolveSelectedSlotField().setInt(inventory, slot);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Failed to set selectedSlot", ex);
            }
        }
    }

    private static Field resolveSelectedSlotField() throws NoSuchFieldException {
        if (selectedSlotField == null) {
            Field field;
            try {
                field = PlayerInventory.class.getDeclaredField("field_7545");
            } catch (NoSuchFieldException ignored) {
                field = PlayerInventory.class.getDeclaredField("selectedSlot");
            }
            field.setAccessible(true);
            selectedSlotField = field;
        }
        return selectedSlotField;
    }

    public static boolean nullCheck() {
        return MinecraftClient.getInstance().world == null || MinecraftClient.getInstance().player == null;
    }
}
