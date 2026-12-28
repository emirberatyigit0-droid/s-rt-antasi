package com.yigit.canta;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidDrainable;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.List;

/* Hortum: sirttaki cantanin tanklarini kullanir. Modlar: cek, dok, ic */
public class HoseItem extends Item {
    private static final String[] MODES = {"cek", "dok", "ic"};

    public HoseItem(Settings settings) {
        super(settings);
    }

    private static int mode(ItemStack stack) {
        return stack.getNbt() == null ? 0 : stack.getNbt().getInt("Mod") % MODES.length;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack hose = player.getStackInHand(hand);
        if (world.isClient()) {
            return TypedActionResult.success(hose);
        }
        if (player.isSneaking()) {
            int next = (mode(hose) + 1) % MODES.length;
            hose.getOrCreateNbt().putInt("Mod", next);
            player.sendMessage(Text.translatable("hortum.sirtcantasi." + MODES[next]), true);
            return TypedActionResult.success(hose);
        }
        ItemStack canta = CantaItem.worn(player);
        if (canta.isEmpty()) {
            player.sendMessage(Text.translatable("hortum.sirtcantasi.yok"), true);
            return TypedActionResult.fail(hose);
        }
        boolean done = switch (mode(hose)) {
            case 0 -> suck(world, player, canta);
            case 1 -> spill(world, player, canta, hose);
            default -> drink(player, canta);
        };
        return done ? TypedActionResult.success(hose) : TypedActionResult.fail(hose);
    }

    private boolean suck(World world, PlayerEntity player, ItemStack canta) {
        BlockHitResult hit = raycast(world, player, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        FluidState fluidState = world.getFluidState(pos);
        int fluid = fluidState.isOf(Fluids.WATER) ? CantaData.WATER
                : fluidState.isOf(Fluids.LAVA) ? CantaData.LAVA : CantaData.EMPTY;
        if (fluid == CantaData.EMPTY || !world.canPlayerModifyAt(player, pos)) {
            return false;
        }
        for (int tank = 0; tank < 2; tank++) {
            if (!CantaData.canFill(canta, tank, fluid)) {
                continue;
            }
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof FluidDrainable drainable
                    && !drainable.tryDrainFluid(world, pos, state).isEmpty()) {
                CantaData.set(canta, tank, fluid, CantaData.amount(canta, tank) + CantaData.BUCKET);
                sound(world, player, SoundEvents.ITEM_BUCKET_FILL);
                return true;
            }
            return false;
        }
        return false;
    }

    private boolean spill(World world, PlayerEntity player, ItemStack canta, ItemStack hose) {
        BlockHitResult hit = raycast(world, player, RaycastContext.FluidHandling.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos().offset(hit.getSide());
        if (!world.canPlayerModifyAt(player, pos) || !player.canPlaceOn(pos, hit.getSide(), hose)
                || !world.getBlockState(pos).isReplaceable()) {
            return false;
        }
        for (int tank = 0; tank < 2; tank++) {
            int fluid = CantaData.fluid(canta, tank);
            int amount = CantaData.amount(canta, tank);
            if (amount < CantaData.BUCKET || (fluid == CantaData.WATER && world.getDimension().ultrawarm())) {
                continue;
            }
            world.setBlockState(pos, (fluid == CantaData.LAVA ? Blocks.LAVA : Blocks.WATER).getDefaultState());
            CantaData.set(canta, tank, fluid, amount - CantaData.BUCKET);
            sound(world, player, SoundEvents.ITEM_BUCKET_EMPTY);
            return true;
        }
        return false;
    }

    /* Su icmek ustundeki atesi sondurur */
    private boolean drink(PlayerEntity player, ItemStack canta) {
        for (int tank = 0; tank < 2; tank++) {
            int amount = CantaData.amount(canta, tank);
            if (CantaData.fluid(canta, tank) == CantaData.WATER && amount >= CantaData.BUCKET && player.isOnFire()) {
                player.extinguish();
                CantaData.set(canta, tank, CantaData.WATER, amount - CantaData.BUCKET);
                sound(player.getWorld(), player, SoundEvents.ENTITY_GENERIC_DRINK);
                return true;
            }
        }
        return false;
    }

    private static void sound(World world, PlayerEntity player, SoundEvent event) {
        world.playSound(null, player.getBlockPos(), event, SoundCategory.PLAYERS, 1.0f, 1.0f);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("hortum.sirtcantasi." + MODES[mode(stack)]).formatted(Formatting.AQUA));
    }
}
