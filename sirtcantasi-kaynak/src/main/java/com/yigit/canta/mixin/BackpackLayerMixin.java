package com.yigit.canta.mixin;

import com.tiviacz.travelersbackpack.client.renderer.BackpackLayer;
import com.yigit.canta.CantaItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* Bizim cantalar sirtta Traveler's kutusu yerine kendi 3D modeliyle cizilir */
@Mixin(value = BackpackLayer.class, remap = false)
public class BackpackLayerMixin {
    @Inject(method = "renderBackpackLayer", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void sirtcantasi$render(BipedEntityModel<?> model, MatrixStack matrices,
                                           VertexConsumerProvider consumers, int light, LivingEntity entity,
                                           ItemStack stack, CallbackInfo ci) {
        if (!(stack.getItem() instanceof CantaItem)) {
            return;
        }
        ci.cancel();
        NbtCompound nbt = stack.getNbt();
        if (nbt != null && nbt.contains("IsVisible") && !nbt.getBoolean("IsVisible")) {
            return;
        }
        matrices.push();
        model.body.rotate(matrices);
        // zirh varsa biraz geriye
        float back = entity.getEquippedStack(EquipmentSlot.CHEST).isEmpty() ? 0.3625f : 0.4225f;
        matrices.translate(0.0f, 0.17f, back);
        matrices.scale(-1.0f, -1.0f, 1.0f);
        MinecraftClient.getInstance().getItemRenderer().renderItem(stack, ModelTransformationMode.NONE,
                light, OverlayTexture.DEFAULT_UV, matrices, consumers, entity.getWorld(), 0);
        matrices.pop();
    }
}
