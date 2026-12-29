package com.yigit.canta;

import com.tiviacz.travelersbackpack.init.ModCreativeTabs;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.collection.DefaultedList;

/* 2.0 surumunun cantalarindaki esyalar kaybolmasin: envantere geri dokulur */
public final class EskiCanta {
    private EskiCanta() {
    }

    public static boolean eskiMi(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && (nbt.contains("Items", NbtElement.LIST_TYPE)
                || nbt.contains("Tank0") || nbt.contains("Tank1"));
    }

    public static void bosalt(ItemStack stack, PlayerEntity player) {
        if (!eskiMi(stack)) {
            return;
        }
        NbtCompound nbt = stack.getNbt();
        DefaultedList<ItemStack> list = DefaultedList.ofSize(66, ItemStack.EMPTY);
        Inventories.readNbt(nbt, list);
        nbt.remove("Items");
        nbt.remove("Tank0");
        nbt.remove("Tank1");
        nbt.remove("HortumMod");
        // yeni cantaya Traveler's tanklari takilsin
        if (stack.getItem() instanceof BlockItem item && !nbt.contains("StorageSlots")) {
            NbtCompound tanks = ModCreativeTabs.withTanks(item.getBlock()).getNbt();
            if (tanks != null) {
                nbt.copyFrom(tanks);
            }
        }
        for (ItemStack content : list) {
            if (!content.isEmpty()) {
                player.getInventory().offerOrDrop(content);
            }
        }
    }
}
