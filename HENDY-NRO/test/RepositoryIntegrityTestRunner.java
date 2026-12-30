import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Dependency-free repository integrity checks.
 *
 * These checks validate checked-in resources and metadata only. They are not
 * a replacement for compiling the server or exercising its network protocol.
 */
public final class RepositoryIntegrityTestRunner {

    private static final byte[] PNG_SIGNATURE = new byte[] {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final Pattern ICON_NAME = Pattern.compile("^(\\d+)\\.png$");
    private static int checks;

    private RepositoryIntegrityTestRunner() {
    }

    public static void main(String[] args) throws Exception {
        verifyIconPack(Path.of("data/girlkun/icon/x1"));
        verifyIconManifest(Path.of("data/girlkun/icon/icons_manifest.json"));
        verifySqlHeader(Path.of("Hendy.sql"));
        verifyJdkMetadata(Path.of("nbproject/project.properties"));
        System.out.println("PASS: " + checks + " repository-integrity checks succeeded.");
    }

    private static void verifyIconPack(Path directory) throws IOException {
        require(Files.isDirectory(directory), "Icon directory is missing: " + directory);
        Set<Integer> ids = new HashSet<>();
        int count = 0;

        try (Stream<Path> paths = Files.list(directory)) {
            for (Path file : (Iterable<Path>) paths.filter(Files::isRegularFile)::iterator) {
                String name = file.getFileName().toString();
                if (!name.toLowerCase().endsWith(".png")) {
                    continue;
                }
                Matcher matcher = ICON_NAME.matcher(name);
                require(matcher.matches(), "Icon filename must be numeric: " + name);
                int id = Integer.parseInt(matcher.group(1));
                require(ids.add(id), "Duplicate icon ID: " + id);
                verifyPngSignature(file);
                count++;
            }
        }

        require(count == 725, "Expected 725 x1 PNG files, found " + count);
        for (int id = 0; id <= 724; id++) {
            require(ids.contains(id), "Missing x1 icon ID " + id);
        }
        checks++;
    }

    private static void verifyPngSignature(Path file) throws IOException {
        byte[] actual = new byte[PNG_SIGNATURE.length];
        try (InputStream input = Files.newInputStream(file)) {
            int read = input.read(actual);
            require(read == PNG_SIGNATURE.length, "PNG header is truncated: " + file);
        }
        for (int i = 0; i < PNG_SIGNATURE.length; i++) {
            require(actual[i] == PNG_SIGNATURE[i], "Invalid PNG signature: " + file);
        }
        checks++;
    }

    private static void verifyIconManifest(Path file) throws IOException {
        String json = Files.readString(file);
        require(json.contains("\"checkedInPngFiles\": 725"), "Icon manifest count is stale");
        require(json.contains("\"checkedInIdRange\": [\n    0,\n    724\n  ]"),
                "Icon manifest ID range is stale");
        checks++;
    }

    private static void verifySqlHeader(Path file) throws IOException {
        String firstLine;
        try (java.io.BufferedReader reader = Files.newBufferedReader(file)) {
            firstLine = reader.readLine();
        }
        require(firstLine != null && firstLine.startsWith("--"),
                "Hendy.sql must start with a SQL comment (unexpected prefix)");
        checks++;
    }

    private static void verifyJdkMetadata(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
        require("17".equals(properties.getProperty("javac.source")),
                "NetBeans javac.source must be 17");
        require("17".equals(properties.getProperty("javac.target")),
                "NetBeans javac.target must be 17");
        require("com.girlkun.server.ServerManager".equals(properties.getProperty("main.class")),
                "NetBeans main.class does not point to the real ServerManager class");
        checks++;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
