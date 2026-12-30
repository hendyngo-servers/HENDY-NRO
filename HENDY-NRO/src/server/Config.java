package server;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Runtime server configuration loaded from data/girlkun/girlkun.properties
 * (with fallback to data/config/server.properties).
 * Targets the `hendy` MariaDB/MySQL database exported in Hendy.sql.
 */
public class Config {
    public final int serverId;
    public final String serverHost;
    public final int serverPort;
    public final int maxConnections;
    public final String jdbcUrl;
    public final String dbUser;
    public final String dbPassword;
    public final String girlkunDataPath;
    public final int expMultiplier;
    public final boolean maintenanceMode;

    private Config(Properties p) {
        this.serverId = Integer.parseInt(p.getProperty("server.sv", p.getProperty("server.girlkun.sv", p.getProperty("server.id", "1"))));
        this.serverHost = p.getProperty("server.host", "0.0.0.0");
        this.serverPort = Integer.parseInt(p.getProperty("server.port", p.getProperty("server.girlkun.port", "14445")));
        this.maxConnections = Integer.parseInt(p.getProperty("server.max_player", p.getProperty("server.girlkun.maxplayer", p.getProperty("server.maxConnections", "2000"))));
        String dbHost = p.getProperty("database.host", "127.0.0.1");
        String dbPort = p.getProperty("database.port", "3306");
        String dbName = p.getProperty("database.name", "hendy");
        String defaultUrl = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName + "?useSSL=false&serverTimezone=UTC&characterEncoding=utf8mb4";
        this.jdbcUrl = p.getProperty("db.url", defaultUrl);
        this.dbUser = p.getProperty("database.user", p.getProperty("db.user", "root"));
        this.dbPassword = System.getenv().getOrDefault("HENDY_DB_PASSWORD", p.getProperty("database.pass", p.getProperty("db.password", "")));
        this.girlkunDataPath = p.getProperty("server.girlkun.path", "data/girlkun/");
        this.expMultiplier = Integer.parseInt(p.getProperty("server.exp_server", p.getProperty("server.girlkun.expserver", p.getProperty("game.expMultiplier", "1"))));
        this.maintenanceMode = Boolean.parseBoolean(p.getProperty("server.maintenance", p.getProperty("server.girlkun.local", "false")));
    }

    public static Config load(Path path) {
        Properties props = new Properties();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Failed to load config file: " + path, e);
            }
        }
        return new Config(props);
    }
}
