package kava.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.function.Predicate;

/**
 * Инвентарь: выбор слота, поиск предметов, клики по слотам открытого контейнера.
 */
public final class InvUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private InvUtil() {
    }

    public static boolean isKeyDown(int key) {
        return InputUtil.isKeyPressed(mc.getWindow().getHandle(), key);
    }

    /** Первый слот хотбара (0..8), где предмет подходит под предикат. -1 если нет. */
    public static int findHotbarSlot(Predicate<ItemStack> pred) {
        if (mc.player == null) {
            return -1;
        }
        PlayerInventory inv = mc.player.getInventory();
        for (int i = 0; i < inv.getHotbarSize(); i++) {
            ItemStack stack = inv.main.get(i);
            if (!stack.isEmpty() && pred.test(stack)) {
                return i;
            }
        }
        return -1;
    }

    /** Первый слот всего инвентаря (не только хотбар). Возвращает screen-handler id или -1. */
    public static int findInventorySlotScreenId(Predicate<ItemStack> pred) {
        if (mc.player == null || mc.player.currentScreenHandler == null) {
            return -1;
        }
        var handler = mc.player.currentScreenHandler;
        for (var slot : handler.slots) {
            ItemStack stack = slot.getStack();
            if (!stack.isEmpty() && pred.test(stack)) {
                return slot.id;
            }
        }
        return -1;
    }

    /** Выбрать слот хотбара + синхронизировать с сервером. */
    public static void selectSlot(int slot) {
        if (mc.player == null || mc.getNetworkHandler() == null) {
            return;
        }
        PlayerInventory inv = mc.player.getInventory();
        if (slot < 0 || slot >= inv.getHotbarSize() || inv.selectedSlot == slot) {
            return;
        }
        inv.setSelectedSlot(slot);
        mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket(slot));
    }

    public static void click(int slotId, int button, SlotActionType type) {
        if (mc.player == null || mc.interactionManager == null || mc.player.currentScreenHandler == null) {
            return;
        }
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slotId, button, type, mc.player);
    }

    /** Переложить слот в оффхэнд (SWAP, button 40 = offhand). */
    public static void swapToOffhand(int slotId) {
        click(slotId, 40, SlotActionType.SWAP);
    }

    /** Найти слот по объекту ItemStack (по ссылке) в открытом контейнере. */
    public static int screenIdOf(ItemStack stack) {
        if (mc.player == null || mc.player.currentScreenHandler == null) {
            return -1;
        }
        for (var slot : mc.player.currentScreenHandler.slots) {
            if (slot.getStack() == stack) {
                return slot.id;
            }
        }
        return -1;
    }

    public static void swing() {
        if (mc.player != null) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
