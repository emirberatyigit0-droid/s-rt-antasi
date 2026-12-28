package com.yigit.canta;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

/* Cantanin seviyesi ve tanklari (NBT) */
public final class CantaData {
    public static final int EMPTY = 0;
    public static final int WATER = 1;
    public static final int LAVA = 2;
    public static final int BUCKET = 1000;

    private CantaData() {
    }

    public static int tier(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt == null ? 0 : Math.max(0, Math.min(4, nbt.getInt("Tier")));
    }

    public static int rows(ItemStack stack) {
        return 3 + tier(stack);
    }

    public static int capacity(ItemStack stack) {
        return (4 + tier(stack)) * BUCKET;
    }

    public static int fluid(ItemStack stack, int tank) {
        NbtCompound nbt = stack.getNbt();
        return nbt == null ? EMPTY : nbt.getCompound("Tank" + tank).getInt("F");
    }

    public static int amount(ItemStack stack, int tank) {
        NbtCompound nbt = stack.getNbt();
        return nbt == null ? 0 : nbt.getCompound("Tank" + tank).getInt("A");
    }

    public static boolean canFill(ItemStack stack, int tank, int fluid) {
        int current = fluid(stack, tank);
        return (current == EMPTY || current == fluid) && amount(stack, tank) + BUCKET <= capacity(stack);
    }

    public static void set(ItemStack stack, int tank, int fluid, int amount) {
        NbtCompound data = new NbtCompound();
        data.putInt("F", amount <= 0 ? EMPTY : fluid);
        data.putInt("A", Math.max(0, amount));
        stack.getOrCreateNbt().put("Tank" + tank, data);
    }
}
