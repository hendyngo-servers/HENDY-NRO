package com.girlkun.server;

import com.girlkun.database.GirlkunDB;

import java.net.ServerSocket;
import java.awt.GraphicsEnvironment;

import com.girlkun.jdbc.daos.HistoryTransactionDAO;
import com.girlkun.models.boss.BossManager;
import com.girlkun.models.item.Item;
import com.girlkun.models.matches.pvp.DaiHoiVoThuat;
import com.girlkun.models.map.challenge.MartialCongressManager;
import com.girlkun.models.player.Player;
import com.girlkun.network.session.ISession;
import com.girlkun.network.example.MessageSendCollect;
import com.girlkun.network.server.GirlkunServer;
import com.girlkun.network.server.IServerClose;
import com.girlkun.network.server.ISessionAcceptHandler;
import com.girlkun.server.io.MyKeyHandler;
import com.girlkun.server.io.MySession;
import com.girlkun.models.kygui.ShopKyGuiManager;
import com.girlkun.panel.JFramePanel;
import com.girlkun.services.ClanService;
import com.girlkun.services.InventoryServiceNew;
import com.girlkun.services.NgocRongNamecService;
import com.girlkun.services.Service;
import com.girlkun.services.func.TaiXiu;
import com.girlkun.services.func.TopService;
import com.girlkun.utils.Logger;
import com.girlkun.utils.TimeUtil;
import com.girlkun.utils.Util;
import java.net.Socket;

import java.util.*;
import java.util.logging.Level;

public class ServerManager {

    public static String timeStart;

    public static final Map CLIENTS = new HashMap();

    public static String NAME = "HENDY-NRO";
    public static int PORT = 14445;

    private static ServerManager instance;

    public static ServerSocket listenSocket;
    public static boolean isRunning;
    public static long delaylogin;

    public void init() {
        // Loading Manager performs the database and game-template preflight.
        // Do not reset every account's login timestamps during ordinary startup.
        Manager.gI();

        if (Boolean.parseBoolean(System.getenv("HENDY_RESET_LOGIN_STATE_ON_START"))) {
            try {
                GirlkunDB.executeUpdate("update account set last_time_login = '2000-01-01', "
                        + "last_time_logout = '2001-01-01'");
                Logger.warning("[HENDY-NRO] Explicit account login-state reset completed.\n");
            } catch (Exception e) {
                throw new IllegalStateException("Cannot reset account login state", e);
            }
        }

        if (Boolean.parseBoolean(System.getenv("HENDY_ENABLE_HISTORY_CLEANUP"))) {
            HistoryTransactionDAO.deleteHistory();
            Logger.warning("[HENDY-NRO] Explicit history cleanup completed.\n");
        }
    }

    public static ServerManager gI() {
        if (instance == null) {
            instance = new ServerManager();
            instance.init();
        }
        return instance;
    }

    public static void main(String[] args) {
        timeStart = TimeUtil.getTimeNow("dd/MM/yyyy HH:mm:ss");
        ServerManager.gI().run();
        if (!GraphicsEnvironment.isHeadless()) {
            JFramePanel.main(args);
        } else {
            System.out.println("[HENDY-NRO] Headless mode: desktop admin panel is disabled.");
        }
    }

    public void run() {
        long delay = 500;
        delaylogin = System.currentTimeMillis();
        isRunning = true;

//        JFrame frame = new JFrame("Ngọc Rồng HENDY");
//        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        ImageIcon icon = new ImageIcon("C:\\Users\\vt220\\Desktop\\CBRO Potara\\data\\girlkun\\icon\\icon.png");
//        frame.setIconImage(icon.getImage());
//        JPanel panel = new panel();
//        frame.add(panel);
//        frame.pack();
//        frame.setVisible(true);
        activeCommandLine();
        activeGame();
        activeServerSocket();
        Logger.log(Logger.PURPLE_BOLD_BRIGHT, "░░░░░░░░░░░░▄▄\n░░░░░░░░░░░█░░█\n░░░░░░░░░░░█░░█\n░░░░░░░░░░█░░░█\n░░░░░░░░░█░░░░█\n███████▄▄█░░░░░██████▄\n▓▓▓▓▓▓█░░░░░░░░░░░░░░█\n▓▓▓▓▓▓█░░░░░░░░░░░░░░█\n▓▓▓▓▓▓█░░░░░░░░░░░░░░█\n▓▓▓▓▓▓█░░░░░░░░░░░░░░█\n▓▓▓▓▓▓█░░░░░░░░░░░░░░█\n▓▓▓▓▓▓█████░░░░░░░░░█\n██████▀░░░░▀▀██████▀");
//        MaQuaTangManager.gI().init();
        new Thread(DaiHoiVoThuat.gI(), "Thread DHVT").start();

//        ChonAiDay.gI().lastTimeEnd = System.currentTimeMillis() + 300000;
//        new Thread(ChonAiDay.gI() , "Thread ChonAiDay").start();
        TaiXiu.gI().lastTimeEnd = System.currentTimeMillis() + 50000;
        new Thread(TaiXiu.gI(), "Thread TaiXiu").start();

        NgocRongNamecService.gI().initNgocRongNamec((byte) 0);

        new Thread(NgocRongNamecService.gI(), "Thread NRNM").start();

        new Thread(TopService.gI(), "Thread TOP").start();

        new Thread(() -> {
            while (isRunning) {
                try {
                    long start = System.currentTimeMillis();
                    MartialCongressManager.gI().update();
                    ShopKyGuiManager.gI().save();
                    long timeUpdate = System.currentTimeMillis() - start;
                    if (timeUpdate < delay) {
                        Thread.sleep(delay - timeUpdate);
                    }
                } catch (Exception e) {
                    System.out.println("qwert");
                }
            }
        }, "Update dai hoi vo thuat").start();
        try {
            Thread.sleep(1000);
            BossManager.gI().loadBoss();
            Manager.MAPS.forEach(com.girlkun.models.map.Map::initBoss);
        } catch (InterruptedException ex) {
            java.util.logging.Logger.getLogger(BossManager.class.getName()).log(Level.SEVERE, null, ex);
        }

        // Optional Medusa helper bot. Keep credentials and destination out of source control.
        String botHost = System.getenv("HENDY_BOT_HOST");
        String botPortValue = System.getenv("HENDY_BOT_PORT");
        String botUsername = System.getenv("HENDY_BOT_USERNAME");
        String botPassword = System.getenv("HENDY_BOT_PASSWORD");
        String botVersionValue = System.getenv("HENDY_BOT_VERSION");

        if (botHost == null || botHost.isBlank()
                || botUsername == null || botUsername.isBlank()
                || botPassword == null || botPassword.isBlank()) {
            System.out.println("[HENDY-NRO] Helper bot disabled: configure HENDY_BOT_HOST, "
                    + "HENDY_BOT_USERNAME and HENDY_BOT_PASSWORD to enable it.");
        } else {
            try {
                int botPort = Integer.parseInt(
                        botPortValue == null || botPortValue.isBlank() ? "14445" : botPortValue);
                int botVersion = Integer.parseInt(
                        botVersionValue == null || botVersionValue.isBlank() ? "231" : botVersionValue);
                MySession botSession = new MySession(new Socket(botHost, botPort));
                botSession.version = botVersion;
                botSession.login(botUsername, botPassword);
                if (botSession.isConnected() && botSession.player != null) {
                    Manager.medusa = botSession.player;
                    Manager.medusa.isBot = true;
                } else {
                    System.out.println("[HENDY-NRO] Helper bot connection did not complete login.");
                }
            } catch (Exception e) {
                Logger.logException(ServerManager.class, e, "lỗi load bot");
            }
        }
    }

    private void act() throws Exception {
        GirlkunServer.gI().init().setAcceptHandler(new ISessionAcceptHandler() {
            @Override
            public void sessionInit(ISession is) {
//                antiddos girlkun
                if (!canConnectWithIp(is.getIP())) {
                    is.disconnect();
                    return;
                }

                is = is.setMessageHandler(Controller.getInstance())
                        .setSendCollect(new MessageSendCollect())
                        .setKeyHandler(new MyKeyHandler())
                        .startCollect();
            }

            @Override
            public void sessionDisconnect(ISession session) {
                Client.gI().kickSession((MySession) session);
            }
        }).setTypeSessioClone(MySession.class)
                .setDoSomeThingWhenClose(new IServerClose() {
                    @Override
                    public void serverClose() {
                        System.out.println("server close");
                        System.exit(0);
                    }
                })
                .start(PORT);

    }

    private void activeServerSocket() {
        try {
            this.act();
            Logger.success("[HENDY-NRO] TCP game server started on port " + PORT + "\n");
        } catch (Exception e) {
            Logger.logException(ServerManager.class, e, "Không thể mở TCP game server trên cổng " + PORT);
            throw new IllegalStateException("HENDY-NRO TCP listener failed to start on port " + PORT, e);
        }
    }

    /* Legacy socket implementation retained below for source-history context. */
    private void activeServerSocketLegacy() {
        if (true) {
            try {
                this.act();
            } catch (Exception e) {
            }
            return;
        }
//        try {
//            Logger.log(Logger.PURPLE, "Start server......... Current thread: " + Thread.activeCount() + "\n");
//            listenSocket = new ServerSocket(PORT);
//            while (isRunning) {
//                try {
//                    Socket sc = listenSocket.accept();
//                    String ip = (((InetSocketAddress) sc.getRemoteSocketAddress()).getAddress()).toString().replace("/", "");
//                    if (canConnectWithIp(ip)) {
//                        Session session = new Session(sc, ip);
//                        session.ipAddress = ip;
//                    } else {
//                        sc.close();
//                    }
//                } catch (Exception e) {
////                        Logger.logException(ServerManager.class, e);
//                }
//            }
//            listenSocket.close();
//        } catch (Exception e) {
//            Logger.logException(ServerManager.class, e, "Lỗi mở port");
//            System.exit(0);
//        }
    }

    private boolean canConnectWithIp(String ipAddress) {
        Object o = CLIENTS.get(ipAddress);
        if (o == null) {
            CLIENTS.put(ipAddress, 1);
            return true;
        } else {
            int n = Integer.parseInt(String.valueOf(o));
            if (n < Manager.MAX_PER_IP) {
                n++;
                CLIENTS.put(ipAddress, n);
                return true;
            } else {
                return false;
            }
        }
    }

    public void disconnect(MySession session) {
        Object o = CLIENTS.get(session.getIP());
        if (o != null) {
            int n = Integer.parseInt(String.valueOf(o));
            n--;
            if (n < 0) {
                n = 0;
            }
            CLIENTS.put(session.getIP(), n);
        }
    }

    private void activeCommandLine() {
        new Thread(() -> {
            Scanner sc = new Scanner(System.in);
            while (true) {
                String line = sc.nextLine();
                if (line.equals("baotri")) {
                    Maintenance.gI().start(60 * 2);
                } else if (line.equals("athread")) {
                    ServerNotify.gI().notify("HENDY debug server: " + Thread.activeCount());
                } else if (line.equals("nplayer")) {
                    Logger.error("Player in game: " + Client.gI().getPlayers().size() + "\n");
                } else if (line.equals("admin")) {
                    new Thread(() -> {
                        Client.gI().close();
                    }).start();
                } else if (line.startsWith("bang")) {
                    new Thread(() -> {
                        try {
                            ClanService.gI().close();
                            Logger.error("Save " + Manager.CLANS.size() + " bang");
                        } catch (Exception e) {
                            Logger.error("Lỗi save clan!...................................\n");
                        }
                    }).start();
                } else if (line.startsWith("a")) {
                    String a = line.replace("a ", "");
                    Service.getInstance().sendThongBaoAllPlayer(a);
                } else if (line.startsWith("qua")) {
//                    qua=1-1-1-1=1-1-1-1=
//                     qua=playerId - soluong - itemId - so_saophale = optioneId - param=
                    try {
                        List<Item.ItemOption> ios = new ArrayList<>();
                        String[] pagram1 = line.split("=")[1].split("-");
                        String[] pagram2 = line.split("=")[2].split("-");
                        if (pagram1.length == 4 && pagram2.length % 2 == 0) {
                            Player p = Client.gI().getPlayer(Integer.parseInt(pagram1[0]));
                            if (p != null) {
                                for (int i = 0; i < pagram2.length; i += 2) {
                                    ios.add(new Item.ItemOption(Integer.parseInt(pagram2[i]), Integer.parseInt(pagram2[i + 1])));
                                }
                                Item i = Util.sendDo(Integer.parseInt(pagram1[2]), Integer.parseInt(pagram1[3]), ios);
                                i.quantity = Integer.parseInt(pagram1[1]);
                                InventoryServiceNew.gI().addItemBag(p, i);
                                InventoryServiceNew.gI().sendItemBags(p);
                                Service.getInstance().sendThongBao(p, "Admin trả đồ. anh em thông cảm nhé...");
                            } else {
                                System.out.println("Người chơi không online");
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Lỗi quà");
                    }
                } else if (line.equals("clean")) {
                    System.gc();
                    System.err.println("Clean.........");
                }
            }
        }, "Active line").start();
    }

    private void activeGame() {
    }

    public void close(long delay) {
        GirlkunServer.gI().stopConnect();

        isRunning = false;
        try {
            ClanService.gI().close();
        } catch (Exception e) {
            Logger.error("Lỗi save clan!...................................\n");
        }
        ShopKyGuiManager.gI().save();
        Client.gI().close();
        Logger.success("SUCCESSFULLY MAINTENANCE!...................................\n");
        System.exit(0);
    }
}
