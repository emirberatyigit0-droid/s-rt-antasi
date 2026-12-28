package com.yigit.canta;

import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class CantaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(CantaMod.SCREEN, CantaScreen::new);

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sirtcantasi.open", GLFW.GLFW_KEY_N, "key.categories.sirtcantasi"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(CantaMod.OPEN_PACKET, PacketByteBufs.empty());
                }
            }
        });

        // Cantayi oyuncunun sirtinda goster
        TrinketRenderer renderer = (stack, slot, model, matrices, vertexConsumers, light, entity,
                                    limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch) -> {
            if (!(model instanceof BipedEntityModel<?> biped)) {
                return;
            }
            matrices.push();
            biped.body.rotate(matrices);
            matrices.translate(0.0f, 0.31f, 0.35f);
            matrices.scale(0.9f, -0.9f, -0.9f);
            MinecraftClient.getInstance().getItemRenderer().renderItem(stack, ModelTransformationMode.NONE,
                    light, OverlayTexture.DEFAULT_UV, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        };
        for (CantaType type : CantaType.values()) {
            TrinketRendererRegistry.registerRenderer(
                    Registries.ITEM.get(new Identifier(CantaMod.ID, type.id)), renderer);
        }
    }
}
