import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Dependency-free repository integrity checks.
 * These do not compile the game server or test database/network behaviour.
 */
public final class RepositoryIntegrityTestRunner {
    private static final byte[] PNG_SIGNATURE = new byte[] {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final Pattern ICON_NAME = Pattern.compile("^(\\d+)\\.png$");
    private static int checks;

    private RepositoryIntegrityTestRunner() { }

    public static void main(String[] args) throws Exception {
        verifyIconPack(Path.of("data/girlkun/icon/x1"));
        verifySql(Path.of("Hendy.sql"));
        verifyJdkMetadata(Path.of("nbproject/project.properties"));
        verifyRuntimeConfig(Path.of("data/girlkun/girlkun.properties"));
        verifyBuildDependencies(Path.of("build.xml"));
        verifyDbTemplate(Path.of("data/config/girlkundb.properties.example"));
        System.out.println("PASS: " + checks + " repository-integrity checks succeeded.");
    }

    private static void verifyIconPack(Path directory) throws IOException {
        require(Files.isDirectory(directory), "Icon directory is missing: " + directory);
        Set<Integer> ids = new HashSet<>();
        int count = 0;
        try (Stream<Path> paths = Files.list(directory)) {
            List<Path> files = paths.filter(Files::isRegularFile).toList();
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (!name.toLowerCase(Locale.ROOT).endsWith(".png")) continue;
                Matcher matcher = ICON_NAME.matcher(name);
                require(matcher.matches(), "Icon filename must be numeric: " + name);
                int id = Integer.parseInt(matcher.group(1));
                require(ids.add(id), "Duplicate icon ID: " + id);
                verifyPngSignature(file);
                count++;
            }
        }
        require(count == 725, "Expected 725 x1 PNG files, found " + count);
        for (int id = 0; id <= 724; id++) require(ids.contains(id), "Missing x1 icon ID " + id);
        checks++;
    }

    private static void verifyPngSignature(Path file) throws IOException {
        byte[] actual;
        try (InputStream input = Files.newInputStream(file)) {
            actual = input.readNBytes(PNG_SIGNATURE.length);
        }
        require(actual.length == PNG_SIGNATURE.length, "PNG header is truncated: " + file);
        for (int i = 0; i < PNG_SIGNATURE.length; i++)
            require(actual[i] == PNG_SIGNATURE[i], "Invalid PNG signature: " + file);
        BufferedImage image = ImageIO.read(file.toFile());
        require(image != null, "PNG cannot be decoded: " + file);
        require(image.getWidth() > 0 && image.getHeight() > 0, "PNG has invalid dimensions: " + file);
        checks++;
    }

    private static void verifySql(Path file) throws IOException {
        String sql = Files.readString(file);
        String firstLine;
        try (java.io.BufferedReader reader = Files.newBufferedReader(file)) {
            firstLine = reader.readLine();
        }
        require(firstLine != null && firstLine.startsWith("--"), "Hendy.sql must start with a SQL comment");
        String lowerSql = sql.toLowerCase(Locale.ROOT);
        String[] privateTables = {
            "account", "player", "adminpanel", "mbbank_log", "history_gold",
            "history_transaction", "clan_sv1", "giftcode", "posts", "pariry_session"
        };
        for (String table : privateTables)
            require(!lowerSql.contains("insert into `" + table + "`"),
                    "Public SQL contains a private/dynamic seed for table " + table);
        require(lowerSql.contains("create function split_str"),
                "Hendy.sql must define split_str used by leaderboard queries");
        require(lowerSql.contains("create table `clan_sv1`"),
                "Hendy.sql must define the configured server clan table clan_sv1");
        checks += 4;
    }

    private static void verifyJdkMetadata(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
        require("17".equals(properties.getProperty("javac.source")), "NetBeans javac.source must be 17");
        require("17".equals(properties.getProperty("javac.target")), "NetBeans javac.target must be 17");
        require("com.girlkun.server.ServerManager".equals(properties.getProperty("main.class")),
                "NetBeans main.class does not point to the real ServerManager class");
        checks++;
    }

    private static void verifyRuntimeConfig(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) { properties.load(input); }
        require("NROHENDY".equals(properties.getProperty("server.girlkun.name")),
                "Runtime config must set NROHENDY server.girlkun.name");
        int port = Integer.parseInt(properties.getProperty("server.girlkun.port", "0"));
        require(port > 0 && port <= 65535, "Runtime config must set a valid server.girlkun.port");
        int serverId = Integer.parseInt(properties.getProperty("server.girlkun.sv", "0"));
        require(serverId > 0, "Runtime config must set a positive server.girlkun.sv");
        require(!properties.getProperty("server.girlkun.sv1", "").trim().isEmpty(),
                "Runtime config must set server.girlkun.sv1");
        checks++;
    }

    private static void verifyBuildDependencies(Path file) throws IOException {
        String xml = Files.readString(file);
        String[] names = {"GirlkunNetwork.jar","girlkundb-1.0.0.jar","apache-commons-lang.jar",
            "json_simple-1.1.jar","lombok.jar","okhttp-3.0.0.jar","okio-1.6.0.jar","rxjava-3.1.6.jar"};
        for (String name : names) require(xml.contains(name), "Ant build is missing dependency: " + name);
        require(xml.contains("NROHENDY.jar"), "Ant build must create NROHENDY.jar");
        checks += names.length + 1;
    }

    private static void verifyDbTemplate(Path file) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        require("com.mysql.jdbc.Driver".equals(p.getProperty("girlkun.database.driver")),
            "GirlkunDB template must use the driver's bundled class name");
        require("hendy".equals(p.getProperty("girlkun.database.name")), "DB template must target hendy");
        require("CHANGE_ME".equals(p.getProperty("girlkun.database.pass")), "DB template must not store a live password");
        checks += 3;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
