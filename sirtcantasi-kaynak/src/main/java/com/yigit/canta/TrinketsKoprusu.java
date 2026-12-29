package com.yigit.canta;

import com.tiviacz.travelersbackpack.compat.trinkets.TravelersBackpackTrinketIntegration;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

/* Sadece Trinkets yukluyse kullanilir */
public final class TrinketsKoprusu {
    private TrinketsKoprusu() {
    }

    public static void kaydet() {
        TravelersBackpackTrinketIntegration.init();
    }

    /* 2.0'da sirt slotuna takilan canta envantere geri verilir */
    public static void eskiCantayiCikar(ServerPlayerEntity player) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            for (var pair : component.getEquipped(EskiCanta::eskiMi)) {
                SlotReference slot = pair.getLeft();
                ItemStack stack = pair.getRight();
                if (stack.getItem() instanceof CantaItem || stack.getItem() instanceof EskiCantaItem) {
                    slot.inventory().setStack(slot.index(), ItemStack.EMPTY);
                    player.getInventory().offerOrDrop(stack);
                }
            }
        });
    }
}
