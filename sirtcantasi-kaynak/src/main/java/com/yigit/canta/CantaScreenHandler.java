package com.yigit.canta;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class CantaScreenHandler extends ScreenHandler {
    public final int rows;
    public final int capacity;
    public final boolean placed;
    private final Inventory inventory;
    private final PropertyDelegate tanks;
    private final ItemStack canta;
    @Nullable
    private final BlockPos pos;

    /* istemci */
    public CantaScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, new SimpleInventory(CantaInventory.SIZE), new ArrayPropertyDelegate(4),
                buf.readInt(), buf.readInt(), buf.readBoolean(), ItemStack.EMPTY, null);
    }

    private CantaScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,
                               PropertyDelegate tanks, int rows, int capacity, boolean placed,
                               ItemStack canta, @Nullable BlockPos pos) {
        super(CantaMod.SCREEN, syncId);
        this.inventory = inventory;
        this.tanks = tanks;
        this.rows = rows;
        this.capacity = capacity;
        this.placed = placed;
        this.canta = canta;
        this.pos = pos;

        for (int i = 0; i < rows * 9; i++) {
            addSlot(new Slot(inventory, i, 35 + (i % 9) * 18, 18 + (i / 9) * 18) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return stack.getItem().canBeNested();
                }
            });
        }
        for (int i = 0; i < CantaInventory.UPGRADES; i++) {
            addSlot(new Slot(inventory, CantaInventory.STORAGE + i, 234, 18 + i * 18) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return isUpgrade(stack) && !has(stack.getItem());
                }

                @Override
                public int getMaxItemCount() {
                    return 1;
                }
            });
        }
        int invY = 18 + rows * 18 + 14;
        for (int i = 0; i < 27; i++) {
            addSlot(new Slot(playerInventory, i + 9, 35 + (i % 9) * 18, invY + (i / 9) * 18));
        }
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(playerInventory, i, 35 + i * 18, invY + 58));
        }
        addProperties(tanks);
    }

    private boolean has(net.minecraft.item.Item item) {
        for (int i = CantaInventory.STORAGE; i < CantaInventory.SIZE; i++) {
            if (inventory.getStack(i).isOf(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isUpgrade(ItemStack stack) {
        return stack.isOf(CantaMod.MIKNATIS) || stack.isOf(CantaMod.BESLEME) || stack.isOf(CantaMod.URETIM);
    }

    public static void open(PlayerEntity player, CantaInventory inventory, @Nullable BlockPos pos) {
        ItemStack canta = inventory.canta;
        PropertyDelegate tanks = new PropertyDelegate() {
            @Override
            public int get(int index) {
                return index % 2 == 0 ? CantaData.fluid(canta, index / 2) : CantaData.amount(canta, index / 2);
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int size() {
                return 4;
            }
        };
        player.openHandledScreen(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayerEntity serverPlayer, PacketByteBuf buf) {
                buf.writeInt(CantaData.rows(canta));
                buf.writeInt(CantaData.capacity(canta));
                buf.writeBoolean(pos != null);
            }

            @Override
            public Text getDisplayName() {
                return canta.getName();
            }

            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity p) {
                return new CantaScreenHandler(syncId, playerInventory, inventory, tanks,
                        CantaData.rows(canta), CantaData.capacity(canta), pos != null, canta, pos);
            }
        });
    }

    public int fluid(int tank) {
        return tanks.get(tank * 2);
    }

    public int amount(int tank) {
        return tanks.get(tank * 2 + 1);
    }

    public boolean hasCraftingUpgrade() {
        return has(CantaMod.URETIM);
    }

    /* 0: sol tank, 1: sag tank, 2: uretim masasi, 3: uyku tulumu */
    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (player.getWorld().isClient()) {
            return true;
        }
        if (id == 0 || id == 1) {
            useBucket(player, id);
        } else if (id == 2 && hasCraftingUpgrade()) {
            openCrafting(player);
        } else if (id == 3 && pos != null && player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.closeHandledScreen();
            serverPlayer.trySleep(pos).ifLeft(reason -> {
                if (reason.getMessage() != null) {
                    serverPlayer.sendMessage(reason.getMessage(), true);
                }
            });
        }
        return true;
    }

    private void useBucket(PlayerEntity player, int tank) {
        ItemStack cursor = getCursorStack();
        int fluid = CantaData.fluid(canta, tank);
        int amount = CantaData.amount(canta, tank);
        if (cursor.isOf(Items.BUCKET) && amount >= CantaData.BUCKET) {
            ItemStack full = new ItemStack(fluid == CantaData.LAVA ? Items.LAVA_BUCKET : Items.WATER_BUCKET);
            CantaData.set(canta, tank, fluid, amount - CantaData.BUCKET);
            if (cursor.getCount() == 1) {
                setCursorStack(full);
            } else {
                cursor.decrement(1);
                player.getInventory().offerOrDrop(full);
            }
        } else {
            int in = cursor.isOf(Items.WATER_BUCKET) ? CantaData.WATER
                    : cursor.isOf(Items.LAVA_BUCKET) ? CantaData.LAVA : CantaData.EMPTY;
            if (in == CantaData.EMPTY || !CantaData.canFill(canta, tank, in)) {
                return;
            }
            CantaData.set(canta, tank, in, amount + CantaData.BUCKET);
            setCursorStack(new ItemStack(Items.BUCKET));
        }
        inventory.markDirty();
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ITEM_BUCKET_FILL,
                SoundCategory.PLAYERS, 1.0f, 1.0f);
    }

    private static void openCrafting(PlayerEntity player) {
        ScreenHandlerContext context = ScreenHandlerContext.create(player.getWorld(), player.getBlockPos());
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory((syncId, inv, p) ->
                new CraftingScreenHandler(syncId, inv, context) {
                    @Override
                    public boolean canUse(PlayerEntity user) {
                        return true;
                    }
                }, Blocks.CRAFTING_TABLE.getName()));
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }

    /* Acik olan canta yerinden oynatilamaz (esya kopyalama/kaybolma onlemi) */
    @Override
    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
        if (!canta.isEmpty()) {
            if (slotIndex >= 0 && slotIndex < this.slots.size() && this.slots.get(slotIndex).getStack() == canta) {
                return;
            }
            if (actionType == SlotActionType.SWAP && player.getInventory().getStack(button) == canta) {
                return;
            }
        }
        super.onSlotClick(slotIndex, button, actionType, player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        int storageEnd = rows * 9;
        int bagEnd = storageEnd + CantaInventory.UPGRADES;
        if (index < bagEnd) {
            if (!insertItem(stack, bagEnd, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (isUpgrade(stack) && !has(stack.getItem())
                && insertItem(stack, storageEnd, bagEnd, false)) {
            // yukseltme slotuna gitti
        } else if (!insertItem(stack, 0, storageEnd, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }
        return copy;
    }
}
