package com.yigit.canta;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class CantaMod implements ModInitializer {
    public static final String ID = "sirtcantasi";
    public static final Identifier OPEN_PACKET = new Identifier(ID, "open");

    @Override
    public void onInitialize() {
        for (CantaType type : CantaType.values()) {
            Item item = Registry.register(Registries.ITEM, new Identifier(ID, type.id),
                    new CantaItem(type, new Item.Settings().maxCount(1)));
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(item));
        }
        ServerPlayNetworking.registerGlobalReceiver(OPEN_PACKET, (server, player, handler, buf, sender) ->
                server.execute(() -> CantaItem.openWorn(player)));
    }
}
