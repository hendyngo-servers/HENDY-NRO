package services;

import consts.Cmd;
import models.GameMap;
import models.Mob;
import models.Player;
import models.Zone;
import network.Message;
import server.ServerManager;

import java.io.IOException;

/**
 * Handles player movement, zone switching, chat broadcasting, and stat sync.
 */
public class PlayerService {
    private final ServerManager server;

    public PlayerService(ServerManager server) {
        this.server = server;
    }

    public void sendMapInfo(Player player, Zone zone) {
        if (player.getSession() == null || zone == null) return;
        try (Message msg = new Message(Cmd.MAP_INFO)) {
            msg.writer().writeShort(zone.map.template.id);
            msg.writer().writeByte(zone.zoneId);
            msg.writer().writeUTF(zone.map.template.name);
            msg.writer().writeShort(player.x);
            msg.writer().writeShort(player.y);
            msg.writer().writeByte(zone.getMobs().size());
            for (Mob mob : zone.getMobs()) {
                msg.writer().writeByte(mob.instanceId);
                msg.writer().writeShort(mob.templateId);
                msg.writer().writeInt(mob.hp);
                msg.writer().writeInt(mob.maxHp);
                msg.writer().writeShort(mob.x);
                msg.writer().writeShort(mob.y);
            }
            player.getSession().sendMessage(new Message(msg.command, msg.getData()));
        } catch (IOException ignored) {
        }
    }

    public void handleMove(Player player, short targetX, short targetY) {
        Zone zone = player.getZone();
        if (zone == null || player.isDead()) return;
        player.clampPosition(targetX, targetY);

        try (Message msg = new Message(Cmd.PLAYER_MOVE)) {
            msg.writer().writeInt(player.id);
            msg.writer().writeShort(player.x);
            msg.writer().writeShort(player.y);
            zone.broadcast(msg, player.id);
        } catch (IOException ignored) {
        }
    }

    public void handleChangeMap(Player player, short targetMapId, short spawnX, short spawnY) {
        GameMap nextMap = server.getMap(targetMapId);
        if (nextMap == null) return;
        Zone nextZone = nextMap.pickAvailableZone();
        if (nextZone == null) return;

        Zone current = player.getZone();
        if (current != null) {
            current.removePlayer(player);
            try (Message rm = new Message(Cmd.PLAYER_REMOVE)) {
                rm.writer().writeInt(player.id);
                current.broadcast(rm, player.id);
            } catch (IOException ignored) {
            }
        }

        player.x = spawnX;
        player.y = spawnY;
        nextZone.addPlayer(player);
        sendMapInfo(player, nextZone);
    }

    public void handleChatMap(Player player, String text) {
        Zone zone = player.getZone();
        if (zone == null || text == null) return;
        String clean = text.trim();
        if (clean.isEmpty()) return;
        if (clean.length() > 140) clean = clean.substring(0, 140);

        try (Message msg = new Message(Cmd.CHAT_MAP)) {
            msg.writer().writeInt(player.id);
            msg.writer().writeUTF(player.name);
            msg.writer().writeUTF(clean);
            zone.broadcast(msg, -1);
        } catch (IOException ignored) {
        }
    }

    public void syncStats(Player player) {
        if (player.getSession() == null) return;
        try (Message msg = new Message(Cmd.ME_LOAD_POINT)) {
            msg.writer().writeLong(player.power);
            msg.writer().writeLong(player.potential);
            msg.writer().writeInt(player.hp);
            msg.writer().writeInt(player.maxHp);
            msg.writer().writeInt(player.mp);
            msg.writer().writeInt(player.maxMp);
            msg.writer().writeInt(player.damage);
            msg.writer().writeInt(player.defense);
            msg.writer().writeByte(player.crit);
            player.getSession().sendMessage(new Message(msg.command, msg.getData()));
        } catch (IOException ignored) {
        }
    }
}
