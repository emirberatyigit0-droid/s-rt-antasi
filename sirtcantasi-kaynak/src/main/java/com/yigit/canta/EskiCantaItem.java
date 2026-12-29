package com.yigit.canta;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/* Eski duz sirt cantasi: icini bosaltip Traveler's cantasina donusur */
public class EskiCantaItem extends Item {
    public EskiCantaItem() {
        super(new Item.Settings().maxCount(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isClient() || stack.isEmpty() || !(entity instanceof PlayerEntity player)) {
            return;
        }
        EskiCanta.bosalt(stack, player);
        stack.decrement(1);
        player.getInventory().offerOrDrop(new ItemStack(
                Registries.ITEM.get(new Identifier("travelersbackpack", "standard"))));
    }
}
