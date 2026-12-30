import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/**
 * Read-only MySQL/MariaDB preflight for the HENDY-NRO schema.
 * It never inserts, updates, or deletes player/account data.
 */
public final class DatabasePreflight {
    private static final List<String> REQUIRED_TABLES = List.of(
        "account", "player", "part", "small_version", "clan_sv1",
        "dhvt_template", "skill_template", "head_avatar", "flag_bag",
        "intrinsic", "task_main_template", "achievement",
        "side_task_template", "item_template", "item_option_template",
        "caption", "img_by_name", "mob_template", "shop_ky_gui",
        "npc_template", "map_template", "radar"
    );

    private DatabasePreflight() { }

    public static void main(String[] args) throws Exception {
        String url = required("HENDY_DB_URL");
        String user = required("HENDY_DB_USER");
        String password = System.getenv().getOrDefault("HENDY_DB_PASSWORD", "");

        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            if (!connection.isValid(5)) {
                throw new IllegalStateException("JDBC connection is not valid");
            }
            System.out.println("PASS: MySQL/MariaDB JDBC connection established.");

            try (Statement statement = connection.createStatement()) {
                for (String table : REQUIRED_TABLES) {
                    try (ResultSet rs = statement.executeQuery("SELECT 1 FROM `" + table + "` LIMIT 0")) {
                        if (rs == null) throw new IllegalStateException("Cannot query table " + table);
                    }
                }
                System.out.println("PASS: " + REQUIRED_TABLES.size() + " required game tables are queryable.");

                try (ResultSet rs = statement.executeQuery("SELECT split_str('hendy,nro,server', ',', 2)")) {
                    if (!rs.next() || !"nro".equals(rs.getString(1))) {
                        throw new IllegalStateException("split_str SQL function returned an unexpected result");
                    }
                }
                System.out.println("PASS: split_str compatibility function works.");
            }
        }
    }

    private static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable " + key);
        }
        return value;
    }
}
