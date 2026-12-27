package com.yigit.canta;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class CantaScreenHandler extends GenericContainerScreenHandler {
    private final ItemStack canta;

    public CantaScreenHandler(int syncId, PlayerInventory playerInventory, CantaInventory inventory, ItemStack canta) {
        super(ScreenHandlerType.GENERIC_9X5, syncId, playerInventory, inventory, 5);
        this.canta = canta;
        // Canta icine canta veya shulker konmasin
        for (int i = 0; i < CantaInventory.SIZE; i++) {
            Slot old = this.slots.get(i);
            Slot slot = new Slot(inventory, i, old.x, old.y) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return stack.getItem().canBeNested();
                }
            };
            slot.id = old.id;
            this.slots.set(i, slot);
        }
    }

    /* Acik olan canta yerinden oynatilamaz (esya kopyalama/kaybolma onlemi) */
    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        if (slotIndex >= 0 && slotIndex < this.slots.size() && this.slots.get(slotIndex).getStack() == canta) {
            return;
        }
        if (actionType == SlotActionType.SWAP && player.getInventory().getStack(button) == canta) {
            return;
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }
}
