package server;

import consts.ConstGame;
import database.DatabaseManager;
import models.GameMap;
import network.MessageHandler;
import network.Session;
import services.CombatService;
import services.ItemService;
import services.NpcService;
import services.PlayerService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * Primary HENDY-NRO server entry point managing networking, tick loop, and shutdown.
 */
public class ServerManager {
    private static final Logger LOG = Logger.getLogger(ServerManager.class.getName());

    private final Config config;
    private final DatabaseManager db;
    private final GameDataManager data;
    private final MessageHandler handler;
    private final Map<Integer, Session> sessions = new ConcurrentHashMap<>();
    private final AtomicInteger nextSessionId = new AtomicInteger(1);
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ServerSocket serverSocket;

    public ServerManager(Config config) {
        this.config = config;
        this.db = new DatabaseManager(config);
        this.data = new GameDataManager();
        PlayerService playerService = new PlayerService(this);
        ItemService itemService = new ItemService();
        CombatService combatService = new CombatService(playerService, itemService);
        NpcService npcService = new NpcService();
        this.handler = new MessageHandler(this, db, playerService, combatService, itemService, npcService);
    }

    public void start() throws IOException {
        LOG.info("Starting " + ConstGame.SERVER_NAME + " v" + ConstGame.SERVER_VERSION + " (serverId=sv" + config.serverId + ", data=" + config.girlkunDataPath + ")");
        boolean dbReady = db.testConnection();
        LOG.info(dbReady ? "Database `hendy` connectivity verified." : "Running without live DB (import Hendy.sql into database `hendy` to enable persistence).");

        data.loadFromDatabaseOrDefaults(db, dbReady);
        LOG.info("Loaded " + data.maps.size() + " maps, " + data.mobTemplates.size() + " mob templates, " + data.npcTemplates.size() + " npc templates.");

        serverSocket = new ServerSocket();
        serverSocket.bind(new InetSocketAddress(config.serverHost, config.serverPort));
        running.set(true);

        scheduler.scheduleAtFixedRate(this::tickWorld, ConstGame.GAME_TICK_MS, ConstGame.GAME_TICK_MS, TimeUnit.MILLISECONDS);
        Runtime.getRuntime().addShutdownHook(new Thread(this::stop, "hendy-shutdown"));

        LOG.info("Listening for game clients on " + config.serverHost + ":" + config.serverPort);
        while (running.get()) {
            Socket socket = serverSocket.accept();
            if (sessions.size() >= config.maxConnections) {
                socket.close();
                continue;
            }
            int sid = nextSessionId.getAndIncrement();
            Session session = new Session(sid, socket, handler);
            sessions.put(sid, session);
            session.start();
        }
    }

    private void tickWorld() {
        long now = System.currentTimeMillis();
        for (GameMap map : data.maps.values()) {
            map.tick(now);
        }
        for (Session session : sessions.values()) {
            if (now - session.getLastActivityMs() > ConstGame.SESSION_TIMEOUT_MS) {
                session.disconnect("idle-timeout");
            }
        }
    }

    public void stop() {
        if (!running.compareAndSet(true, false)) return;
        LOG.info("Shutting down " + ConstGame.SERVER_NAME + "...");
        scheduler.shutdownNow();
        for (Session session : sessions.values()) {
            session.disconnect("server-shutdown");
        }
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
        }
    }

    public Config getConfig() {
        return config;
    }

    public GameMap getMap(short mapId) {
        return data.maps.get(mapId);
    }

    public void removeSession(int sessionId) {
        sessions.remove(sessionId);
    }

    public static void main(String[] args) throws IOException {
        Path girlkunProps = Path.of("data", "girlkun", "girlkun.properties");
        Path configPath = java.nio.file.Files.exists(girlkunProps)
                ? girlkunProps
                : Path.of("data", "config", "server.properties");
        LOG.info("Loading configuration from " + configPath);
        Config config = Config.load(configPath);
        new ServerManager(config).start();
    }
}
