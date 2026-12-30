package network;

import consts.Cmd;
import consts.ConstGame;
import database.DatabaseManager;
import models.GameMap;
import models.Player;
import models.Zone;
import server.ServerManager;
import services.CombatService;
import services.ItemService;
import services.NpcService;
import services.PlayerService;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Routes decrypted client packets to their corresponding game service.
 */
public class MessageHandler {
    private static final Logger LOG = Logger.getLogger(MessageHandler.class.getName());

    private final ServerManager server;
    private final DatabaseManager db;
    private final PlayerService playerService;
    private final CombatService combatService;
    private final ItemService itemService;
    private final NpcService npcService;

    public MessageHandler(ServerManager server, DatabaseManager db, PlayerService playerService,
                          CombatService combatService, ItemService itemService, NpcService npcService) {
        this.server = server;
        this.db = db;
        this.playerService = playerService;
        this.combatService = combatService;
        this.itemService = itemService;
        this.npcService = npcService;
    }

    public void onMessage(Session session, Message msg) {
        try {
            switch (msg.command) {
                case Cmd.GET_SESSION_ID -> session.sendHandshakeKey();
                case Cmd.PING -> session.sendMessage(new Message(Cmd.PING));
                case Cmd.LOGIN -> handleLogin(session, msg);
                case Cmd.PLAYER_MOVE -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        short x = msg.reader().readShort();
                        short y = msg.reader().readShort();
                        playerService.handleMove(p, x, y);
                    }
                }
                case Cmd.CHANGE_MAP -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        short mapId = msg.reader().readShort();
                        playerService.handleChangeMap(p, mapId, (short) 100, (short) 360);
                    }
                }
                case Cmd.PLAYER_ATTACK_MOB -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        int mobId = msg.reader().readUnsignedByte();
                        combatService.handleAttackMob(p, mobId);
                    }
                }
                case Cmd.ITEM_PICKUP -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        itemService.handlePickupItem(p, msg.reader().readInt());
                    }
                }
                case Cmd.ITEM_USE -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        itemService.handleUseItem(p, msg.reader().readUnsignedByte());
                    }
                }
                case Cmd.NPC_MENU -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        npcService.openNpcMenu(p, msg.reader().readShort());
                    }
                }
                case Cmd.NPC_CONFIRM -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        short npcId = msg.reader().readShort();
                        byte select = msg.reader().readByte();
                        npcService.confirmNpcMenu(p, npcId, select);
                    }
                }
                case Cmd.CHAT_MAP -> {
                    Player p = requirePlayer(session);
                    if (p != null) {
                        playerService.handleChatMap(p, msg.reader().readUTF());
                    }
                }
                default -> LOG.fine("Unhandled cmd=" + msg.command + " from session=" + session.getSessionId());
            }
        } catch (IOException e) {
            LOG.warning("Malformed packet cmd=" + msg.command + " from " + session.getRemoteAddress() + ": " + e.getMessage());
        }
    }

    private void handleLogin(Session session, Message msg) throws IOException {
        String username = msg.reader().readUTF().trim();
        String password = msg.reader().readUTF();
        if (username.isEmpty() || password.isEmpty()) {
            sendDialog(session, "Username and password are required.");
            return;
        }

        Optional<DatabaseManager.AccountRecord> accountOpt = db.findAccountByUsername(username);
        if (accountOpt.isEmpty() || accountOpt.get().banned()) {
            sendDialog(session, "Account unavailable or suspended.");
            return;
        }

        DatabaseManager.AccountRecord account = accountOpt.get();
        if (!password.equals(account.password())) {
            sendDialog(session, "Invalid username or password.");
            return;
        }

        session.setAccountId(account.id());
        session.setUsername(account.username());
        session.setRole((byte) (account.isAdmin() ? ConstGame.ROLE_ADMIN : account.role()));
        db.markAccountLogin(account.id(), session.getRemoteAddress());

        Player player = db.loadPlayerByAccountId(account.id()).orElseGet(() -> {
            Player starter = new Player();
            starter.id = account.id();
            starter.accountId = account.id();
            starter.name = account.username();
            starter.skills.add(new Player.LearnedSkill((short) 0, (byte) 1, 0L));
            return starter;
        });
        player.setSession(session);
        session.setPlayer(player);

        GameMap spawnMap = server.getMap(player.mapId);
        if (spawnMap != null) {
            Zone zone = spawnMap.pickAvailableZone();
            if (zone != null) {
                zone.addPlayer(player);
                playerService.sendMapInfo(player, zone);
            }
        }
        playerService.syncStats(player);
        LOG.info("Login account=" + account.username() + " player=" + player.name + " server=sv" + server.getConfig().serverId);
    }

    private Player requirePlayer(Session session) {
        return session.getPlayer();
    }

    private void sendDialog(Session session, String text) {
        try (Message msg = new Message(Cmd.SERVER_DIALOG)) {
            msg.writer().writeUTF(text);
            session.sendMessage(new Message(msg.command, msg.getData()));
        } catch (IOException ignored) {
        }
    }

    public void onDisconnected(Session session, String reason) {
        Player p = session.getPlayer();
        if (p != null) {
            Zone z = p.getZone();
            if (z != null) z.removePlayer(p);
            db.savePlayer(p);
            db.markAccountLogout(p.accountId);
            LOG.info("Logout player=" + p.name + " reason=" + reason);
        }
        server.removeSession(session.getSessionId());
    }
}
