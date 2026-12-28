package com.yigit.canta;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

public class CantaBlockEntity extends BlockEntity {
    private ItemStack canta = ItemStack.EMPTY;
    private CantaInventory inventory;

    public CantaBlockEntity(BlockPos pos, BlockState state) {
        super(CantaMod.BLOCK_ENTITY, pos, state);
    }

    public ItemStack getCanta() {
        return canta;
    }

    public void setCanta(ItemStack stack) {
        this.canta = stack;
        this.inventory = null;
        markDirty();
    }

    public ItemStack takeCanta() {
        ItemStack result = canta;
        canta = ItemStack.EMPTY;
        inventory = null;
        markDirty();
        return result;
    }

    /* Ayni anda acan oyuncular ayni envanteri gorur */
    public CantaInventory getInventory() {
        if (inventory == null) {
            ItemStack opened = canta;
            inventory = new CantaInventory(opened, () -> !isRemoved() && canta == opened, () -> markDirty());
        }
        return inventory;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        nbt.put("Canta", canta.writeNbt(new NbtCompound()));
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        canta = ItemStack.fromNbt(nbt.getCompound("Canta"));
        inventory = null;
    }
}
