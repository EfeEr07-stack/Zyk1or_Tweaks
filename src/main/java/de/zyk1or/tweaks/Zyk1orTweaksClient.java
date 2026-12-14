package de.zyk1or.tweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Client-side D-Tap sequence controller. All actions are sent through vanilla's interaction manager. */
public final class Zyk1orTweaksClient implements ClientModInitializer {
    private static boolean previousHotkey;
    private static boolean previousMenuKey;
    private static int phase;
    private static int waitTicks;
    private static int retryTicks;
    private static BlockPos basePos;
    private static int originalSelectedSlot = -1;
    private static final List<int[]> inventorySwaps = new ArrayList<>();
    private static String status = "Bereit";
    private static int statusTicks;

    // Sequence: 0 idle, 1 place crystal 1, 2 detonate crystal 1,
    // 3 wait for crystal 1 to disappear/place crystal 2, 4 detonate crystal 2.
    private static final int IDLE = 0;

    @Override
    public void onInitializeClient() {
        ZykConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(Zyk1orTweaksClient::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            previousHotkey = false;
            previousMenuKey = false;
            if (phase != IDLE) clearSequence();
            return;
        }

        boolean menuDown = InputUtil.isKeyPressed(client.getWindow(), ZykConfig.menuKey);
        if (menuDown && !previousMenuKey && client.currentScreen == null) {
            client.setScreen(new ZykScreen());
        }
        previousMenuKey = menuDown;

        boolean hotkeyDown = client.currentScreen == null
                && InputUtil.isKeyPressed(client.getWindow(), ZykConfig.hotkey);
        if (hotkeyDown && !previousHotkey && ZykConfig.enabled && phase == IDLE) {
            begin(client);
        }
        previousHotkey = hotkeyDown;

        if (statusTicks > 0) statusTicks--;
        if (phase == IDLE || client.currentScreen != null) return;
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }

        switch (phase) {
            case 1 -> placeFirstCrystal(client);
            case 2 -> detonateFirstCrystal(client);
            case 3 -> placeSecondCrystal(client);
            case 4 -> detonateSecondCrystal(client);
            default -> finish(client, "Sequenz beendet");
        }
    }

    private static void begin(MinecraftClient client) {
        if (client.interactionManager == null) return;
        if (!ZykConfig.autoCrystal) {
            notify(client, "§cZyk1or: Auto Crystal ist ausgeschaltet.");
            return;
        }
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) {
            notify(client, "§cZyk1or: Ziele auf eine Blockfläche, auf der Obsidian platziert werden kann.");
            return;
        }

        int obsidianCount = countItem(client, Items.OBSIDIAN);
        int crystalCount = countItem(client, Items.END_CRYSTAL);
        if (ZykConfig.autoObsidian && obsidianCount < 1) {
            notify(client, "§cZyk1or: Kein Obsidian im Inventar.");
            return;
        }
        int requiredCrystals = ZykConfig.secondCrystal ? 2 : 1;
        if (crystalCount < requiredCrystals) {
            notify(client, "§cZyk1or: Du brauchst mindestens " + requiredCrystals + " Endkristall(e).");
            return;
        }

        BlockPos candidate = hit.getBlockPos().offset(hit.getSide());
        if (ZykConfig.autoObsidian) {
            if (!client.world.getBlockState(candidate).isReplaceable()) {
                notify(client, "§cZyk1or: Der Platz für Obsidian ist nicht frei.");
                return;
            }
            if (!hasTwoAirBlocks(client, candidate)) {
                notify(client, "§cZyk1or: Über dem Obsidian müssen zwei Blöcke frei sein.");
                return;
            }
            if (hasBlockingEntity(client, candidate)) {
                notify(client, "§cZyk1or: Eine Entity blockiert den Platz.");
                return;
            }
        } else {
            BlockPos aimed = hit.getBlockPos();
            if (!client.world.getBlockState(aimed).isOf(Blocks.OBSIDIAN)
                    && !client.world.getBlockState(aimed).isOf(Blocks.BEDROCK)) {
                notify(client, "§cZyk1or: Ziele auf Obsidian oder Bedrock.");
                return;
            }
            candidate = aimed;
        }

        originalSelectedSlot = client.player.getInventory().getSelectedSlot();
        inventorySwaps.clear();
        basePos = candidate.toImmutable();
        retryTicks = 0;

        if (ZykConfig.autoObsidian) {
            int slot = findOrMoveToSelectedSlot(client, Items.OBSIDIAN);
            if (slot < 0) {
                finish(client, "Obsidian konnte nicht ausgewählt werden");
                return;
            }
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            client.player.swingHand(Hand.MAIN_HAND);
            phase = 1;
            waitTicks = ZykConfig.firstCrystalDelay;
            notify(client, "§aZyk1or: Obsidian-Placement gesendet.");
        } else {
            if (!client.world.getBlockState(basePos).isOf(Blocks.OBSIDIAN)
                    && !client.world.getBlockState(basePos).isOf(Blocks.BEDROCK)) {
                finish(client, "Kein gültiger Kristall-Untergrund");
                return;
            }
            phase = 1;
            waitTicks = 0;
        }
    }

    private static void placeFirstCrystal(MinecraftClient client) {
        if (!validCrystalBase(client)) {
            if (retryTicks++ < ZykConfig.serverRetryTicks) {
                waitTicks = 1;
                return;
            }
            finish(client, "Obsidian wurde vom Server nicht bestätigt");
            return;
        }
        if (!canPlaceCrystal(client, basePos)) {
            finish(client, "Kristallplatz ist blockiert");
            return;
        }
        if (!placeCrystal(client)) {
            finish(client, "Endkristall konnte nicht ausgewählt werden");
            return;
        }
        retryTicks = 0;
        phase = 2;
        waitTicks = 1;
        retryTicks = 0;
    }

    private static void detonateFirstCrystal(MinecraftClient client) {
        EndCrystalEntity crystal = findCrystal(client, basePos);
        if (crystal == null) {
            if (retryTicks++ < ZykConfig.serverRetryTicks) {
                waitTicks = 1;
                return;
            }
            finish(client, "Erster Kristall wurde vom Server nicht bestätigt");
            return;
        }

        client.interactionManager.attackEntity(client.player, crystal);
        client.player.swingHand(Hand.MAIN_HAND);
        retryTicks = 0;
        if (!ZykConfig.secondCrystal) {
            finish(client, "Ein-Kristall-Sequenz gesendet");
            return;
        }
        phase = 3;
        waitTicks = ZykConfig.delayTicks();
        notify(client, "§eZyk1or: Erster Kristall ausgelöst.");
    }

    private static void placeSecondCrystal(MinecraftClient client) {
        if (!validCrystalBase(client)) {
            finish(client, "Untergrund nicht mehr vorhanden");
            return;
        }
        // Never send a second placement until the first entity is gone on the client world.
        if (findCrystal(client, basePos) != null) {
            if (retryTicks++ < ZykConfig.serverRetryTicks) {
                waitTicks = 1;
                return;
            }
            finish(client, "Server hat den ersten Kristall noch nicht entfernt");
            return;
        }
        retryTicks = 0;
        if (!canPlaceCrystal(client, basePos)) {
            finish(client, "Zweiter Kristallplatz ist blockiert");
            return;
        }
        if (!placeCrystal(client)) {
            finish(client, "Zweiter Endkristall fehlt");
            return;
        }
        phase = 4;
        waitTicks = 1;
    }

    private static void detonateSecondCrystal(MinecraftClient client) {
        EndCrystalEntity crystal = findCrystal(client, basePos);
        if (crystal == null) {
            if (retryTicks++ < ZykConfig.serverRetryTicks) {
                waitTicks = 1;
                return;
            }
            finish(client, "Zweiter Kristall wurde nicht bestätigt");
            return;
        }
        client.interactionManager.attackEntity(client.player, crystal);
        client.player.swingHand(Hand.MAIN_HAND);
        finish(client, "§aD-Tap-Sequenz gesendet");
    }

    private static boolean placeCrystal(MinecraftClient client) {
        int slot = findOrMoveToSelectedSlot(client, Items.END_CRYSTAL);
        if (slot < 0) return false;
        BlockHitResult hit = new BlockHitResult(
                new Vec3d(basePos.getX() + 0.5, basePos.getY() + 1.0, basePos.getZ() + 0.5),
                Direction.UP, basePos, false
        );
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
        client.player.swingHand(Hand.MAIN_HAND);
        return true;
    }

    private static boolean validCrystalBase(MinecraftClient client) {
        return basePos != null && (client.world.getBlockState(basePos).isOf(Blocks.OBSIDIAN)
                || client.world.getBlockState(basePos).isOf(Blocks.BEDROCK));
    }

    private static boolean hasTwoAirBlocks(MinecraftClient client, BlockPos pos) {
        return client.world.getBlockState(pos.up()).isAir() && client.world.getBlockState(pos.up(2)).isAir();
    }

    private static boolean canPlaceCrystal(MinecraftClient client, BlockPos pos) {
        if (!hasTwoAirBlocks(client, pos)) return false;
        Box crystalBox = new Box(pos.getX(), pos.getY() + 1.0, pos.getZ(),
                pos.getX() + 1.0, pos.getY() + 3.0, pos.getZ() + 1.0);
        return client.world.getOtherEntities(null, crystalBox, entity -> true).isEmpty();
    }

    private static boolean hasBlockingEntity(MinecraftClient client, BlockPos pos) {
        Box placementBox = new Box(pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0);
        return !client.world.getOtherEntities(null, placementBox, Entity::isAlive).isEmpty();
    }

    private static EndCrystalEntity findCrystal(MinecraftClient client, BlockPos pos) {
        if (pos == null) return null;
        Box area = new Box(pos.getX() - 0.25, pos.getY() + 0.5, pos.getZ() - 0.25,
                pos.getX() + 1.25, pos.getY() + 3.25, pos.getZ() + 1.25);
        return client.world.getOtherEntities(null, area, entity -> entity instanceof EndCrystalEntity)
                .stream().map(entity -> (EndCrystalEntity) entity)
                .min(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(Vec3d.ofCenter(pos.up()))))
                .orElse(null);
    }

    private static int countItem(MinecraftClient client, Item item) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            var stack = client.player.getInventory().getStack(i);
            if (stack.isOf(item)) count += stack.getCount();
        }
        return count;
    }

    /** Finds the item in all 36 inventory slots and swaps it into the currently selected hotbar slot. */
    private static int findOrMoveToSelectedSlot(MinecraftClient client, Item item) {
        for (int i = 0; i < 36; i++) {
            if (!client.player.getInventory().getStack(i).isOf(item)) continue;
            if (i < 9) {
                client.player.getInventory().setSelectedSlot(i);
                return i;
            }
            int selected = client.player.getInventory().getSelectedSlot();
            // Player inventory slots 9..35 share their slot IDs with the player screen handler.
            inventorySwaps.add(new int[]{i, selected});
            client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId,
                    i, selected, SlotActionType.SWAP, client.player);
            return selected;
        }
        return -1;
    }

    private static void notify(MinecraftClient client, String message) {
        status = stripFormatting(message);
        statusTicks = 60;
        if (client.player != null) client.player.sendMessage(Text.literal(message), true);
    }

    private static void finish(MinecraftClient client, String message) {
        if (client.player != null && client.interactionManager != null) {
            for (int i = inventorySwaps.size() - 1; i >= 0; i--) {
                int[] swap = inventorySwaps.get(i);
                client.interactionManager.clickSlot(client.player.currentScreenHandler.syncId,
                        swap[0], swap[1], SlotActionType.SWAP, client.player);
            }
            if (originalSelectedSlot >= 0) {
                client.player.getInventory().setSelectedSlot(originalSelectedSlot);
            }
        }
        inventorySwaps.clear();
        originalSelectedSlot = -1;
        clearSequence();
        status = stripFormatting(message);
        statusTicks = 60;
        if (client.player != null) client.player.sendMessage(Text.literal(message), true);
    }

    private static String stripFormatting(String value) {
        return value.replaceAll("§.", "");
    }

    private static void clearSequence() {
        phase = IDLE;
        waitTicks = 0;
        retryTicks = 0;
        basePos = null;
    }

    public static String getStatus() { return status; }
    public static int getStatusTicks() { return statusTicks; }
}
