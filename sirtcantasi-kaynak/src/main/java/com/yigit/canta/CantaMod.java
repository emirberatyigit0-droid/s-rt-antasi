package com.yigit.canta;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

public class CantaMod implements ModInitializer {
    public static final String ID = "sirtcantasi";
    public static final Identifier OPEN_PACKET = new Identifier(ID, "open");

    public static final Map<CantaType, Block> BLOCKS = new EnumMap<>(CantaType.class);
    public static final Map<CantaType, Item> ITEMS = new EnumMap<>(CantaType.class);
    public static BlockEntityType<CantaBlockEntity> BLOCK_ENTITY;
    public static ScreenHandlerType<CantaScreenHandler> SCREEN;
    public static RecipeSerializer<TierRecipe> TIER_RECIPE;

    public static Item HORTUM;
    public static Item MIKNATIS;
    public static Item BESLEME;
    public static Item URETIM;

    @Override
    public void onInitialize() {
        for (CantaType type : CantaType.values()) {
            Block block = Registry.register(Registries.BLOCK, id(type.id),
                    new CantaBlock(type, AbstractBlock.Settings.create()
                            .strength(0.8f).nonOpaque().sounds(BlockSoundGroup.WOOL)));
            BLOCKS.put(type, block);
            ITEMS.put(type, item(type.id, new CantaItem(type, new Item.Settings().maxCount(1))));
        }
        BLOCK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("canta"),
                FabricBlockEntityTypeBuilder.create(CantaBlockEntity::new,
                        BLOCKS.values().toArray(new Block[0])).build());

        item("tank", new Item(new Item.Settings()));
        item("hortum_agzi", new Item(new Item.Settings()));
        HORTUM = item("hortum", new HoseItem(new Item.Settings().maxCount(1)));
        item("uyku_tulumu", new Item(new Item.Settings()));
        item("bos_yukseltme", new Item(new Item.Settings()));
        item("demir_yukseltme", new Item(new Item.Settings()));
        item("altin_yukseltme", new Item(new Item.Settings()));
        item("elmas_yukseltme", new Item(new Item.Settings()));
        item("netherit_yukseltme", new Item(new Item.Settings().fireproof()));
        MIKNATIS = item("miknatis_yukseltme", new Item(new Item.Settings().maxCount(1)));
        BESLEME = item("besleme_yukseltme", new Item(new Item.Settings().maxCount(1)));
        URETIM = item("uretim_yukseltme", new Item(new Item.Settings().maxCount(1)));

        SCREEN = Registry.register(Registries.SCREEN_HANDLER, id("canta"),
                new ExtendedScreenHandlerType<>(CantaScreenHandler::new));
        TIER_RECIPE = Registry.register(Registries.RECIPE_SERIALIZER, id("tier"), new TierRecipe.Serializer());

        ServerPlayNetworking.registerGlobalReceiver(OPEN_PACKET, (server, player, handler, buf, sender) ->
                server.execute(() -> CantaItem.openWorn(player)));

        // Uyku tulumu: yere konan cantada uyunur, dogma noktasi degismez
        EntitySleepEvents.ALLOW_BED.register((entity, pos, state, vanillaResult) ->
                state.getBlock() instanceof CantaBlock ? ActionResult.SUCCESS : ActionResult.PASS);
        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((player, pos) ->
                !(player.getWorld().getBlockState(pos).getBlock() instanceof CantaBlock));
    }

    public static Identifier id(String path) {
        return new Identifier(ID, path);
    }

    private static Item item(String name, Item item) {
        Item registered = Registry.register(Registries.ITEM, id(name), item);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(registered));
        return registered;
    }
}
