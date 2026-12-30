package database;

import models.Player;
import models.TemplateModels;
import server.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * JDBC persistence layer executing parameterized statements against the 51-table `hendy` schema (Hendy.sql).
 */
public class DatabaseManager {
    private static final Logger LOG = Logger.getLogger(DatabaseManager.class.getName());
    private final Config config;

    public record AccountRecord(
            int id,
            String username,
            String password,
            int role,
            boolean isAdmin,
            boolean banned,
            int active,
            int thoiVang,
            int vnd,
            int coin,
            int tongNap,
            int serverLogin
    ) {}

    public DatabaseManager(Config config) {
        this.config = config;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.jdbcUrl, config.dbUser, config.dbPassword);
    }

    public boolean testConnection() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1")) {
            return rs.next();
        } catch (SQLException e) {
            LOG.warning("Database connection check failed: " + e.getMessage());
            return false;
        }
    }

    public Optional<AccountRecord> findAccountByUsername(String username) {
        String sql = "SELECT id, username, password, role, is_admin, ban, active, thoi_vang, vnd, coin, tongnap, server_login "
                   + "FROM account WHERE username = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new AccountRecord(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getInt("role"),
                            rs.getBoolean("is_admin"),
                            rs.getShort("ban") != 0,
                            rs.getByte("active"),
                            rs.getInt("thoi_vang"),
                            rs.getInt("vnd"),
                            rs.getInt("coin"),
                            rs.getInt("tongnap"),
                            rs.getInt("server_login")
                    ));
                }
            }
        } catch (SQLException e) {
            LOG.severe("findAccountByUsername failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    public void markAccountLogin(int accountId, String ipAddress) {
        String sql = "UPDATE account SET last_time_login = CURRENT_TIMESTAMP, ip_address = ?, server_login = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ipAddress);
            ps.setInt(2, config.serverId);
            ps.setInt(3, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.warning("markAccountLogin failed: " + e.getMessage());
        }
    }

    public void markAccountLogout(int accountId) {
        String sql = "UPDATE account SET last_time_logout = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.warning("markAccountLogout failed: " + e.getMessage());
        }
    }

    public Optional<Player> loadPlayerByAccountId(int accountId) {
        String sql = "SELECT id, account_id, name, head, gender, have_tennis_space_ship, clan_id_sv1, clan_id_sv2, "
                   + "data_inventory, data_location, data_point, data_magic_tree, items_body, items_bag, items_box, "
                   + "items_box_lucky_round, friends, enemies, data_intrinsic, data_item_time, data_task, data_mabu_egg, "
                   + "data_charm, skills, skills_shortcut, pet, data_black_ball, data_side_task, violate, pointPvp, "
                   + "NguHanhSonPoint, data_card, bill_data, data_item_time_sieu_cap, khi_gas, info_phoban, data_may_do, "
                   + "info_achievement, data_cai_trang_send, data_binh_can, capcs, capTT, item_event, item_doan, mua_tv "
                   + "FROM player WHERE account_id = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Player p = new Player();
                    p.id = rs.getInt("id");
                    p.accountId = rs.getInt("account_id");
                    p.name = rs.getString("name");
                    p.head = rs.getInt("head");
                    p.gender = (byte) rs.getInt("gender");
                    p.haveTennisSpaceShip = rs.getBoolean("have_tennis_space_ship");
                    p.clanIdSv1 = rs.getInt("clan_id_sv1");
                    p.clanIdSv2 = rs.getInt("clan_id_sv2");

                    long[] inv = parseLongArray(rs.getString("data_inventory"));
                    if (inv.length >= 1) p.gold = inv[0];
                    if (inv.length >= 2) p.gem = (int) inv[1];
                    if (inv.length >= 3) p.ruby = (int) inv[2];

                    long[] loc = parseLongArray(rs.getString("data_location"));
                    if (loc.length >= 1) p.mapId = (short) loc[0];
                    if (loc.length >= 2) p.x = (short) loc[1];
                    if (loc.length >= 3) p.y = (short) loc[2];

                    long[] pt = parseLongArray(rs.getString("data_point"));
                    if (pt.length >= 1) p.limitPower = (int) pt[0];
                    if (pt.length >= 2) p.power = pt[1];
                    if (pt.length >= 3) p.potential = pt[2];
                    if (pt.length >= 4) p.stamina = (int) pt[3];
                    if (pt.length >= 5) p.maxStamina = (int) pt[4];
                    if (pt.length >= 6) p.hp = (int) pt[5];
                    if (pt.length >= 7) p.maxHp = (int) pt[6];
                    if (pt.length >= 8) p.damage = (int) pt[7];
                    if (pt.length >= 9) p.defense = (int) pt[8];
                    if (pt.length >= 10) p.crit = (byte) pt[9];
                    if (pt.length >= 11) p.mp = (int) pt[10];
                    if (pt.length >= 12) p.maxMp = (int) pt[11];

                    long[] task = parseLongArray(rs.getString("data_task"));
                    if (task.length >= 1) p.taskId = (short) task[0];
                    if (task.length >= 2) p.taskIndex = (byte) task[1];
                    if (task.length >= 3) p.taskCount = (int) task[2];

                    p.dataMagicTree = nonNull(rs.getString("data_magic_tree"), "[1,5,0,0,0]");
                    p.itemsBodyJson = nonNull(rs.getString("items_body"), "[]");
                    p.itemsBagJson = nonNull(rs.getString("items_bag"), "[]");
                    p.itemsBoxJson = nonNull(rs.getString("items_box"), "[]");
                    p.itemsBoxLuckyRoundJson = nonNull(rs.getString("items_box_lucky_round"), "[]");
                    p.friendsJson = nonNull(rs.getString("friends"), "[]");
                    p.enemiesJson = nonNull(rs.getString("enemies"), "[]");
                    p.dataIntrinsicJson = nonNull(rs.getString("data_intrinsic"), "[]");
                    p.dataItemTimeJson = nonNull(rs.getString("data_item_time"), "[]");
                    p.dataMabuEggJson = nonNull(rs.getString("data_mabu_egg"), "[]");
                    p.dataCharmJson = nonNull(rs.getString("data_charm"), "[]");
                    p.skillsJson = nonNull(rs.getString("skills"), "[]");
                    p.skillsShortcutJson = nonNull(rs.getString("skills_shortcut"), "[]");
                    p.petJson = nonNull(rs.getString("pet"), "[]");
                    p.dataBlackBallJson = nonNull(rs.getString("data_black_ball"), "[]");
                    p.dataSideTaskJson = nonNull(rs.getString("data_side_task"), "[]");
                    p.violate = rs.getInt("violate");
                    p.pointPvp = rs.getInt("pointPvp");
                    p.nguHanhSonPoint = rs.getInt("NguHanhSonPoint");
                    p.dataCardJson = nonNull(rs.getString("data_card"), "[]");
                    p.billDataJson = nonNull(rs.getString("bill_data"), "[]");
                    p.dataItemTimeSieuCapJson = nonNull(rs.getString("data_item_time_sieu_cap"), "[]");
                    p.khiGas = rs.getInt("khi_gas");
                    p.infoPhoBanJson = nonNull(rs.getString("info_phoban"), "[]");
                    p.dataMayDoJson = nonNull(rs.getString("data_may_do"), "[]");
                    p.infoAchievementJson = nonNull(rs.getString("info_achievement"), "[]");
                    p.dataCaiTrangSendJson = nonNull(rs.getString("data_cai_trang_send"), "[]");
                    p.dataBinhCanJson = nonNull(rs.getString("data_binh_can"), "[]");
                    p.capcs = rs.getByte("capcs");
                    p.capTT = rs.getByte("capTT");
                    p.itemEventJson = nonNull(rs.getString("item_event"), "[]");
                    p.itemDoanJson = nonNull(rs.getString("item_doan"), "[]");
                    p.muaTv = rs.getLong("mua_tv");

                    if (p.skills.isEmpty()) {
                        p.skills.add(new Player.LearnedSkill((short) 0, (byte) 1, 0L));
                    }
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            LOG.severe("loadPlayerByAccountId failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    public void savePlayer(Player player) {
        String sql = "UPDATE player SET head=?, clan_id_sv1=?, clan_id_sv2=?, data_inventory=?, data_location=?, "
                   + "data_point=?, data_task=?, items_body=?, items_bag=?, items_box=?, skills=?, "
                   + "pointPvp=?, NguHanhSonPoint=?, khi_gas=?, info_achievement=?, capcs=?, capTT=?, mua_tv=? "
                   + "WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, player.head);
            ps.setInt(2, player.clanIdSv1);
            ps.setInt(3, player.clanIdSv2);
            ps.setString(4, player.encodeInventoryJson());
            ps.setString(5, player.encodeLocationJson());
            ps.setString(6, player.encodePointJson());
            ps.setString(7, player.encodeTaskJson());
            ps.setString(8, player.itemsBodyJson);
            ps.setString(9, player.itemsBagJson);
            ps.setString(10, player.itemsBoxJson);
            ps.setString(11, player.skillsJson);
            ps.setInt(12, player.pointPvp);
            ps.setInt(13, player.nguHanhSonPoint);
            ps.setInt(14, player.khiGas);
            ps.setString(15, player.infoAchievementJson);
            ps.setByte(16, player.capcs);
            ps.setByte(17, player.capTT);
            ps.setLong(18, player.muaTv);
            ps.setInt(19, player.id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.severe("savePlayer failed for playerId=" + player.id + ": " + e.getMessage());
        }
    }

    public List<TemplateModels.MobTemplate> loadMobTemplates() {
        List<TemplateModels.MobTemplate> list = new ArrayList<>();
        String sql = "SELECT id, TYPE, NAME, hp, range_move, speed, dart_type, percent_dame, percent_tiem_nang FROM mob_template ORDER BY id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TemplateModels.MobTemplate(
                        (short) rs.getInt("id"),
                        (byte) rs.getInt("TYPE"),
                        rs.getString("NAME"),
                        rs.getInt("hp"),
                        rs.getShort("range_move"),
                        rs.getShort("speed"),
                        rs.getShort("dart_type"),
                        rs.getShort("percent_dame"),
                        rs.getShort("percent_tiem_nang")
                ));
            }
        } catch (SQLException e) {
            LOG.warning("loadMobTemplates failed: " + e.getMessage());
        }
        return list;
    }

    public List<TemplateModels.NpcTemplate> loadNpcTemplates() {
        List<TemplateModels.NpcTemplate> list = new ArrayList<>();
        String sql = "SELECT id, NAME, head, body, leg, avatar FROM npc_template ORDER BY id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TemplateModels.NpcTemplate(
                        (short) rs.getInt("id"),
                        rs.getString("NAME"),
                        rs.getInt("head"),
                        rs.getInt("body"),
                        rs.getInt("leg"),
                        rs.getInt("avatar")
                ));
            }
        } catch (SQLException e) {
            LOG.warning("loadNpcTemplates failed: " + e.getMessage());
        }
        return list;
    }

    public List<TemplateModels.CaptionTemplate> loadCaptions() {
        List<TemplateModels.CaptionTemplate> list = new ArrayList<>();
        String sql = "SELECT id, NAME FROM caption ORDER BY id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TemplateModels.CaptionTemplate(rs.getInt("id"), rs.getString("NAME")));
            }
        } catch (SQLException e) {
            LOG.warning("loadCaptions failed: " + e.getMessage());
        }
        return list;
    }

    public List<TemplateModels.AchievementTemplate> loadAchievements() {
        List<TemplateModels.AchievementTemplate> list = new ArrayList<>();
        String sql = "SELECT id, info1, info2, count_purpose, gem FROM achievement ORDER BY id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new TemplateModels.AchievementTemplate(
                        rs.getInt("id"),
                        rs.getString("info1"),
                        rs.getString("info2"),
                        rs.getInt("count_purpose"),
                        rs.getInt("gem")
                ));
            }
        } catch (SQLException e) {
            LOG.warning("loadAchievements failed: " + e.getMessage());
        }
        return list;
    }

    public void logTransaction(String player1, String player2, String items1, String items2,
                               String bag1Before, String bag2Before, String bag1After, String bag2After) {
        String sql = "INSERT INTO history_transaction (player_1, player_2, item_player_1, item_player_2, "
                   + "bag_1_before_tran, bag_2_before_tran, bag_1_after_tran, bag_2_after_tran) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, player1);
            ps.setString(2, player2);
            ps.setString(3, items1);
            ps.setString(4, items2);
            ps.setString(5, bag1Before);
            ps.setString(6, bag2Before);
            ps.setString(7, bag1After);
            ps.setString(8, bag2After);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.warning("logTransaction failed: " + e.getMessage());
        }
    }

    private static String nonNull(String value, String fallback) {
        return value == null ? fallback : value;
    }

    private static long[] parseLongArray(String json) {
        if (json == null) return new long[0];
        String trimmed = json.trim();
        if (trimmed.startsWith("[")) trimmed = trimmed.substring(1);
        if (trimmed.endsWith("]")) trimmed = trimmed.substring(0, trimmed.length() - 1);
        if (trimmed.isBlank()) return new long[0];
        String[] parts = trimmed.split(",");
        long[] out = new long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String token = parts[i].trim().replace("\"", "");
            try {
                out[i] = Long.parseLong(token);
            } catch (NumberFormatException ignored) {
                out[i] = 0L;
            }
        }
        return out;
    }
}
