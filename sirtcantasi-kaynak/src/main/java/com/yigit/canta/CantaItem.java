package com.yigit.canta;

import com.tiviacz.travelersbackpack.items.TravelersBackpackItem;
import net.minecraft.block.Block;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.List;

public class CantaItem extends TravelersBackpackItem {
    public final CantaType type;

    public CantaItem(Block block, CantaType type) {
        super(block, new Identifier(CantaMod.ID, "textures/block/" + type.id + ".png"));
        this.type = type;
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient() && entity instanceof PlayerEntity player) {
            EskiCanta.bosalt(stack, player);
        }
        super.inventoryTick(stack, world, entity, slot, selected);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.sirtcantasi." + type.id).formatted(Formatting.AQUA));
        super.appendTooltip(stack, world, tooltip, context);
    }
}
