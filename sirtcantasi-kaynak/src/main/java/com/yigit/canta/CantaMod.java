package com.yigit.canta;

import com.tiviacz.travelersbackpack.blocks.TravelersBackpackBlock;
import com.tiviacz.travelersbackpack.init.ModCreativeTabs;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

/* Traveler's Backpack eklentisi: cantalar gercek Traveler's cantasi olarak kaydedilir */
public class CantaMod implements ModInitializer {
    public static final String ID = "sirtcantasi";
    public static final Set<Block> BLOCKS = new HashSet<>();

    @Override
    public void onInitialize() {
        for (CantaType type : CantaType.values()) {
            Identifier id = new Identifier(ID, type.id);
            Block block = Registry.register(Registries.BLOCK, id, new TravelersBackpackBlock(
                    AbstractBlock.Settings.create().nonOpaque().sounds(BlockSoundGroup.WOOL)));
            BLOCKS.add(block);
            Item item = Registry.register(Registries.ITEM, id, new CantaItem(block, type));
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                    .register(entries -> entries.add(ModCreativeTabs.withTanks(block)));
        }
        // Eski surumdeki duz canta: icindeki esyalar geri verilsin diye duruyor
        Registry.register(Registries.ITEM, new Identifier(ID, "sirt_cantasi"), new EskiCantaItem());

        boolean trinkets = FabricLoader.getInstance().isModLoaded("trinkets");
        if (trinkets) {
            TrinketsKoprusu.kaydet();
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                Ozellikler.tick(player);
                if (trinkets && player.age % 20 == 0) {
                    TrinketsKoprusu.eskiCantayiCikar(player);
                }
            }
        });
    }
}
