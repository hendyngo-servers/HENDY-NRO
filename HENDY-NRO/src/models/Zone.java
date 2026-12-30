package models;

import consts.Cmd;
import consts.ConstGame;
import network.Message;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Isolated channel instance inside a GameMap containing players, mobs, and ground loot.
 */
public class Zone {
    public record GroundItem(int dropId, short templateId, int quantity, short x, short y, int ownerPlayerId, long spawnedAtMs) {}

    public final GameMap map;
    public final byte zoneId;
    public final int maxPlayers;

    private final Map<Integer, Player> players = new ConcurrentHashMap<>();
    private final Map<Integer, Mob> mobs = new ConcurrentHashMap<>();
    private final Map<Integer, GroundItem> groundItems = new ConcurrentHashMap<>();
    private final AtomicInteger dropIdSeq = new AtomicInteger(1);

    public Zone(GameMap map, byte zoneId, int maxPlayers) {
        this.map = map;
        this.zoneId = zoneId;
        this.maxPlayers = Math.max(1, maxPlayers);
    }

    public boolean isFull() {
        return players.size() >= maxPlayers;
    }

    public Collection<Player> getPlayers() {
        return players.values();
    }

    public Collection<Mob> getMobs() {
        return mobs.values();
    }

    public Mob getMob(int instanceId) {
        return mobs.get(instanceId);
    }

    public void addMob(Mob mob) {
        mobs.put(mob.instanceId, mob);
    }

    public boolean addPlayer(Player player) {
        if (isFull()) return false;
        players.put(player.id, player);
        player.setZone(this);
        player.mapId = map.template.id;
        player.zoneId = zoneId;
        return true;
    }

    public void removePlayer(Player player) {
        players.remove(player.id);
        if (player.getZone() == this) {
            player.setZone(null);
        }
    }

    public GroundItem spawnGroundItem(short templateId, int quantity, short x, short y, int ownerPlayerId, long nowMs) {
        int id = dropIdSeq.getAndIncrement();
        GroundItem item = new GroundItem(id, templateId, quantity, x, y, ownerPlayerId, nowMs);
        groundItems.put(id, item);
        return item;
    }

    public GroundItem removeGroundItem(int dropId) {
        return groundItems.remove(dropId);
    }

    public void tick(long nowMs) {
        for (Mob mob : mobs.values()) {
            if (mob.tryRespawn(nowMs)) {
                broadcastMobRespawn(mob);
            }
        }
        groundItems.values().removeIf(item -> nowMs - item.spawnedAtMs() >= ConstGame.ITEM_EXPIRE_MS);
    }

    public void broadcast(Message msg, int excludePlayerId) {
        byte[] payload = msg.getData();
        for (Player target : players.values()) {
            if (target.id == excludePlayerId || target.getSession() == null) continue;
            target.getSession().sendMessage(new Message(msg.command, payload));
        }
    }

    private void broadcastMobRespawn(Mob mob) {
        try (Message msg = new Message(Cmd.MOB_RESPAWN)) {
            msg.writer().writeByte(mob.instanceId);
            msg.writer().writeInt(mob.hp);
            broadcast(msg, -1);
        } catch (IOException ignored) {
        }
    }
}
