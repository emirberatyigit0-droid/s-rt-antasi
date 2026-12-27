package com.yigit.canta;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketItem;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.BooleanSupplier;

public class CantaItem extends TrinketItem {
    public final CantaType type;

    public CantaItem(CantaType type, Settings settings) {
        super(settings);
        this.type = type;
    }

    /* Sag tik: ac. Egilerek sag tik: sirta tak. */
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            if (TrinketItem.equipItem(user, stack)) {
                return TypedActionResult.success(stack, world.isClient());
            }
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient()) {
            open(user, stack, () -> user.getStackInHand(hand) == stack);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    private static void open(PlayerEntity player, ItemStack stack, BooleanSupplier stillThere) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> new CantaScreenHandler(syncId, playerInventory,
                        new CantaInventory(stack, stillThere), stack),
                stack.getName()));
    }

    public static void openWorn(PlayerEntity player) {
        TrinketsApi.getTrinketComponent(player).ifPresent(component -> {
            var list = component.getEquipped(s -> s.getItem() instanceof CantaItem);
            if (list.isEmpty()) {
                return;
            }
            SlotReference slot = list.get(0).getLeft();
            ItemStack stack = list.get(0).getRight();
            open(player, stack, () -> slot.inventory().getStack(slot.index()) == stack);
        });
    }

    public static boolean isWearing(LivingEntity entity, CantaType type) {
        return TrinketsApi.getTrinketComponent(entity)
                .map(c -> c.isEquipped(s -> s.getItem() instanceof CantaItem canta && canta.type == type))
                .orElse(false);
    }

    @Override
    public void tick(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (entity.getWorld().isClient() || !(entity instanceof PlayerEntity player)) {
            return;
        }
        switch (type) {
            case YUNUS -> {
                give(player, StatusEffects.DOLPHINS_GRACE, 40);
                if (player.isSubmergedInWater()) {
                    // 200 tick altinda gece gorusu yanip sondugu icin uzun veriliyor
                    give(player, StatusEffects.NIGHT_VISION, 260);
                } else {
                    removeOwn(player, StatusEffects.NIGHT_VISION);
                }
            }
            case KEDI -> {
                give(player, StatusEffects.SPEED, 40);
                give(player, StatusEffects.JUMP_BOOST, 40);
            }
            case MADENCI -> {
                // Sadece yer altinda kazma hizi
                if (player.getY() < 50) {
                    give(player, StatusEffects.HASTE, 40);
                }
            }
            case CIFTCI -> {
                // Dakikada yarim but aclik
                if (player.age % 1200 == 0 && player.getHungerManager().isNotFull()) {
                    player.getHungerManager().add(1, 0.0f);
                }
            }
            case ATES -> {
                // Yanma suresi daha hizli biter (lavdan korumaz)
                if (player.getFireTicks() > 1 && !player.isInLava()) {
                    player.setFireTicks(Math.max(1, player.getFireTicks() - 3));
                }
            }
            case TUY -> {
                if (player.fallDistance > 4.0f && !player.isSneaking() && !player.isFallFlying()) {
                    give(player, StatusEffects.SLOW_FALLING, 30);
                }
            }
            default -> {
            }
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        if (type == CantaType.YUNUS && !entity.getWorld().isClient()) {
            removeOwn(entity, StatusEffects.NIGHT_VISION);
        }
    }

    private static void give(LivingEntity entity, StatusEffect effect, int duration) {
        entity.addStatusEffect(new StatusEffectInstance(effect, duration, 0, true, false, true));
    }

    /* Iksirden gelen etkiyi silmemek icin sadece cantanin verdigini kaldirir */
    private static void removeOwn(LivingEntity entity, StatusEffect effect) {
        StatusEffectInstance current = entity.getStatusEffect(effect);
        if (current != null && current.isAmbient() && current.getDuration() <= 260) {
            entity.removeStatusEffect(effect);
        }
    }

    @Override
    public boolean canBeNested() {
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.sirtcantasi." + type.id).formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.sirtcantasi.kullanim").formatted(Formatting.GRAY));
    }
}
