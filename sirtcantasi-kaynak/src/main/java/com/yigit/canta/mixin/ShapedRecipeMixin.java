package com.yigit.canta.mixin;

import com.yigit.canta.CantaItem;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.DynamicRegistryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* Canta yukseltilirken icindeki esyalar kaybolmasin */
@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {
    @Inject(method = "craft(Lnet/minecraft/inventory/RecipeInputInventory;Lnet/minecraft/registry/DynamicRegistryManager;)Lnet/minecraft/item/ItemStack;",
            at = @At("RETURN"))
    private void sirtcantasi$keepItems(RecipeInputInventory input, DynamicRegistryManager manager,
                                       CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (!(result.getItem() instanceof CantaItem)) {
            return;
        }
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getStack(i);
            if (stack.getItem() instanceof CantaItem && stack.getNbt() != null) {
                result.setNbt(stack.getNbt().copy());
                return;
            }
        }
    }
}
