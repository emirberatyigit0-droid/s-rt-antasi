package com.yigit.canta.mixin;

import com.yigit.canta.CantaMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* Yere konan cantalarimiz Traveler's'in blok verisini kullanabilsin */
@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {
    @Inject(method = "supports", at = @At("HEAD"), cancellable = true)
    private void sirtcantasi$supports(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (CantaMod.BLOCKS.contains(state.getBlock())) {
            cir.setReturnValue(true);
        }
    }
}
