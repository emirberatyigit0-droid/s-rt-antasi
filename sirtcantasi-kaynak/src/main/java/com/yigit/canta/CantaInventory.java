package com.yigit.canta;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;

import java.util.function.BooleanSupplier;

/* Esyalar cantanin NBT verisinde saklanir. Son 3 slot yukseltmeler icin. */
public class CantaInventory extends SimpleInventory {
    public static final int STORAGE = 63;
    public static final int UPGRADES = 3;
    public static final int SIZE = STORAGE + UPGRADES;

    public final ItemStack canta;
    private final BooleanSupplier stillThere;
    private final Runnable onChange;
    private boolean loaded;

    public CantaInventory(ItemStack canta, BooleanSupplier stillThere) {
        this(canta, stillThere, () -> {
        });
    }

    public CantaInventory(ItemStack canta, BooleanSupplier stillThere, Runnable onChange) {
        super(SIZE);
        this.canta = canta;
        this.stillThere = stillThere;
        this.onChange = onChange;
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
        onChange.run();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return stillThere.getAsBoolean();
    }

    public boolean hasUpgrade(net.minecraft.item.Item upgrade) {
        for (int i = STORAGE; i < SIZE; i++) {
            if (getStack(i).isOf(upgrade)) {
                return true;
            }
        }
        return false;
    }
}
