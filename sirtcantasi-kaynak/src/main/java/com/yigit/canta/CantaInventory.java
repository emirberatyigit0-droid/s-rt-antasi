package com.yigit.canta;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;

import java.util.function.BooleanSupplier;

/* Esyalar cantanin NBT verisinde saklanir */
public class CantaInventory extends SimpleInventory {
    public static final int SIZE = 45;
    private final ItemStack canta;
    private final BooleanSupplier stillThere;
    private boolean loaded;

    public CantaInventory(ItemStack canta, BooleanSupplier stillThere) {
        super(SIZE);
        this.canta = canta;
        this.stillThere = stillThere;
        NbtCompound nbt = canta.getNbt();
        if (nbt != null) {
            DefaultedList<ItemStack> list = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
            Inventories.readNbt(nbt, list);
            for (int i = 0; i < SIZE; i++) {
                setStack(i, list.get(i));
            }
        }
        this.loaded = true;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (!loaded) {
            return;
        }
        DefaultedList<ItemStack> list = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < SIZE; i++) {
            list.set(i, getStack(i));
        }
        Inventories.writeNbt(canta.getOrCreateNbt(), list);
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return stillThere.getAsBoolean();
    }
}
