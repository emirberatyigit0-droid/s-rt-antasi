package com.yigit.canta;

import com.google.gson.JsonObject;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/* Demirci masasi: yukseltme + canta + deri */
public class TierRecipe implements SmithingRecipe {
    private final Identifier id;
    private final int tier;

    public TierRecipe(Identifier id, int tier) {
        this.id = id;
        this.tier = tier;
    }

    private String template() {
        return switch (tier) {
            case 1 -> "demir_yukseltme";
            case 2 -> "altin_yukseltme";
            case 3 -> "elmas_yukseltme";
            default -> "netherit_yukseltme";
        };
    }

    @Override
    public boolean testTemplate(ItemStack stack) {
        return stack.isOf(Registries.ITEM.get(CantaMod.id(template())));
    }

    @Override
    public boolean testBase(ItemStack stack) {
        return stack.getItem() instanceof CantaItem && CantaData.tier(stack) == tier - 1;
    }

    @Override
    public boolean testAddition(ItemStack stack) {
        return stack.isOf(Items.LEATHER);
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        return testTemplate(inventory.getStack(0)) && testBase(inventory.getStack(1))
                && testAddition(inventory.getStack(2));
    }

    @Override
    public ItemStack craft(Inventory inventory, DynamicRegistryManager manager) {
        ItemStack result = inventory.getStack(1).copy();
        result.getOrCreateNbt().putInt("Tier", tier);
        return result;
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager manager) {
        ItemStack result = new ItemStack(CantaMod.ITEMS.get(CantaType.NORMAL));
        result.getOrCreateNbt().putInt("Tier", tier);
        return result;
    }

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CantaMod.TIER_RECIPE;
    }

    public static class Serializer implements RecipeSerializer<TierRecipe> {
        @Override
        public TierRecipe read(Identifier id, JsonObject json) {
            return new TierRecipe(id, json.get("tier").getAsInt());
        }

        @Override
        public TierRecipe read(Identifier id, PacketByteBuf buf) {
            return new TierRecipe(id, buf.readInt());
        }

        @Override
        public void write(PacketByteBuf buf, TierRecipe recipe) {
            buf.writeInt(recipe.tier);
        }
    }
}
