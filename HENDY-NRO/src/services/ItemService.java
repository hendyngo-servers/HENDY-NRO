package services;

import consts.Cmd;
import models.Mob;
import models.Player;
import models.Zone;
import network.Message;

import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles ground loot spawning, pickup checks, and consumable item usage.
 */
public class ItemService {
    private static final short ITEM_SENZU_LV1 = 13;

    public void tryDropMobLoot(Zone zone, Mob mob, int ownerId, long nowMs) {
        if (ThreadLocalRandom.current().nextInt(100) < 35) {
            Zone.GroundItem drop = zone.spawnGroundItem(ITEM_SENZU_LV1, 1, mob.x, mob.y, ownerId, nowMs);
            try (Message msg = new Message(Cmd.ITEM_MAP_ADD)) {
                msg.writer().writeInt(drop.dropId());
                msg.writer().writeShort(drop.templateId());
                msg.writer().writeShort(drop.x());
                msg.writer().writeShort(drop.y());
                zone.broadcast(msg, -1);
            } catch (IOException ignored) {
            }
        }
    }

    public void handlePickupItem(Player player, int dropId) {
        Zone zone = player.getZone();
        if (zone == null || !player.hasFreeBagSlot()) return;

        Zone.GroundItem item = zone.removeGroundItem(dropId);
        if (item == null) return;

        player.inventory.add(new Player.ItemStack(item.templateId(), item.quantity(), "[]"));

        try (Message msg = new Message(Cmd.ITEM_MAP_REMOVE)) {
            msg.writer().writeInt(dropId);
            msg.writer().writeInt(player.id);
            zone.broadcast(msg, -1);
        } catch (IOException ignored) {
        }
    }

    public void handleUseItem(Player player, int bagIndex) {
        if (bagIndex < 0 || bagIndex >= player.inventory.size()) return;
        Player.ItemStack stack = player.inventory.get(bagIndex);
        if (stack.templateId() == ITEM_SENZU_LV1) {
            player.hp = Math.min(player.maxHp, player.hp + 100);
            player.mp = Math.min(player.maxMp, player.mp + 100);
            if (stack.quantity() <= 1) {
                player.inventory.remove(bagIndex);
            } else {
                player.inventory.set(bagIndex, new Player.ItemStack(stack.templateId(), stack.quantity() - 1, stack.optionsJson()));
            }
        }
    }
}
