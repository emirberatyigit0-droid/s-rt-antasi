package com.yigit.canta;

import com.tiviacz.travelersbackpack.component.ComponentUtils;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/* Sirta takili cantanin gucleri */
public final class Ozellikler {
    private static final Set<UUID> GECE_GORUSU = new HashSet<>();

    private Ozellikler() {
    }

    public static CantaType takili(PlayerEntity player) {
        return ComponentUtils.getWearingBackpack(player).getItem() instanceof CantaItem canta ? canta.type : null;
    }

    public static void tick(ServerPlayerEntity player) {
        CantaType type = player.isSpectator() ? null : takili(player);

        if (type == CantaType.YUNUS && player.isSubmergedInWater()) {
            // 200 tick altinda gece gorusu yanip sondugu icin uzun veriliyor
            ver(player, StatusEffects.NIGHT_VISION, 260);
            GECE_GORUSU.add(player.getUuid());
        } else if (GECE_GORUSU.remove(player.getUuid())) {
            StatusEffectInstance current = player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (current != null && current.isAmbient()) {
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }
        if (type == null) {
            return;
        }
        switch (type) {
            case YUNUS -> ver(player, StatusEffects.DOLPHINS_GRACE, 40);
            case KEDI -> {
                ver(player, StatusEffects.SPEED, 40);
                ver(player, StatusEffects.JUMP_BOOST, 40);
            }
            case MADENCI -> {
                if (player.getY() < 50) {
                    ver(player, StatusEffects.HASTE, 40);
                }
            }
            case CIFTCI -> {
                if (player.age % 1200 == 0 && player.getHungerManager().isNotFull()) {
                    player.getHungerManager().add(1, 0.0f);
                }
            }
            case ATES -> {
                if (player.getFireTicks() > 1 && !player.isInLava()) {
                    player.setFireTicks(Math.max(1, player.getFireTicks() - 3));
                }
            }
            case TUY -> {
                if (player.fallDistance > 4.0f && !player.isSneaking() && !player.isFallFlying()) {
                    ver(player, StatusEffects.SLOW_FALLING, 30);
                }
            }
        }
    }

    private static void ver(ServerPlayerEntity player, StatusEffect effect, int duration) {
        StatusEffectInstance current = player.getStatusEffect(effect);
        if (current == null || current.getDuration() < duration - 10) {
            player.addStatusEffect(new StatusEffectInstance(effect, duration, 0, true, false, true));
        }
    }
}
